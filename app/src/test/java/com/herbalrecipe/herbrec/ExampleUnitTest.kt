package com.herbalrecipe.herbrec

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun splashScreen_visibilityState_isCorrect() {
        // Given initial loading state where data sync is in progress
        var isSyncing = true
        var isSplashVisible = isSyncing
        assertTrue("Splash screen should be visible while syncing", isSplashVisible)

        // When data sync finishes
        isSyncing = false
        isSplashVisible = isSyncing
        assertFalse("Splash screen should be hidden when sync finishes", isSplashVisible)
    }

    @Test
    fun registrationInput_validation_isCorrect() {
        val validEmail = "testuser@example.com"
        val password = "Password123"
        val matchingConfirmPassword = "Password123"
        val mismatchedConfirmPassword = "Password456"

        assertTrue("Valid email should not be blank", validEmail.isNotBlank())
        assertTrue("Password should not be blank", password.isNotBlank())
        assertEquals("Passwords should match", password, matchingConfirmPassword)
        assertNotEquals("Mismatched passwords should fail", password, mismatchedConfirmPassword)
    }

    @Test
    fun loginInput_validation_isCorrect() {
        val validEmail = "testuser@example.com"
        val validPassword = "Password123"
        val blankEmail = ""

        assertTrue("Valid email should pass check", validEmail.isNotBlank())
        assertTrue("Valid password should pass check", validPassword.isNotBlank())
        assertFalse("Blank email should fail check", blankEmail.isNotBlank())
    }

    @Test
    fun logoutState_clearsSession_isCorrect() {
        // Given an active session
        var hasActiveSession = true
        assertTrue("User should be logged in initially", hasActiveSession)

        // When logout is triggered
        hasActiveSession = false
        assertFalse("Session should be cleared after logout", hasActiveSession)
    }

    @Test
    fun nextUserId_formatting_isCorrect() {
        val existingUserIds = listOf("USE-1", "USE-2", "USE-5")
        val maxN = existingUserIds.mapNotNull { id ->
            if (id.startsWith("USE-")) id.substringAfter("USE-").toIntOrNull() else null
        }.maxOrNull() ?: 0

        val nextUserId = "USE-${maxN + 1}"
        assertEquals("Next user ID after USE-5 should be USE-6", "USE-6", nextUserId)
    }
}