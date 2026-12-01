package com.example.fitnesstracker

import com.example.fitnesstracker.data.local.Measurement
import com.example.fitnesstracker.ui.Period
import com.example.fitnesstracker.ui.changeOver
import com.example.fitnesstracker.ui.measurementsIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MeasureStatsTest {
    private fun entry(id: Int, date: String, weight: Double) =
        Measurement(id = id, date = date, weightKg = weight, waistCm = 90.0, hipsCm = 100.0)

    // Новіші першими, як віддає репозиторій
    private val entries = listOf(
        entry(4, "01.12.2026", 93.4),
        entry(3, "25.11.2026", 93.8),
        entry(2, "24.11.2026", 94.0),
        entry(1, "01.01.2026", 99.0)
    )

    @Test
    fun periodKeepsOnlyItsDaysInChronologicalOrder() {
        fun ids(period: Period) = measurementsIn(entries, "01.12.2026", period).map { it.id }
        // Тиждень — сім днів разом із сьогодні: з 25.11
        assertEquals(listOf(3, 4), ids(Period.WEEK))
        assertEquals(listOf(2, 3, 4), ids(Period.MONTH))
        assertEquals(listOf(1, 2, 3, 4), ids(Period.YEAR))
    }

    @Test
    fun changeNeedsTwoPoints() {
        assertNull(changeOver(entries.take(1)) { it.weightKg })
        val points = measurementsIn(entries, "01.12.2026", Period.MONTH)
        assertEquals(-0.6, changeOver(points) { it.weightKg }!!, 0.0001)
    }
}
