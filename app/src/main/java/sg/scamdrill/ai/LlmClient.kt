package sg.scamdrill.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ChatMessage(val role: String, val content: String)

class LlmException(message: String) : Exception(message)

/**
 * Minimal client for any OpenAI-compatible /chat/completions endpoint.
 * The default config points at Google Gemini's OpenAI-compatible API.
 *
 * Hackathon note: the API key is compiled into the APK, so anyone with the APK can extract it.
 * Use a key with a low spending limit, or put a small proxy server in front of the AI for a public release.
 */
class LlmClient(
    private val baseUrl: String,
    private val apiKey: String,
    private val model: String,
) {
    val isConfigured: Boolean get() = apiKey.isNotBlank()

    suspend fun complete(
        messages: List<ChatMessage>,
        temperature: Double,
        jsonOutput: Boolean = false,
    ): String = withContext(Dispatchers.IO) {
        if (!isConfigured) throw LlmException("LLM_API_KEY is not set")

        val body = JSONObject().apply {
            put("model", model)
            put("temperature", temperature)
            put("messages", JSONArray().apply {
                messages.forEach { put(JSONObject().put("role", it.role).put("content", it.content)) }
            })
            if (jsonOutput) put("response_format", JSONObject().put("type", "json_object"))
        }

        val conn = (URL(baseUrl.trimEnd('/') + "/chat/completions").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 60_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Authorization", "Bearer $apiKey")
        }

        try {
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw LlmException("HTTP $code ${errorMessage(text)}")

            val content = JSONObject(text)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .optString("content")
            if (content.isBlank()) throw LlmException("empty reply")
            content
        } finally {
            conn.disconnect()
        }
    }

    private fun errorMessage(text: String): String =
        runCatching { JSONObject(text).getJSONObject("error").optString("message") }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: text.take(200)
}
