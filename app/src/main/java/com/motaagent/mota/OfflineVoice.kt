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
import kotlin.math.abs

/** eSpeak NG, through src/main/cpp/motaspeak.c. */
object Espeak {
    external fun init(dataPath: ByteArray): Boolean
    external fun phonemes(text: ByteArray, voice: ByteArray): ByteArray
}

/** MOTA's own Bengali voices (Tiny-Swara), made entirely on the phone. */
class OfflineVoice(private val context: Context) {
    private val main = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    private var session: OrtSession? = null
    private var frontend: BanglaFrontend? = null

    // Says which step was running, so that a crash in native code is noticed next time
    // and does not repeat on every start. A new app version tries again.
    private val crashNote = File(context.noBackupFilesDir, "voice-step-21")

    /** Lets the user try again after a crash. */
    fun retry() {
        crashNote.delete()
    }

    @Volatile private var generation = 0
    @Volatile var speaking = false
        private set

    /** Loads on first use, so the app starts fast and no memory is used until needed. */
    private fun load() {
        if (session != null) return
        crashNote.writeText("1-library")
        System.loadLibrary("motaspeak")
        val folder = File(context.filesDir, "swara1")
        val done = File(folder, "ready")
        if (!done.exists()) {
            copy("swara/espeak-ng-data", File(folder, "espeak-ng-data"))
            done.createNewFile()
        }
        crashNote.writeText("2-espeak")
        check(Espeak.init(folder.path.toByteArray())) { "eSpeak could not start" }
        val json = JSONObject(context.assets.open("swara/lexicon.json").bufferedReader().use { it.readText() })
        val lexicon = json.keys().asSequence().associateWith { json.getString(it) }
        frontend = BanglaFrontend(lexicon) { text, voice ->
            String(Espeak.phonemes(text.toByteArray(), voice.toByteArray()))
        }
        crashNote.writeText("3-model")
        val model = context.assets.open("swara/model.onnx").use { it.readBytes() }
        val options = OrtSession.SessionOptions().apply {
            setIntraOpNumThreads(2)
            // 32-bit ARM can crash on the optimised form of a small (int8) model.
            if (!Process.is64Bit()) setOptimizationLevel(OrtSession.SessionOptions.OptLevel.NO_OPT)
        }
        session = OrtEnvironment.getEnvironment().createSession(model, options)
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

    /** 16-bit, 24 kHz, mono sound for one sentence. */
    private fun make(sentence: String, voice: Int): ShortArray? {
        val tokens = frontend!!.tokens(sentence) ?: return null
        val env = OrtEnvironment.getEnvironment()
        val inputs = mapOf(
            "tokens" to OnnxTensor.createTensor(env, arrayOf(tokens.ids)),
            "stress" to OnnxTensor.createTensor(env, arrayOf(tokens.stress)),
            "voice" to OnnxTensor.createTensor(env, longArrayOf(voice.toLong())),
            "speed" to OnnxTensor.createTensor(env, floatArrayOf(1f)),
            "pitch_shift" to OnnxTensor.createTensor(env, floatArrayOf(0f)),
            "pitch_range" to OnnxTensor.createTensor(env, floatArrayOf(1f))
        )
        try {
            session!!.run(inputs).use { result ->
                val buffer = (result.get("audio").get() as OnnxTensor).floatBuffer
                val samples = FloatArray(buffer.remaining()).also { buffer.get(it) }
                var peak = 0f
                samples.forEach { peak = maxOf(peak, abs(it)) }
                val gain = if (peak > 0) 0.9f * 32767 / peak else 0f
                return ShortArray(samples.size) { (samples[it] * gain).toInt().toShort() }
            }
        } finally {
            inputs.values.forEach { it.close() }
        }
    }

    /** voice 0 is BF, 1 is BM. The callbacks run on the main thread. */
    fun speak(text: String, voice: Int, onStart: () -> Unit, onDone: () -> Unit, onFail: (String) -> Unit) {
        val mine = ++generation
        speaking = true
        worker.execute {
            var track: AudioTrack? = null
            var written = 0
            if (mine != generation) return@execute
            if (crashNote.exists()) {
                speaking = false
                val step = crashNote.readText()
                main.post {
                    if (mine == generation) {
                        onFail(tr("আগের বার অ্যাপ বন্ধ হয়ে গিয়েছিল, ধাপ: ", "the app closed last time, at step: ") + step)
                    }
                }
                return@execute
            }
            val result = runCatching {
                load()
                for (sentence in BanglaFrontend.sentences(text)) {
                    if (mine != generation) break
                    if (crashNote.exists()) crashNote.writeText("4-sound")
                    val sound = make(sentence, voice)
                    crashNote.delete()
                    if (sound == null) continue
                    val player = track ?: player().also {
                        track = it
                        it.play()
                        main.post { if (mine == generation) onStart() }
                    }
                    var at = 0
                    while (at < sound.size && mine == generation) {
                        val count = player.write(sound, at, minOf(2400, sound.size - at))
                        check(count > 0) { "audio output failed" }
                        at += count
                        written += count
                    }
                }
                // Wait for the end of the sound.
                var waited = 0
                while (mine == generation && waited < 200 && (track?.playbackHeadPosition ?: written) < written) {
                    Thread.sleep(50)
                    waited++
                }
            }
            // Reaching here means nothing crashed.
            crashNote.delete()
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

    private fun player() = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
        )
        .setAudioFormat(
            AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(24000)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
        )
        .setBufferSizeInBytes(9600)
        .build()

    fun stop() {
        generation++
        speaking = false
    }
}
