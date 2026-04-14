package com.example.pocketpt.ui.nav

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pocketpt.ui.workouts.ExListView
import com.example.pocketpt.ui.workouts.ExListViewModelFactory
import com.example.pocketpt.ui.workouts.RoListView
import com.example.pocketpt.ui.workouts.RoListViewModel
import com.example.pocketpt.ui.pt.GenerateViewModel
import com.example.pocketpt.ui.pt.GenerateScreen

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalComposeUiApi::class)
@ExperimentalFoundationApi
@Composable
fun WorkoutNavGraph(
    navController: NavHostController = rememberNavController(),
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
){
    NavHost(
        navController = navController,
        startDestination = Workouts
    ){
        // Workouts screen
        composable<Workouts>{
            val roListViewModel: RoListViewModel = viewModel()
            val wait = roListViewModel.wait.collectAsState().value
            val deleting = roListViewModel.deleting.collectAsState().value
            RoListView(
                roListViewModel = roListViewModel,
                onDelete = roListViewModel::deleteRoutine,
                onSelectedRoutine = { routine ->
                    roListViewModel.selectRoutine(routine)
                    // Navigate to ExerciseList and pass routineId
                    navController.navigate("ExerciseScreen/${routine.routineId}")
                },
                wait = wait,
                deleting = deleting,
                onConfirmDelete = roListViewModel::onConfirmDelete,
                showDialog = roListViewModel::showDialog,
                modifier = modifier
            )
        }

        // Nested exercise screen
        composable(
            route = "ExerciseScreen/{routineId}"
        ){ backStackEntry ->
            val routineId = backStackEntry.arguments?.getString("routineId") ?: ""

            ExListView(
                routineId = routineId,
                //onDelete = { },
                onSelectedExercise = {
                    // Implement later
                },
                modifier = modifier
            )
        }

        // PT screen
        composable<PT>{
            val generateViewModel: GenerateViewModel = viewModel()
            GenerateScreen(snackbarHostState)
        }
    }
}
