package dev.dongeeo.milibreria.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.dongeeo.milibreria.model.Book
import dev.dongeeo.milibreria.model.BookGoogleBooks
import dev.dongeeo.milibreria.ui.components.BookCard
import dev.dongeeo.milibreria.ui.components.ErrorMessage
import dev.dongeeo.milibreria.ui.components.LoadingIndicator
import dev.dongeeo.milibreria.ui.components.NoBooksFound
import dev.dongeeo.milibreria.viewmodel.BookViewModel
import dev.dongeeo.milibreria.viewmodel.CartViewModel

/**
 * Pantalla principal que muestra la lista de libros
 * Esta es la primera pantalla que ve el usuario al abrir la aplicación
 * 
 * @param bookViewModel ViewModel que maneja el estado de los libros
 * @param cartViewModel ViewModel que maneja el estado del carrito
 * @param onBookClick Función que se ejecuta cuando el usuario hace clic en un libro
 * @param modifier Modificador para personalizar el layout
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    bookViewModel: BookViewModel,
    cartViewModel: CartViewModel,
    onBookClick: (Book) -> Unit,
    modifier: Modifier = Modifier
) {
    // Observamos los estados del ViewModel
    val books by bookViewModel.books.collectAsState()
    val isLoading by bookViewModel.isLoading.collectAsState()
    val errorMessage by bookViewModel.errorMessage.collectAsState()
    
    // Estado local para el texto de búsqueda
    var searchText by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mi Librería",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Barra de búsqueda
            SearchBar(
                searchText = searchText,
                onSearchTextChange = { newText ->
                    searchText = newText
                    // Cuando el usuario deja de escribir, hacemos la búsqueda
                    if (newText.isBlank()) {
                        bookViewModel.loadPopularBooks()
                    } else {
                        bookViewModel.searchBooks(newText)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
            
            // Contenido principal
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    // Si está cargando, mostramos el indicador
                    isLoading -> {
                        LoadingIndicator()
                    }
                    
                    // Si hay error, mostramos el mensaje de error
                    errorMessage != null -> {
                        ErrorMessage(
                            message = errorMessage!!,
                            onRetry = {
                                bookViewModel.clearError()
                                if (searchText.isBlank()) {
                                    bookViewModel.loadPopularBooks()
                                } else {
                                    bookViewModel.searchBooks(searchText)
                                }
                            }
                        )
                    }
                    
                    // Si no hay libros, mostramos mensaje
                    books.isEmpty() -> {
                        NoBooksFound(
                            onRetry = {
                                if (searchText.isBlank()) {
                                    bookViewModel.loadPopularBooks()
                                } else {
                                    bookViewModel.searchBooks(searchText)
                                }
                            }
                        )
                    }
                    
                    // Si hay libros, los mostramos en la lista
                    else -> {
                        BookList(
                            books = books,
                            onBookClick = onBookClick,
                            onAddToCart = { book ->
                                cartViewModel.addToCart(book)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Componente de barra de búsqueda
 * Permite al usuario buscar libros por título o autor
 * 
 * @param searchText Texto actual de búsqueda
 * @param onSearchTextChange Función que se ejecuta cuando cambia el texto
 * @param modifier Modificador para personalizar el layout
 */
@Composable
fun SearchBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = searchText,
        onValueChange = onSearchTextChange,
        label = {
            Text("Buscar libros...")
        },
        placeholder = {
            Text("Título, autor, género...")
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Buscar"
            )
        },
        modifier = modifier,
        singleLine = true,
        shape = MaterialTheme.shapes.medium
    )
}

/**
 * Lista de libros usando LazyColumn
 * Muestra todos los libros encontrados en tarjetas
 * 
 * @param books Lista de libros a mostrar
 * @param onBookClick Función que se ejecuta cuando se hace clic en un libro
 * @param onAddToCart Función que se ejecuta cuando se agrega un libro al carrito
 * @param modifier Modificador para personalizar el layout
 */
@Composable
fun BookList(
    books: List<Book>,
    onBookClick: (Book) -> Unit,
    onAddToCart: (Book) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        items(
            items = books,
            key = { book -> book.key } // Clave única para cada libro
        ) { book ->
            BookCard(
                book = book,
                onClick = { onBookClick(book) },
                onAddToCart = { onAddToCart(book) }
            )
        }
    }
}
