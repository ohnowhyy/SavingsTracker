package com.projectreport.savingstracker

/**
 * Checks the values entered on the New challenge screen.
 * Kept separate from the screen so it can be unit tested. It only says what is wrong;
 * the screen decides how to word it (from strings.xml).
 */
object ChallengeValidator {

    /** The problems a field can have. */
    sealed class FieldError {
        /** The goal name is empty or only spaces. */
        data object NameMissing : FieldError()

        /** A number field is empty. */
        data object AmountMissing : FieldError()

        /** The target is below €1 per day. */
        data class TargetBelowDays(val days: Int) : FieldError()

        /** The daily maximum is €0. */
        data object MaxNotPositive : FieldError()

        /** Days × daily maximum can never reach the target. */
        data class MaxTooLow(val days: Int, val maxPerDay: Int, val total: Int) : FieldError()
    }

    /**
     * The outcome of a check: one problem per field.
     * null means "this field is fine".
     */
    data class Result(
        val goalNameError: FieldError? = null,
        val targetError: FieldError? = null,
        val maxPerDayError: FieldError? = null
    ) {
        /** True only when no field has a problem. */
        val isValid: Boolean
            get() = goalNameError == null && targetError == null && maxPerDayError == null
    }

    /** Checks all form values and returns any problems found. */
    fun validate(
        goalName: String,
        targetText: String,
        maxPerDayText: String,
        durationDays: Int
    ): Result {
        // 1. The goal name must not be empty
        val goalNameError = if (goalName.isBlank()) FieldError.NameMissing else null

        // 2. The target must be filled in, and at least €1 per day
        val target = targetText.toIntOrNull()
        val targetError = when {
            target == null -> FieldError.AmountMissing
            target < durationDays -> FieldError.TargetBelowDays(durationDays)
            else -> null
        }

        // 3. The daily maximum must be filled in and above 0
        val maxPerDay = maxPerDayText.toIntOrNull()
        var maxPerDayError: FieldError? = when {
            maxPerDay == null -> FieldError.AmountMissing
            maxPerDay <= 0 -> FieldError.MaxNotPositive
            else -> null
        }

        // 4. Days × daily maximum must be enough to reach the target
        if (target != null && maxPerDay != null && maxPerDay > 0
            && maxPerDay * durationDays < target
        ) {
            maxPerDayError = FieldError.MaxTooLow(durationDays, maxPerDay, maxPerDay * durationDays)
        }

        return Result(goalNameError, targetError, maxPerDayError)
    }
}
