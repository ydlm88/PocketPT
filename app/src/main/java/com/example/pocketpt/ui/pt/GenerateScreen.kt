package com.example.pocketpt.ui.pt

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.launch

@Composable
fun GenerateScreen(snackbarHostState : SnackbarHostState) {
    val vm: GenerateViewModel = viewModel()
    val loading by vm.loading.collectAsState()
    val raw by vm.rawResponse.collectAsState()
    val error by vm.error.collectAsState()

    var prompt by remember { mutableStateOf("") }
    var parsedRoutine by remember { mutableStateOf<RoutineJson?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(raw) {
        if (raw.isNotBlank()) {
            try {
                val json = extractJsonLocal(raw)
                parsedRoutine = Gson().fromJson(json, RoutineJson::class.java)
            } catch (_: Exception) {
                parsedRoutine = null
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Ask the bot to create a workout routine",
                modifier = Modifier.padding(bottom = 12.dp)
            )
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                label = { Text("Prompt (e.g. 'I want a chest day for hypertrophy')") },
                singleLine = false,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFB22222),
                    unfocusedBorderColor = Color(0xFF8B0000),
                    cursorColor = Color(0xFFB22222)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (prompt.isBlank()) {
                            scope.launch { snackbarHostState.showSnackbar("Please enter a prompt") }
                        } else {
                            parsedRoutine = null
                            scope.launch {
                                vm.generateRoutine(prompt)
                            }
                        }
                    },
                    enabled = !loading
                ) {
                    Text(if (loading) "Generating..." else "Generate Routine")
                }
                if (loading) {
                    CircularProgressIndicator(modifier = Modifier.size(36.dp))
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            when {
                loading -> LoadingRoutineCard()
                parsedRoutine != null -> RoutineCard(parsedRoutine!!)
            }
            if (!error.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Error: $error", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private fun extractJsonLocal(raw: String): String {
    val t = raw.trim()
    if (t.startsWith("{") && t.endsWith("}")) return t
    val s = t.indexOf('{')
    val e = t.lastIndexOf('}')
    return if (s >= 0 && e > s) t.substring(s, e + 1) else t
}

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

@Composable
fun LoadingRoutineCard() {
    val shimmer = rememberInfiniteTransition()
    val alpha by shimmer.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Gray.copy(alpha = alpha),
                        Color.LightGray.copy(alpha = alpha)
                    )
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
    ) {
        Text("Generating routine...", color = Color.White.copy(alpha = 0.8f))
    }
}

@Composable
private fun RoutineCard(r: RoutineJson) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(r.name, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text("Days: ${r.days.joinToString(", ")}")
            Spacer(Modifier.height(12.dp))
            Text("Exercises:", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            r.exercises.forEach {
                Text("• ${it.name} — ${it.sets} x ${it.reps} @ ${it.weight ?: "0"} lbs")
            }
        }
    }
}
