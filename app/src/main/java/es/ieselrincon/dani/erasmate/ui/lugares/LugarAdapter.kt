package es.ieselrincon.dani.erasmate.ui.lugares

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import es.ieselrincon.dani.erasmate.R
import es.ieselrincon.dani.erasmate.model.Lugar

// Conecta la lista de lugares con las vistas del RecyclerView (una tarjeta item_lugar.xml por lugar).
// Las acciones de los botones se reciben como funciones (lambdas) desde la Activity.
class LugarAdapter(
    private val onEditar: (Lugar) -> Unit,
    private val onBorrar: (Lugar) -> Unit,
    private val onFavorito: (Lugar) -> Unit
) : RecyclerView.Adapter<LugarAdapter.LugarViewHolder>() {

    private var lugares: List<Lugar> = emptyList()

    // Guarda las referencias a las vistas de cada tarjeta para no buscarlas cada vez
    class LugarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombre)
        val tvInfo: TextView = view.findViewById(R.id.tvInfo)
        val tvDescripcion: TextView = view.findViewById(R.id.tvDescripcion)
        val tvPrecio: TextView = view.findViewById(R.id.tvPrecio)
        val btnFavorito: Button = view.findViewById(R.id.btnFavorito)
        val btnEditar: Button = view.findViewById(R.id.btnEditar)
        val btnBorrar: Button = view.findViewById(R.id.btnBorrar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LugarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lugar, parent, false)
        return LugarViewHolder(view)
    }

    override fun onBindViewHolder(holder: LugarViewHolder, position: Int) {
        val lugar = lugares[position]
        val contexto = holder.itemView.context

        holder.tvNombre.text = lugar.nombre
        holder.tvInfo.text = listOfNotNull(lugar.ciudad?.nombre, lugar.categoria?.nombre)
            .joinToString(" · ")
        holder.tvDescripcion.text = lugar.descripcion
        holder.tvDescripcion.isVisible = !lugar.descripcion.isNullOrBlank()
        holder.tvPrecio.text = when {
            lugar.precioAprox == null -> contexto.getString(R.string.precio_desconocido)
            lugar.precioAprox == 0.0 -> contexto.getString(R.string.precio_gratis)
            else -> contexto.getString(R.string.precio_formato, lugar.precioAprox)
        }

        holder.btnFavorito.setOnClickListener { onFavorito(lugar) }
        holder.btnEditar.setOnClickListener { onEditar(lugar) }
        holder.btnBorrar.setOnClickListener { onBorrar(lugar) }
    }

    override fun getItemCount(): Int = lugares.size

    @SuppressLint("NotifyDataSetChanged")
    fun actualizar(nuevaLista: List<Lugar>) {
        lugares = nuevaLista
        notifyDataSetChanged()
    }
}
