package com.example.rutinagym

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

sealed class EstadoRutina {
    data object Cargando : EstadoRutina()
    data class Exito(val lista: List<Ejercicio>) : EstadoRutina()
    data class Error(val mensaje: String, val listaLocal: List<Ejercicio>) : EstadoRutina()
}

class RutinaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EjercicioRepository
    private val _estado = MutableLiveData<EstadoRutina>()
    val estado: LiveData<EstadoRutina> = _estado

    private var listaCompleta = listOf<Ejercicio>()

    init {
        val dao = AppDatabase.getInstance(application).ejercicioDao()
        repository = EjercicioRepository(dao)
    }

    fun cargarEjercicios() {
        _estado.value = EstadoRutina.Cargando
        viewModelScope.launch {
            try {
                val (ejercicios, esOffline) = repository.obtenerEjercicios()
                listaCompleta = ejercicios
                if (esOffline) {
                    _estado.value = EstadoRutina.Error(
                        "Sin conexión a Internet. Mostrando datos guardados",
                        ejercicios
                    )
                } else {
                    _estado.value = EstadoRutina.Exito(ejercicios)
                }
            } catch (e: Exception) {
                listaCompleta = emptyList()
                _estado.value = EstadoRutina.Error(
                    "Error al conectar con el servidor y no hay datos locales",
                    emptyList()
                )
            }
        }
    }

    fun filtrarPorCategoria(texto: String) {
        val filtrados = if (texto.isBlank()) {
            listaCompleta
        } else {
            listaCompleta.filter {
                it.tipo.contains(texto, ignoreCase = true) ||
                        it.nombre.contains(texto, ignoreCase = true)
            }
        }
        _estado.value = EstadoRutina.Exito(filtrados)
    }

    fun guardarEjercicio(
        nombre: String,
        repeticiones: Int,
        tipo: String,
        fotoPath: String? = null,
        latitud: Double? = null,
        longitud: Double? = null,
        onExito: () -> Unit
    ) {
        viewModelScope.launch {
            val nuevo = Ejercicio(
                nombre = nombre,
                repeticiones = repeticiones,
                tipo = tipo,
                imagenUrl = null,
                fotoPath = fotoPath,
                latitud = latitud,
                longitud = longitud
            )
            repository.insertEjercicio(nuevo)
            onExito()
        }
    }

    fun borrarEjercicio(ejercicio: Ejercicio) {
        viewModelScope.launch {
            repository.eliminarEjercicio(ejercicio)
            listaCompleta = listaCompleta.filter { it.id != ejercicio.id }
            _estado.value = EstadoRutina.Exito(listaCompleta)
        }
    }
}