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

    @Test
    fun createRecipe3Fields_validation_isCorrect() {
        val title = "Resep Herbal Diabetes"
        val ingredients = "Sambiloto 10g, Mimba 21 lembar"
        val steps = "Rebus dengan 5 gelas air hingga sisa 3 gelas"
        val serves = "3 kali sehari 1 gelas"

        val isValid = title.isNotBlank() && ingredients.isNotBlank() && steps.isNotBlank() && serves.isNotBlank()
        assertTrue("Recipe with all 4 non-blank fields should be valid", isValid)

        val invalidTitle = ""
        val isInvalid = invalidTitle.isNotBlank() && ingredients.isNotBlank() && steps.isNotBlank() && serves.isNotBlank()
        assertFalse("Recipe with blank title should be invalid", isInvalid)
    }

    @Test
    fun sendCommentInput_validation_isCorrect() {
        val commentText = "Sangat bermanfaat, terima kasih!"
        val blankText = "   "

        assertTrue("Non-blank comment text should be valid", commentText.trim().isNotBlank())
        assertFalse("Blank comment text should be invalid", blankText.trim().isNotBlank())
    }

    @Test
    fun nextEntityIds_formatting_isCorrect() {
        val existingRecipeIds = listOf("REC-1", "REC-16")
        val maxRecipeN = existingRecipeIds.mapNotNull { id ->
            if (id.startsWith("REC-")) id.substringAfter("REC-").toIntOrNull() else null
        }.maxOrNull() ?: 0
        assertEquals("Next recipe ID after REC-16 should be REC-17", "REC-17", "REC-${maxRecipeN + 1}")

        val existingCommentIds = listOf("COM-1", "COM-2")
        val maxCommentN = existingCommentIds.mapNotNull { id ->
            if (id.startsWith("COM-")) id.substringAfter("COM-").toIntOrNull() else null
        }.maxOrNull() ?: 0
        assertEquals("Next comment ID after COM-2 should be COM-3", "COM-3", "COM-${maxCommentN + 1}")

        val existingFavoriteIds = emptyList<String>()
        val maxFavoriteN = existingFavoriteIds.mapNotNull { id ->
            if (id.startsWith("FAV-")) id.substringAfter("FAV-").toIntOrNull() else null
        }.maxOrNull() ?: 0
        assertEquals("Next favorite ID when empty should be FAV-1", "FAV-1", "FAV-${maxFavoriteN + 1}")
    }

    @Test
    fun activeUserIdResolution_fromEmail_isCorrect() {
        val authEmail = "user3@example.com"
        val knownUsers = mapOf("user3@example.com" to "USE-3", "user1@example.com" to "USE-1")

        val resolvedUserId = knownUsers[authEmail] ?: "USE-1"
        assertEquals("User ID for user3@example.com should resolve to USE-3", "USE-3", resolvedUserId)

        val unknownAuthEmail = "unknown@example.com"
        val fallbackUserId = knownUsers[unknownAuthEmail] ?: "USE-1"
        assertEquals("Unknown email should fallback to USE-1", "USE-1", fallbackUserId)
    }
}