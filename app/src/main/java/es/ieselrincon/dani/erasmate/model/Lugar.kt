package es.ieselrincon.dani.erasmate.model

// Lugar del backend. idLugar es null cuando el lugar todavía no existe (al crearlo).
data class Lugar(
    val idLugar: Long? = null,
    val nombre: String,
    val descripcion: String? = null,
    val precioAprox: Double? = null,
    val ciudad: Ciudad? = null,
    val categoria: Categoria? = null
)
