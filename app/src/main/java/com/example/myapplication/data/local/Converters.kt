package com.example.myapplication.data.local

import androidx.room.TypeConverter
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.model.SetKind

class Converters {
    @TypeConverter
    fun fromSetKind(value: SetKind): String = value.code

    @TypeConverter
    fun toSetKind(value: String): SetKind = SetKind.fromCode(value)

    @TypeConverter
    fun fromExerciseStatus(value: ExerciseStatus?): String? = value?.code

    @TypeConverter
    fun toExerciseStatus(value: String?): ExerciseStatus? = value?.let(ExerciseStatus::fromCode)
}
