package com.example.pocketpt.data.impl
import com.example.pocketpt.data.Routine
import kotlinx.coroutines.flow.StateFlow

interface IRoRepository {
    val rCheck: StateFlow<List<Routine>>
    fun getRoutines(): List<Routine>

    suspend fun deleteRoutine(routine : Routine)
    suspend fun addRoutine(routine : Routine)

    suspend fun saveToDisk()      // REQUIRED FIX
}
