package com.bunkguru.app.data.model

import com.bunkguru.app.core.local.SyncStatus
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupabaseDtosTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
        isLenient = true
    }

    @Test
    fun `shared batch payload decodes snake_case fields and string day_of_week`() {
        val raw = """
            {
              "share_code": "AB12CD",
              "creator_id": "user-1",
              "data": {
                "subjects": [
                  {
                    "id": "sub-1",
                    "user_id": "user-1",
                    "name": "DBMS",
                    "professor": "Dr. Rao",
                    "total_classes": 12,
                    "attended_classes": 10,
                    "has_practical": true,
                    "is_practical_only": false,
                    "practical_total": 4,
                    "practical_attended": 4,
                    "icon": "storage",
                    "color": "indigo",
                    "created_at": "2026-09-01T08:00:00Z"
                  }
                ],
                "schedule": [
                  {
                    "id": "slot-1",
                    "user_id": "user-1",
                    "subject_id": "sub-1",
                    "day_of_week": "2",
                    "time": "09:30",
                    "end_time": "10:20",
                    "slot_type": "theory",
                    "room": "AI-114",
                    "created_at": "2026-09-01T08:00:00Z"
                  }
                ]
              }
            }
        """.trimIndent()

        val row = json.decodeFromString<SharedBatchRowDto>(raw)
        assertEquals("AB12CD", row.shareCode)
        assertEquals(1, row.data.subjects.size)
        assertEquals(1, row.data.schedule.size)

        val subject = row.data.subjects.first().toDomain()
        assertEquals("DBMS", subject.name)
        assertEquals(12, subject.totalClasses)
        assertEquals(10, subject.attendedClasses)
        assertTrue(subject.hasPractical)
        assertFalse(subject.isPracticalOnly)
        assertEquals(4, subject.practicalTotal)
        assertEquals(4, subject.practicalAttended)
        assertEquals(16, subject.combinedTotal)
        assertEquals(14, subject.combinedAttended)
        assertEquals(SyncStatus.SYNCED, subject.syncStatus)

        val slot = row.data.schedule.first().toDomain()
        assertEquals(2, slot.dayOfWeek)
        assertEquals("09:30", slot.time)
        assertEquals("10:20", slot.endTime)
        assertEquals("AI-114", slot.room)
    }
}
