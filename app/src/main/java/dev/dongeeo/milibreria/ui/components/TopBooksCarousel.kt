package dev.dongeeo.milibreria.ui.components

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import dev.dongeeo.milibreria.model.BookGoogleBooks
import dev.dongeeo.milibreria.utils.Constants

/**
 * Carrusel horizontal para mostrar los libros más vendidos
 * Diseño compacto con portada, título y precio
 */
@Composable
fun TopBooksCarousel(
    books: List<BookGoogleBooks>,
    onBookClick: (BookGoogleBooks) -> Unit,
    onToggleFavorite: (BookGoogleBooks) -> Unit,
    onAddToCart: (BookGoogleBooks) -> Unit,
    isFavorite: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    if (books.isEmpty()) {
        // Mostrar placeholder cuando no hay libros
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "📚 Cargando top libros...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
            modifier = modifier
        ) {
            items(
                items = books.take(10), // Mostrar máximo 10 libros en el carrusel
                key = { book -> book.key }
            ) { book ->
                TopBookCard(
                    book = book,
                    onClick = { onBookClick(book) },
                    onToggleFavorite = { onToggleFavorite(book) },
                    onAddToCart = { onAddToCart(book) },
                    isFavorite = isFavorite(book.key)
                )
            }
        }
    }
}

/**
 * Tarjeta individual para cada libro en el carrusel
 * Diseño compacto con portada pequeña, título y precio
 */
@Composable
private fun TopBookCard(
    book: BookGoogleBooks,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit,
    isFavorite: Boolean,
    modifier: Modifier = Modifier
) {
    // Estado para feedback visual del carrito
    var isAddedToCart by remember { mutableStateOf(false) }
    
    LaunchedEffect(isAddedToCart) {
        if (isAddedToCart) {
            delay(1000)
            isAddedToCart = false
        }
    }
    
    Card(
        modifier = modifier
            .width(150.dp)
            .height(200.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            // Portada del libro
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                if (book.thumbnailUrl.isNotEmpty()) {
                    AsyncImage(
                        model = book.thumbnailUrl,
                        contentDescription = "Portada de ${book.title}",
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.Crop,
                        onError = { 
                            android.util.Log.e("TopBooksCarousel", "Error cargando imagen: ${book.thumbnailUrl}")
                        },
                        onSuccess = {
                            android.util.Log.d("TopBooksCarousel", "Imagen cargada exitosamente: ${book.title}")
                        }
                    )
                } else {
                    // Placeholder cuando no hay imagen
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📖",
                            fontSize = 24.sp
                        )
                    }
                }
                
                // Botón de favorito
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "Eliminar de favoritos" else "Agregar a favoritos",
                        tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Información del libro
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Título del libro
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                // Descripción breve
                if (book.description.isNotEmpty()) {
                    Text(
                        text = book.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Autor
                Text(
                    text = book.author.ifEmpty { "Autor desconocido" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            // Precio y botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Constants.Format.formatPrice(book.price),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Botón de favoritos
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                            tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    
                    // Botón de carrito
                    IconButton(
                        onClick = { 
                            onAddToCart()
                            isAddedToCart = true
                        },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = if (isAddedToCart) Icons.Default.Check else Icons.Default.ShoppingCart,
                            contentDescription = "Agregar al carrito",
                            tint = if (isAddedToCart) Color.Green else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
