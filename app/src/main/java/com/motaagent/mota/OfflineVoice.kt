package com.motaagent.mota

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.os.Process
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

/** eSpeak NG, through src/main/cpp/motaspeak.c. Only the Dhwani voice uses it. */
object Espeak {
    external fun init(dataPath: ByteArray): Boolean
    external fun phonemes(text: ByteArray, voice: ByteArray): ByteArray
}

/** One offline voice model. Used from one background thread. */
private interface Engine {
    val rate: Int
    fun load(step: (String) -> Unit)
    /** One function per sentence, each making its sound. */
    fun sentences(text: String): List<() -> FloatArray>
    fun close()
}

private fun session(context: Context, asset: String): OrtSession {
    val model = context.assets.open(asset).use { it.readBytes() }
    return OrtSession.SessionOptions().use { options ->
        options.setIntraOpNumThreads(2)
        // 32-bit ARM can crash on the optimised form of a small (int8) model.
        if (!Process.is64Bit()) options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.NO_OPT)
        OrtEnvironment.getEnvironment().createSession(model, options)
    }
}

/** Runs the model and returns its first output, the sound. */
private fun OrtSession.sound(inputs: Map<String, OnnxTensor>): FloatArray = try {
    run(inputs).use { result ->
        val buffer = (result.get(0) as OnnxTensor).floatBuffer
        FloatArray(buffer.remaining()).also { buffer.get(it) }
    }
} finally {
    inputs.values.forEach { it.close() }
}

private fun tensor(values: LongArray) = OnnxTensor.createTensor(OrtEnvironment.getEnvironment(), values)
private fun tensor(values: FloatArray) = OnnxTensor.createTensor(OrtEnvironment.getEnvironment(), values)
private fun row(values: LongArray) = OnnxTensor.createTensor(OrtEnvironment.getEnvironment(), arrayOf(values))

/** Shobdo Voice (Apache-2.0), the Bangladeshi female speaker. */
private class ShobdoEngine(private val context: Context) : Engine {
    override val rate = 24000
    private val text = ShobdoText(context)
    private var model: OrtSession? = null

    override fun load(step: (String) -> Unit) {
        step("pronunciation")
        text.parts("হ্যাঁ")
        step("model")
        model = session(context, "shobdo/voice.onnx")
    }

    override fun sentences(text: String) = this.text.parts(text).map { part ->
        {
            model!!.sound(
                mapOf(
                    "tokens" to row(part.ids),
                    "weight" to row(part.weights),
                    "voice" to tensor(longArrayOf(2)), // bd_female
                    "speed" to tensor(floatArrayOf(1f)),
                    "pitch_shift" to tensor(floatArrayOf(0f)),
                    "pitch_range" to tensor(floatArrayOf(1f))
                )
            )
        }
    }

    override fun close() {
        model?.close()
        text.close()
    }
}

/** The Piper voice bn_BD-google-medium, the one the Dhwani project uses for Bengali. */
private class PiperEngine(private val context: Context) : Engine {
    override var rate = 22050
        private set
    private var model: OrtSession? = null
    private var map: Map<String, List<Long>> = emptyMap()
    private var espeakVoice = "bn"
    private var speakers = 1
    private var scales = floatArrayOf(0.667f, 1f, 0.8f)

    override fun load(step: (String) -> Unit) {
        step("library")
        System.loadLibrary("motaspeak")
        val folder = File(context.filesDir, "piper1")
        val done = File(folder, "ready")
        if (!done.exists()) {
            copy("espeak-ng-data", File(folder, "espeak-ng-data"))
            done.createNewFile()
        }
        step("espeak")
        check(Espeak.init(folder.path.toByteArray())) { "eSpeak could not start" }
        val config = JSONObject(context.assets.open("piper/voice.json").bufferedReader().use { it.readText() })
        rate = config.getJSONObject("audio").getInt("sample_rate")
        espeakVoice = config.getJSONObject("espeak").getString("voice")
        speakers = config.optInt("num_speakers", 1)
        config.optJSONObject("inference")?.let {
            scales = floatArrayOf(
                it.optDouble("noise_scale", 0.667).toFloat(),
                it.optDouble("length_scale", 1.0).toFloat(),
                it.optDouble("noise_w", 0.8).toFloat()
            )
        }
        val ids = config.getJSONObject("phoneme_id_map")
        map = ids.keys().asSequence().associateWith { key ->
            val list = ids.getJSONArray(key)
            List(list.length()) { list.getLong(it) }
        }
        step("model")
        model = session(context, "piper/voice.onnx")
    }

    private fun copy(asset: String, target: File) {
        val children = context.assets.list(asset).orEmpty()
        if (children.isEmpty()) {
            target.parentFile?.mkdirs()
            context.assets.open(asset).use { input -> target.outputStream().use { input.copyTo(it) } }
        } else {
            children.forEach { copy("$asset/$it", File(target, it)) }
        }
    }

    override fun sentences(text: String) = PiperText.sentences(text).mapNotNull { sentence ->
        val phonemes = PiperText.phonemes(sentence) {
            String(Espeak.phonemes(it.toByteArray(), espeakVoice.toByteArray()))
        }
        PiperText.ids(phonemes, map)?.let { ids ->
            {
                val inputs = mutableMapOf(
                    "input" to row(ids),
                    "input_lengths" to tensor(longArrayOf(ids.size.toLong())),
                    "scales" to tensor(scales)
                )
                if (speakers > 1) inputs["sid"] = tensor(longArrayOf(0))
                model!!.sound(inputs)
            }
        }
    }

    override fun close() {
        model?.close()
    }
}

/** MOTA's offline voices, made entirely on the phone. */
class OfflineVoice(private val context: Context) {
    private val main = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    // Sound is played on its own thread, so that the next piece is made meanwhile.
    private val speakers = Executors.newSingleThreadExecutor()
    @Volatile var volume = 1f
    @Volatile private var current: AudioTrack? = null
    /** Short answers said before are not made again. Used on the worker thread only. */
    private val kept = object : LinkedHashMap<String, ShortArray>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ShortArray>?) = size > 40
    }
    private var engine: Engine? = null
    private var engineName = ""

    @Volatile private var generation = 0
    @Volatile var speaking = false
        private set

    // Says which step was running, so that a crash in native code is noticed next time
    // and does not repeat on every start. A new app version tries again.
    private fun crashNote(name: String) = File(context.noBackupFilesDir, "voice-step-22-$name")

    /** Lets the user try again after a crash. */
    fun retry(name: String) {
        crashNote(name).delete()
    }

    /** Loads on first use. Only one model stays in memory, for small phones. */
    private fun engine(name: String): Engine {
        engine?.let { if (engineName == name) return it }
        engine?.close()
        engine = null
        val note = crashNote(name)
        val fresh = if (name == DHWANI) PiperEngine(context) else ShobdoEngine(context)
        try {
            fresh.load { note.writeText(it) }
        } catch (error: Throwable) {
            fresh.close()
            note.delete() // An ordinary error, not a crash.
            throw error
        }
        engine = fresh
        engineName = name
        return fresh
    }

    /** Makes the sound for a whole text without playing it; used by the device test. */
    fun render(text: String, name: String): Pair<FloatArray, Int> {
        val voice = engine(name)
        val parts = voice.sentences(text).map { it() }
        crashNote(name).delete()
        val all = FloatArray(parts.sumOf { it.size })
        var at = 0
        parts.forEach {
            it.copyInto(all, at)
            at += it.size
        }
        return all to voice.rate
    }

    /** The callbacks run on the main thread. */
    fun speak(text: String, name: String, onStart: () -> Unit, onDone: () -> Unit, onFail: (String) -> Unit) {
        val mine = ++generation
        speaking = true
        worker.execute {
            if (mine != generation) return@execute
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            val note = crashNote(name)
            var track: AudioTrack? = null
            var written = 0
            var playing: Future<*>? = null
            val ready = LinkedBlockingQueue<ShortArray>(3)
            val finished = AtomicBoolean(false)
            val result = runCatching {
                check(!note.exists()) {
                    tr("আগের বার অ্যাপ বন্ধ হয়ে গিয়েছিল, ধাপ: ", "the app closed last time, at step: ") + note.readText()
                }
                try {
                    val voice = engine(name)
                    fun play(sound: ShortArray) {
                        if (playing == null) {
                            val player = player(voice.rate).also { track = it; current = it }
                            player.play()
                            main.post { if (mine == generation) onStart() }
                            playing = speakers.submit {
                                while (mine == generation) {
                                    val next = ready.poll(50, TimeUnit.MILLISECONDS)
                                    if (next == null) {
                                        if (finished.get() && ready.isEmpty()) break
                                        continue
                                    }
                                    var at = 0
                                    while (at < next.size && mine == generation) {
                                        player.setVolume(volume)
                                        val count = player.write(next, at, minOf(2400, next.size - at))
                                        check(count > 0) { "audio output failed" }
                                        at += count
                                        written += count
                                    }
                                }
                            }
                        }
                        while (mine == generation && playing?.isDone != true && !ready.offer(sound, 50, TimeUnit.MILLISECONDS)) Unit
                    }
                    for (chunk in Chunks.split(text)) {
                        if (mine != generation) break
                        val key = "$name|$chunk"
                        val before = kept[key]
                        if (before != null) {
                            play(before)
                            continue
                        }
                        val made = ArrayList<ShortArray>()
                        for (make in voice.sentences(chunk)) {
                            if (mine != generation) break
                            // Only the first sound after loading is watched.
                            if (note.exists()) note.writeText("sound")
                            val sound = pcm(make())
                            note.delete()
                            made.add(sound)
                            play(sound)
                        }
                        if (chunk.length <= 80 && made.size == 1 && mine == generation) kept[key] = made[0]
                    }
                } finally {
                    // Reaching here means nothing crashed.
                    note.delete()
                    finished.set(true)
                }
                playing?.get()
                // Wait for the end of the sound.
                var waited = 0
                while (mine == generation && waited < 200 && (track?.playbackHeadPosition ?: written) < written) {
                    Thread.sleep(50)
                    waited++
                }
            }
            finished.set(true)
            runCatching { playing?.get() }
            runCatching {
                track?.pause()
                track?.flush()
                track?.release()
            }
            if (mine != generation) return@execute
            speaking = false
            main.post {
                if (mine != generation) return@post
                result.fold({ onDone() }, { onFail(it.message.orEmpty()) })
            }
        }
    }

    /** 16-bit sound at an even loudness. */
    private fun pcm(samples: FloatArray): ShortArray {
        var peak = 0f
        samples.forEach { peak = maxOf(peak, abs(it)) }
        val gain = if (peak > 0) 0.9f * 32767 / peak else 0f
        return ShortArray(samples.size) { (samples[it] * gain).toInt().toShort() }
    }

    private fun player(rate: Int) = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
        )
        .setAudioFormat(
            AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
        )
        .setBufferSizeInBytes(maxOf(rate, AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT) * 2))
        .build()

    fun stop() {
        generation++
        speaking = false
        // Silence at once, even while the next sentence is still being made.
        runCatching {
            current?.pause()
            current?.flush()
        }
        current = null
    }

    companion object {
        const val SHOBDO = "shobdo"
        const val DHWANI = "dhwani"
    }
}
