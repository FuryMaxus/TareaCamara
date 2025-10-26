package com.example.tareacamara.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PerfilViewModel : ViewModel() {

    private val _imagenUri = MutableStateFlow<Uri?>(null)
    val imagenUri = _imagenUri.asStateFlow()

    fun actualizarDesdeGaleria(uri: Uri?) {
        viewModelScope.launch{
            _imagenUri.value = uri
        }
    }

    fun actualizarDesdeCamara(uri: Uri?){
        viewModelScope.launch {
            _imagenUri.value = uri
        }
    }
}