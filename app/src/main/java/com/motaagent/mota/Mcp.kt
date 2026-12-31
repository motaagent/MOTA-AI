package com.motaagent.mota

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** An MCP server the user added. The token stays on this phone and only goes to this address. */
data class McpServer(val name: String, val url: String, val token: String)

data class McpTool(val server: McpServer, val name: String, val description: String, val inputs: String)

data class ToolCall(val server: String, val tool: String, val args: JSONObject)

/** Small client for MCP over Streamable HTTP: list tools and call one. Call off the main thread. */
object Mcp {
    /** Reads "TOOL: server|tool|{json}" from the first line of an AI reply. */
    fun parseCall(reply: String): ToolCall? {
        val line = reply.trim()
        if (!line.startsWith("TOOL:")) return null
        val parts = line.removePrefix("TOOL:").split("|", limit = 3)
        if (parts.size < 2) return null
        val raw = parts.getOrElse(2) { "" }.trim()
        val args = runCatching { JSONObject(raw.ifEmpty { "{}" }) }.getOrNull() ?: return null
        return ToolCall(parts[0].trim(), parts[1].trim(), args)
    }

    /** Lines of the tool list the AI is told about. */
    fun describe(tools: List<McpTool>): String = tools.take(40).joinToString("\n") {
        "- ${it.server.name}|${it.name}: ${it.description.take(150)} arguments: ${it.inputs.take(300)}"
    }

    fun tools(server: McpServer): List<McpTool> = session(server) { request ->
        val list = request("tools/list", JSONObject()).optJSONArray("tools") ?: JSONArray()
        List(list.length()) {
            val o = list.getJSONObject(it)
            val inputs = o.optJSONObject("inputSchema")?.optJSONObject("properties")?.toString() ?: "{}"
            McpTool(server, o.getString("name"), o.optString("description"), inputs)
        }
    }

    fun call(server: McpServer, tool: String, args: JSONObject): String = session(server) { request ->
        val result = request("tools/call", JSONObject().put("name", tool).put("arguments", args))
        val content = result.optJSONArray("content") ?: JSONArray()
        val text = (0 until content.length()).joinToString("\n") { content.getJSONObject(it).optString("text") }.trim()
        val shown = text.ifEmpty { result.toString() }.take(4000)
        if (result.optBoolean("isError")) "Error: $shown" else shown
    }

    private fun <T> session(server: McpServer, work: ((String, JSONObject) -> JSONObject) -> T): T {
        check(server.url.startsWith("https://")) { "MCP address must start with https://" }
        var sessionId: String? = null
        var id = 0

        fun post(body: JSONObject, expect: Int?): JSONObject {
            val connection = URL(server.url).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "POST"
                connection.instanceFollowRedirects = false
                connection.connectTimeout = 15000
                connection.readTimeout = 45000
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Accept", "application/json, text/event-stream")
                connection.setRequestProperty("MCP-Protocol-Version", "2025-06-18")
                if (server.token.isNotEmpty()) connection.setRequestProperty("Authorization", "Bearer ${server.token}")
                sessionId?.let { connection.setRequestProperty("Mcp-Session-Id", it) }
                connection.outputStream.use { it.write(body.toString().toByteArray()) }
                check(connection.responseCode in 200..299) { "MCP server code ${connection.responseCode}" }
                connection.getHeaderField("Mcp-Session-Id")?.let { sessionId = it }
                if (expect == null) return JSONObject()
                val reader = connection.inputStream.bufferedReader()
                if (connection.contentType.orEmpty().startsWith("text/event-stream")) {
                    while (true) {
                        val line = reader.readLine() ?: break
                        if (!line.startsWith("data:")) continue
                        val message = runCatching { JSONObject(line.removePrefix("data:").trim()) }.getOrNull() ?: continue
                        if (message.optInt("id", -1) == expect) return message
                    }
                    error("MCP server sent no answer")
                }
                return JSONObject(reader.readText())
            } finally {
                connection.disconnect()
            }
        }

        fun request(method: String, params: JSONObject): JSONObject {
            val number = ++id
            val message = post(JSONObject().put("jsonrpc", "2.0").put("id", number).put("method", method).put("params", params), number)
            message.optJSONObject("error")?.let { error("MCP: " + it.optString("message").take(200)) }
            return message.getJSONObject("result")
        }

        request(
            "initialize",
            JSONObject().put("protocolVersion", "2025-06-18").put("capabilities", JSONObject())
                .put("clientInfo", JSONObject().put("name", "MOTA").put("version", "6.0"))
        )
        post(JSONObject().put("jsonrpc", "2.0").put("method", "notifications/initialized"), null)
        return work(::request)
    }
}
