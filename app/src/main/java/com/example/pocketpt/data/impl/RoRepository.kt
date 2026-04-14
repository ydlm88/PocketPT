package com.example.pocketpt.data.impl

import com.example.pocketpt.data.Exercise
import com.example.pocketpt.data.Routine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.pocketpt.data.roDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

object RoRepository : IRoRepository {

    private val _routines = MutableStateFlow<List<Routine>>(listOf())
    val routines: StateFlow<List<Routine>> get() = _routines
    override val rCheck: StateFlow<List<Routine>> get() = _routines

    private val _exercises = MutableStateFlow<List<Exercise>>(listOf())
    val exercises: StateFlow<List<Exercise>> get() = _exercises

    private fun rDefaults() = listOf(
        Routine("Beginner Push", mutableListOf("Monday", "Friday"), "001"),
        Routine("Beginner Pull", mutableListOf("Wednesday", "Sunday"), "002"),
        Routine("Beginner Legs", mutableListOf("Thursday"), "003"),
        Routine("Beginner Calisthenics", mutableListOf("Tuesday"), "004")
    )

    private fun eDefaults() = listOf(
        Exercise("Bench Press", 175.0f, 10, 3, "001", "01"),
        Exercise("Shoulder Press", 80.0f, 10, 3, "001", "02"),
        Exercise("Tricep Pushdown", 40.0f, 10, 3, "001", "03"),
        Exercise("Lat Pulldown", 90.0f, 10, 3, "002", "01"),
        Exercise("Barbell Curl", 50.0f, 10, 3, "002", "02"),
        Exercise("Dumbbell Rows", 35.0f, 10, 3, "002", "03"),
        Exercise("Leg Press", 175.0f, 10, 3, "003", "01"),
        Exercise("Leg Curl", 40.0f, 10, 3, "003", "02"),
        Exercise("Dips", 0.0f, 10, 3, "004", "01"),
        Exercise("Pull-Ups", 0.0f, 10, 3, "004", "02"),
        Exercise("Push-Ups", 0.0f, 10, 3, "004", "03")
    )

    override fun getRoutines(): List<Routine> = _routines.value

    override suspend fun addRoutine(routine: Routine) {
        _routines.value = listOf(routine) + _routines.value
        saveToDisk()
    }

    override suspend fun deleteRoutine(routine: Routine) {
        delay(2000)
        _routines.value = _routines.value.filter { it.routineId != routine.routineId }
        _exercises.value = _exercises.value.filter { it.routineId != routine.routineId }
        ExRepository.setAll(_exercises.value)
        saveToDisk()
    }

    private lateinit var appContext: Context
    private val gson = Gson()
    private val rKey = stringPreferencesKey("routine_list")
    private val eKey = stringPreferencesKey("exercise_list")

    private suspend fun loadFromDisk() {
        val prefs = appContext.roDataStore.data.first()
        val rJson = prefs[rKey]
        val eJson = prefs[eKey]

        _routines.value = try {
            rJson?.let {
                val list: List<Routine> = gson.fromJson(it, Array<Routine>::class.java).toList()
                if (list.isEmpty()) rDefaults() else list
            } ?: rDefaults()
        } catch (e: JsonSyntaxException) {
            rDefaults()
        }

        _exercises.value = try {
            val type = object : TypeToken<List<Exercise>>() {}.type
            eJson?.let {
                val list: List<Exercise> = gson.fromJson(it, type)
                if (list.isNullOrEmpty()) eDefaults() else list
            } ?: eDefaults()
        } catch (e: Exception) {
            eDefaults()
        }

        ExRepository.setAll(_exercises.value)
    }

    fun initialize(context: Context) {
        appContext = context.applicationContext
        ExRepository.attachRoRepository(this)
        runBlocking {
            loadFromDisk()
        }
    }

    override suspend fun saveToDisk() {
        _exercises.value = ExRepository.exercises.value
        appContext.roDataStore.edit { prefs ->
            prefs[rKey] = gson.toJson(_routines.value)
            prefs[eKey] = gson.toJson(_exercises.value)
        }
    }
}
