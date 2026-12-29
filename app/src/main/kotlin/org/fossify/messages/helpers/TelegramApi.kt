package org.fossify.messages.helpers

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object TelegramApi {
    private const val API_BASE = "https://api.telegram.org/bot"
    private const val CONNECT_TIMEOUT_MS = 5000
    private const val READ_TIMEOUT_MS = 5000
    private const val MAX_UPDATES = 100
    private const val HTTP_SUCCESS_DIVISOR = 100
    private const val HTTP_OK_CLASS = 2

    data class TelegramResult(val success: Boolean, val error: String? = null)
    data class DetectedChat(val chatId: String? = null, val error: String? = null)

    fun sendMessage(token: String, chatId: String, text: String): TelegramResult {
        val body = encodeParams(
            listOf(
                "chat_id" to chatId,
                "text" to text,
                "parse_mode" to "HTML",
                "disable_web_page_preview" to "true"
            )
        )
        val response = request(token.trim(), "sendMessage", body)
        return TelegramResult(success = response.error == null, error = response.error)
    }

    fun detectChatId(token: String): DetectedChat {
        val response = get("${API_BASE}${token.trim()}/getUpdates?limit=$MAX_UPDATES")
        if (response.error != null) {
            return DetectedChat(error = response.error)
        }
        return DetectedChat(chatId = parseLatestChatId(response.body))
    }

    private fun parseLatestChatId(body: String?): String? {
        if (body == null) return null
        return runCatching {
            val updates = Json.parseToJsonElement(body).jsonObject["result"] as? JsonArray
            updates.orEmpty().asReversed().firstNotNullOfOrNull { element ->
                val update = element.jsonObject
                val message = update["message"] as? JsonObject
                    ?: update["edited_message"] as? JsonObject
                    ?: update["channel_post"] as? JsonObject
                message?.let { extractChatId(it) }
            }
        }.getOrNull()
    }

    private fun extractChatId(message: JsonObject): String? {
        val chat = message["chat"] as? JsonObject ?: return null
        return chat["id"]?.jsonPrimitive?.contentOrNull
    }

    private fun request(token: String, method: String, body: String): ApiResponse {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL("$API_BASE$token/$method").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            }
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            return readResponse(connection)
        } catch (e: IOException) {
            return ApiResponse(error = e.message ?: e.javaClass.simpleName)
        } finally {
            connection?.disconnect()
        }
    }

    private fun get(url: String): ApiResponse {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
            }
            return readResponse(connection)
        } catch (e: IOException) {
            return ApiResponse(error = e.message ?: e.javaClass.simpleName)
        } finally {
            connection?.disconnect()
        }
    }

    private fun readResponse(connection: HttpURLConnection): ApiResponse {
        val code = connection.responseCode
        val stream = if (code / HTTP_SUCCESS_DIVISOR == HTTP_OK_CLASS) {
            connection.inputStream
        } else {
            connection.errorStream
        }
        val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
        if (code / HTTP_SUCCESS_DIVISOR == HTTP_OK_CLASS) {
            return ApiResponse(body = body)
        }
        return ApiResponse(body = body, error = parseDescription(body) ?: "HTTP $code")
    }

    private fun parseDescription(body: String): String? {
        return runCatching {
            Json.parseToJsonElement(body).jsonObject["description"]?.jsonPrimitive?.contentOrNull
        }.getOrNull()
    }

    private fun encodeParams(params: List<Pair<String, String>>): String {
        return params.joinToString("&") { (key, value) ->
            "${URLEncoder.encode(key, Charsets.UTF_8.name())}=${URLEncoder.encode(value, Charsets.UTF_8.name())}"
        }
    }

    private data class ApiResponse(val body: String? = null, val error: String? = null)
}
