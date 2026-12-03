package es.ieselrincon.dani.erasmate.model

// Ciudad del backend: {"idCiudad": 1, "nombre": "Las Palmas", "pais": "España"}
// Al crear o editar un lugar solo se manda el id: {"idCiudad": 1}
data class Ciudad(
    val idCiudad: Long,
    val nombre: String? = null,
    val pais: String? = null
) {
    // Lo que se muestra en el desplegable (Spinner) del formulario
    override fun toString(): String = nombre ?: ""
}
