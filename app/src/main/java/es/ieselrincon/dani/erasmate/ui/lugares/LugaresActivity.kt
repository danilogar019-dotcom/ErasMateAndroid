package es.ieselrincon.dani.erasmate.ui.lugares

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import es.ieselrincon.dani.erasmate.R
import es.ieselrincon.dani.erasmate.data.SesionManager
import es.ieselrincon.dani.erasmate.model.Lugar
import es.ieselrincon.dani.erasmate.ui.ajustarABarrasDelSistema
import es.ieselrincon.dani.erasmate.ui.detalle.FormLugarActivity
import es.ieselrincon.dani.erasmate.ui.favoritos.FavoritosActivity
import es.ieselrincon.dani.erasmate.ui.login.LoginActivity
import kotlinx.coroutines.launch

// Pantalla 2 (XML + RecyclerView): lista de lugares con búsqueda, borrar y añadir a favoritos
class LugaresActivity : AppCompatActivity() {

    private val viewModel: LugaresViewModel by viewModels()
    private lateinit var sesion: SesionManager
    private lateinit var adapter: LugarAdapter
    private lateinit var etBuscar: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lugares)
        findViewById<View>(R.id.main).ajustarABarrasDelSistema()

        sesion = SesionManager(this)

        val tvSaludo = findViewById<TextView>(R.id.tvSaludo)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)
        val btnBuscar = findViewById<Button>(R.id.btnBuscar)
        val btnFavoritos = findViewById<Button>(R.id.btnFavoritos)
        val rvLugares = findViewById<RecyclerView>(R.id.rvLugares)
        val tvVacio = findViewById<TextView>(R.id.tvVacio)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val fabNuevo = findViewById<ExtendedFloatingActionButton>(R.id.fabNuevo)
        etBuscar = findViewById(R.id.etBuscar)

        tvSaludo.text = getString(R.string.saludo, sesion.nombre())

        // RecyclerView: LayoutManager (lista vertical) + Adapter
        adapter = LugarAdapter(
            onEditar = { lugar -> abrirFormulario(lugar.idLugar) },
            onBorrar = { lugar -> confirmarBorrado(lugar) },
            onFavorito = { lugar -> viewModel.anadirFavorito(sesion.token(), sesion.idUsuario(), lugar) }
        )
        rvLugares.layoutManager = LinearLayoutManager(this)
        rvLugares.adapter = adapter

        // Acciones del usuario
        btnBuscar.setOnClickListener { buscar() }
        etBuscar.setOnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                buscar()
                true
            } else {
                false
            }
        }
        btnFavoritos.setOnClickListener {
            startActivity(Intent(this, FavoritosActivity::class.java))
        }
        fabNuevo.setOnClickListener { abrirFormulario(null) }
        btnCerrarSesion.setOnClickListener { irALogin(caducada = false) }

        // Observa el estado del ViewModel
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { estado ->
                    progressBar.isVisible = estado.cargando
                    adapter.actualizar(estado.lugares)
                    tvVacio.isVisible = !estado.cargando && estado.lugares.isEmpty()

                    estado.mensaje?.let { mensaje ->
                        Toast.makeText(this@LugaresActivity, mensaje, Toast.LENGTH_SHORT).show()
                        viewModel.mensajeMostrado()
                    }
                    if (estado.sesionCaducada) irALogin(caducada = true)
                }
            }
        }
    }

    // Se recarga la lista cada vez que se vuelve a esta pantalla (por ejemplo, después de crear o editar)
    override fun onResume() {
        super.onResume()
        viewModel.cargar(etBuscar.text.toString())
    }

    private fun buscar() {
        viewModel.cargar(etBuscar.text.toString())
    }

    // idLugar = null: crear uno nuevo. Con id: editar ese lugar.
    private fun abrirFormulario(idLugar: Long?) {
        val intent = Intent(this, FormLugarActivity::class.java)
        if (idLugar != null) intent.putExtra(FormLugarActivity.EXTRA_ID_LUGAR, idLugar)
        startActivity(intent)
    }

    private fun confirmarBorrado(lugar: Lugar) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.borrar_titulo)
            .setMessage(getString(R.string.borrar_mensaje, lugar.nombre))
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.borrar) { _, _ -> viewModel.borrar(lugar) }
            .show()
    }

    private fun irALogin(caducada: Boolean) {
        sesion.cerrar()
        val intent = Intent(this, LoginActivity::class.java)
            .putExtra(LoginActivity.EXTRA_SESION_CADUCADA, caducada)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
