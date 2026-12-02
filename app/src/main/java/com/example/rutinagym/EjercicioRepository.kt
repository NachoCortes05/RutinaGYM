package com.example.rutinagym

class EjercicioRepository(
    private val dao: EjercicioDao,
    private val apiService: EjercicioApiService = RetrofitClient.apiService
) {

    suspend fun eliminarEjercicio(ejercicio: Ejercicio) {
        dao.delete(ejercicio)
    }
    suspend fun obtenerEjercicios(): Pair<List<Ejercicio>, Boolean> {
        return try {
            val respuesta = apiService.getEjercicios()
            val listaMapeada = respuesta.results.mapNotNull { dto ->
                // Buscamos la traducción en español (id = 4) y descartamos los que vengan sin nombre
                val traduccionEs = dto.traducciones?.find { it.idioma == 4 }
                val nombreLimpio = traduccionEs?.nombre?.trim()

                if (nombreLimpio.isNullOrEmpty()) {
                    null
                } else {
                    val foto = dto.imagenes?.firstOrNull()?.url
                    Ejercicio(
                        apiId = dto.id.toString(),
                        nombre = nombreLimpio,
                        repeticiones = 12,
                        tipo = traducirCategoria(dto.categoria?.nombre),
                        imagenUrl = foto
                    )
                }
            }
            dao.insertAll(listaMapeada)
            Pair(dao.getAllEjercicios(), false)
        } catch (e: Exception) {
            val guardados = dao.getAllEjercicios()
            if (guardados.isEmpty()) {
                throw e
            }
            Pair(guardados, true)
        }
    }

    private fun traducirCategoria(cat: String?): String {
        return when (cat?.lowercase()) {
            "abs" -> "Abdominales"
            "arms" -> "Brazos"
            "back" -> "Espalda"
            "calves" -> "Gemelos"
            "cardio" -> "Cardio"
            "chest" -> "Pecho"
            "legs" -> "Piernas"
            "shoulders" -> "Hombros"
            else -> cat ?: "General"
        }
    }

    suspend fun insertEjercicio(ejercicio: Ejercicio): Long {
        return dao.insert(ejercicio)
    }

    suspend fun getEjerciciosLocales(): List<Ejercicio> {
        return dao.getAllEjercicios()
    }
}