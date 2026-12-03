package es.ieselrincon.dani.erasmate.data

import android.content.Context

// Guarda la sesión (token JWT y datos del usuario) con SharedPreferences,
// para que no se pierda al cerrar la app (almacenamiento de preferencias clave-valor).
class SesionManager(context: Context) {

    private val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)

    fun guardar(token: String, idUsuario: Long, nombre: String) {
        prefs.edit()
            .putString(CLAVE_TOKEN, token)
            .putLong(CLAVE_ID, idUsuario)
            .putString(CLAVE_NOMBRE, nombre)
            .apply()
    }

    fun token(): String? = prefs.getString(CLAVE_TOKEN, null)

    fun idUsuario(): Long = prefs.getLong(CLAVE_ID, -1)

    fun nombre(): String = prefs.getString(CLAVE_NOMBRE, "") ?: ""

    fun haySesion(): Boolean = token() != null

    fun cerrar() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val NOMBRE_PREFS = "sesion_erasmate"
        private const val CLAVE_TOKEN = "token"
        private const val CLAVE_ID = "id_usuario"
        private const val CLAVE_NOMBRE = "nombre"
    }
}
