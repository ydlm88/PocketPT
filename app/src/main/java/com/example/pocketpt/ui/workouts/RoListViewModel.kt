package com.example.pocketpt.ui.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpt.data.Routine
import com.example.pocketpt.data.impl.IRoRepository
import com.example.pocketpt.data.impl.RoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RoListViewModel : ViewModel(){
    private val _selected = MutableStateFlow<Routine?>(null)
    val selectedRoutine: StateFlow<Routine?> = _selected.asStateFlow()

    private val _wait = MutableStateFlow(false)
    val wait: StateFlow<Boolean> = _wait.asStateFlow()

    private val _deleting = MutableStateFlow(false)
    val deleting: StateFlow<Boolean> = _deleting.asStateFlow()

    private val _repository: IRoRepository = RoRepository

    private val _routines = MutableStateFlow<List<Routine>>(emptyList())
    val routines: StateFlow<List<Routine>> = _routines.asStateFlow()

    init {
        // Collect from repository StateFlow so updates propagate automatically
        if (_repository is RoRepository) {
            viewModelScope.launch {
                _repository.routines.collectLatest { list ->
                    _routines.value = list
                }
            }
        } else {
            // fallback for repositories without StateFlow
            _routines.value = _repository.getRoutines()
        }
    }

    fun addRoutine(routine: Routine){
        viewModelScope.launch {
            _repository.addRoutine(routine)
            // No need to refresh manually, StateFlow emits automatically
        }
    }

    fun deleteRoutine(routine : Routine){
        _wait.value = true
        viewModelScope.launch{
            _repository.deleteRoutine(routine)
            _wait.value=false
        }
    }

    fun selectRoutine(routine: Routine){
        _selected.value = routine
    }

    fun onConfirmDelete(){
        _deleting.value = false
    }

    //fun showDialog(song: Song? = null){
    fun showDialog(){
        _deleting.value = true
        //_selected.value = routine
    }

    fun clear(){
        _selected.value = null
    }

}
