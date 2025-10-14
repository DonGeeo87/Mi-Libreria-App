package dev.dongeeo.milibreria.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.dongeeo.milibreria.model.Book
import dev.dongeeo.milibreria.utils.ToastHelper
import dev.dongeeo.milibreria.model.BookGoogleBooks
import dev.dongeeo.milibreria.ui.components.BookCard
import dev.dongeeo.milibreria.ui.components.CompactBookCard
import dev.dongeeo.milibreria.ui.components.GoogleBooksCard
import dev.dongeeo.milibreria.ui.components.ErrorMessage
import dev.dongeeo.milibreria.ui.components.LoadingIndicator
import dev.dongeeo.milibreria.viewmodel.CartViewModel
import dev.dongeeo.milibreria.viewmodel.FavoritesViewModel
import dev.dongeeo.milibreria.utils.Constants

/**
 * Pantalla que muestra los libros favoritos del usuario
 * Conectada con FavoritesViewModel para manejo de datos real
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    favoritesViewModel: FavoritesViewModel,
    cartViewModel: CartViewModel,
    onBookClick: (BookGoogleBooks) -> Unit,
    modifier: Modifier = Modifier
) {
    // Estados observables del ViewModel
    val favoriteBooks by favoritesViewModel.favorites.collectAsState()
    val isLoading by favoritesViewModel.isLoading.collectAsState()
    val errorMessage by favoritesViewModel.errorMessage.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mis Favoritos",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                // Estado de carga
                isLoading -> {
                    LoadingIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                
                // Estado de error
                errorMessage != null -> {
                    ErrorMessage(
                        message = errorMessage!!,
                        onRetry = {
                            favoritesViewModel.clearError()
                            favoritesViewModel.loadFavorites()
                        },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                
                // Lista vacía cuando no hay favoritos
                favoriteBooks.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Sin favoritos",
                            modifier = Modifier.padding(bottom = 16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "No tienes libros favoritos",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Agrega libros a tus favoritos desde la pantalla principal",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
                
                // Lista de libros favoritos
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = favoriteBooks,
                            key = { book -> book.key }
                        ) { book ->
                            val context = LocalContext.current
                            FavoriteBookCard(
                                book = book,
                                onClick = { onBookClick(book) },
                                onAddToCart = { 
                                    // Convertir BookGoogleBooks a Book para el carrito
                                    val bookForCart = Book(
                                        title = book.title,
                                        author = book.author,
                                        description = book.description,
                                        coverUrl = book.thumbnailUrl,
                                        publishYear = book.publishYear,
                                        isbn = book.isbn,
                                        price = book.price,
                                        key = book.key,
                                        subject = book.categories
                                    )
                                    cartViewModel.addToCart(bookForCart)
                                    ToastHelper.showSuccess(context, "Agregado al carrito 🛒")
                                },
                                onRemoveFavorite = {
                                    favoritesViewModel.removeFavorite(book.key)
                                    ToastHelper.showInfo(context, "Eliminado de favoritos")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tarjeta personalizada para favoritos con botón de carrito y eliminar
 */
@Composable
private fun FavoriteBookCard(
    book: BookGoogleBooks,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    onRemoveFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Portada del libro
            dev.dongeeo.milibreria.ui.components.BookCoverGoogleBooks(
                coverUrl = book.thumbnailUrl,
                modifier = Modifier.size(80.dp, 100.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Información del libro
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Título
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                // Autor
                Text(
                    text = book.author.ifEmpty { "Autor desconocido" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                // Precio
                Text(
                    text = Constants.Format.formatPrice(book.price),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            // Botones de acción
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Botón de eliminar de favoritos
                androidx.compose.material3.IconButton(onClick = onRemoveFavorite) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar de favoritos",
                        tint = androidx.compose.ui.graphics.Color.Red,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                // Botón para agregar al carrito
                androidx.compose.material3.IconButton(onClick = onAddToCart) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Agregar al carrito",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
