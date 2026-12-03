package com.projectreport.savingstracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for ChallengeValidator: the checks on the New challenge form. */
class ChallengeValidatorTest {

    /**
     * Runs the validator with sensible values (€300 in 30 days, at most €20 a day),
     * so each test only changes the value it is about.
     */
    private fun validate(
        goalName: String = "Holiday Fund",
        target: String = "300",
        maxPerDay: String = "20",
        days: Int = 30
    ) = ChallengeValidator.validate(goalName, target, maxPerDay, days)

    // --- Valid input ---

    @Test
    fun normalChallenge_isValid() {
        val result = validate()
        assertTrue(result.isValid)
        assertNull(result.goalNameError)
        assertNull(result.targetError)
        assertNull(result.maxPerDayError)
    }

    @Test
    fun targetEqualToDays_isValid() {
        // €30 in 30 days: €1 a day, the lowest possible
        assertTrue(validate(target = "30", maxPerDay = "1", days = 30).isValid)
    }

    @Test
    fun maxTimesDaysExactlyTarget_isValid() {
        // 30 days × €10 = €300: just enough
        assertTrue(validate(target = "300", maxPerDay = "10", days = 30).isValid)
    }

    // --- Goal name ---

    @Test
    fun emptyName_hasError() {
        val result = validate(goalName = "")
        assertEquals(ChallengeValidator.FieldError.NameMissing, result.goalNameError)
        assertFalse(result.isValid)
    }

    @Test
    fun nameWithOnlySpaces_hasError() {
        assertEquals(ChallengeValidator.FieldError.NameMissing, validate(goalName = "   ").goalNameError)
    }

    // --- Target ---

    @Test
    fun emptyTarget_hasError() {
        val result = validate(target = "")
        assertEquals(ChallengeValidator.FieldError.AmountMissing, result.targetError)
        assertFalse(result.isValid)
    }

    @Test
    fun targetBelowDays_explainsTheMinimum() {
        // Every cell needs at least €1, so 30 days need at least €30
        val result = validate(target = "20", days = 30)
        assertEquals(ChallengeValidator.FieldError.TargetBelowDays(days = 30), result.targetError)
    }

    // --- Maximum per day ---

    @Test
    fun emptyMax_hasError() {
        assertEquals(ChallengeValidator.FieldError.AmountMissing, validate(maxPerDay = "").maxPerDayError)
    }

    @Test
    fun zeroMax_hasError() {
        assertEquals(ChallengeValidator.FieldError.MaxNotPositive, validate(maxPerDay = "0").maxPerDayError)
    }

    @Test
    fun maxTooLow_showsTheNumbers() {
        // 10 days × €20 can never reach €300
        val result = validate(target = "300", maxPerDay = "20", days = 10)
        assertEquals(
            ChallengeValidator.FieldError.MaxTooLow(days = 10, maxPerDay = 20, total = 200),
            result.maxPerDayError
        )
        assertFalse(result.isValid)
    }

    // --- Together ---

    @Test
    fun severalProblems_eachFieldGetsItsOwnError() {
        val result = validate(goalName = "", target = "", maxPerDay = "0")
        assertNotNull(result.goalNameError)
        assertNotNull(result.targetError)
        assertNotNull(result.maxPerDayError)
        assertFalse(result.isValid)
    }

    @Test
    fun missingTarget_doesNotAlsoCallMaxTooLow() {
        // Without a target there's nothing to compare the maximum with
        val result = validate(target = "", maxPerDay = "1")
        assertNotNull(result.targetError)
        assertNull(result.maxPerDayError)
    }
}
