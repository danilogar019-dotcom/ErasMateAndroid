package es.ieselrincon.dani.erasmate.model

// Categoría del backend: {"idCategoria": 1, "nombre": "Playas", "descripcion": "..."}
data class Categoria(
    val idCategoria: Long,
    val nombre: String? = null,
    val descripcion: String? = null
) {
    override fun toString(): String = nombre ?: ""
}
