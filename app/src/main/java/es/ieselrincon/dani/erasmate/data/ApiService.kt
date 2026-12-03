package es.ieselrincon.dani.erasmate.data

import es.ieselrincon.dani.erasmate.model.Categoria
import es.ieselrincon.dani.erasmate.model.Ciudad
import es.ieselrincon.dani.erasmate.model.LoginPeticion
import es.ieselrincon.dani.erasmate.model.LoginRespuesta
import es.ieselrincon.dani.erasmate.model.Lugar
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoints del backend Spring (erasmate-backend).
// Retrofit genera el código de cada petición a partir de estas anotaciones.
interface ApiService {

    // ---------- Login ----------
    @POST("api/usuarios/login")
    suspend fun login(@Body datos: LoginPeticion): Response<LoginRespuesta>

    // ---------- CRUD de lugares ----------
    @GET("api/lugares")
    suspend fun listarLugares(@Query("texto") texto: String? = null): Response<List<Lugar>>

    @GET("api/lugares/{id}")
    suspend fun obtenerLugar(@Path("id") id: Long): Response<Lugar>

    @POST("api/lugares")
    suspend fun crearLugar(@Body lugar: Lugar): Response<Lugar>

    @PUT("api/lugares/{id}")
    suspend fun actualizarLugar(@Path("id") id: Long, @Body lugar: Lugar): Response<Lugar>

    @DELETE("api/lugares/{id}")
    suspend fun borrarLugar(@Path("id") id: Long): Response<Unit>

    // ---------- Datos para los desplegables del formulario ----------
    @GET("api/ciudades")
    suspend fun listarCiudades(): Response<List<Ciudad>>

    @GET("api/categorias")
    suspend fun listarCategorias(): Response<List<Categoria>>

    // ---------- Favoritos (necesitan el token JWT) ----------
    @GET("api/usuarios/{id}/favoritos")
    suspend fun listarFavoritos(
        @Header("Authorization") token: String,
        @Path("id") idUsuario: Long
    ): Response<List<Lugar>>

    @POST("api/usuarios/{id}/favoritos/{idLugar}")
    suspend fun anadirFavorito(
        @Header("Authorization") token: String,
        @Path("id") idUsuario: Long,
        @Path("idLugar") idLugar: Long
    ): Response<List<Lugar>>

    @DELETE("api/usuarios/{id}/favoritos/{idLugar}")
    suspend fun quitarFavorito(
        @Header("Authorization") token: String,
        @Path("id") idUsuario: Long,
        @Path("idLugar") idLugar: Long
    ): Response<Unit>
}
