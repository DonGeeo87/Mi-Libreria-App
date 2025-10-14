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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.dongeeo.milibreria.model.BookGoogleBooks
import dev.dongeeo.milibreria.ui.components.GoogleBooksCard
import dev.dongeeo.milibreria.ui.components.ErrorMessage
import dev.dongeeo.milibreria.ui.components.LoadingIndicator
import dev.dongeeo.milibreria.viewmodel.GoogleBooksViewModel

/**
 * Pantalla principal que muestra una lista de libros usando Google Books API
 * Incluye barra de búsqueda y lista de libros con estado de carga y error
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleBooksHomeScreen(
    googleBooksViewModel: GoogleBooksViewModel,
    cartViewModel: dev.dongeeo.milibreria.viewmodel.CartViewModel,
    onBookClick: (BookGoogleBooks) -> Unit,
    modifier: Modifier = Modifier
) {
    // Estados observables del ViewModel
    val books by googleBooksViewModel.books.collectAsState()
    val isLoading by googleBooksViewModel.isLoading.collectAsState()
    val errorMessage by googleBooksViewModel.errorMessage.collectAsState()
    
    // Estado local para la búsqueda
    var searchQuery by remember { mutableStateOf("") }
    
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
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { 
                    searchQuery = it
                    // Buscar libros cuando el usuario escribe
                    googleBooksViewModel.searchBooks(it)
                },
                placeholder = { Text("Buscar libros...") },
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
                                text = "No se encontraron libros",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Intenta con otra búsqueda",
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
                                GoogleBooksCard(
                                    book = book,
                                    onClick = { onBookClick(book) },
                                    onAddToCart = { 
                                        // Convertir BookGoogleBooks a Book para el carrito
                                        val bookForCart = dev.dongeeo.milibreria.model.Book(
                                            title = book.title,
                                            author = book.author,
                                            description = book.description,
                                            coverUrl = book.coverUrl,
                                            publishYear = book.publishYear,
                                            isbn = book.isbn,
                                            price = book.price,
                                            key = book.key,
                                            subject = book.categories
                                        )
                                        cartViewModel.addToCart(bookForCart) 
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}



