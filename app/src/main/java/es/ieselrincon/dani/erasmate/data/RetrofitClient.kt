package es.ieselrincon.dani.erasmate.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Crea Retrofit una sola vez para toda la app (object = singleton en Kotlin)
object RetrofitClient {

    // 10.0.2.2 es el "localhost" del PC visto desde el emulador.
    // El backend Spring está en el puerto 8081.
    private const val BASE_URL = "http://10.0.2.2:8081/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // JSON <-> objetos Kotlin
            .build()
            .create(ApiService::class.java)
    }
}
