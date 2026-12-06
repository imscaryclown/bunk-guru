package com.bunkguru.app.feature.subjects

import com.bunkguru.app.core.network.GeminiClient
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubjectParserAndGeminiTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun `detectMimeType identifies PNG JPEG WEBP signatures`() {
        assertEquals(
            "image/png",
            GeminiClient.detectMimeType(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0, 0, 0, 0)),
        )
        assertEquals(
            "image/jpeg",
            GeminiClient.detectMimeType(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte())),
        )
        assertEquals(
            "image/webp",
            GeminiClient.detectMimeType(byteArrayOf(0x52, 0x49, 0x46, 0x46)),
        )
    }

    @Test
    fun `extractJsonArrayObjects handles code fences and preamble`() {
        val raw = """
            Here is the parsed JSON:
            ```json
            [
              {
                "subjectName": "DBMS",
                "professor": "Dr. Vartika",
                "totalClasses": 16,
                "attendedClasses": 12,
                "hasPractical": true,
                "practicalTotal": 6,
                "practicalAttended": 6,
                "confidence": 0.95
              }
            ]
            ```
        """.trimIndent()

        val objects = GeminiClient.extractJsonArrayObjects(raw, json)
        assertEquals(1, objects.size)
        val parsed = ParsedSubject.fromJsonObject(objects.first())
        assertEquals("DBMS", parsed.subjectName)
        assertEquals("Dr. Vartika", parsed.professor)
        assertEquals(16, parsed.totalClasses)
        assertEquals(12, parsed.attendedClasses)
        assertTrue(parsed.hasPractical)
        assertEquals(6, parsed.practicalTotal)
        assertEquals(6, parsed.practicalAttended)
    }

    @Test
    fun `parseCsv parses standard header and quoted rows`() {
        val csv = """
            Subject Name,Total Classes,Attended Classes
            "Data Structures",20,14
            Design Thinking,7,6
        """.trimIndent()

        val subjects = SubjectParser.parseCsv(csv)
        assertEquals(2, subjects.size)
        assertEquals("Data Structures", subjects[0].subjectName)
        assertEquals(20, subjects[0].totalClasses)
        assertEquals(14, subjects[0].attendedClasses)
        assertEquals("Design Thinking", subjects[1].subjectName)
        assertEquals(7, subjects[1].totalClasses)
        assertEquals(6, subjects[1].attendedClasses)
    }

    @Test
    fun `parseWithRegex extracts fallback lines and orders total vs attended`() {
        val text = """
            Data Structures 40 35
            Operating Systems 25 30
        """.trimIndent()

        val subjects = SubjectParser.parseWithRegex(text)
        assertEquals(2, subjects.size)
        assertEquals("Data Structures", subjects[0].subjectName)
        assertEquals(40, subjects[0].totalClasses)
        assertEquals(35, subjects[0].attendedClasses)
        assertEquals(30, subjects[1].totalClasses)
        assertEquals(25, subjects[1].attendedClasses)
    }
}
