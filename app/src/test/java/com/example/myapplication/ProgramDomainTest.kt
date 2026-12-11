package com.example.myapplication

import com.example.myapplication.domain.program.ProgramValidation
import com.example.myapplication.domain.program.WorkoutOrdering
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgramDomainTest {
    @Test
    fun blankProgramNameIsRejected() {
        assertEquals("Введите название", ProgramValidation.validateName("  "))
        assertNull(ProgramValidation.validateName("Фулбади"))
    }

    @Test
    fun blankWorkoutNameIsRejected() {
        assertEquals(
            "Введите название тренировки",
            ProgramValidation.validateWorkoutName(""),
        )
        assertNull(ProgramValidation.validateWorkoutName("A"))
    }

    @Test
    fun nextAfterLastIsFirst() {
        assertEquals(1L, WorkoutOrdering.next(3L, listOf(1L, 2L, 3L)))
    }

    @Test
    fun nextAfterMiddleIsFollowing() {
        assertEquals(3L, WorkoutOrdering.next(2L, listOf(1L, 2L, 3L)))
    }

    @Test
    fun nextWithoutCurrentIsFirst() {
        assertEquals(1L, WorkoutOrdering.next(null, listOf(1L, 2L, 3L)))
    }

    @Test
    fun nextWithoutWorkoutsIsNull() {
        assertNull(WorkoutOrdering.next(1L, emptyList()))
    }
}
