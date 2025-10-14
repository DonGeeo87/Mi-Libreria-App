package dev.dongeeo.milibreria.service

import android.util.Log
import dev.dongeeo.milibreria.model.GoogleBooksResponse
import dev.dongeeo.milibreria.model.toBookGoogleBooks
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Servicio para interactuar con la API de Google Books
 * Define todas las operaciones que podemos realizar con Google Books
 * 
 * Google Books API ofrece:
 * - Búsqueda de libros con filtros avanzados
 * - Información detallada de cada libro
 * - Portadas de alta calidad
 * - Metadatos completos
 * - Soporte para múltiples idiomas
 */
interface GoogleBooksService {
    
    /**
     * Busca libros en Google Books
     * 
     * @param q Término de búsqueda (obligatorio)
     * @param key API Key de Google Books (obligatorio)
     * @param maxResults Número máximo de resultados (opcional, por defecto 10)
     * @param startIndex Índice de inicio para paginación (opcional, por defecto 0)
     * @param langRestrict Restricción de idioma (opcional, ej: "es" para español)
     * @param printType Tipo de impresión (opcional, ej: "books", "magazines")
     * @param orderBy Orden de resultados (opcional, ej: "relevance", "newest")
     * @param filter Filtro de disponibilidad (opcional, ej: "free-ebooks", "paid-ebooks")
     * @return Respuesta con la lista de libros encontrados
     */
    @GET("volumes")
    suspend fun searchBooks(
        @Query("q") q: String,
        @Query("key") key: String,
        @Query("maxResults") maxResults: Int = 20,
        @Query("startIndex") startIndex: Int = 0,
        @Query("langRestrict") langRestrict: String? = null,
        @Query("printType") printType: String? = null,
        @Query("orderBy") orderBy: String? = null,
        @Query("filter") filter: String? = null
    ): GoogleBooksResponse
    
    /**
     * Obtiene información detallada de un libro específico
     * 
     * @param volumeId ID único del volumen
     * @param key API Key de Google Books
     * @param projection Proyección de datos (opcional, por defecto "full")
     * @return Información completa del libro
     */
    @GET("volumes/{volumeId}")
    suspend fun getBookDetails(
        @retrofit2.http.Path("volumeId") volumeId: String,
        @Query("key") key: String,
        @Query("projection") projection: String = "full"
    ): dev.dongeeo.milibreria.model.GoogleBookItem
}

/**
 * Clase helper para realizar búsquedas comunes en Google Books
 * Simplifica las llamadas más frecuentes a la API
 */
class GoogleBooksHelper(private val service: GoogleBooksService) {
    
    companion object {
        private const val TAG = "GoogleBooksHelper"
    }
    
    /**
     * Busca libros populares en español con resultados aleatorios
     * @param maxResults Número máximo de resultados
     * @return Lista de libros populares en español
     */
    suspend fun searchPopularSpanishBooks(
        maxResults: Int = 20
    ): List<dev.dongeeo.milibreria.model.BookGoogleBooks> {
        Log.d(TAG, "searchPopularSpanishBooks() iniciado con maxResults: $maxResults")
        return try {
            // Generar un startIndex aleatorio para variar los resultados
            val randomStart = kotlin.random.Random.nextInt(0, 50)
            Log.d(TAG, "Usando startIndex aleatorio: $randomStart")
            
            // Usar búsquedas más específicas para obtener libros de calidad en español
            val queries = listOf(
                "Gabriel García Márquez",
                "Isabel Allende",
                "Mario Vargas Llosa",
                "bestsellers español 2024",
                "novelas latinoamericanas recomendadas",
                "libros más vendidos Chile",
                "literatura española contemporánea",
                "Carlos Fuentes",
                "Octavio Paz",
                "Jorge Luis Borges"
            )
            
            val randomQuery = queries.random()
            Log.d(TAG, "Llamando a Google Books API con query: '$randomQuery'")
            Log.d(TAG, "API Key: ${dev.dongeeo.milibreria.utils.Constants.Api.API_KEY}")
            
            val response = service.searchBooks(
                q = randomQuery,
                key = dev.dongeeo.milibreria.utils.Constants.Api.API_KEY,
                maxResults = maxResults,
                startIndex = randomStart,
                langRestrict = "es",
                orderBy = "relevance"
            )
            
            Log.d(TAG, "Respuesta recibida - Total items: ${response.totalItems}")
            Log.d(TAG, "Items en la respuesta: ${response.items?.size ?: 0}")
            
            val books = response.items?.map { it.toBookGoogleBooks() } ?: emptyList()
            Log.d(TAG, "Libros convertidos: ${books.size}")
            
            books
        } catch (e: Exception) {
            Log.e(TAG, "Error en searchPopularSpanishBooks: ${e.message}", e)
            emptyList()
        }
    }
    
    /**
     * Busca libros por término específico en español
     * @param query Término de búsqueda
     * @param maxResults Número máximo de resultados
     * @return Lista de libros que coinciden con la búsqueda
     */
    suspend fun searchBooks(
        query: String,
        maxResults: Int = 20
    ): List<dev.dongeeo.milibreria.model.BookGoogleBooks> {
        return try {
            val response = service.searchBooks(
                q = query,
                key = dev.dongeeo.milibreria.utils.Constants.Api.API_KEY,
                maxResults = maxResults,
                langRestrict = "es"
            )
            
            response.items?.map { it.toBookGoogleBooks() } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Busca libros por categoría en español
     * @param category Categoría del libro (ej: "ficción", "novela", "historia")
     * @param maxResults Número máximo de resultados
     * @return Lista de libros de la categoría especificada
     */
    suspend fun searchBooksByCategory(
        category: String,
        maxResults: Int = 20
    ): List<dev.dongeeo.milibreria.model.BookGoogleBooks> {
        return try {
            val response = service.searchBooks(
                q = "subject:${category}",
                key = dev.dongeeo.milibreria.utils.Constants.Api.API_KEY,
                maxResults = maxResults,
                langRestrict = "es"
            )
            
            response.items?.map { it.toBookGoogleBooks() } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Busca libros por autor en español
     * @param author Nombre del autor
     * @param maxResults Número máximo de resultados
     * @return Lista de libros del autor especificado
     */
    suspend fun searchBooksByAuthor(
        author: String,
        maxResults: Int = 20
    ): List<dev.dongeeo.milibreria.model.BookGoogleBooks> {
        return try {
            val response = service.searchBooks(
                q = "inauthor:${author}",
                key = dev.dongeeo.milibreria.utils.Constants.Api.API_KEY,
                maxResults = maxResults,
                langRestrict = "es"
            )
            
            response.items?.map { it.toBookGoogleBooks() } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Obtiene los libros más nuevos en español
     * @param maxResults Número máximo de resultados
     * @return Lista de libros más recientes
     */
    suspend fun getLatestSpanishBooks(
        maxResults: Int = 20
    ): List<dev.dongeeo.milibreria.model.BookGoogleBooks> {
        return try {
            val response = service.searchBooks(
                q = "libros español",
                key = dev.dongeeo.milibreria.utils.Constants.Api.API_KEY,
                maxResults = maxResults,
                langRestrict = "es",
                orderBy = "newest"
            )
            
            response.items?.map { it.toBookGoogleBooks() } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
