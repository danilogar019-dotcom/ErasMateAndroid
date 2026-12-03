package es.ieselrincon.dani.erasmate.ui.favoritos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import es.ieselrincon.dani.erasmate.R
import es.ieselrincon.dani.erasmate.model.Categoria
import es.ieselrincon.dani.erasmate.model.Ciudad
import es.ieselrincon.dani.erasmate.model.Lugar

// Colores de ErasMate (los mismos que res/values/colors.xml)
private val AzulErasMate = Color(0xFF2F5BEA)
private val CoralErasMate = Color(0xFFFF7A59)
private val FondoErasMate = Color(0xFFF5F7FB)
private val TextoSecundario = Color(0xFF6B7280)

// Tema de Material 3 para las pantallas de Compose
@Composable
fun ErasMateTema(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AzulErasMate,
            secondary = CoralErasMate,
            background = FondoErasMate,
            surface = Color.White
        ),
        content = content
    )
}

// Pantalla 4 (Jetpack Compose): lista de favoritos del usuario
@Composable
fun FavoritosPantalla(
    estado: FavoritosEstado,
    onQuitar: (Lugar) -> Unit,
    onVolver: () -> Unit
) {
    // Estado de la propia pantalla: qué lugar se está preguntando si quitar (null = ningún diálogo)
    var lugarAQuitar by remember { mutableStateOf<Lugar?>(null) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.favoritos_titulo),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedButton(onClick = onVolver) {
                    Text(stringResource(R.string.volver))
                }
            }

            Spacer(Modifier.height(16.dp))

            when {
                estado.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                estado.error != null -> Text(
                    text = estado.error,
                    color = MaterialTheme.colorScheme.error
                )

                estado.favoritos.isEmpty() -> Text(
                    text = stringResource(R.string.favoritos_vacio),
                    color = TextoSecundario
                )

                // LazyColumn: el equivalente en Compose al RecyclerView (sin Adapter)
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(estado.favoritos, key = { it.idLugar ?: 0L }) { lugar ->
                        FavoritoTarjeta(lugar = lugar, onQuitar = { lugarAQuitar = lugar })
                    }
                }
            }
        }
    }

    // Diálogo de confirmación antes de quitar un favorito
    lugarAQuitar?.let { lugar ->
        AlertDialog(
            onDismissRequest = { lugarAQuitar = null },
            title = { Text(stringResource(R.string.quitar_titulo)) },
            text = { Text(stringResource(R.string.quitar_mensaje, lugar.nombre)) },
            confirmButton = {
                TextButton(onClick = {
                    onQuitar(lugar)
                    lugarAQuitar = null
                }) {
                    Text(stringResource(R.string.quitar), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { lugarAQuitar = null }) {
                    Text(stringResource(R.string.cancelar))
                }
            }
        )
    }
}

// Tarjeta de un favorito (equivale a item_lugar.xml en la versión XML)
@Composable
fun FavoritoTarjeta(lugar: Lugar, onQuitar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = lugar.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = listOfNotNull(lugar.ciudad?.nombre, lugar.categoria?.nombre).joinToString(" · "),
                color = TextoSecundario
            )
            Text(
                text = when {
                    lugar.precioAprox == null -> stringResource(R.string.precio_desconocido)
                    lugar.precioAprox == 0.0 -> stringResource(R.string.precio_gratis)
                    else -> stringResource(R.string.precio_formato, lugar.precioAprox)
                },
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onQuitar) {
                    Text(stringResource(R.string.quitar), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

// Vista previa en Android Studio (pestaña Split / Design), sin ejecutar la app
@Preview(showBackground = true)
@Composable
fun FavoritosPantallaPreview() {
    ErasMateTema {
        FavoritosPantalla(
            estado = FavoritosEstado(
                cargando = false,
                favoritos = listOf(
                    Lugar(1, "Playa de Las Canteras", "Playa urbana", 0.0, Ciudad(1, "Las Palmas"), Categoria(1, "Playas")),
                    Lugar(2, "Mercado del Puerto", "Tapas y ambiente", 12.5, Ciudad(1, "Las Palmas"), Categoria(2, "Comida"))
                )
            ),
            onQuitar = {},
            onVolver = {}
        )
    }
}
