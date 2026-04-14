package com.example.pocketpt.ui.pt

import android.util.Log
import com.example.pocketpt.data.Exercise
import com.example.pocketpt.data.Routine
import com.example.pocketpt.network.OpenAIRequest
import com.example.pocketpt.network.OpenAIRetrofit
import com.example.pocketpt.network.ChatMessage
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpt.data.impl.IRoRepository
import com.example.pocketpt.data.impl.RoRepository
import com.example.pocketpt.data.impl.IExRepository
import com.example.pocketpt.data.impl.ExRepository

//Talk abt coroutines and thread scheduling
class GenerateViewModel : ViewModel(){
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _rawResponse = MutableStateFlow<String>("")
    val rawResponse: StateFlow<String> = _rawResponse

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Use singleton repository instance
    private val _roRepository: IRoRepository = RoRepository
    private val _exRepository: IExRepository = ExRepository

    private data class ExerciseJson(
        @SerializedName("name") val name: String,
        @SerializedName("weight") val weight: String?,
        @SerializedName("reps") val reps: String?,
        @SerializedName("sets") val sets: String?,
        @SerializedName("routineId") val routineId: String?,
        @SerializedName("eId") val eId: String?
    )

    private data class RoutineJson(
        @SerializedName("name") val name: String,
        @SerializedName("days") val days: List<String>,
        @SerializedName("routineId") val routineId: String,
        @SerializedName("exercises") val exercises: List<ExerciseJson>
    )

    private val SYSTEM_INSTRUCTION = """
        You are a personal training assistant that MUST respond ONLY in JSON (no explanation, no text, only valid JSON).
        Output must exactly match the following schema (field names and types):
        
        {
          "name": "Routine Name",
          "days": ["Monday","Tuesday"],
          "routineId": "123",
          "exercises": [
            {
              "name": "Exercise Name",
              "weight": "100.0",
              "reps": "8",
              "sets": "4",
              "routineId": "123",
              "eId": "01"
            }
          ]
        }
        
        Constraints:
        - routineId must be a 3-digit string (pad with leading zeros if needed).
        - eId must be a 2-digit string (pad with leading zeros if needed).
        - Respond only with the JSON object. Do NOT include any extra text.
        - Include at least 3–6 exercises in the exercises array. If the user specifies a body part or goal, generate more exercises as appropriate.
        - Exercises should be quality science based workouts that will stimulate the best muscle growth
    """.trimIndent()

    private fun extractJson(raw: String): String{
        val trimmed = raw.trim()
        if(trimmed.startsWith("{") && trimmed.endsWith("}")) return trimmed
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        return if (start >= 0 && end > start) trimmed.substring(start, end + 1) else trimmed
    }

    private fun normalizeRoutineId(input: String?): String {
        val digits = input?.filter { it.isDigit() } ?: ""
        val n = when {
            digits.length >= 3 -> digits.takeLast(3)
            digits.isEmpty() -> Random.nextInt(0, 999).toString().padStart(3,'0')
            else -> digits.padStart(3,'0')
        }
        return n
    }

    private fun normalizeEId(input: String?): String {
        val digits = input?.filter { it.isDigit() } ?: ""
        val n = when {
            digits.length >= 2 -> digits.takeLast(2)
            digits.isEmpty() -> Random.nextInt(0,99).toString().padStart(2,'0')
            else -> digits.padStart(2,'0')
        }
        return n
    }

    private fun parseWeightToFloat(raw: String?): Float {
        if (raw == null) return 0f
        val num = raw.filter { it.isDigit() || it == '.' }
        return try { num.toFloat() } catch (e: Exception) { 0f }
    }

    private fun parseStringToInt(raw: String?): Int {
        if(raw == null) return 0
        val num = raw.filter { it.isDigit() }
        return try { if (num.isEmpty()) 0 else num.toInt() } catch (e: Exception) { 0 }
    }

    suspend fun onAddRoutine(
        routine: Routine,
        exercises: List<Exercise>
    ){
        _roRepository.addRoutine(routine)
        for (exercise in exercises){
            _exRepository.addExercise(exercise)
        }
        Log.d("GenerateVM", "Routine added: $routine")
    }

    private fun generateNewRoutineId(): String {
        return Random.nextInt(0, 999).toString().padStart(3, '0')
    }
    private fun generateNewEId(): String {
        return Random.nextInt(0, 99).toString().padStart(2, '0')
    }

    private fun validate(
        routineId: String,
        exercises: List<Exercise>
    ): Pair<String, List<Exercise>> {

        var newRoutineId = routineId

        // Read existing routine IDs from the singleton repository
        val existingRoutineIds = _roRepository.rCheck.value.map { it.routineId }

        // Regenerate routine ID until unique
        while (existingRoutineIds.contains(newRoutineId)) {
            newRoutineId = generateNewRoutineId()
        }

        // Get all existing exercise IDs for this routine
        val existingExerciseIds = _exRepository.eCheck.value
            .filter { it.routineId == newRoutineId }
            .map { it.eId }
            .toMutableSet()

        val fixedExercises = exercises.map { ex ->
            var newEId = ex.eId

            while (existingExerciseIds.contains(newEId)) {
                newEId = generateNewEId()
            }

            existingExerciseIds.add(newEId)

            ex.copy(
                routineId = newRoutineId,
                eId = newEId
            )
        }

        return newRoutineId to fixedExercises
    }


    fun generateRoutine(prompt: String){
        viewModelScope.launch{
            _loading.value = true
            _error.value = null
            _rawResponse.value = ""

            try{
                val messages = listOf(
                    ChatMessage(role = "system", content = SYSTEM_INSTRUCTION),
                    ChatMessage(role = "user", content = prompt)
                )

                val request = OpenAIRequest(
                    model = "gpt-3.5-turbo",
                    messages = messages,
                    max_tokens = 512
                )

                val response = OpenAIRetrofit.api.generate(request)
                val text = response.choices.firstOrNull()?.message?.content?.trim() ?: ""
                _rawResponse.value = text

                val gson = Gson()
                val jsonText = extractJson(text)
                val routineJson = gson.fromJson(jsonText, RoutineJson::class.java)

                val routineIdNormalized = normalizeRoutineId(routineJson.routineId)
                val routine = Routine(
                    name = routineJson.name,
                    days = routineJson.days?.toMutableList() ?: mutableListOf(),
                    routineId = routineIdNormalized
                )

                val exercises = routineJson.exercises.mapIndexed { index, ej ->
                    val rawEId = ej.eId ?: (index + 1).toString().padStart(2,'0')
                    val eIdNorm = normalizeEId(rawEId)
                    val rId = ej.routineId?.takeIf { it.isNotBlank() } ?: routineIdNormalized
                    val weightFloat = parseWeightToFloat(ej.weight)
                    val repsInt = parseStringToInt(ej.reps)
                    val setsInt = parseStringToInt(ej.sets)
                    Exercise(
                        name = ej.name,
                        weight = weightFloat,
                        reps = repsInt,
                        sets = setsInt,
                        routineId = rId,
                        eId = eIdNorm
                    )
                }

                val (finalRoutineId, finalExercises) = validate(routine.routineId, exercises)
                val finalRoutine = routine.copy(routineId = finalRoutineId)
                onAddRoutine(finalRoutine, finalExercises)

            } catch (e: Exception){
                _error.value = e.message ?: "Unknown error"
            } finally {
                _loading.value = false
            }
        }
    }
}
