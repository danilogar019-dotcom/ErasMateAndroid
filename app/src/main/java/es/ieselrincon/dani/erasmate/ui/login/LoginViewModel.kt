package es.ieselrincon.dani.erasmate.ui.login

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ieselrincon.dani.erasmate.data.ErasMateRepository
import es.ieselrincon.dani.erasmate.model.LoginRespuesta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Los estados por los que pasa la pantalla de login
sealed interface LoginEstado {
    data object Inicial : LoginEstado
    data object Cargando : LoginEstado
    data class Error(val mensaje: String) : LoginEstado
    data class Correcto(val respuesta: LoginRespuesta) : LoginEstado
}

// El ViewModel no conoce el XML: solo valida los datos, llama al repositorio
// y expone el estado para que la Activity lo observe.
class LoginViewModel(
    private val repositorio: ErasMateRepository = ErasMateRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow<LoginEstado>(LoginEstado.Inicial)
    val estado = _estado.asStateFlow()

    fun entrar(email: String, password: String) {
        val emailLimpio = email.trim()

        // Validaciones antes de llamar al backend
        if (emailLimpio.isEmpty() || password.isEmpty()) {
            _estado.value = LoginEstado.Error("Rellena el email y la contraseña")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(emailLimpio).matches()) {
            _estado.value = LoginEstado.Error("El email no tiene un formato válido")
            return
        }

        _estado.value = LoginEstado.Cargando
        viewModelScope.launch {
            repositorio.login(emailLimpio, password)
                .onSuccess { _estado.value = LoginEstado.Correcto(it) }
                .onFailure { _estado.value = LoginEstado.Error(it.message ?: "Error al iniciar sesión") }
        }
    }
}
