package com.projectreport.savingstracker

import kotlin.random.Random

/**
 * Builds the list of cell amounts for a new challenge.
 *
 * Every list it returns has exactly `days` values, each value is between 1 and
 * `maxPerDay`, and the values add up exactly to `target`.
 * Pure Kotlin with no Android code, so it can be unit tested on the computer.
 */
object GridGenerator {

    /**
     * Returns the cell amounts for a challenge, in grid order.
     *
     * The inputs must already have passed ChallengeValidator
     * (at least €1 per day, and days × maxPerDay reaches the target).
     * `random` can be swapped in tests so the "random" grid is the same every run.
     */
    fun generate(
        target: Int,
        maxPerDay: Int,
        days: Int,
        distribution: Distribution,
        random: Random = Random.Default
    ): List<Int> {
        require(days > 0) { "days must be more than 0" }
        require(target >= days) { "target must be at least 1 per day" }
        require(maxPerDay * days >= target) { "maxPerDay is too low to reach the target" }

        return when (distribution) {
            Distribution.FIXED -> fixed(target, days)
            Distribution.ASCENDING -> ascending(target, maxPerDay, days)
            Distribution.DESCENDING -> ascending(target, maxPerDay, days).reversed()
            Distribution.RANDOM -> random(target, maxPerDay, days, random)
        }
    }

    /**
     * Gives every cell the same amount. When the target doesn't divide evenly,
     * the leftover euros go one each to the last cells.
     * Example: €100 over 30 days gives 20 cells of €3 and 10 cells of €4.
     */
    private fun fixed(target: Int, days: Int): List<Int> {
        val base = target / days
        val leftover = target % days
        return List(days) { i -> if (i >= days - leftover) base + 1 else base }
    }

    /**
     * Makes amounts that climb evenly from small to large, centered on the average.
     * Example: €500 over 30 days with a €50 max runs from €1 up to about €33.
     */
    private fun ascending(target: Int, maxPerDay: Int, days: Int): List<Int> {
        if (days == 1) return listOf(target)

        // How far the values can stretch either side of the average
        // without dropping below €1 or going above the max
        val average = target.toDouble() / days
        val halfSpan = minOf(average - 1, maxPerDay - average)
        val lowest = average - halfSpan
        val highest = average + halfSpan

        // Evenly spaced values from lowest to highest, rounded down to whole euros
        val values = MutableList(days) { i ->
            (lowest + (highest - lowest) * i / (days - 1)).toInt().coerceIn(1, maxPerDay)
        }

        // Rounding down lost a few euros. Add them back one at a time,
        // starting at the largest cell and skipping any cell already at the max.
        var missing = target - values.sum()
        var i = days - 1
        while (missing > 0) {
            if (values[i] < maxPerDay) {
                values[i]++
                missing--
            }
            i = if (i == 0) days - 1 else i - 1
        }

        return values.sorted()
    }

    /**
     * Starts from equal amounts, then moves random sums of money between random
     * pairs of cells many times. Moving money keeps the total the same, and each
     * move is limited so no cell drops below €1 or goes above the max.
     */
    private fun random(target: Int, maxPerDay: Int, days: Int, random: Random): List<Int> {
        val values = fixed(target, days).toMutableList()

        repeat(days * 20) {
            val from = random.nextInt(days)
            val to = random.nextInt(days)
            // The most that can move without breaking either limit
            val room = minOf(values[from] - 1, maxPerDay - values[to])
            if (from != to && room > 0) {
                val amount = random.nextInt(1, room + 1)
                values[from] -= amount
                values[to] += amount
            }
        }

        return values
    }
}
