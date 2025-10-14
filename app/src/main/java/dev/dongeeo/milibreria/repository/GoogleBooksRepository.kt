package dev.dongeeo.milibreria.repository

import android.util.Log
import dev.dongeeo.milibreria.model.BookGoogleBooks
import dev.dongeeo.milibreria.model.toBookGoogleBooks
import dev.dongeeo.milibreria.model.filterQualityBooks
import dev.dongeeo.milibreria.service.GoogleBooksHelper
import dev.dongeeo.milibreria.service.GoogleBooksService

/**
 * Repositorio que maneja los datos de libros usando Google Books API
 * Esta clase actúa como una capa de abstracción entre la UI y la API
 * 
 * El patrón Repository nos permite:
 * - Centralizar la lógica de acceso a datos
 * - Cambiar fácilmente entre diferentes fuentes de datos
 * - Manejar errores de manera consistente
 * - Proporcionar datos en caché si es necesario
 */
class GoogleBooksRepository(
    private val googleBooksService: GoogleBooksService
) {
    private val helper = GoogleBooksHelper(googleBooksService)
    
    companion object {
        private const val TAG = "GoogleBooksRepository"
    }
    
    /**
     * Obtiene los libros más populares en español
     * Esta función se llama cuando la app se inicia por primera vez
     * 
     * @return Lista de libros populares o lista vacía si hay error
     */
    suspend fun getPopularBooks(): List<BookGoogleBooks> {
        Log.d(TAG, "getPopularBooks() iniciado")
        return try {
            Log.d(TAG, "Intentando obtener libros populares en español...")
            // Intentamos obtener libros populares en español
            val books = helper.searchPopularSpanishBooks(maxResults = 30)
            Log.d(TAG, "Libros populares obtenidos: ${books.size}")
            
            // Filtrar libros de calidad (con autor, descripción y portada)
            val qualityBooks = books.filterQualityBooks().take(20)
            Log.d(TAG, "Libros de calidad después del filtro: ${qualityBooks.size}")
            
            qualityBooks.forEach { book ->
                Log.d(TAG, "Libro: ${book.title} - ${book.author}")
            }
            qualityBooks
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener libros populares: ${e.message}", e)
            // Si hay error, devolvemos lista vacía
            // En una app real, podríamos loggear el error o mostrar un mensaje
            emptyList()
        }
    }
    
    /**
     * Busca libros por término de búsqueda
     * Esta función se llama cuando el usuario escribe en la barra de búsqueda
     * 
     * @param query Término de búsqueda del usuario
     * @return Lista de libros que coinciden con la búsqueda
     */
    suspend fun searchBooks(query: String): List<BookGoogleBooks> {
        return try {
            // Si la búsqueda está vacía, devolvemos libros populares
            if (query.trim().isEmpty()) {
                getPopularBooks()
            } else {
                // Buscamos libros con el término ingresado
                val books = helper.searchBooks(query = query, maxResults = 30)
                // Filtrar libros de calidad
                books.filterQualityBooks().take(20)
            }
        } catch (e: Exception) {
            // Si hay error, devolvemos lista vacía
            emptyList()
        }
    }
    
    /**
     * Obtiene los libros más nuevos en español
     * Útil para mostrar contenido fresco en la app
     * 
     * @return Lista de libros más recientes
     */
    suspend fun getLatestBooks(): List<BookGoogleBooks> {
        return try {
            helper.getLatestSpanishBooks(maxResults = 20)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Busca libros por categoría específica
     * Útil para mostrar secciones como "Ficción", "Historia", etc.
     * 
     * @param category Categoría a buscar
     * @return Lista de libros de la categoría
     */
    suspend fun getBooksByCategory(category: String): List<BookGoogleBooks> {
        return try {
            helper.searchBooksByCategory(category = category, maxResults = 20)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Busca libros por autor específico
     * Útil para mostrar todos los libros de un autor
     * 
     * @param author Nombre del autor
     * @return Lista de libros del autor
     */
    suspend fun getBooksByAuthor(author: String): List<BookGoogleBooks> {
        return try {
            helper.searchBooksByAuthor(author = author, maxResults = 20)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Obtiene un libro específico por su ID
     * Útil para mostrar detalles completos de un libro
     * 
     * @param bookId ID único del libro
     * @return Libro específico o null si no se encuentra
     */
    suspend fun getBookById(bookId: String): BookGoogleBooks? {
        return try {
            val bookItem = googleBooksService.getBookDetails(
                volumeId = bookId,
                key = dev.dongeeo.milibreria.utils.Constants.Api.API_KEY
            )
            bookItem.toBookGoogleBooks()
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Obtiene libros de ejemplo para mostrar cuando no hay conexión
     * Estos son libros clásicos en español que siempre están disponibles
     * 
     * @return Lista de libros de ejemplo
     */
    fun getSampleBooks(): List<BookGoogleBooks> {
        return listOf(
            BookGoogleBooks(
                title = "Cien años de soledad",
                author = "Gabriel García Márquez",
                description = "Una obra maestra del realismo mágico que narra la historia de la familia Buendía a lo largo de siete generaciones en el pueblo ficticio de Macondo.",
                key = "sample1",
                isbn = "9788439728345",
                publishYear = 1967,
                publisher = "Editorial Sudamericana",
                coverUrl = "",
                categories = listOf("Ficción", "Literatura latinoamericana", "Realismo mágico"),
                language = "es",
                pageCount = 471,
                price = 25000.0
            ),
            BookGoogleBooks(
                title = "Don Quijote de la Mancha",
                author = "Miguel de Cervantes",
                description = "La novela más importante de la literatura española y una de las más influyentes de la literatura universal.",
                key = "sample2",
                isbn = "9788467023263",
                publishYear = 1605,
                publisher = "Francisco de Robles",
                coverUrl = "",
                categories = listOf("Ficción", "Literatura clásica", "Novela"),
                language = "es",
                pageCount = 863,
                price = 22000.0
            ),
            BookGoogleBooks(
                title = "La casa de los espíritus",
                author = "Isabel Allende",
                description = "Una saga familiar que abarca cuatro generaciones en Chile, desde principios del siglo XX hasta el golpe de estado de 1973.",
                key = "sample3",
                isbn = "9788401014739",
                publishYear = 1982,
                publisher = "Plaza & Janés",
                coverUrl = "",
                categories = listOf("Ficción", "Literatura latinoamericana", "Novela histórica"),
                language = "es",
                pageCount = 488,
                price = 28000.0
            ),
            BookGoogleBooks(
                title = "Rayuela",
                author = "Julio Cortázar",
                description = "Una novela experimental que puede leerse de forma lineal o siguiendo un orden alternativo, explorando temas como el amor, la muerte y la búsqueda del sentido.",
                key = "sample4",
                isbn = "9788437604572",
                publishYear = 1963,
                publisher = "Editorial Sudamericana",
                coverUrl = "",
                categories = listOf("Ficción", "Literatura experimental", "Novela"),
                language = "es",
                pageCount = 736,
                price = 26000.0
            ),
            BookGoogleBooks(
                title = "Como agua para chocolate",
                author = "Laura Esquivel",
                description = "Una novela que combina realismo mágico con recetas de cocina, contando la historia de Tita y su familia a través de doce capítulos, uno por cada mes del año.",
                key = "sample5",
                isbn = "9788497595189",
                publishYear = 1989,
                publisher = "Planeta",
                coverUrl = "",
                categories = listOf("Ficción", "Literatura mexicana", "Realismo mágico"),
                language = "es",
                pageCount = 224,
                price = 18000.0
            )
        )
    }
}
