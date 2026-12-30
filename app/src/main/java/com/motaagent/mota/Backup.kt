package com.motaagent.mota

import org.json.JSONArray
import org.json.JSONObject

/** What moves to another phone: memories, notes, tasks and talk. API keys never do. */
data class Backup(
    val memories: List<String>,
    val notes: List<String>,
    val tasks: List<String>,
    val talk: List<Message>
) {
    fun toJson(): String = JSONObject()
        .put("memories", JSONArray(memories))
        .put("notes", JSONArray(notes))
        .put("tasks", JSONArray(tasks))
        .put("talk", JSONArray().also { array ->
            talk.forEach {
                array.put(JSONObject().put("user", it.fromUser).put("text", it.text).put("ai", it.ai).put("time", it.time))
            }
        })
        .toString()

    /** Nothing on either side is lost: both are put together. */
    fun merge(other: Backup) = Backup(
        (memories + other.memories).distinct(),
        (notes + other.notes).distinct(),
        (tasks + other.tasks).distinct(),
        (talk + other.talk).distinctBy { Triple(it.time, it.fromUser, it.text) }.sortedBy { it.time }
    )

    companion object {
        fun read(json: String): Backup {
            val o = JSONObject(json)
            fun list(name: String) = o.optJSONArray(name)?.let { a -> List(a.length()) { a.getString(it) } }.orEmpty()
            val talk = o.optJSONArray("talk")?.let { a ->
                List(a.length()) {
                    val m = a.getJSONObject(it)
                    Message(m.getBoolean("user"), m.getString("text"), m.optBoolean("ai"), m.getLong("time"))
                }
            }.orEmpty()
            return Backup(list("memories"), list("notes"), list("tasks"), talk)
        }
    }
}
