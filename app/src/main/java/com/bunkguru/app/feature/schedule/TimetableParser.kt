package com.bunkguru.app.feature.schedule

import com.bunkguru.app.core.domain.util.CsvParser
import com.bunkguru.app.core.network.GeminiClient
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class ParsedSlot(
    val subjectName: String,
    val professor: String = "",
    val dayOfWeek: Int, // 0=Mon..6=Sun
    val startTime: String,
    val endTime: String,
    val room: String = "unknown",
    val slotType: String = "theory", // theory or practical
    val confidence: Double = 1.0,
) {
    companion object {
        fun fromJsonObject(obj: JsonObject): ParsedSlot {
            fun str(key: String): String? = obj[key]?.jsonPrimitive?.contentOrNull
            fun intVal(key: String): Int? =
                obj[key]?.jsonPrimitive?.intOrNull ?: str(key)?.toIntOrNull()
            fun doubleVal(key: String): Double? =
                obj[key]?.jsonPrimitive?.doubleOrNull ?: str(key)?.toDoubleOrNull()

            return ParsedSlot(
                subjectName = str("subjectName") ?: "Unknown Subject",
                professor = str("professor").orEmpty(),
                dayOfWeek = (intVal("dayOfWeek") ?: 0).coerceIn(0, 6),
                startTime = str("startTime") ?: "09:00",
                endTime = str("endTime") ?: "10:00",
                room = str("room") ?: "unknown",
                slotType = if (str("slotType").equals("practical", ignoreCase = true)) {
                    "practical"
                } else {
                    "theory"
                },
                confidence = doubleVal("confidence") ?: 1.0,
            )
        }
    }
}

@Singleton
class TimetableParser @Inject constructor(
    private val geminiClient: GeminiClient,
) {
    suspend fun parseImages(imagesBytes: List<ByteArray>): List<ParsedSlot> {
        val objects = geminiClient.parseTimetable(text = "", imagesBytes = imagesBytes)
        return objects?.map(ParsedSlot::fromJsonObject).orEmpty()
    }

    suspend fun parseText(rawText: String): List<ParsedSlot> {
        val objects = geminiClient.parseTimetable(text = rawText)
        if (!objects.isNullOrEmpty()) {
            return objects.map(ParsedSlot::fromJsonObject)
        }
        return parseWithRegex(rawText)
    }

    companion object {
        private val FULL_DAY_NAMES = listOf(
            "monday",
            "tuesday",
            "wednesday",
            "thursday",
            "friday",
            "saturday",
            "sunday",
        )
        private val TIME_RANGE_COLON_REGEX = Regex(
            """(\d{1,2}:\d{2})\s*(?:AM|PM|am|pm)?\s*(?:-|to)\s*(\d{1,2}:\d{2})\s*(?:AM|PM|am|pm)?""",
            RegexOption.IGNORE_CASE,
        )
        private val SIMPLE_TIME_RANGE_REGEX = Regex("""(\d{1,2})\s*-\s*(\d{1,2})""")

        fun parseCsv(csvContent: String): List<ParsedSlot> {
            val rows = CsvParser.parseRows(csvContent)
            if (rows.isEmpty()) return emptyList()

            val header = rows.first().map { it.lowercase() }
            var dayIdx = header.indexOfFirst { it.contains("day") }
            var timeIdx = header.indexOfFirst { it.contains("time") }
            var subjectIdx = header.indexOfFirst { it.contains("subject") || it.contains("course") }
            val roomIdx = header.indexOfFirst { it.contains("room") || it.contains("venue") }

            if (dayIdx == -1) dayIdx = 0
            if (timeIdx == -1) timeIdx = 1
            if (subjectIdx == -1) subjectIdx = 2

            val slots = mutableListOf<ParsedSlot>()
            for (i in 1 until rows.size) {
                val row = rows[i]
                if (row.size <= subjectIdx) continue
                val subjectStr = row[subjectIdx]
                if (subjectStr.trim().isEmpty()) continue

                val dayStr = row.getOrNull(dayIdx).orEmpty()
                val timeStr = row.getOrNull(timeIdx).orEmpty()
                val roomStr = if (roomIdx != -1) {
                    row.getOrNull(roomIdx)?.ifBlank { "unknown" } ?: "unknown"
                } else {
                    "unknown"
                }

                val dayOfWeek = detectDay(dayStr) ?: 0
                val timePair = detectTimeRange(timeStr)

                slots += ParsedSlot(
                    subjectName = subjectStr,
                    dayOfWeek = dayOfWeek,
                    startTime = timePair?.first ?: "09:00",
                    endTime = timePair?.second ?: "10:00",
                    room = roomStr,
                    confidence = 0.9,
                )
            }
            return slots
        }

        fun parseWithRegex(text: String): List<ParsedSlot> {
            val slots = mutableListOf<ParsedSlot>()
            var currentDay = -1

            for (rawLine in text.lines()) {
                val trimmedLine = rawLine.trim()
                if (trimmedLine.isEmpty()) continue

                val detectedDay = detectDay(rawLine)
                if (detectedDay != null) {
                    currentDay = detectedDay
                    if (trimmedLine.length < 10) continue
                }

                if (currentDay == -1) continue

                val (startTime, endTime) = detectTimeRange(rawLine) ?: continue
                var subjectPart = rawLine
                    .replace(TIME_RANGE_COLON_REGEX, "")
                    .replace(SIMPLE_TIME_RANGE_REGEX, "")

                val dayStr = FULL_DAY_NAMES[currentDay]
                subjectPart = subjectPart
                    .replace(Regex(dayStr, RegexOption.IGNORE_CASE), "")
                    .trim()

                if (subjectPart.isEmpty()) continue

                slots += ParsedSlot(
                    subjectName = subjectPart,
                    dayOfWeek = currentDay,
                    startTime = startTime,
                    endTime = endTime ?: addHour(startTime),
                    confidence = 0.6,
                )
            }
            return slots
        }

        internal fun detectDay(text: String): Int? {
            val lower = text.lowercase()
            return when {
                lower.contains("monday") || lower.contains("mon") -> 0
                lower.contains("tuesday") || lower.contains("tue") -> 1
                lower.contains("wednesday") || lower.contains("wed") -> 2
                lower.contains("thursday") || lower.contains("thu") -> 3
                lower.contains("friday") || lower.contains("fri") -> 4
                lower.contains("saturday") || lower.contains("sat") -> 5
                lower.contains("sunday") || lower.contains("sun") -> 6
                else -> null
            }
        }

        internal fun detectTimeRange(text: String): Pair<String, String?>? {
            val match = TIME_RANGE_COLON_REGEX.find(text)
            if (match != null) {
                val start = padHour(match.groupValues[1])
                val end = padHour(match.groupValues[2])
                return start to end
            }

            val simpleMatch = SIMPLE_TIME_RANGE_REGEX.find(text)
            if (simpleMatch != null) {
                val s = simpleMatch.groupValues[1].toIntOrNull()
                val e = simpleMatch.groupValues[2].toIntOrNull()
                if (s != null && e != null) {
                    return "${s.toString().padStart(2, '0')}:00" to
                        "${e.toString().padStart(2, '0')}:00"
                }
            }
            return null
        }

        private fun padHour(hhmm: String): String =
            if (hhmm.length == 4) "0$hhmm" else hhmm

        private fun addHour(time: String): String = runCatching {
            val parts = time.split(':')
            val h = parts[0].toInt() + 1
            "${h.toString().padStart(2, '0')}:${parts[1]}"
        }.getOrDefault(time)
    }
}
