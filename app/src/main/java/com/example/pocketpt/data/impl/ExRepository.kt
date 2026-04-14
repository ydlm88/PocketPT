package com.example.pocketpt.data.impl

import com.example.pocketpt.data.Exercise
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Make ExRepository a singleton so there's only one source of truth for exercises
object ExRepository : IExRepository {

    private val _exercises = MutableStateFlow<List<Exercise>>(listOf())
    val exercises: StateFlow<List<Exercise>> get() = _exercises
    override val eCheck: StateFlow<List<Exercise>> get() = _exercises

    private var roRepo: IRoRepository? = null

    fun attachRoRepository(repo: IRoRepository) {
        roRepo = repo
    }

    override suspend fun addExercise(exercise: Exercise) {
        _exercises.value = _exercises.value + exercise
        roRepo?.saveToDisk()
    }

    override suspend fun deleteExercise(exercise: Exercise) {
        delay(2000)
        _exercises.value = _exercises.value.filter { it.eId != exercise.eId }
        roRepo?.saveToDisk()
    }

    override fun getExerciseById(routineId: String): List<Exercise> {
        return _exercises.value.filter { it.routineId == routineId }
    }

    fun setAll(list: List<Exercise>) {
        _exercises.value = list
    }
}
