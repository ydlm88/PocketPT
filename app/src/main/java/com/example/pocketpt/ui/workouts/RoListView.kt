package com.example.pocketpt.ui.workouts

import android.content.res.Configuration
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpt.data.Routine
import com.example.pocketpt.ui.RoutineCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RoutineListUI(
    modifier: Modifier = Modifier,
    routines: List<Routine>,
    onDeleteClick: (Routine) -> Unit,
    onSelectedRoutine: (Routine) -> Unit
){
    LazyColumn(
        modifier = modifier
    ) {
        items(routines) { routine ->
            RoutineCard(
                routine = routine,
                onDeleteClick = { onDeleteClick(routine) },
                onSelect = { onSelectedRoutine(routine) }
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TodayWidgetCard(
    routines: List<Routine>,
    modifier: Modifier = Modifier
) {
    val today = java.time.LocalDate.now().dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
    // routines that match today's day
    val todaysRoutines = routines.filter { routine ->
        routine.days.any { it.equals(today, ignoreCase = true) }
    }

    Card(
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background,
        ),
        border =  BorderStroke(2.dp, Color(0xFFB22222))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "$today",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = if (todaysRoutines.isEmpty()) {
                    "No routines scheduled for today."
                } else {
                    todaysRoutines.joinToString { it.name }
                },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Portrait(
    modifier: Modifier = Modifier,
    routines: List<Routine>,
    onDeleteClick: (Routine) -> Unit,
    onSelectedRoutine: (Routine) -> Unit
){
    Column(
        modifier = modifier
    ){
        TodayWidgetCard(routines)
        RoutineListUI(
            routines = routines,
            onDeleteClick = onDeleteClick,
            onSelectedRoutine = onSelectedRoutine
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Landscape(
    modifier: Modifier = Modifier,
    routines: List<Routine>,
    selectedRoutine: Routine? = null,
    onDeleteClick: (Routine) -> Unit,
    onSelectedRoutine: (Routine) -> Unit
){
    Row(
        modifier = modifier
    ){
        Card(
            modifier = Modifier
                .weight(1.0f)
                .padding(16.dp)
        ){
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ){
                Text(selectedRoutine?.name ?: "")
            }
        }
        TodayWidgetCard(routines)
        RoutineListUI(
            modifier = Modifier.weight(1.0f),
            routines = routines,
            onDeleteClick = onDeleteClick,
            onSelectedRoutine = onSelectedRoutine
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
){
    AlertDialog(
        onDismissRequest = {
            onDismiss()
        },
        title = { Text("Confirm") },
        text = { Text("Are you sure?") },
        confirmButton = {
            Button({
                onConfirm()
            }){
                Text("Confirm")
            }
        },
        containerColor = MaterialTheme.colorScheme.tertiary
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@ExperimentalFoundationApi
@Composable
fun RoListView(
    roListViewModel: RoListViewModel = viewModel(),
    onDelete: (Routine) -> Unit,
    onSelectedRoutine: (Routine) -> Unit,
    modifier: Modifier = Modifier,
    wait: Boolean,
    deleting: Boolean,
    onConfirmDelete: () -> Unit,
    showDialog: () -> Unit
){
    val routines by roListViewModel.routines.collectAsState()
    val selectedRoutine by roListViewModel.selectedRoutine.collectAsState()

    Box(
        contentAlignment = Alignment.Center
    ){
        val configuration = LocalConfiguration.current
        if(configuration.orientation == Configuration.ORIENTATION_LANDSCAPE){
            Landscape(
                routines = routines,
                selectedRoutine = selectedRoutine,
                onDeleteClick = { routine ->
                    roListViewModel.selectRoutine(routine)
                    showDialog()
                },
                onSelectedRoutine = {
                    roListViewModel.selectRoutine(it)
                    onSelectedRoutine(it) // notify NavGraph for navigation
                },
                modifier = modifier
            )
        } else {
            Portrait(
                routines = routines,
                onDeleteClick = { routine ->
                    roListViewModel.selectRoutine(routine)
                    showDialog()
                },
                onSelectedRoutine = {
                    roListViewModel.selectRoutine(it)
                    onSelectedRoutine(it) // notify NavGraph for navigation
                },
                modifier = modifier
            )
        }

        val scope = rememberCoroutineScope()
        if(deleting && selectedRoutine != null){
            DeleteDialog(
                onDismiss = {
                    onConfirmDelete()
                },
                onConfirm = {
                    scope.launch {
                        selectedRoutine?.let { routine ->
                            onDelete(routine)  // performs actual deletion
                            roListViewModel.clear() // clears selection
                        }
                        onConfirmDelete() // hides dialog
                    }
                }
            )
        }

        val a: Float = if(wait){
            0.2f
        }else{
            1.0f
        }
        if(wait){
            CircularProgressIndicator()
        }
    }
}
