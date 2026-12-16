package com.example.myapplication

import com.example.myapplication.domain.catalog.ExerciseValidation
import com.example.myapplication.domain.catalog.MachineValidation
import com.example.myapplication.domain.catalog.WeightOptionValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CatalogValidationTest {
    @Test
    fun machineNameIsRequired() {
        assertEquals("Введите название тренажёра", MachineValidation.validate("  ", 7.0))
    }

    @Test
    fun machineBaseWeightCannotBeNegative() {
        assertEquals(
            "Базовый вес не может быть отрицательным",
            MachineValidation.validate("Жим", -1.0),
        )
        assertNull(MachineValidation.validate("Жим", 0.0))
    }

    @Test
    fun weightOptionValidationRejectsNegativeAndNonFinite() {
        assertEquals(
            "Вес ступени не может быть отрицательным",
            WeightOptionValidation.validate(-5.0),
        )
        assertEquals("Вес ступени должен быть числом", WeightOptionValidation.validate(Double.NaN))
        assertNull(WeightOptionValidation.validate(20.0))
    }

    @Test
    fun exerciseValidationChecksNameAndRest() {
        assertEquals("Введите название упражнения", ExerciseValidation.validate("", 60))
        assertEquals(
            "Время отдыха не может быть отрицательным",
            ExerciseValidation.validate("Жим", -1),
        )
        assertNull(ExerciseValidation.validate("Жим", 0))
    }

    @Test
    fun nameFieldsAcceptCyrillic() {
        assertNull(MachineValidation.validate("Жим лёжа", 20.0))
        assertNull(ExerciseValidation.validate("Подтягивания на перекладине", 60))
    }
}
