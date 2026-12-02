package com.example.rutinagym

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object Fotos {

    fun crearArchivo(context: Context): File {
        val carpeta = File(context.filesDir, "fotos")
        if (!carpeta.exists()) carpeta.mkdirs()
        return File(carpeta, "ej_${System.currentTimeMillis()}.jpg")
    }

    fun uriDe(context: Context, archivo: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivo
        )
    }

    fun copiarDesdeUri(context: Context, uri: Uri): String? {
        return try {
            val destino = crearArchivo(context)
            context.contentResolver.openInputStream(uri)?.use { entrada ->
                FileOutputStream(destino).use { salida ->
                    entrada.copyTo(salida)
                }
            }
            destino.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun cargar(ruta: String?): Bitmap? {
        if (ruta.isNullOrBlank()) return null
        val archivo = File(ruta)
        if (!archivo.exists()) return null
        return BitmapFactory.decodeFile(archivo.absolutePath)
    }
}