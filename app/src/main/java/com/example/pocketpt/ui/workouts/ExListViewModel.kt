package com.example.pocketpt.ui.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider
import com.example.pocketpt.data.Exercise
import com.example.pocketpt.data.impl.IExRepository
import com.example.pocketpt.data.impl.ExRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExListViewModel(
    val routineId: String,
    private val _repository: IExRepository = ExRepository
) : ViewModel(){

    private val _exercises = MutableStateFlow<List<Exercise>>(emptyList())
    val exercises: StateFlow<List<Exercise>> = _exercises.asStateFlow()

    private val _selected = MutableStateFlow<Exercise?>(null)
    val selectedExercise: StateFlow<Exercise?> = _selected.asStateFlow()

    private val _wait = MutableStateFlow(false)
    val wait: StateFlow<Boolean> = _wait.asStateFlow()

    private val _deleting = MutableStateFlow(false)
    val deleting: StateFlow<Boolean> = _deleting.asStateFlow()

    private fun refreshExercises() {
        _exercises.value = _repository.getExerciseById(routineId)
    }

    init{
        refreshExercises()
    }

    fun addExercise(exercise: Exercise){
        viewModelScope.launch{
            _repository.addExercise(exercise)
            refreshExercises()
        }
    }

    fun deleteExercise(exercise: Exercise){
        _wait.value = true
        viewModelScope.launch{
            _repository.deleteExercise(exercise)
            refreshExercises()
            _wait.value = false
        }
    }

    fun selectExercise(exercise: Exercise){
        _selected.value = exercise
    }

}

/*
fun onConfirmDelete(){
        _deleting.value = false
    }

    //fun showDialog(song: Song? = null){
    fun showDialog(){
        _deleting.value = true
        //_selected.value = song
    }
 */

class ExListViewModelFactory(
    private val routineId: String
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExListViewModel::class.java)) {
            return ExListViewModel(routineId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
