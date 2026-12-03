package es.ieselrincon.dani.erasmate.data

import android.util.Log
import es.ieselrincon.dani.erasmate.model.Categoria
import es.ieselrincon.dani.erasmate.model.Ciudad
import es.ieselrincon.dani.erasmate.model.LoginPeticion
import es.ieselrincon.dani.erasmate.model.LoginRespuesta
import es.ieselrincon.dani.erasmate.model.Lugar
import org.json.JSONObject
import retrofit2.Response

// Error especial: el token JWT ha caducado (10 minutos) o no es válido.
// Las pantallas lo usan para mandar al usuario otra vez al login.
class SesionCaducadaException(mensaje: String) : Exception(mensaje)

// El repositorio es el único que habla con la API.
// Los ViewModel le piden los datos y reciben un Result: éxito con los datos, o fallo con un mensaje.
class ErasMateRepository(private val api: ApiService = RetrofitClient.api) {

    suspend fun login(email: String, password: String): Result<LoginRespuesta> =
        llamar { api.login(LoginPeticion(email, password)) }

    suspend fun listarLugares(texto: String? = null): Result<List<Lugar>> =
        llamar { api.listarLugares(texto) }

    suspend fun obtenerLugar(id: Long): Result<Lugar> =
        llamar { api.obtenerLugar(id) }

    suspend fun crearLugar(lugar: Lugar): Result<Lugar> =
        llamar { api.crearLugar(lugar) }

    suspend fun actualizarLugar(id: Long, lugar: Lugar): Result<Lugar> =
        llamar { api.actualizarLugar(id, lugar) }

    suspend fun borrarLugar(id: Long): Result<Unit> =
        llamar { api.borrarLugar(id) }

    suspend fun listarCiudades(): Result<List<Ciudad>> =
        llamar { api.listarCiudades() }

    suspend fun listarCategorias(): Result<List<Categoria>> =
        llamar { api.listarCategorias() }

    suspend fun listarFavoritos(token: String, idUsuario: Long): Result<List<Lugar>> =
        llamar(conToken = true) { api.listarFavoritos(bearer(token), idUsuario) }

    suspend fun anadirFavorito(token: String, idUsuario: Long, idLugar: Long): Result<List<Lugar>> =
        llamar(conToken = true) { api.anadirFavorito(bearer(token), idUsuario, idLugar) }

    suspend fun quitarFavorito(token: String, idUsuario: Long, idLugar: Long): Result<Unit> =
        llamar(conToken = true) { api.quitarFavorito(bearer(token), idUsuario, idLugar) }

    // ---------- Métodos auxiliares ----------

    // El backend espera la cabecera "Authorization: Bearer <token>"
    private fun bearer(token: String) = "Bearer $token"

    // Hace la llamada y convierte la respuesta en un Result.
    // Si el backend devuelve un error, intenta leer su mensaje: {"error": "..."}
    // conToken = true en las peticiones que llevan el JWT: un 401 significa que la sesión ha caducado.
    private suspend fun <T> llamar(
        conToken: Boolean = false,
        peticion: suspend () -> Response<T>
    ): Result<T> {
        return try {
            val respuesta = peticion()
            if (respuesta.isSuccessful) {
                @Suppress("UNCHECKED_CAST")
                Result.success(respuesta.body() ?: Unit as T)
            } else if (conToken && respuesta.code() == 401) {
                Result.failure(SesionCaducadaException(mensajeError(respuesta)))
            } else {
                Result.failure(Exception(mensajeError(respuesta)))
            }
        } catch (e: Exception) {
            Log.e("ErasMate", "Error en la petición", e) // el error real sale en el Logcat
            Result.failure(Exception("No se puede conectar con el servidor. ¿Está arrancado el backend?"))
        }
    }

    private fun mensajeError(respuesta: Response<*>): String {
        val texto = respuesta.errorBody()?.string()
        return try {
            JSONObject(texto ?: "").getString("error")
        } catch (e: Exception) {
            "Error ${respuesta.code()}"
        }
    }
}
