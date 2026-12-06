package com.bunkguru.app

import com.bunkguru.app.core.domain.util.AttendanceHistoryProcessor
import com.bunkguru.app.core.domain.util.CsvParser
import com.bunkguru.app.feature.schedule.TimetableParser
import com.bunkguru.app.feature.subjects.SubjectParser
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParsersTest {

    @Test
    fun `CsvParser preserves quoted commas, escaped quotes, and skips blank lines`() {
        val raw = "\"Name, With Comma\",\"He said \"\"Hi\"\"\"\r\n\r\nAlgorithms,42,35\n"
        val rows = CsvParser.parseRows(raw)

        assertEquals(2, rows.size)
        assertEquals(listOf("Name, With Comma", "He said \"Hi\""), rows[0])
        assertEquals(listOf("Algorithms", "42", "35"), rows[1])
    }

    @Test
    fun `SubjectParser handles CSV fallback indices and regex count ordering`() {
        val csvFallback = """
            ColA,ColB,ColC
            Linear Algebra,25,21
        """.trimIndent()
        val csvParsed = SubjectParser.parseCsv(csvFallback)
        assertEquals(1, csvParsed.size)
        assertEquals("Linear Algebra", csvParsed[0].subjectName)
        assertEquals(25, csvParsed[0].totalClasses)
        assertEquals(21, csvParsed[0].attendedClasses)

        val regexParsed = SubjectParser.parseWithRegex("Compiler Design 18 22\nInvalid Line")
        assertEquals(1, regexParsed.size)
        assertEquals("Compiler Design", regexParsed[0].subjectName)
        assertEquals(22, regexParsed[0].totalClasses)
        assertEquals(18, regexParsed[0].attendedClasses)
    }

    @Test
    fun `TimetableParser handles empty CSV, weekend abbreviations, and regex cleanup`() {
        assertTrue(TimetableParser.parseCsv("").isEmpty())

        val weekendCsv = """
            Day,Time,Course,Venue
            Sat,10:00 - 11:30,Robotics Lab,R-204
            Sun,14:00-15:00,Seminar,Auditorium
        """.trimIndent()
        val parsed = TimetableParser.parseCsv(weekendCsv)
        assertEquals(2, parsed.size)
        assertEquals(5, parsed[0].dayOfWeek)
        assertEquals("R-204", parsed[0].room)
        assertEquals(6, parsed[1].dayOfWeek)
        assertEquals("14:00", parsed[1].startTime)
        assertEquals("15:00", parsed[1].endTime)
    }

    @Test
    fun `AttendanceHistoryProcessor parseTimestamp handles ISO UTC and blank fallbacks`() {
        val utc = ZoneOffset.UTC
        val parsedIso = AttendanceHistoryProcessor.parseTimestamp("2026-10-05T08:30:00Z", utc)
        assertEquals(2026, parsedIso.year)
        assertEquals(10, parsedIso.monthValue)
        assertEquals(5, parsedIso.dayOfMonth)
        assertEquals(8, parsedIso.hour)

        val fallbackEpoch = AttendanceHistoryProcessor.parseTimestamp("not-a-date", utc)
        assertEquals(1970, fallbackEpoch.year)
    }
}
