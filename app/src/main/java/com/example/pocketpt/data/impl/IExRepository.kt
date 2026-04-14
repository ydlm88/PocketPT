package com.example.pocketpt.data.impl

import com.example.pocketpt.data.Exercise
import kotlinx.coroutines.flow.StateFlow

interface IExRepository {
    val eCheck: StateFlow<List<Exercise>>
    fun getExerciseById(routineId : String): List<Exercise>
    suspend fun deleteExercise(exercise: Exercise)
    suspend fun addExercise(exercise: Exercise)
}
