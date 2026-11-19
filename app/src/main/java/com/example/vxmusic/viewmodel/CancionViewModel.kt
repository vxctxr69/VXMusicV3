package com.example.vxmusic.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vxmusic.repositorio.CancionRepository
import com.example.vxmusic.repositorio.ResultadoBusqueda
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CancionViewModel(
    private val repository: CancionRepository
) : ViewModel() {

    private val _resultado = MutableStateFlow<ResultadoBusqueda?>(null)
    val resultado: StateFlow<ResultadoBusqueda?> = _resultado

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun buscarCanciones(termino: String) {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null

            try {
                _resultado.value = repository.buscarCanciones(termino)
            } catch (e: Exception) {
                _error.value = "No se encontraron canciones guardadas."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun actualizarFavorito(url: String, favorito: Boolean) {
        viewModelScope.launch {
            repository.actualizarFavorito(url, favorito)
        }
    }

}
