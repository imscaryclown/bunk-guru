package com.bunkguru.app.feature.auth

import com.bunkguru.app.core.ui.components.BunkNavTab
import com.bunkguru.app.navigation.CalendarTabRoute
import com.bunkguru.app.navigation.HomeTabRoute
import com.bunkguru.app.navigation.ProfileTabRoute
import com.bunkguru.app.navigation.ScheduleTabRoute
import com.bunkguru.app.navigation.SubjectsTabRoute
import com.bunkguru.app.navigation.toRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidatorsAndRoutesTest {

    @Test
    fun `validateName rejects blank and accepts trimmed names`() {
        assertEquals("Full name is required", AuthValidators.validateName(""))
        assertEquals("Full name is required", AuthValidators.validateName("   "))
        assertNull(AuthValidators.validateName("Md Alfaaz"))
    }

    @Test
    fun `validateEmail matches Flutter email rules`() {
        assertEquals("Email is required", AuthValidators.validateEmail(""))
        assertEquals("Email is required", AuthValidators.validateEmail("  "))
        assertEquals("Enter a valid email", AuthValidators.validateEmail("not-an-email"))
        assertEquals("Enter a valid email", AuthValidators.validateEmail("user@domain"))
        assertNull(AuthValidators.validateEmail("  student@galgotias.edu.in  "))
    }

    @Test
    fun `validatePassword enforces non-empty and min 6 chars`() {
        assertEquals("Password is required", AuthValidators.validatePassword(""))
        assertEquals("Password must be at least 6 characters", AuthValidators.validatePassword("12345"))
        assertNull(AuthValidators.validatePassword("123456"))
    }

    @Test
    fun `all BunkNavTabs map to distinct type-safe tab routes`() {
        assertEquals(HomeTabRoute, BunkNavTab.HOME.toRoute())
        assertEquals(SubjectsTabRoute, BunkNavTab.SUBJECTS.toRoute())
        assertEquals(ScheduleTabRoute, BunkNavTab.SCHEDULE.toRoute())
        assertEquals(CalendarTabRoute, BunkNavTab.CALENDAR.toRoute())
        assertEquals(ProfileTabRoute, BunkNavTab.PROFILE.toRoute())
    }
}
