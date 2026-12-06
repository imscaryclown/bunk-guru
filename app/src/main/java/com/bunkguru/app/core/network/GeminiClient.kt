package com.bunkguru.app.core.network

import android.util.Base64
import com.bunkguru.app.BuildConfig
import com.bunkguru.app.core.common.IoDispatcher
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject

/**
 * Clean Ktor REST client for Gemini multimodal/text OCR with valid cascading fallback models
 * (`gemini-2.5-flash-lite` -> `gemini-2.5-flash`), MIME detection, per-attempt timeout,
 * and 503 retry backoff.
 */
@Singleton
class GeminiClient @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    companion object {
        private val FALLBACK_MODELS = listOf(
            "gemini-2.5-flash-lite",
            "gemini-2.5-flash",
        )
        private const val ATTEMPT_TIMEOUT_MS = 30_000L
        private const val RETRY_503_BACKOFF_MS = 1_500L
        private const val MAX_ATTEMPTS_PER_MODEL = 2

        fun detectMimeType(bytes: ByteArray): String {
            if (bytes.size >= 8 &&
                bytes[0] == 0x89.toByte() &&
                bytes[1] == 0x50.toByte() &&
                bytes[2] == 0x4E.toByte() &&
                bytes[3] == 0x47.toByte()
            ) {
                return "image/png"
            }
            if (bytes.size >= 2 &&
                bytes[0] == 0xFF.toByte() &&
                bytes[1] == 0xD8.toByte()
            ) {
                return "image/jpeg"
            }
            if (bytes.size >= 4 &&
                bytes[0] == 0x52.toByte() &&
                bytes[1] == 0x49.toByte() &&
                bytes[2] == 0x46.toByte() &&
                bytes[3] == 0x46.toByte()
            ) {
                return "image/webp"
            }
            return "image/jpeg"
        }

        fun extractJsonArrayObjects(raw: String, json: Json): List<JsonObject> {
            var text = raw.trim()
            val startIdx = text.indexOf('[')
            val endIdx = text.lastIndexOf(']')
            if (startIdx != -1 && endIdx >= startIdx) {
                text = text.substring(startIdx, endIdx + 1)
            } else {
                if (text.startsWith("```json")) {
                    text = text.removePrefix("```json")
                } else if (text.startsWith("```")) {
                    text = text.removePrefix("```")
                }
                if (text.endsWith("```")) {
                    text = text.removeSuffix("```")
                }
                text = text.trim()
            }

            return runCatching {
                val array = json.decodeFromString<JsonArray>(text)
                array.mapNotNull { it as? JsonObject }
            }.getOrDefault(emptyList())
        }
    }

    suspend fun parseSubjects(
        text: String,
        imagesBytes: List<ByteArray> = emptyList(),
    ): List<JsonObject>? = withContext(ioDispatcher) {
        val sourceContext = if (imagesBytes.isNotEmpty()) {
            "the provided images"
        } else {
            "the following text"
        }
        val textSection = if (text.trim().isNotEmpty()) {
            "\nText to parse:\n\"\"\"\n$text\n\"\"\"\n"
        } else {
            ""
        }

        val prompt = """
            You are an expert college subject and attendance parser. Extract subjects and their attendance counts from $sourceContext.
            Respond ONLY with a valid JSON array of objects. No markdown formatting, no backticks, no explanations.
            If you can't parse anything, return an empty array [].

            INSTRUCTIONS:
            1. Extract ONLY the clean core subject name into "subjectName" (e.g. "Data Base management System", "Java Programming"). Strip out course codes, prefixes, or section tags.
            2. In attendance tables:
               - Rows marked with "(PP)", "Theory", or "Lecture" represent theory lectures.
               - Rows marked with "(PR)", "Practical", or "Lab" represent practical/lab sessions.
               - "Attended/Delivered: X/Y" or "X/Y" means X classes attended out of Y total classes held.
            3. If a subject appears with both theory "(PP)" and practical "(PR)" rows, MERGE THEM into a single object:
               - "totalClasses": theory classes held
               - "attendedClasses": theory classes attended
               - "hasPractical": true
               - "practicalTotal": practical classes held
               - "practicalAttended": practical classes attended
            4. If a subject only has practical classes, set "hasPractical": true, "practicalTotal" and "practicalAttended" accordingly, and set "totalClasses": 0, "attendedClasses": 0.
            $textSection
            Required JSON format:
            [
              {
                "subjectName": "String",
                "professor": "String (optional, empty if not found)",
                "totalClasses": 16,
                "attendedClasses": 11,
                "hasPractical": true,
                "practicalTotal": 6,
                "practicalAttended": 6,
                "confidence": 0.95
              }
            ]
        """.trimIndent()

        val rawResponse = generateContentWithFallback(prompt, imagesBytes) ?: return@withContext null
        extractJsonArrayObjects(rawResponse, json)
    }

    suspend fun parseTimetable(
        text: String,
        imagesBytes: List<ByteArray> = emptyList(),
    ): List<JsonObject>? = withContext(ioDispatcher) {
        val sourceContext = if (imagesBytes.isNotEmpty()) {
            "the provided images"
        } else {
            "the following text"
        }
        val textSection = if (text.trim().isNotEmpty()) {
            "\nText to parse:\n\"\"\"\n$text\n\"\"\"\n"
        } else {
            ""
        }

        val prompt = """
            You are an expert timetable schedule parser. Extract class schedules from $sourceContext.
            Respond ONLY with a valid JSON array of objects. No markdown formatting, no backticks, no explanations.
            If you can't parse anything, return an empty array [].

            INSTRUCTIONS:
            1. For "subjectName", extract ONLY the clean core subject name (e.g. "Data Base management System", "Java Programming"). Ignore and strip degree/semester prefixes (e.g. "Btech_AIDS II 2025-2026 Sem III -") and trailing course codes/sections.
            2. For "dayOfWeek", map the day: 0 for Monday, 1 for Tuesday, 2 for Wednesday, 3 for Thursday, 4 for Friday, 5 for Saturday, 6 for Sunday. Check any day header (e.g., "Oct 9, Friday" -> 4, "Oct 6, Tuesday" -> 1).
            3. For "slotType", identify whether the class is theory or practical:
               - "(PR)" or "Practical" or "Lab" indicates 'practical'.
               - "(PP)" or "Theory" or "Lecture" indicates 'theory'.
               - Default to 'theory' if unspecified.
            4. Extract room numbers (e.g. "GU_AI-114", "GU_AI-225") into the "room" field.
            5. Extract professor/faculty name (e.g. "Puri Dr. Vartika", "Singh Dr.Pooja") into "professor".
            6. Format "startTime" and "endTime" strictly in HH:MM format (24-hour).
            $textSection
            Required JSON format:
            [
              {
                "subjectName": "String (core subject only, no prefixes/suffixes)",
                "professor": "String (optional, empty if not found)",
                "dayOfWeek": 0,
                "startTime": "08:30",
                "endTime": "09:20",
                "room": "GU_AI-114",
                "slotType": "theory",
                "confidence": 0.95
              }
            ]
        """.trimIndent()

        val rawResponse = generateContentWithFallback(prompt, imagesBytes) ?: return@withContext null
        extractJsonArrayObjects(rawResponse, json)
    }

    suspend fun parseAttendanceForSubjects(
        imagesBytes: List<ByteArray>,
        expectedSubjects: List<String>,
    ): List<JsonObject>? = withContext(ioDispatcher) {
        val expectedList = expectedSubjects.joinToString(", ") { "\"$it\"" }
        val prompt = """
            You are an expert college attendance parser. Extract subjects and their attendance counts from the provided images.
            Target subjects in the user's tracker:
            [$expectedList]

            INSTRUCTIONS:
            1. Examine all attendance tables and rows in the provided image(s).
            2. For each subject you see, match it to the closest subject from the target list above (including acronyms like "EDP", "CN", "DBMS", course codes, or abbreviations). If it matches a target subject, use that target subject's exact name. If there are other subjects in the image not in the target list, also include them using their clean name from the image.
            3. Distinguish theory and practical:
               - Rows with "(PP)", "Theory", or "Lecture" represent theory classes -> map to "attendedClasses" and "totalClasses".
               - Rows with "(PR)", "Practical", or "Lab" represent practical classes -> map to "practicalAttended" and "practicalTotal".
            4. "Attended/Delivered: X/Y" means X classes attended and Y total classes delivered/conducted.
            5. Merge theory and practical counts for the same subject into a single JSON object.
            6. Do NOT confuse attendance percentage (e.g. 85%) with class counts. Only extract whole number counts of classes.

            Respond ONLY with a valid JSON array of objects. No markdown formatting, no backticks, no explanations.
            If no attendance tables or rows are found, return [].

            Required JSON format:
            [
              {
                "subjectName": "String",
                "totalClasses": 10,
                "attendedClasses": 8,
                "practicalTotal": 0,
                "practicalAttended": 0
              }
            ]
        """.trimIndent()

        val rawResponse = generateContentWithFallback(prompt, imagesBytes) ?: return@withContext null
        extractJsonArrayObjects(rawResponse, json)
    }

    private suspend fun generateContentWithFallback(
        prompt: String,
        imagesBytes: List<ByteArray>,
    ): String? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) return null

        val parts = buildList {
            add(GeminiPart(text = prompt))
            for (bytes in imagesBytes) {
                add(
                    GeminiPart(
                        inlineData = GeminiInlineData(
                            mimeType = detectMimeType(bytes),
                            data = Base64.encodeToString(bytes, Base64.NO_WRAP),
                        ),
                    ),
                )
            }
        }
        val requestBody = GeminiRequest(contents = listOf(GeminiContent(parts = parts)))

        for (model in FALLBACK_MODELS) {
            for (attempt in 1..MAX_ATTEMPTS_PER_MODEL) {
                try {
                    val response: HttpResponse = withTimeout(ATTEMPT_TIMEOUT_MS) {
                        httpClient.post(
                            "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey",
                        ) {
                            contentType(ContentType.Application.Json)
                            setBody(requestBody)
                        }
                    }

                    val bodyText = response.bodyAsText()
                    if (!response.status.isSuccess()) {
                        val isOverloaded = response.status.value == 503 ||
                            bodyText.contains("demand", ignoreCase = true)
                        if (isOverloaded && attempt < MAX_ATTEMPTS_PER_MODEL) {
                            delay(RETRY_503_BACKOFF_MS)
                            continue
                        }
                        break
                    }

                    val parsed = json.decodeFromString<GeminiResponse>(bodyText)
                    val text = parsed.candidates
                        .firstOrNull()
                        ?.content
                        ?.parts
                        ?.mapNotNull { it.text }
                        ?.joinToString("\n")
                        ?.trim()
                    if (!text.isNullOrEmpty()) return text
                } catch (_: TimeoutCancellationException) {
                    // Switch immediately to next fallback model on timeout
                    break
                } catch (_: Throwable) {
                    if (attempt < MAX_ATTEMPTS_PER_MODEL) {
                        delay(RETRY_503_BACKOFF_MS)
                    }
                }
            }
        }
        return null
    }

    @Serializable
    private data class GeminiRequest(
        val contents: List<GeminiContent>,
    )

    @Serializable
    private data class GeminiContent(
        val parts: List<GeminiPart>,
    )

    @Serializable
    private data class GeminiPart(
        val text: String? = null,
        @SerialName("inline_data") val inlineData: GeminiInlineData? = null,
    )

    @Serializable
    private data class GeminiInlineData(
        @SerialName("mime_type") val mimeType: String,
        val data: String,
    )

    @Serializable
    private data class GeminiResponse(
        val candidates: List<GeminiCandidate> = emptyList(),
    )

    @Serializable
    private data class GeminiCandidate(
        val content: GeminiResponseContent? = null,
    )

    @Serializable
    private data class GeminiResponseContent(
        val parts: List<GeminiResponsePart> = emptyList(),
    )

    @Serializable
    private data class GeminiResponsePart(
        val text: String? = null,
    )
}
