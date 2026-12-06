package com.bunkguru.app.feature.subjects

import com.bunkguru.app.core.domain.util.CsvParser
import com.bunkguru.app.core.network.GeminiClient
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class ParsedSubject(
    val subjectName: String,
    val professor: String = "",
    val totalClasses: Int = 0,
    val attendedClasses: Int = 0,
    val hasPractical: Boolean = false,
    val practicalTotal: Int = 0,
    val practicalAttended: Int = 0,
    val confidence: Double = 1.0,
) {
    companion object {
        fun fromJsonObject(obj: JsonObject): ParsedSubject {
            fun str(key: String): String? = obj[key]?.jsonPrimitive?.contentOrNull
            fun intVal(key: String): Int =
                obj[key]?.jsonPrimitive?.intOrNull
                    ?: str(key)?.toIntOrNull()
                    ?: 0
            fun boolVal(key: String): Boolean {
                val prim = obj[key]?.jsonPrimitive ?: return false
                return prim.booleanOrNull ?: prim.contentOrNull.equals("true", ignoreCase = true)
            }
            fun doubleVal(key: String): Double =
                obj[key]?.jsonPrimitive?.doubleOrNull
                    ?: str(key)?.toDoubleOrNull()
                    ?: 1.0

            return ParsedSubject(
                subjectName = str("subjectName") ?: "Unknown Subject",
                professor = str("professor").orEmpty(),
                totalClasses = intVal("totalClasses"),
                attendedClasses = intVal("attendedClasses"),
                hasPractical = boolVal("hasPractical"),
                practicalTotal = intVal("practicalTotal"),
                practicalAttended = intVal("practicalAttended"),
                confidence = doubleVal("confidence"),
            )
        }
    }
}

@Singleton
class SubjectParser @Inject constructor(
    private val geminiClient: GeminiClient,
) {
    suspend fun parseImages(imagesBytes: List<ByteArray>): List<ParsedSubject> {
        val objects = geminiClient.parseSubjects(text = "", imagesBytes = imagesBytes)
        return objects?.map(ParsedSubject::fromJsonObject).orEmpty()
    }

    suspend fun parseText(rawText: String): List<ParsedSubject> {
        val objects = geminiClient.parseSubjects(text = rawText)
        if (!objects.isNullOrEmpty()) {
            return objects.map(ParsedSubject::fromJsonObject)
        }
        return parseWithRegex(rawText)
    }

    suspend fun parseMappedImages(
        imagesBytes: List<ByteArray>,
        expectedSubjects: List<String>,
    ): List<ParsedSubject>? {
        val objects = geminiClient.parseAttendanceForSubjects(imagesBytes, expectedSubjects)
            ?: return null
        return objects.map(ParsedSubject::fromJsonObject)
    }

    companion object {
        private val BASIC_SUBJECT_REGEX = Regex("^([a-zA-Z\\s]+)\\s+(\\d+)\\s+(\\d+)$")

        fun parseWithRegex(text: String): List<ParsedSubject> {
            val results = mutableListOf<ParsedSubject>()
            for (line in text.split('\n')) {
                val cleanLine = line.trim()
                if (cleanLine.isEmpty()) continue
                val match = BASIC_SUBJECT_REGEX.matchEntire(cleanLine) ?: continue
                val name = match.groupValues[1].trim()
                val num1 = match.groupValues[2].toIntOrNull() ?: continue
                val num2 = match.groupValues[3].toIntOrNull() ?: continue
                val total = maxOf(num1, num2)
                val attended = minOf(num1, num2)
                results += ParsedSubject(
                    subjectName = name,
                    totalClasses = total,
                    attendedClasses = attended,
                    confidence = 0.5,
                )
            }
            return results
        }

        fun parseCsv(csvContent: String): List<ParsedSubject> {
            val rows = CsvParser.parseRows(csvContent)
            if (rows.isEmpty()) return emptyList()

            val header = rows.first().map { it.lowercase() }
            var subjectIdx = header.indexOfFirst {
                it.contains("subject") || it.contains("course") || it.contains("name")
            }
            var totalIdx = header.indexOfFirst {
                it.contains("total") && !it.contains("lab") && !it.contains("practical")
            }
            var attendedIdx = header.indexOfFirst {
                it.contains("attend") && !it.contains("lab") && !it.contains("practical")
            }
            if (subjectIdx == -1) subjectIdx = 0
            if (totalIdx == -1) totalIdx = 1
            if (attendedIdx == -1) attendedIdx = 2

            val results = mutableListOf<ParsedSubject>()
            for (i in 1 until rows.size) {
                val row = rows[i]
                if (subjectIdx >= row.size) continue
                val name = row[subjectIdx].trim()
                if (name.isEmpty()) continue
                val total = row.getOrNull(totalIdx)?.trim()?.toIntOrNull() ?: 0
                val attended = row.getOrNull(attendedIdx)?.trim()?.toIntOrNull() ?: 0
                results += ParsedSubject(
                    subjectName = name,
                    totalClasses = total,
                    attendedClasses = attended,
                    confidence = 0.9,
                )
            }
            return results
        }
    }
}
