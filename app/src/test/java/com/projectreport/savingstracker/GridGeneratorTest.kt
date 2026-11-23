package com.projectreport.savingstracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Unit tests for GridGenerator. grid size, exact sum and per-cell limits for all four distribution types. **/
class GridGeneratorTest {

    /** Checks the three rules every grid must follow. */
    private fun assertValidGrid(grid: List<Int>, target: Int, maxPerDay: Int, days: Int) {
        assertEquals("number of cells", days, grid.size)
        assertEquals("sum of cells", target, grid.sum())
        assertTrue("every cell between 1 and $maxPerDay", grid.all { it in 1..maxPerDay })
    }

    @Test
    fun everyDistribution_followsTheRules() {
        for (distribution in Distribution.entries) {
            val grid = GridGenerator.generate(500, 50, 30, distribution, Random(42))
            assertValidGrid(grid, 500, 50, 30)
        }
    }

    @Test
    fun fixed_cellsDifferByAtMostOneEuro() {
        // €100 over 30 days doesn't divide evenly: expect only €3 and €4 cells
        val grid = GridGenerator.generate(100, 30, 30, Distribution.FIXED)
        assertValidGrid(grid, 100, 30, 30)
        assertTrue(grid.max() - grid.min() <= 1)
    }

    @Test
    fun ascending_isSortedSmallToLarge() {
        val grid = GridGenerator.generate(500, 50, 30, Distribution.ASCENDING)
        assertEquals(grid.sorted(), grid)
    }

    @Test
    fun descending_isSortedLargeToSmall() {
        val grid = GridGenerator.generate(500, 50, 30, Distribution.DESCENDING)
        assertEquals(grid.sortedDescending(), grid)
    }

    @Test
    fun lowestPossibleTarget_givesAllOnes() {
        // Target equals the number of days, so every cell must be €1
        for (distribution in Distribution.entries) {
            val grid = GridGenerator.generate(30, 50, 30, distribution, Random(1))
            assertEquals(List(30) { 1 }, grid)
        }
    }

    @Test
    fun highestPossibleTarget_givesAllMax() {
        // Target equals days × max, so every cell must be at the max
        for (distribution in Distribution.entries) {
            val grid = GridGenerator.generate(1500, 50, 30, distribution, Random(1))
            assertEquals(List(30) { 50 }, grid)
        }
    }

    @Test
    fun random_followsTheRulesForManyInputs() {
        // Try lots of different targets, maximums and durations
        val picker = Random(7)
        repeat(1000) { run ->
            val days = listOf(10, 30, 50, 100)[picker.nextInt(4)]
            val maxPerDay = picker.nextInt(1, 500)
            val target = picker.nextInt(days, maxPerDay * days + 1)
            val grid = GridGenerator.generate(target, maxPerDay, days, Distribution.RANDOM, Random(run))
            assertValidGrid(grid, target, maxPerDay, days)
        }
    }

    @Test
    fun random_sameSeedGivesSameGrid() {
        val first = GridGenerator.generate(500, 50, 30, Distribution.RANDOM, Random(3))
        val second = GridGenerator.generate(500, 50, 30, Distribution.RANDOM, Random(3))
        assertEquals(first, second)
    }

    @Test(expected = IllegalArgumentException::class)
    fun maxTooLow_isRejected() {
        // 30 days × €10 is only €300, so €500 can't be reached
        GridGenerator.generate(500, 10, 30, Distribution.FIXED)
    }
}
