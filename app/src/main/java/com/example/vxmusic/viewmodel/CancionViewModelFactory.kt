package com.example.vxmusic.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.vxmusic.repositorio.CancionRepository

class CancionViewModelFactory(
    private val repository: CancionRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CancionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CancionViewModel(repository) as T
        }

        throw IllegalArgumentException("ViewModel desconocido")
    }
}
