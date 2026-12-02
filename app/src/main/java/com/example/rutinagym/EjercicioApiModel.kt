package com.example.rutinagym

import com.google.gson.annotations.SerializedName

data class WgerResponse(
    @SerializedName("results")
    val results: List<EjercicioApiModel>
)

data class EjercicioApiModel(
    @SerializedName("id")
    val id: Int,

    @SerializedName("category")
    val categoria: CategoriaApi?,

    @SerializedName("translations")
    val traducciones: List<TraduccionApi>?,

    @SerializedName("images")
    val imagenes: List<ImagenApi>?
)

data class CategoriaApi(
    @SerializedName("name")
    val nombre: String?
)

data class TraduccionApi(
    @SerializedName("language")
    val idioma: Int,

    @SerializedName("name")
    val nombre: String?
)

data class ImagenApi(
    @SerializedName("image")
    val url: String?
)