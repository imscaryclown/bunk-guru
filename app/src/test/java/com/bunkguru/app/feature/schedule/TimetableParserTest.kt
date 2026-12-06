package com.bunkguru.app.feature.schedule

import com.bunkguru.app.navigation.TimetableReviewRoute
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimetableParserTest {

    @Test
    fun `parseCsv extracts header-mapped timetable slots with day and room`() {
        val csv = """
            Day,Time,Subject,Room
            Monday,08:30 - 09:20,COA,GU_AI - 310
            Thu,9:00 AM - 10:00 AM,Multivariable Calculus,
        """.trimIndent()

        val slots = TimetableParser.parseCsv(csv)

        assertEquals(2, slots.size)
        assertEquals(0, slots[0].dayOfWeek)
        assertEquals("08:30", slots[0].startTime)
        assertEquals("09:20", slots[0].endTime)
        assertEquals("COA", slots[0].subjectName)
        assertEquals("GU_AI - 310", slots[0].room)
        assertEquals(0.9, slots[0].confidence, 0.001)

        assertEquals(3, slots[1].dayOfWeek)
        assertEquals("09:00", slots[1].startTime)
        assertEquals("10:00", slots[1].endTime)
        assertEquals("unknown", slots[1].room)
    }

    @Test
    fun `parseWithRegex detects day sections and time ranges`() {
        val text = """
            Monday
            9:00 - 10:00 Data Structures
            10:15 to 11:15 Operating Systems
            Friday
            9-10 Computer Networks
        """.trimIndent()

        val slots = TimetableParser.parseWithRegex(text)

        assertEquals(3, slots.size)
        assertEquals(0, slots[0].dayOfWeek)
        assertEquals("09:00", slots[0].startTime)
        assertEquals("10:00", slots[0].endTime)
        assertEquals("Data Structures", slots[0].subjectName)
        assertEquals(0.6, slots[0].confidence, 0.001)

        assertEquals(0, slots[1].dayOfWeek)
        assertEquals("10:15", slots[1].startTime)
        assertEquals("11:15", slots[1].endTime)
        assertEquals("Operating Systems", slots[1].subjectName)

        assertEquals(4, slots[2].dayOfWeek)
        assertEquals("09:00", slots[2].startTime)
        assertEquals("10:00", slots[2].endTime)
        assertEquals("Computer Networks", slots[2].subjectName)
    }

    @Test
    fun `ParsedSlot fromJsonObject normalizes slotType and bounds dayOfWeek`() {
        val obj = buildJsonObject {
            put("subjectName", "DBMS")
            put("professor", "Dr. Vartika")
            put("dayOfWeek", "9")
            put("startTime", "14:00")
            put("endTime", "15:30")
            put("room", "GU_AI-114")
            put("slotType", "Practical")
            put("confidence", 0.94)
        }

        val slot = ParsedSlot.fromJsonObject(obj)
        assertEquals("DBMS", slot.subjectName)
        assertEquals("Dr. Vartika", slot.professor)
        assertEquals(6, slot.dayOfWeek)
        assertEquals("practical", slot.slotType)
        assertEquals("GU_AI-114", slot.room)
        assertEquals(0.94, slot.confidence, 0.001)
    }

    @Test
    fun `TimetableReviewRoute round-trips serialized ParsedSlots`() {
        val payload = listOf(
            ParsedSlot(
                subjectName = "Algorithms",
                dayOfWeek = 1,
                startTime = "09:00",
                endTime = "10:00",
                room = "Lab 2",
                slotType = "practical",
                confidence = 0.92,
            ),
        )
        val encoded = Json.encodeToString(payload)
        val route = TimetableReviewRoute(encoded)
        val decoded = Json.decodeFromString<List<ParsedSlot>>(route.slotsJson)
        assertTrue(decoded.size == 1)
        assertEquals("Algorithms", decoded.first().subjectName)
        assertEquals("practical", decoded.first().slotType)
    }
}
