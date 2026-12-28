/*
 * Turns text into phonemes with eSpeak NG (GPL-3.0), for MOTA's offline voice.
 * Text travels as UTF-8 bytes, because Java's own string format differs from it.
 */
#include <stdlib.h>
#include <string.h>
#include <espeak-ng/speak_lib.h>

int mota_init(const char *data_path) {
    return espeak_Initialize(AUDIO_OUTPUT_RETRIEVAL, 0, data_path, espeakINITIALIZE_DONT_EXIT) > 0;
}

/* Returns the IPA phonemes of the text, "_" between phonemes; the caller frees it. */
char *mota_phonemes(const char *text, const char *voice) {
    size_t length = 0, room = 256;
    char *out = calloc(room, 1);
    if (!out || espeak_SetVoiceByName(voice) != EE_OK) return out;
    const void *rest = text;
    while (rest) {
        const char *part = espeak_TextToPhonemes(&rest, espeakCHARS_UTF8, 0x02 | ('_' << 8));
        if (!part) break;
        size_t add = strlen(part);
        if (length + add + 2 > room) {
            room = (length + add + 2) * 2;
            char *bigger = realloc(out, room);
            if (!bigger) break;
            out = bigger;
        }
        out[length++] = ' ';
        memcpy(out + length, part, add + 1);
        length += add;
    }
    return out;
}

#ifndef MOTA_NO_JNI
#include <jni.h>

static char *to_c(JNIEnv *env, jbyteArray bytes) {
    jsize size = (*env)->GetArrayLength(env, bytes);
    char *text = calloc((size_t) size + 1, 1);
    if (text) (*env)->GetByteArrayRegion(env, bytes, 0, size, (jbyte *) text);
    return text;
}

JNIEXPORT jboolean JNICALL
Java_com_motaagent_mota_Espeak_init(JNIEnv *env, jobject self, jbyteArray path) {
    char *data = to_c(env, path);
    jboolean ok = data && mota_init(data);
    free(data);
    return ok;
}

JNIEXPORT jbyteArray JNICALL
Java_com_motaagent_mota_Espeak_phonemes(JNIEnv *env, jobject self, jbyteArray text, jbyteArray voice) {
    char *words = to_c(env, text), *name = to_c(env, voice);
    char *result = words && name ? mota_phonemes(words, name) : NULL;
    jsize size = result ? (jsize) strlen(result) : 0;
    jbyteArray out = (*env)->NewByteArray(env, size);
    if (out && size) (*env)->SetByteArrayRegion(env, out, 0, size, (const jbyte *) result);
    free(words);
    free(name);
    free(result);
    return out;
}
#endif
