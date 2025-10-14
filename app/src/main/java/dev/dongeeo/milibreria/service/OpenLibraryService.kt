package dev.dongeeo.milibreria.service

import dev.dongeeo.milibreria.model.ApiResponse
import dev.dongeeo.milibreria.utils.Constants
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interfaz que define las llamadas a la API de Open Library
 * Retrofit usa esta interfaz para crear las llamadas HTTP automáticamente
 * 
 * Cada función con @GET, @POST, etc. se convierte en una llamada HTTP real
 */
interface OpenLibraryService {
    
    /**
     * Función para buscar libros en la API de Open Library
     * @param q Query de búsqueda (qué libros buscar)
     * @param fields Campos que queremos obtener de cada libro
     * @param limit Cantidad máxima de resultados
     * @param offset Posición de inicio (para paginación)
     * @return Response con la lista de libros encontrados
     */
    @GET(Constants.Api.SEARCH_ENDPOINT)
    suspend fun searchBooks(
        @Query("q") q: String,
        @Query("fields") fields: String = "title,author_name,first_publish_year,cover_i,key,subject,isbn",
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): Response<ApiResponse>
    
    /**
     * Función para buscar libros por título específico
     * @param title Título del libro a buscar
     * @param limit Cantidad máxima de resultados
     * @return Response con los libros que coinciden con el título
     */
    @GET(Constants.Api.SEARCH_ENDPOINT)
    suspend fun searchBooksByTitle(
        @Query("title") title: String,
        @Query("limit") limit: Int = 20
    ): Response<ApiResponse>
    
    /**
     * Función para buscar libros por autor
     * @param author Nombre del autor
     * @param limit Cantidad máxima de resultados
     * @return Response con los libros del autor
     */
    @GET(Constants.Api.SEARCH_ENDPOINT)
    suspend fun searchBooksByAuthor(
        @Query("author") author: String,
        @Query("limit") limit: Int = 20
    ): Response<ApiResponse>
}

/**
 * Objeto que crea y configura la instancia de Retrofit
 * Este es el patrón Singleton - solo existe una instancia en toda la app
 */
object OpenLibraryApiClient {
    
    /**
     * Instancia única de Retrofit configurada para Open Library
     * Se crea solo una vez y se reutiliza en toda la aplicación
     */
    val service: OpenLibraryService by lazy {
        // Creamos el objeto Retrofit con la configuración necesaria
        val retrofit = Retrofit.Builder()
            .baseUrl(Constants.Api.BASE_URL)                    // URL base de la API
            .addConverterFactory(GsonConverterFactory.create()) // Convertidor JSON → Kotlin
            .build()
        
        // Creamos la instancia del servicio usando Retrofit
        retrofit.create(OpenLibraryService::class.java)
    }
    
    /**
     * Función de conveniencia para hacer búsquedas rápidas
     * @param query Texto a buscar
     * @return Lista de libros encontrados o lista vacía si hay error
     */
    suspend fun quickSearch(query: String): List<dev.dongeeo.milibreria.model.Book> {
        return try {
            // Hacemos la llamada a la API
            val response = service.searchBooks(q = query)
            
            // Verificamos si la llamada fue exitosa
            if (response.isSuccessful) {
                val apiResponse = response.body()
                // Convertimos los ApiBook a Book usando nuestra función de extensión
                apiResponse?.docs?.map { it.toBook() } ?: emptyList()
            } else {
                // Si hay error, devolvemos lista vacía
                emptyList()
            }
        } catch (e: Exception) {
            // Si hay excepción (problema de red, etc.), devolvemos lista vacía
            emptyList()
        }
    }
    
    /**
     * Función para obtener los libros más populares en español
     * @return Lista de libros populares en español
     */
    suspend fun getPopularBooks(): List<dev.dongeeo.milibreria.model.Book> {
        return quickSearch("libros en español")
    }
    
    /**
     * Función para obtener libros de ficción
     * @return Lista de libros de ficción
     */
    suspend fun getFictionBooks(): List<dev.dongeeo.milibreria.model.Book> {
        return quickSearch("fiction novels")
    }
}
