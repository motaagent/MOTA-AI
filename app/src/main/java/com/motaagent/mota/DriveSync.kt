package com.motaagent.mota

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Keeps one file in the hidden app folder of the user's own Google Drive. MOTA has no server,
 * and this access cannot see any of the user's other files. Call off the main thread.
 */
object DriveSync {
    const val SCOPE = "https://www.googleapis.com/auth/drive.appdata"
    private const val NAME = "mota-backup.json"
    private const val FILES = "https://www.googleapis.com/drive/v3/files"
    private const val UPLOAD = "https://www.googleapis.com/upload/drive/v3/files"

    private fun call(token: String, url: String, method: String = "GET", type: String? = null, body: ByteArray? = null): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15000
            connection.readTimeout = 60000
            connection.setRequestProperty("Authorization", "Bearer $token")
            // HttpURLConnection has no PATCH; Google accepts it this way.
            connection.requestMethod = if (method == "PATCH") "POST" else method
            if (method == "PATCH") connection.setRequestProperty("X-HTTP-Method-Override", "PATCH")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", type)
                connection.outputStream.use { it.write(body) }
            }
            val code = connection.responseCode
            if (code !in 200..299) error("Google Drive: $code")
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun find(token: String): String? {
        val query = URLEncoder.encode("name='$NAME'", "UTF-8")
        val files = JSONObject(call(token, "$FILES?spaces=appDataFolder&q=$query&fields=files(id)")).getJSONArray("files")
        return if (files.length() == 0) null else files.getJSONObject(0).getString("id")
    }

    fun download(token: String): String? = find(token)?.let { call(token, "$FILES/$it?alt=media") }

    fun upload(token: String, json: String) {
        val id = find(token) ?: JSONObject(
            call(
                token, FILES, "POST", "application/json; charset=utf-8",
                JSONObject().put("name", NAME).put("parents", org.json.JSONArray().put("appDataFolder")).toString().toByteArray()
            )
        ).getString("id")
        call(token, "$UPLOAD/$id?uploadType=media", "PATCH", "application/json; charset=utf-8", json.toByteArray())
    }
}
