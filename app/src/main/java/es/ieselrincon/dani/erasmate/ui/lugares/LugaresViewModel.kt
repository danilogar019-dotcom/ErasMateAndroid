package es.ieselrincon.dani.erasmate.ui.lugares

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ieselrincon.dani.erasmate.data.ErasMateRepository
import es.ieselrincon.dani.erasmate.data.SesionCaducadaException
import es.ieselrincon.dani.erasmate.model.Lugar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Todo lo que necesita la pantalla para dibujarse
data class LugaresEstado(
    val cargando: Boolean = false,
    val lugares: List<Lugar> = emptyList(),
    val mensaje: String? = null,          // mensaje puntual (Toast)
    val sesionCaducada: Boolean = false
)

// CRUD: Read (listar y buscar) y Delete (borrar) de lugares, y añadir a favoritos
class LugaresViewModel(
    private val repositorio: ErasMateRepository = ErasMateRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(LugaresEstado())
    val estado = _estado.asStateFlow()

    fun cargar(texto: String = "") {
        val busqueda = texto.trim()
        // Misma validación que el backend: entre 2 y 50 caracteres (o vacío = sin filtro)
        if (busqueda.length == 1 || busqueda.length > 50) {
            _estado.update { it.copy(mensaje = "La búsqueda debe tener entre 2 y 50 caracteres") }
            return
        }

        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            repositorio.listarLugares(busqueda.ifEmpty { null })
                .onSuccess { lista -> _estado.update { it.copy(cargando = false, lugares = lista) } }
                .onFailure { error -> _estado.update { it.copy(cargando = false, mensaje = error.message) } }
        }
    }

    fun borrar(lugar: Lugar) {
        val id = lugar.idLugar ?: return
        viewModelScope.launch {
            repositorio.borrarLugar(id)
                .onSuccess {
                    _estado.update { estadoActual ->
                        estadoActual.copy(
                            lugares = estadoActual.lugares.filter { it.idLugar != id },
                            mensaje = "«${lugar.nombre}» borrado"
                        )
                    }
                }
                .onFailure { error -> _estado.update { it.copy(mensaje = error.message) } }
        }
    }

    fun anadirFavorito(token: String?, idUsuario: Long, lugar: Lugar) {
        val idLugar = lugar.idLugar ?: return
        if (token == null) {
            _estado.update { it.copy(sesionCaducada = true) }
            return
        }
        viewModelScope.launch {
            repositorio.anadirFavorito(token, idUsuario, idLugar)
                .onSuccess { _estado.update { it.copy(mensaje = "«${lugar.nombre}» añadido a favoritos") } }
                .onFailure { error ->
                    if (error is SesionCaducadaException) {
                        _estado.update { it.copy(sesionCaducada = true) }
                    } else {
                        _estado.update { it.copy(mensaje = error.message) }
                    }
                }
        }
    }

    // La Activity avisa de que ya ha enseñado el mensaje, para no repetirlo
    fun mensajeMostrado() {
        _estado.update { it.copy(mensaje = null) }
    }
}
