package dev.dongeeo.milibreria.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.dongeeo.milibreria.utils.Constants

/**
 * Componente que muestra un mensaje de error
 * Se usa cuando hay problemas al cargar datos o conectarse a la API
 * 
 * @param message Mensaje de error a mostrar
 * @param onRetry Función que se ejecuta cuando el usuario presiona "Reintentar"
 * @param modifier Modificador para personalizar el layout
 */
@Composable
fun ErrorMessage(
    message: String = Constants.Messages.ERROR_GENERIC,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(16.dp)
        ) {
            // Icono de error
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = "Error",
                modifier = Modifier.padding(bottom = 16.dp),
                tint = MaterialTheme.colorScheme.error
            )
            
            // Mensaje de error
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Botón para reintentar (solo si se proporciona la función)
            onRetry?.let {
                Button(
                    onClick = it,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reintentar",
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Reintentar")
                }
            }
        }
    }
}

/**
 * Componente de error más pequeño para usar dentro de tarjetas o secciones específicas
 * 
 * @param message Mensaje de error a mostrar
 * @param modifier Modificador para personalizar el layout
 */
@Composable
fun SmallErrorMessage(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Error,
            contentDescription = "Error",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Componente para mostrar cuando no se encuentran libros
 * 
 * @param onRetry Función que se ejecuta cuando el usuario presiona "Reintentar"
 * @param modifier Modificador para personalizar el layout
 */
@Composable
fun NoBooksFound(
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    ErrorMessage(
        message = Constants.Messages.NO_BOOKS_FOUND,
        onRetry = onRetry,
        modifier = modifier
    )
}
