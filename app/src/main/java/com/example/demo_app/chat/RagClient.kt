package com.example.demo_app.chat

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

data class SourceRef(
    val docId: String,
    val title: String,
    val confidence: String,
    val generalContext: Boolean,
)

data class AskResult(
    val answer: String,
    val refused: Boolean,
    val sources: List<SourceRef>,
    val notes: List<String>,
)

sealed interface AskOutcome {
    data class Success(val result: AskResult) : AskOutcome
    data class Failure(val message: String) : AskOutcome
}

/** Talks to rag_server.py. Blocking network work runs on Dispatchers.IO. */
class RagClient(
    private val baseUrl: String = RagConfig.BASE_URL,
    private val apiKey: String? = RagConfig.API_KEY,
) {
    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .readTimeout(240, TimeUnit.SECONDS) // CPU inference on the server can be slow
        .build()

    private val jsonType = "application/json; charset=utf-8".toMediaType()

    /** Give a question, a YOLO class name, or both. */
    suspend fun ask(question: String?, className: String?): AskOutcome = withContext(Dispatchers.IO) {
        val payload = JSONObject().apply {
            if (!question.isNullOrBlank()) put("question", question.trim())
            if (!className.isNullOrBlank()) put("class_name", className)
        }
        val request = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/ask")
            .post(payload.toString().toRequestBody(jsonType))
            .apply { if (!apiKey.isNullOrBlank()) header("X-API-Key", apiKey) }
            .build()
        try {
            http.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (response.isSuccessful) AskOutcome.Success(parse(text))
                else AskOutcome.Failure(errorMessage(response.code, text))
            }
        } catch (e: SocketTimeoutException) {
            AskOutcome.Failure("The server took too long to answer. The model may still be loading; try again in a minute.")
        } catch (e: IOException) {
            AskOutcome.Failure("Can't reach the knowledge server. Check that it is running and that the phone is on the same network.")
        } catch (e: JSONException) {
            AskOutcome.Failure("The server sent a reply the app couldn't read.")
        }
    }

    private fun parse(text: String): AskResult {
        val json = JSONObject(text)
        val sources = json.optJSONArray("sources")?.let { arr ->
            (0 until arr.length()).map { i ->
                val s = arr.getJSONObject(i)
                SourceRef(
                    docId = s.getString("doc_id"),
                    title = s.getString("title"),
                    confidence = s.optString("confidence"),
                    generalContext = s.optBoolean("general_context"),
                )
            }
        }.orEmpty()
        val notes = json.optJSONArray("notes")?.let { arr ->
            (0 until arr.length()).map { arr.getString(it) }
        }.orEmpty()
        return AskResult(
            answer = json.getString("answer"),
            refused = json.optBoolean("refused"),
            sources = sources,
            notes = notes,
        )
    }

    private fun errorMessage(code: Int, body: String): String {
        val serverMessage = try {
            JSONObject(body).optString("error")
        } catch (e: JSONException) {
            ""
        }
        return when (code) {
            401 -> "The server rejected the request (check the API key)."
            502 -> serverMessage.ifBlank { "The language model on the server isn't available." }
            else -> serverMessage.ifBlank { "Server error ($code)." }
        }
    }
}
