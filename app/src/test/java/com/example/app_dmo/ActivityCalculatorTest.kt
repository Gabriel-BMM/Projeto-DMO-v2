package com.example.app_dmo

import com.example.app_dmo.model.ActivityType
import com.example.app_dmo.model.EffortLevel
import com.example.app_dmo.util.ActivityCalculator
import com.example.app_dmo.util.MetTable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ActivityCalculatorTest {

    private val delta = 0.0001

    @Test
    fun averageSpeed_convertsMinutesToHours() {
        assertEquals(10.0, ActivityCalculator.averageSpeedKmh(5.0, 30)!!, delta)
        assertEquals(14.0, ActivityCalculator.averageSpeedKmh(21.0, 90)!!, delta)
    }

    @Test
    fun averageSpeed_isNullWithoutValidData() {
        assertNull(ActivityCalculator.averageSpeedKmh(5.0, 0))
        assertNull(ActivityCalculator.averageSpeedKmh(5.0, null))
        assertNull(ActivityCalculator.averageSpeedKmh(5.0, -10))
        assertNull(ActivityCalculator.averageSpeedKmh(0.0, 30))
    }

    @Test
    fun calories_followMetWeightHours() {
        // 8.5 x 70 kg x 0.5 h = 297.5
        val result = ActivityCalculator.estimatedCalories(ActivityType.RUNNING, EffortLevel.MODERATE, 70.0, 30)
        assertEquals(297.5, result!!, delta)
    }

    @Test
    fun calories_areNullWithMissingData() {
        assertNull(ActivityCalculator.estimatedCalories(ActivityType.WALKING, null, 70.0, 30))
        assertNull(ActivityCalculator.estimatedCalories(ActivityType.WALKING, EffortLevel.LIGHT, null, 30))
        assertNull(ActivityCalculator.estimatedCalories(ActivityType.WALKING, EffortLevel.LIGHT, 70.0, null))
        assertNull(ActivityCalculator.estimatedCalories(ActivityType.WALKING, EffortLevel.LIGHT, 70.0, 0))
    }

    @Test
    fun metTable_increasesWithEffortInEveryType() {
        for (type in ActivityType.entries) {
            val values = EffortLevel.entries.map { MetTable.metFor(type, it) }
            assertEquals(values.sorted(), values)
            assertEquals(3, values.distinct().size)
        }
    }

    @Test
    fun duration_acceptsValidValues() {
        assertEquals(30, ActivityCalculator.parseDurationMinutes("", "30"))
        assertEquals(120, ActivityCalculator.parseDurationMinutes("2", ""))
        assertEquals(119, ActivityCalculator.parseDurationMinutes("1", "59"))
    }

    @Test
    fun duration_rejectsInvalidValues() {
        assertNull(ActivityCalculator.parseDurationMinutes("", ""))
        assertNull(ActivityCalculator.parseDurationMinutes("0", "0"))
        assertNull(ActivityCalculator.parseDurationMinutes("1", "60"))
        assertNull(ActivityCalculator.parseDurationMinutes("-1", "30"))
        assertNull(ActivityCalculator.parseDurationMinutes("1", "-5"))
        assertNull(ActivityCalculator.parseDurationMinutes("1000", "0"))
        assertNull(ActivityCalculator.parseDurationMinutes("a", "10"))
        assertNull(ActivityCalculator.parseDurationMinutes("1.5", "0"))
    }

    @Test
    fun distanceAndWeight_areValidated() {
        assertEquals(5.5, ActivityCalculator.parseDistanceKm("5,5")!!, delta)
        assertNull(ActivityCalculator.parseDistanceKm("0"))
        assertNull(ActivityCalculator.parseDistanceKm("-3"))
        assertNull(ActivityCalculator.parseDistanceKm("NaN"))
        assertNull(ActivityCalculator.parseDistanceKm("Infinity"))
        assertEquals(70.5, ActivityCalculator.parseWeightKg("70,5")!!, delta)
        assertNull(ActivityCalculator.parseWeightKg("0"))
        assertNull(ActivityCalculator.parseWeightKg("19.9"))
        assertNull(ActivityCalculator.parseWeightKg("351"))
        assertNull(ActivityCalculator.parseWeightKg(""))
    }
}
