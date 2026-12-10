package com.example.myapplication

import com.example.myapplication.data.local.Converters
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConvertersTest {
    private val converters = Converters()

    @Test
    fun setKindRoundTripUsesStableCode() {
        assertEquals("CALCULATED", converters.fromSetKind(SetKind.CALCULATED))
        assertEquals(SetKind.CALCULATED, converters.toSetKind("CALCULATED"))
    }

    @Test
    fun exerciseStatusRoundTripUsesStableCode() {
        assertEquals("BELOW", converters.fromExerciseStatus(ExerciseStatus.BELOW))
        assertEquals(ExerciseStatus.BELOW, converters.toExerciseStatus("BELOW"))
        assertNull(converters.fromExerciseStatus(null))
        assertNull(converters.toExerciseStatus(null))
    }

    @Test(expected = IllegalStateException::class)
    fun unknownCodeFails() {
        converters.toSetKind("WARMUP")
    }
}
