package es.ieselrincon.dani.erasmate.model

// Lo que se envía al hacer login: {"email": "...", "password": "..."}
data class LoginPeticion(
    val email: String,
    val password: String
)

// Lo que devuelve el backend si el login es correcto: {"token": "...", "usuario": {...}}
data class LoginRespuesta(
    val token: String,
    val usuario: Usuario
)
