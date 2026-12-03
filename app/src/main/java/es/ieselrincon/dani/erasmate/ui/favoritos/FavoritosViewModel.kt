package es.ieselrincon.dani.erasmate.ui.favoritos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ieselrincon.dani.erasmate.data.ErasMateRepository
import es.ieselrincon.dani.erasmate.data.SesionCaducadaException
import es.ieselrincon.dani.erasmate.model.Lugar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritosEstado(
    val cargando: Boolean = true,
    val favoritos: List<Lugar> = emptyList(),
    val error: String? = null,
    val sesionCaducada: Boolean = false
)

// Favoritos del usuario (relación N:M usuario-lugar). Las peticiones llevan el token JWT.
class FavoritosViewModel(
    private val repositorio: ErasMateRepository = ErasMateRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(FavoritosEstado())
    val estado = _estado.asStateFlow()

    fun cargar(token: String?, idUsuario: Long) {
        if (token == null) {
            _estado.update { it.copy(sesionCaducada = true) }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            repositorio.listarFavoritos(token, idUsuario)
                .onSuccess { lista ->
                    _estado.update { it.copy(cargando = false, favoritos = lista.sortedBy { l -> l.nombre }) }
                }
                .onFailure { e -> tratarError(e) }
        }
    }

    fun quitar(token: String?, idUsuario: Long, lugar: Lugar) {
        val idLugar = lugar.idLugar ?: return
        if (token == null) {
            _estado.update { it.copy(sesionCaducada = true) }
            return
        }
        viewModelScope.launch {
            repositorio.quitarFavorito(token, idUsuario, idLugar)
                .onSuccess {
                    _estado.update { estadoActual ->
                        estadoActual.copy(favoritos = estadoActual.favoritos.filter { it.idLugar != idLugar })
                    }
                }
                .onFailure { e -> tratarError(e) }
        }
    }

    private fun tratarError(e: Throwable) {
        if (e is SesionCaducadaException) {
            _estado.update { it.copy(cargando = false, sesionCaducada = true) }
        } else {
            _estado.update { it.copy(cargando = false, error = e.message) }
        }
    }
}
