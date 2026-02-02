package com.example.marsphotos.data

import android.util.Log
import com.example.marsphotos.model.ProfileStudent
import com.example.marsphotos.model.Usuario
import com.example.marsphotos.network.SICENETWService
import com.example.marsphotos.network.bodyacceso
import okhttp3.RequestBody.Companion.toRequestBody

interface SNRepository {
    // Se agregan los 3 parámetros necesarios para el login dinámico
    suspend fun acceso(m: String, p: String, t: String): String
    suspend fun accesoObjeto(m: String, p: String): Usuario
    suspend fun profile(): String
}

/**
 * Implementación de Red que se comunica con el servicio Retrofit.
 */
class NetworSNRepository(
    private val snApiService: SICENETWService
) : SNRepository {

    /**
     * Realiza el login enviando matrícula, contraseña y tipo de usuario.
     */
    override suspend fun acceso(m: String, p: String, t: String): String {
        return try {
            // Se formatea el XML bodyacceso con los 3 valores: matrícula, pass y tipo
            val res = snApiService.acceso(bodyacceso.format(m, p, t).toRequestBody())
            val responseString = res.string()

            // Log para depuración en el Logcat
            Log.d("RXML", "Respuesta Servidor: $responseString")

            responseString
        } catch (e: Exception) {
            Log.e("RXML", "Error en acceso: ${e.message}")
            "Error: ${e.message}"
        }
    }

    override suspend fun accesoObjeto(m: String, p: String): Usuario {
        // Implementación futura para retornar un objeto Usuario parseado
        return Usuario(matricula = m)
    }

    /**
     * Ejemplo de cómo llamarías al perfil una vez autenticado.
     */
    override suspend fun profile(): String {
        // Aquí iría la lógica similar a acceso pero usando el body del perfil
        return "Perfil cargado correctamente"
    }
}

/**
 * Implementación opcional para base de datos local (Room).
 */
class DBLocalSNRepository(val apiDB : Any): SNRepository {
    override suspend fun acceso(m: String, p: String, t: String): String {
        return ""
    }

    override suspend fun accesoObjeto(m: String, p: String): Usuario {
        return Usuario(matricula = "")
    }

    override suspend fun profile(): String {
        return ""
    }
}