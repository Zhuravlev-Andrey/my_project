package com.example.myapplication

import com.example.myapplication.domain.catalog.MachineValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MachineValidationTest {
    @Test
    fun zeroBaseWeightIsAllowed() {
        assertNull(MachineValidation.validate("Жим", 0.0))
    }

    @Test
    fun positiveBaseWeightIsAllowed() {
        assertNull(MachineValidation.validate("Гантели", 31.0))
    }

    @Test
    fun negativeBaseWeightIsRejected() {
        assertEquals("Базовый вес не может быть отрицательным", MachineValidation.validate("Жим", -1.0))
    }

    @Test
    fun blankNameIsRejected() {
        assertEquals("Введите название тренажёра", MachineValidation.validate("  ", 10.0))
    }
}
