package es.ieselrincon.dani.erasmate.model

// El backend nunca devuelve la contraseña, solo estos datos
data class Usuario(
    val idUsuario: Long,
    val nombre: String,
    val email: String
)
