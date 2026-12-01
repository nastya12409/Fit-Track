package com.example.fitnesstracker

import com.example.fitnesstracker.ui.components.FieldError
import com.example.fitnesstracker.ui.components.Limits
import com.example.fitnesstracker.ui.components.normalizeDecimal
import com.example.fitnesstracker.ui.components.validateDecimal
import com.example.fitnesstracker.ui.components.validateInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidationTest {
    @Test
    fun emptyRequiredFieldIsError() {
        assertEquals(FieldError.REQUIRED, validateInt("", Limits.Calories, required = true))
    }

    @Test
    fun emptyOptionalFieldIsValid() {
        assertNull(validateInt("", Limits.Macro))
    }

    @Test
    fun nonIntegerIsError() {
        listOf("abc", "12.5", "12,5", "-", "99999999999").forEach {
            assertEquals(it, FieldError.NOT_A_NUMBER, validateInt(it, Limits.Calories))
        }
    }

    @Test
    fun zeroDurationIsError() {
        assertEquals(FieldError.OUT_OF_RANGE, validateInt("0", Limits.Duration, required = true))
        assertNull(validateInt("600", Limits.Duration, required = true))
    }

    @Test
    fun rangeBoundsAreInclusive() {
        assertNull(validateInt("0", Limits.Calories))
        assertNull(validateInt("5000", Limits.Calories))
        assertEquals(FieldError.OUT_OF_RANGE, validateInt("5001", Limits.Calories))
        assertEquals(FieldError.OUT_OF_RANGE, validateInt("-1", Limits.Calories))
    }

    @Test
    fun commaIsAcceptedAsDecimalSeparator() {
        assertEquals("93.4", normalizeDecimal(" 93,4 "))
        assertNull(validateDecimal(normalizeDecimal("93,4"), Limits.Weight))
    }

    @Test
    fun waistRangeMatchesHandoff() {
        assertNull(validateDecimal("40", Limits.Waist))
        assertNull(validateDecimal("200", Limits.Waist))
        assertEquals(FieldError.OUT_OF_RANGE, validateDecimal("39.9", Limits.Waist))
        assertEquals(FieldError.OUT_OF_RANGE, validateDecimal("200.1", Limits.Waist))
    }

    @Test
    fun unusualDoubleNotationIsRejected() {
        listOf("NaN", "Infinity", "75d", "1e2", "7.5.1", ".").forEach {
            assertEquals(it, FieldError.NOT_A_NUMBER, validateDecimal(it, Limits.Weight))
        }
        assertEquals(FieldError.REQUIRED, validateDecimal("", Limits.Weight))
    }
}
