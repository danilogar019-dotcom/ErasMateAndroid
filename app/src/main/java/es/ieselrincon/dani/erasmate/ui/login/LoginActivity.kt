package es.ieselrincon.dani.erasmate.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.textfield.TextInputEditText
import es.ieselrincon.dani.erasmate.R
import es.ieselrincon.dani.erasmate.data.SesionManager
import es.ieselrincon.dani.erasmate.ui.ajustarABarrasDelSistema
import es.ieselrincon.dani.erasmate.ui.lugares.LugaresActivity
import kotlinx.coroutines.launch

// Pantalla 1 (XML + ConstraintLayout): inicio de sesión contra el backend
class LoginActivity : AppCompatActivity() {

    private val viewModel: LoginViewModel by viewModels()
    private lateinit var sesion: SesionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        findViewById<View>(R.id.main).ajustarABarrasDelSistema()

        sesion = SesionManager(this)

        // Si ya había una sesión guardada, entra directamente
        if (sesion.haySesion()) {
            irALugares()
            return
        }

        // Si venimos de una sesión caducada, se avisa al usuario
        if (intent.getBooleanExtra(EXTRA_SESION_CADUCADA, false)) {
            Toast.makeText(this, R.string.sesion_caducada, Toast.LENGTH_LONG).show()
        }

        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)
        val tvError = findViewById<TextView>(R.id.tvError)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        // 1. Acción del usuario: se la pasa al ViewModel
        btnEntrar.setOnClickListener {
            viewModel.entrar(etEmail.text.toString(), etPassword.text.toString())
        }

        // 2. Observa el estado y actualiza la interfaz
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { estado ->
                    progressBar.isVisible = estado is LoginEstado.Cargando
                    btnEntrar.isEnabled = estado !is LoginEstado.Cargando
                    tvError.isVisible = estado is LoginEstado.Error

                    when (estado) {
                        is LoginEstado.Error -> tvError.text = estado.mensaje
                        is LoginEstado.Correcto -> {
                            val usuario = estado.respuesta.usuario
                            sesion.guardar(estado.respuesta.token, usuario.idUsuario, usuario.nombre)
                            irALugares()
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    private fun irALugares() {
        startActivity(Intent(this, LugaresActivity::class.java))
        finish() // al pulsar "atrás" en la lista no se vuelve al login
    }

    companion object {
        const val EXTRA_SESION_CADUCADA = "sesion_caducada"
    }
}
