package com.example.mpaztickets.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpaztickets.data.ClimaRepository
import com.example.mpaztickets.data.remote.ClimaActual
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ClimaViewModel(
    private val repository: ClimaRepository = ClimaRepository()
) : ViewModel() {

    private val _clima = MutableStateFlow<ClimaActual?>(null)
    val clima: StateFlow<ClimaActual?> = _clima

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error

    init {
        cargarClima()
    }

    fun cargarClima() {
        viewModelScope.launch {
            try {
                _clima.value = repository.obtenerClimaSantiago()
                _error.value = false
            } catch (e: Exception) {
                _error.value = true
            }
        }
    }
}