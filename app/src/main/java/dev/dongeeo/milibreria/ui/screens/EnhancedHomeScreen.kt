package dev.dongeeo.milibreria.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.dongeeo.milibreria.model.BookGoogleBooks
import dev.dongeeo.milibreria.utils.ToastHelper
import dev.dongeeo.milibreria.ui.components.EnhancedGoogleBooksCard
import dev.dongeeo.milibreria.ui.components.ErrorMessage
import dev.dongeeo.milibreria.ui.components.LoadingIndicator
import dev.dongeeo.milibreria.ui.components.TopBooksCarousel
import dev.dongeeo.milibreria.viewmodel.GoogleBooksViewModel
import dev.dongeeo.milibreria.viewmodel.FavoritesViewModel

/**
 * Pantalla principal mejorada con secciones para diferentes tipos de libros
 * Incluye barra de búsqueda, sección de top libros y lista de libros populares
 * Diseño optimizado para la temática biblioteca
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedHomeScreen(
    googleBooksViewModel: GoogleBooksViewModel,
    favoritesViewModel: FavoritesViewModel,
    cartViewModel: dev.dongeeo.milibreria.viewmodel.CartViewModel,
    onBookClick: (BookGoogleBooks) -> Unit,
    modifier: Modifier = Modifier
) {
    // Estados observables del ViewModel
    val books by googleBooksViewModel.books.collectAsState()
    val isLoading by googleBooksViewModel.isLoading.collectAsState()
    val errorMessage by googleBooksViewModel.errorMessage.collectAsState()
    
    // Estados para top libros y libros populares
    var topBooks by remember { mutableStateOf<List<BookGoogleBooks>>(emptyList()) }
    var popularBooks by remember { mutableStateOf<List<BookGoogleBooks>>(emptyList()) }
    var isLoadingTopBooks by remember { mutableStateOf(false) }
    
    // Estado local para la búsqueda
    var searchQuery by remember { mutableStateOf("") }
    
    // Estado para Pull-to-Refresh
    var isRefreshing by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    // Cargar datos al iniciar (solo una vez)
    LaunchedEffect(Unit) {
        // Cargar libros populares para la lista principal
        googleBooksViewModel.loadPopularBooks()
        
        // Cargar top libros para el carrusel
        isLoadingTopBooks = true
        try {
            googleBooksViewModel.loadTopSellingBooks()
        } finally {
            isLoadingTopBooks = false
        }
    }
    
    // Actualizar listas cuando cambian los datos del ViewModel
    LaunchedEffect(books, searchQuery) {
        // Actualizar la lista principal con los datos actuales
        popularBooks = books
        
        // Si estamos en modo búsqueda, no cargar top books automáticamente
        if (searchQuery.isBlank() && topBooks.isEmpty()) {
            // Solo cargar top books si no hay búsqueda activa y no tenemos top books
            isLoadingTopBooks = true
            try {
                googleBooksViewModel.loadTopSellingBooks()
                topBooks = googleBooksViewModel.books.value
            } finally {
                isLoadingTopBooks = false
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "📚 Mi Librería",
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
        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing || isLoading),
            onRefresh = {
                // Recargar libros populares y top books
                googleBooksViewModel.loadPopularBooks()
                googleBooksViewModel.loadTopSellingBooks()
                ToastHelper.showSuccess(context, "Libros actualizados ✨")
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
            // Barra de búsqueda
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { 
                    searchQuery = it
                    // Buscar libros cuando el usuario escribe
                    if (it.isBlank()) {
                        googleBooksViewModel.loadPopularBooks()
                    } else {
                        googleBooksViewModel.searchBooks(it)
                    }
                },
                placeholder = { Text("🔍 Buscar libros...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )
            
            // Título del carrusel de top libros
            Text(
                text = "🔥 Descubre Tu Próxima Lectura",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.primary
            )
            
            // Carrusel horizontal de top libros
            val context = LocalContext.current
            val favorites by favoritesViewModel.favorites.collectAsState()
            
            TopBooksCarousel(
                books = topBooks,
                onBookClick = { book ->
                    // Guardar el libro seleccionado antes de navegar
                    googleBooksViewModel.selectBook(book)
                    onBookClick(book)
                },
                onToggleFavorite = { book ->
                    val isFavorite = favorites.any { it.key == book.key }
                    if (isFavorite) {
                        favoritesViewModel.removeFavorite(book.key)
                        ToastHelper.showInfo(context, "Eliminado de favoritos")
                    } else {
                        favoritesViewModel.addFavorite(book)
                        ToastHelper.showSuccess(context, "Agregado a favoritos ❤️")
                    }
                },
                onAddToCart = { book ->
                    // Convertir BookGoogleBooks a Book para el carrito
                    val bookForCart = dev.dongeeo.milibreria.model.Book(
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
                isFavorite = { bookKey -> favorites.any { it.key == bookKey } },
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Título de la lista principal
            Text(
                text = if (searchQuery.isBlank()) "📚 Recomendados Para Ti" else "🔍 Resultados de búsqueda",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.primary
            )
            
            // Contenido principal
            Box(
                modifier = Modifier.fillMaxSize()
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
                                googleBooksViewModel.clearError()
                                googleBooksViewModel.loadPopularBooks()
                            },
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    
                    // Lista vacía
                    books.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "📖 No se encontraron libros",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Intenta con otra búsqueda o cambia de sección",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                    
                    // Lista de libros
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = books,
                                key = { book -> book.key }
                            ) { book ->
                                val context = LocalContext.current
                                val favorites by favoritesViewModel.favorites.collectAsState()
                                val isFavorite = favorites.any { it.key == book.key }
                                
                                EnhancedGoogleBooksCard(
                                    book = book,
                                    onClick = { onBookClick(book) },
                                    onAddToCart = { 
                                        // Convertir BookGoogleBooks a Book para el carrito
                                        val bookForCart = dev.dongeeo.milibreria.model.Book(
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
                                    onToggleFavorite = {
                                        if (isFavorite) {
                                            favoritesViewModel.removeFavorite(book.key)
                                            ToastHelper.showInfo(context, "Eliminado de favoritos")
                                        } else {
                                            favoritesViewModel.addFavorite(book)
                                            ToastHelper.showSuccess(context, "Agregado a favoritos ❤️")
                                        }
                                    },
                                    isFavorite = isFavorite
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }
}
