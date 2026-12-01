package com.example.fitnesstracker

import com.example.fitnesstracker.ui.PluralForm
import com.example.fitnesstracker.ui.ukrainianPluralForm
import org.junit.Assert.assertEquals
import org.junit.Test

class PluralTest {
    @Test
    fun ukrainianForms() {
        listOf(1, 21, 101).forEach { assertEquals(PluralForm.ONE, ukrainianPluralForm(it)) }
        listOf(2, 3, 4, 22).forEach { assertEquals(PluralForm.FEW, ukrainianPluralForm(it)) }
        listOf(0, 5, 11, 12, 14, 25, 111).forEach {
            assertEquals(it.toString(), PluralForm.MANY, ukrainianPluralForm(it))
        }
    }
}
