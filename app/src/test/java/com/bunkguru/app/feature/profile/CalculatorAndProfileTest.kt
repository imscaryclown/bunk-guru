package com.bunkguru.app.feature.profile

import com.bunkguru.app.core.domain.model.AttendanceStatus
import com.bunkguru.app.data.model.Subject
import com.bunkguru.app.feature.calculator.CalculatorUiState
import com.bunkguru.app.feature.calculator.SubjectChipItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorAndProfileTest {

    @Test
    fun `matchSubjectByNameOrAcronym resolves exact, substring, and initials matches`() {
        val edp = Subject(
            id = "1",
            userId = "u",
            name = "Engineering Design and Prototyping",
        )
        val dbms = Subject(
            id = "2",
            userId = "u",
            name = "DBMS",
        )
        val yoga = Subject(
            id = "3",
            userId = "u",
            name = "YOGA",
        )
        val candidates = listOf(edp, dbms, yoga)

        assertEquals(yoga, ProfileViewModel.matchSubjectByNameOrAcronym("  yoga ", candidates))
        assertEquals(dbms, ProfileViewModel.matchSubjectByNameOrAcronym("DBMS (PP)", candidates))
        assertEquals(edp, ProfileViewModel.matchSubjectByNameOrAcronym("EDAP", candidates))
        assertNull(ProfileViewModel.matchSubjectByNameOrAcronym("Quantum Mechanics", candidates))
    }

    @Test
    fun `CalculatorUiState computes predicted percentage, delta, and recovery counts accurately`() {
        val sub = Subject(
            id = "s1",
            userId = "u1",
            name = "Design Thinking",
            attendedClasses = 6,
            totalClasses = 7,
        )
        val chip = SubjectChipItem(
            subject = sub,
            attended = 6,
            total = 7,
            percent = (6.0 / 7.0) * 100.0,
            status = AttendanceStatus.SAFE,
        )

        val sim = CalculatorUiState(
            subjects = listOf(chip),
            selectedSubjectId = "s1",
            activeSubject = chip,
            bunkCount = 3,
            attendCount = 0,
        )

        assertEquals(10, sim.newTotal)
        assertEquals(6, sim.newAttended)
        assertEquals(60.0, sim.newPercent, 0.001)
        assertEquals(AttendanceStatus.DANGER, sim.predictedStatus)
        assertEquals(6, sim.requiredToRecover)
    }
}
