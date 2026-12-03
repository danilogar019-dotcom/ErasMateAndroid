package es.ieselrincon.dani.erasmate.ui

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Con enableEdgeToEdge() la app se dibuja debajo de la barra de estado y de navegación.
// Esta función suma esas barras (y el teclado) al padding que ya tenga la vista en el XML,
// para que el contenido no quede tapado.
fun View.ajustarABarrasDelSistema() {
    val izquierda = paddingLeft
    val arriba = paddingTop
    val derecha = paddingRight
    val abajo = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { vista, insets ->
        val barras = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        )
        vista.setPadding(
            izquierda + barras.left,
            arriba + barras.top,
            derecha + barras.right,
            abajo + barras.bottom
        )
        insets
    }
}
