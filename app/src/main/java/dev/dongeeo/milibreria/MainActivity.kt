package dev.dongeeo.milibreria

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.dongeeo.milibreria.repository.GoogleBooksRepository
import dev.dongeeo.milibreria.repository.FavoritesRepository
import dev.dongeeo.milibreria.service.GoogleBooksService
import dev.dongeeo.milibreria.ui.navigation.AppNavigation
import dev.dongeeo.milibreria.ui.theme.MiLibreriaTheme
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import dev.dongeeo.milibreria.viewmodel.BookViewModel
import dev.dongeeo.milibreria.viewmodel.GoogleBooksViewModel
import dev.dongeeo.milibreria.viewmodel.FavoritesViewModel
import dev.dongeeo.milibreria.viewmodel.CartViewModel

/**
 * Actividad principal de la aplicación Mi Librería
 * 
 * Esta es la actividad que se ejecuta cuando el usuario abre la aplicación.
 * Aquí configuramos:
 * - El tema de la aplicación
 * - Los ViewModels para manejar el estado
 * - La navegación entre pantallas
 * - El contenido principal de la app
 */
class MainActivity : ComponentActivity() {
    
    companion object {
        private const val TAG = "MainActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity onCreate iniciado")
        
        // Habilitamos edge-to-edge para una experiencia moderna
        enableEdgeToEdge()
        
        // Configuramos el contenido de la actividad
        setContent {
            MiLibreriaTheme {
                // Creamos el servicio de Google Books
                Log.d(TAG, "Creando servicio de Google Books...")
                val retrofit = Retrofit.Builder()
                    .baseUrl(dev.dongeeo.milibreria.utils.Constants.Api.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                
                Log.d(TAG, "Base URL: ${dev.dongeeo.milibreria.utils.Constants.Api.BASE_URL}")
                val googleBooksService = retrofit.create(GoogleBooksService::class.java)
                val googleBooksRepository = remember { 
                    Log.d(TAG, "Creando GoogleBooksRepository")
                    GoogleBooksRepository(googleBooksService) 
                }
                
                // Creamos el repositorio de favoritos
                val favoritesRepository = remember { 
                    Log.d(TAG, "Creando FavoritesRepository")
                    FavoritesRepository(this) 
                }
                
                // Creamos los ViewModels que manejarán el estado de la aplicación
                val bookViewModel = remember { BookViewModel() }
                val googleBooksViewModel = remember { 
                    Log.d(TAG, "Creando GoogleBooksViewModel")
                    GoogleBooksViewModel(googleBooksRepository) 
                }
                val favoritesViewModel = remember {
                    Log.d(TAG, "Creando FavoritesViewModel")
                    FavoritesViewModel(favoritesRepository)
                }
                val cartViewModel = remember { CartViewModel() }
                
                // Inicializamos el CartViewModel con el contexto
                cartViewModel.initialize(this)
                
                // Configuramos la navegación principal de la aplicación
                AppNavigation(
                    bookViewModel = bookViewModel,
                    googleBooksViewModel = googleBooksViewModel,
                    favoritesViewModel = favoritesViewModel,
                    cartViewModel = cartViewModel
                )
            }
        }
    }
}

/**
 * Función de preview para Android Studio
 * Permite ver cómo se ve la aplicación en el diseñador
 */
@Preview(showBackground = true)
@Composable
fun MiLibreriaPreview() {
    MiLibreriaTheme {
        // Para el preview, creamos ViewModels temporales
        val bookViewModel = remember { BookViewModel() }
        val cartViewModel = remember { CartViewModel() }
        
        // Creamos un servicio mock para el preview
        val retrofit = Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/books/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val googleBooksService = retrofit.create(GoogleBooksService::class.java)
        val googleBooksRepository = GoogleBooksRepository(googleBooksService)
        val googleBooksViewModel = remember { GoogleBooksViewModel(googleBooksRepository) }
        
        // Para el preview, creamos un FavoritesRepository mock
        // En un preview real necesitaríamos contexto, pero aquí lo omitimos
        // val favoritesRepository = FavoritesRepository(context)
        // val favoritesViewModel = FavoritesViewModel(favoritesRepository)
        
        // Para el preview, omitimos FavoritesViewModel por simplicidad
        // AppNavigation(
        //     bookViewModel = bookViewModel,
        //     googleBooksViewModel = googleBooksViewModel,
        //     favoritesViewModel = favoritesViewModel,
        //     cartViewModel = cartViewModel
        // )
    }
}