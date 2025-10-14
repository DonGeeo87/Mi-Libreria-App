package dev.dongeeo.milibreria.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import dev.dongeeo.milibreria.utils.ToastHelper
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.dongeeo.milibreria.model.Book
import dev.dongeeo.milibreria.ui.components.BottomNavigationBar
import dev.dongeeo.milibreria.ui.screens.CartScreen
import dev.dongeeo.milibreria.ui.screens.EnhancedHomeScreen
import dev.dongeeo.milibreria.ui.screens.FavoritesScreen
import dev.dongeeo.milibreria.ui.screens.GoogleBooksDetailScreen
import dev.dongeeo.milibreria.utils.Constants
import dev.dongeeo.milibreria.viewmodel.BookViewModel
import dev.dongeeo.milibreria.viewmodel.GoogleBooksViewModel
import dev.dongeeo.milibreria.viewmodel.FavoritesViewModel
import dev.dongeeo.milibreria.viewmodel.CartViewModel

/**
 * Configuración de navegación de la aplicación
 * Define todas las rutas y cómo navegar entre pantallas
 * 
 * @param navController Controlador de navegación
 * @param bookViewModel ViewModel para los libros
 * @param cartViewModel ViewModel para el carrito
 */
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    bookViewModel: BookViewModel,
    googleBooksViewModel: GoogleBooksViewModel,
    favoritesViewModel: FavoritesViewModel,
    cartViewModel: CartViewModel
) {
    androidx.compose.material3.Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Constants.Navigation.HOME_ROUTE
        ) {
            // Pantalla principal con lista de libros usando Google Books
            composable("home") {
                EnhancedHomeScreen(
                    googleBooksViewModel = googleBooksViewModel,
                    favoritesViewModel = favoritesViewModel,
                    cartViewModel = cartViewModel,
                    onBookClick = { book ->
                        // Cuando se hace clic en un libro, navegamos a los detalles
                        navController.navigate("${Constants.Navigation.BOOK_DETAIL_ROUTE}/${book.key}")
                    }
                )
            }

            // Pantalla de favoritos
            composable("favorites") {
                FavoritesScreen(
                    favoritesViewModel = favoritesViewModel,
                    cartViewModel = cartViewModel,
                    onBookClick = { book ->
                        navController.navigate("${Constants.Navigation.BOOK_DETAIL_ROUTE}/${book.key}")
                    }
                )
            }

            // Pantalla de carrito
            composable("cart") {
                CartScreen(
                    cartViewModel = cartViewModel,
                    onBookClick = { book ->
                        navController.navigate("${Constants.Navigation.BOOK_DETAIL_ROUTE}/${book.key}")
                    }
                )
            }

            // Pantalla de detalles del libro
            composable("${Constants.Navigation.BOOK_DETAIL_ROUTE}/{${Constants.Navigation.BOOK_ID_PARAM}}") { backStackEntry ->
                val bookId = backStackEntry.arguments?.getString(Constants.Navigation.BOOK_ID_PARAM) ?: ""
                
                // Observar el libro seleccionado
                val selectedBook by googleBooksViewModel.selectedBook.collectAsState()
                
                // Si no tenemos el libro seleccionado, intentar cargarlo por ID
                if (selectedBook == null || selectedBook?.key != bookId) {
                    // Cargar el libro por su ID solo si es necesario
                    androidx.compose.runtime.LaunchedEffect(bookId) {
                        googleBooksViewModel.getBookById(bookId)
                    }
                }
                
                if (selectedBook != null && selectedBook?.key == bookId) {
                    val context = LocalContext.current
                    GoogleBooksDetailScreen(
                        book = selectedBook!!,
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onAddToCart = {
                            // Convertir BookGoogleBooks a Book para el carrito
                            val bookForCart = Book(
                                title = selectedBook!!.title,
                                author = selectedBook!!.author,
                                description = selectedBook!!.description,
                                coverUrl = selectedBook!!.thumbnailUrl,
                                publishYear = selectedBook!!.publishYear,
                                isbn = selectedBook!!.isbn,
                                price = selectedBook!!.price,
                                key = selectedBook!!.key,
                                subject = selectedBook!!.categories
                            )
                            cartViewModel.addToCart(bookForCart)
                            ToastHelper.showSuccess(context, "Agregado al carrito 🛒")
                        },
                        onToggleFavorite = {
                            if (favoritesViewModel.isFavorite(selectedBook!!.key)) {
                                favoritesViewModel.removeFavorite(selectedBook!!.key)
                                ToastHelper.showInfo(context, "Eliminado de favoritos")
                            } else {
                                favoritesViewModel.addFavorite(selectedBook!!)
                                ToastHelper.showSuccess(context, "Agregado a favoritos ❤️")
                            }
                        },
                        isFavorite = favoritesViewModel.isFavorite(selectedBook!!.key)
                    )
                } else {
                    // Mostrar pantalla de carga mientras se obtiene el libro
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.CircularProgressIndicator()
                    }
                }
            }
        }
    }
}
