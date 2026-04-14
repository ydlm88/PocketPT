package com.example.pocketpt.ui.workouts

import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpt.data.Exercise
import com.example.pocketpt.ui.ExerciseCard

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExerciseListUI(
    modifier: Modifier = Modifier,
    exercises: List<Exercise>,
    //onDelete: (Exercise) -> Unit,
    onSelectedExercise: (Exercise) -> Unit
){
    LazyColumn(
        modifier = modifier
    ) {
        items(exercises) { exercise ->
            ExerciseCard(exercise, onSelectedExercise)
        }
    }
}

@Composable
fun Portrait(
    modifier: Modifier = Modifier,
    exercises: List<Exercise>,
    //onDelete: (Exercise) -> Unit,
    onSelectedExercise: (Exercise) -> Unit
){
    Column(
        modifier = modifier
    ){
        ExerciseListUI(
            exercises = exercises,
            //onDelete = onDelete,
            onSelectedExercise = onSelectedExercise
        )
    }
}

@Composable
fun Landscape(
    modifier: Modifier = Modifier,
    exercises: List<Exercise>,
    selectedExercise: Exercise? = null,
    //onDelete: (Song) -> Unit,
    onSelectedExercise: (Exercise) -> Unit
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
                Text(selectedExercise?.name ?: "")
            }
        }
        ExerciseListUI(
            modifier = Modifier.weight(1.0f),
            exercises = exercises,
            //onDelete = onDelete,
            onSelectedExercise = onSelectedExercise
        )
    }
}

@ExperimentalFoundationApi
@Composable
fun ExListView(
    routineId: String,
    //onDelete: (Exercise) -> Unit,
    onSelectedExercise: (Exercise) -> Unit,
    modifier: Modifier = Modifier
){
    val exListViewModel: ExListViewModel = viewModel(factory = ExListViewModelFactory(routineId))

    val exercises by exListViewModel.exercises.collectAsState()
    val selectedExercise by exListViewModel.selectedExercise.collectAsState()

    Box(
        contentAlignment = Alignment.Center
    ){
        val configuration = LocalConfiguration.current
        if(configuration.orientation == Configuration.ORIENTATION_LANDSCAPE){
            Landscape(
                exercises = exercises,
                selectedExercise = selectedExercise,
                //onDelete = onDelete,
                onSelectedExercise = {
                    exListViewModel.selectExercise(it)
                    onSelectedExercise(it) // notify NavGraph for any actions
                },
                modifier = modifier
            )
        } else {
            Portrait(
                exercises = exercises,
                //onDelete = {showDialog()}
                onSelectedExercise = {
                    exListViewModel.selectExercise(it)
                    onSelectedExercise(it) // notify NavGraph for any actions
                },
                modifier = modifier
            )
        }
        /*
        if(wait){
            CircularProgressIndicator()
        } */
    }
}
