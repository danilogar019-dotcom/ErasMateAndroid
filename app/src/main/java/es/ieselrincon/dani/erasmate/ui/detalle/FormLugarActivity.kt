package es.ieselrincon.dani.erasmate.ui.detalle

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Spinner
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
import es.ieselrincon.dani.erasmate.model.Categoria
import es.ieselrincon.dani.erasmate.model.Ciudad
import es.ieselrincon.dani.erasmate.ui.ajustarABarrasDelSistema
import kotlinx.coroutines.launch

// Pantalla 3 (XML): formulario para crear un lugar nuevo o editar uno existente
class FormLugarActivity : AppCompatActivity() {

    private val viewModel: FormLugarViewModel by viewModels()
    private var camposRellenados = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_form_lugar)
        findViewById<View>(R.id.main).ajustarABarrasDelSistema()

        val tvTitulo = findViewById<TextView>(R.id.tvTitulo)
        val etNombre = findViewById<TextInputEditText>(R.id.etNombre)
        val etDescripcion = findViewById<TextInputEditText>(R.id.etDescripcion)
        val etPrecio = findViewById<TextInputEditText>(R.id.etPrecio)
        val spCiudad = findViewById<Spinner>(R.id.spCiudad)
        val spCategoria = findViewById<Spinner>(R.id.spCategoria)
        val tvError = findViewById<TextView>(R.id.tvError)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnCancelar = findViewById<Button>(R.id.btnCancelar)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        // Si llega un id, se edita ese lugar; si no, se crea uno nuevo
        val idLugar = intent.getLongExtra(EXTRA_ID_LUGAR, -1L).takeIf { it != -1L }
        tvTitulo.setText(if (idLugar == null) R.string.titulo_nuevo_lugar else R.string.titulo_editar_lugar)
        viewModel.iniciar(idLugar)

        btnGuardar.setOnClickListener {
            viewModel.guardar(
                nombre = etNombre.text.toString(),
                descripcion = etDescripcion.text.toString(),
                precioTexto = etPrecio.text.toString(),
                ciudad = spCiudad.selectedItem as? Ciudad,
                categoria = spCategoria.selectedItem as? Categoria
            )
        }
        btnCancelar.setOnClickListener { finish() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { estado ->
                    progressBar.isVisible = estado.cargando
                    btnGuardar.isEnabled = !estado.cargando
                    tvError.isVisible = estado.error != null
                    tvError.text = estado.error

                    // Los desplegables se rellenan una sola vez, cuando llegan los datos
                    if (spCiudad.adapter == null && estado.ciudades.isNotEmpty()) {
                        spCiudad.adapter = crearAdapter(estado.ciudades)
                    }
                    if (spCategoria.adapter == null && estado.categorias.isNotEmpty()) {
                        spCategoria.adapter = crearAdapter(estado.categorias)
                    }

                    // Al editar, se rellenan los campos con los datos del lugar
                    val lugar = estado.lugar
                    if (lugar != null && !camposRellenados && spCiudad.adapter != null && spCategoria.adapter != null) {
                        etNombre.setText(lugar.nombre)
                        etDescripcion.setText(lugar.descripcion ?: "")
                        etPrecio.setText(lugar.precioAprox?.toString() ?: "")
                        val posCiudad = estado.ciudades.indexOfFirst { it.idCiudad == lugar.ciudad?.idCiudad }
                        val posCategoria = estado.categorias.indexOfFirst { it.idCategoria == lugar.categoria?.idCategoria }
                        if (posCiudad >= 0) spCiudad.setSelection(posCiudad)
                        if (posCategoria >= 0) spCategoria.setSelection(posCategoria)
                        camposRellenados = true
                    }

                    if (estado.guardado) {
                        Toast.makeText(this@FormLugarActivity, R.string.lugar_guardado, Toast.LENGTH_SHORT).show()
                        finish() // vuelve a la lista, que se recarga en onResume()
                    }
                }
            }
        }
    }

    // ArrayAdapter: muestra en el Spinner el toString() de cada objeto (el nombre)
    private fun <T> crearAdapter(datos: List<T>): ArrayAdapter<T> =
        ArrayAdapter(this, android.R.layout.simple_spinner_item, datos).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

    companion object {
        const val EXTRA_ID_LUGAR = "id_lugar"
    }
}
