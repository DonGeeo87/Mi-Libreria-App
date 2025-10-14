package dev.dongeeo.milibreria.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import dev.dongeeo.milibreria.model.Book
import dev.dongeeo.milibreria.model.BookGoogleBooks
import dev.dongeeo.milibreria.ui.theme.LibreriaBrown
import dev.dongeeo.milibreria.ui.theme.LibreriaGold

/**
 * Componente que muestra la información de un libro en una tarjeta
 * Este es el componente principal que se usa en la lista de libros
 * 
 * @param book El libro a mostrar
 * @param onClick Función que se ejecuta cuando se hace clic en la tarjeta
 * @param onAddToCart Función que se ejecuta cuando se presiona el botón de agregar al carrito
 * @param modifier Modificador para personalizar el layout
 */
@Composable
fun BookCard(
    book: Book,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen de portada del libro
            BookCover(
                coverUrl = book.getFullCoverUrl(),
                modifier = Modifier.size(80.dp, 100.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Información del libro
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Título y autor
                Column {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    // Año de publicación
                    if (book.publishYear > 0) {
                        Text(
                            text = book.publishYear.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                
                // Precio
                Text(
                    text = book.getFormattedPrice(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = LibreriaBrown,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            // Botón para agregar al carrito
            IconButton(
                onClick = onAddToCart,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(LibreriaBrown, LibreriaGold)
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar al carrito",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * Componente que muestra la portada del libro
 * Si no hay portada disponible, muestra un placeholder
 * 
 * @param coverUrl URL de la imagen de portada
 * @param modifier Modificador para personalizar el layout
 */
@Composable
fun BookCover(
    coverUrl: String,
    modifier: Modifier = Modifier
) {
    if (coverUrl.isNotEmpty()) {
        // Si hay URL de portada, la cargamos con Coil
        AsyncImage(
            model = coverUrl,
            contentDescription = "Portada del libro",
            modifier = modifier
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop,
            error = null // Si hay error, mostramos el placeholder de abajo
        )
    } else {
        // Si no hay portada, mostramos un placeholder atractivo hecho en Compose
        BookPlaceholder(
            modifier = modifier
        )
    }
}

/**
 * Placeholder atractivo para libros sin portada
 * Completamente hecho en Compose - más eficiente que XML
 * 
 * @param modifier Modificador para personalizar el layout
 */
@Composable
fun BookPlaceholder(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icono de libro con gradiente
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                LibreriaBrown.copy(alpha = 0.3f),
                                LibreriaGold.copy(alpha = 0.2f)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = "Sin portada",
                    tint = LibreriaBrown,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            // Texto pequeño indicando que no hay portada
            Text(
                text = "Sin portada",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/**
 * Componente más pequeño para mostrar un libro en formato compacto
 * Útil para listas con muchos elementos o espacios reducidos
 * 
 * @param book El libro a mostrar
 * @param onClick Función que se ejecuta cuando se hace clic
 * @param modifier Modificador para personalizar el layout
 */
@Composable
fun CompactBookCard(
    book: Book,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCover(
                coverUrl = book.getFullCoverUrl(),
                modifier = Modifier.size(60.dp, 80.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
                
                Text(
                    text = book.getFormattedPrice(),
                    style = MaterialTheme.typography.bodySmall,
                    color = LibreriaBrown,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
