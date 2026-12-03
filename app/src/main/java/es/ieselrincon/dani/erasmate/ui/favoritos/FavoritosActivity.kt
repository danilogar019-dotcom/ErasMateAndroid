package es.ieselrincon.dani.erasmate.ui.favoritos

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import es.ieselrincon.dani.erasmate.data.SesionManager
import es.ieselrincon.dani.erasmate.ui.login.LoginActivity

// Actividad hecha con Jetpack Compose: hereda de ComponentActivity y usa setContent { } en vez de un XML
class FavoritosActivity : ComponentActivity() {

    private val viewModel: FavoritosViewModel by viewModels()
    private lateinit var sesion: SesionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        sesion = SesionManager(this)
        if (savedInstanceState == null) {
            viewModel.cargar(sesion.token(), sesion.idUsuario())
        }

        setContent {
            ErasMateTema {
                // Cada vez que cambia el StateFlow del ViewModel, Compose vuelve a dibujar la pantalla
                val estado by viewModel.estado.collectAsState()

                if (estado.sesionCaducada) {
                    LaunchedEffect(Unit) { irALogin() }
                }

                FavoritosPantalla(
                    estado = estado,
                    onQuitar = { lugar -> viewModel.quitar(sesion.token(), sesion.idUsuario(), lugar) },
                    onVolver = { finish() }
                )
            }
        }
    }

    private fun irALogin() {
        sesion.cerrar()
        val intent = Intent(this, LoginActivity::class.java)
            .putExtra(LoginActivity.EXTRA_SESION_CADUCADA, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
