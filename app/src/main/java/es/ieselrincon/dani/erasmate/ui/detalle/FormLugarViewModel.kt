package es.ieselrincon.dani.erasmate.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ieselrincon.dani.erasmate.data.ErasMateRepository
import es.ieselrincon.dani.erasmate.model.Categoria
import es.ieselrincon.dani.erasmate.model.Ciudad
import es.ieselrincon.dani.erasmate.model.Lugar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormEstado(
    val cargando: Boolean = false,
    val ciudades: List<Ciudad> = emptyList(),
    val categorias: List<Categoria> = emptyList(),
    val lugar: Lugar? = null,       // el lugar que se edita (null si es nuevo)
    val error: String? = null,
    val guardado: Boolean = false
)

// CRUD: Create (crear lugar) y Update (editar lugar)
class FormLugarViewModel(
    private val repositorio: ErasMateRepository = ErasMateRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(FormEstado())
    val estado = _estado.asStateFlow()

    private var idLugar: Long? = null
    private var iniciado = false

    // Carga los desplegables y, si se está editando, el lugar. Solo una vez (aunque se gire la pantalla).
    fun iniciar(id: Long?) {
        if (iniciado) return
        iniciado = true
        idLugar = id

        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val ciudades = repositorio.listarCiudades()
            val categorias = repositorio.listarCategorias()
            val lugar = if (id != null) repositorio.obtenerLugar(id) else null

            val error = listOfNotNull(
                ciudades.exceptionOrNull(),
                categorias.exceptionOrNull(),
                lugar?.exceptionOrNull()
            ).firstOrNull()?.message

            _estado.update {
                it.copy(
                    cargando = false,
                    ciudades = ciudades.getOrDefault(emptyList()),
                    categorias = categorias.getOrDefault(emptyList()),
                    lugar = lugar?.getOrNull(),
                    error = error
                )
            }
        }
    }

    fun guardar(
        nombre: String,
        descripcion: String,
        precioTexto: String,
        ciudad: Ciudad?,
        categoria: Categoria?
    ) {
        val nombreLimpio = nombre.trim()
        val descripcionLimpia = descripcion.trim()
        val precioLimpio = precioTexto.trim().replace(',', '.')
        val precio = precioLimpio.toDoubleOrNull()

        // Validaciones (los mismos límites que las columnas de la base de datos)
        val error = when {
            nombreLimpio.length < 2 -> "El nombre debe tener al menos 2 caracteres"
            nombreLimpio.length > 150 -> "El nombre no puede pasar de 150 caracteres"
            descripcionLimpia.length > 500 -> "La descripción no puede pasar de 500 caracteres"
            precioLimpio.isNotEmpty() && precio == null -> "El precio no es un número válido"
            precio != null && precio < 0 -> "El precio no puede ser negativo"
            ciudad == null -> "Elige una ciudad"
            categoria == null -> "Elige una categoría"
            else -> null
        }
        if (error != null || ciudad == null || categoria == null) {
            _estado.update { it.copy(error = error) }
            return
        }

        // Solo se mandan los ids de la ciudad y la categoría: {"ciudad": {"idCiudad": 1}}
        val lugar = Lugar(
            nombre = nombreLimpio,
            descripcion = descripcionLimpia.ifEmpty { null },
            precioAprox = precio,
            ciudad = Ciudad(ciudad.idCiudad),
            categoria = Categoria(categoria.idCategoria)
        )

        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            val id = idLugar
            val resultado = if (id == null) {
                repositorio.crearLugar(lugar)
            } else {
                repositorio.actualizarLugar(id, lugar)
            }
            resultado
                .onSuccess { _estado.update { it.copy(cargando = false, guardado = true) } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.message) } }
        }
    }
}
