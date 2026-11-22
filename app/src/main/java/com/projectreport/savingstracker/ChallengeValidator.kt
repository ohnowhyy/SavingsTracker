package com.projectreport.savingstracker

/**
 * Checks the values entered on the New challenge screen.
 * Kept separate from the screen so it can be unit tested.
 */
object ChallengeValidator {

    /**
     * The outcome of a check: one error message per field.
     * null means "this field is fine".
     */
    data class Result(
        val goalNameError: String? = null,
        val targetError: String? = null,
        val maxPerDayError: String? = null
    ) {
        /** True only when no field has an error. */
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
        val goalNameError =
            if (goalName.isBlank()) "Please enter a name" else null

        // 2. The target must be filled in, and at least €1 per day
        val target = targetText.toIntOrNull()
        val targetError = when {
            target == null -> "Please enter an amount"
            target < durationDays -> "Must be at least €$durationDays for $durationDays days"
            else -> null
        }

        // 3. The daily maximum must be filled in and above 0
        val maxPerDay = maxPerDayText.toIntOrNull()
        var maxPerDayError = when {
            maxPerDay == null -> "Please enter an amount"
            maxPerDay <= 0 -> "Must be more than €0"
            else -> null
        }

        // 4. Days × daily maximum must be enough to reach the target
        if (target != null && maxPerDay != null && maxPerDay > 0
            && maxPerDay * durationDays < target
        ) {
            maxPerDayError =
                "Too low: $durationDays days × €$maxPerDay is only €${maxPerDay * durationDays}"
        }

        return Result(goalNameError, targetError, maxPerDayError)
    }
}