package dev.dongeeo.milibreria.repository

import dev.dongeeo.milibreria.model.Book
import dev.dongeeo.milibreria.service.OpenLibraryApiClient
import dev.dongeeo.milibreria.utils.Constants

/**
 * Repositorio que maneja todos los datos relacionados con libros
 * Esta clase actúa como intermediario entre la UI y las fuentes de datos
 * 
 * Patrón Repository: Centraliza el acceso a datos y facilita el testing
 */
class BookRepository {
    
    /**
     * Función para buscar libros usando la API de Open Library
     * @param query Texto de búsqueda (título, autor, etc.)
     * @return Lista de libros encontrados
     */
    suspend fun searchBooks(query: String): Result<List<Book>> {
        return try {
            // Llamamos a la API usando nuestro cliente
            val books = OpenLibraryApiClient.quickSearch(query)
            
            // Si obtenemos libros, devolvemos éxito
            if (books.isNotEmpty()) {
                Result.success(books)
            } else {
                // Si no hay libros, devolvemos error con mensaje
                Result.failure(Exception(Constants.Messages.NO_BOOKS_FOUND))
            }
        } catch (e: Exception) {
            // Si hay error de red u otro problema, devolvemos el error
            Result.failure(e)
        }
    }
    
    /**
     * Función para obtener libros populares
     * @return Lista de libros populares
     */
    suspend fun getPopularBooks(): Result<List<Book>> {
        return try {
            val books = OpenLibraryApiClient.getPopularBooks()
            
            if (books.isNotEmpty()) {
                Result.success(books)
            } else {
                Result.failure(Exception(Constants.Messages.NO_BOOKS_FOUND))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Función para obtener libros de ficción
     * @return Lista de libros de ficción
     */
    suspend fun getFictionBooks(): Result<List<Book>> {
        return try {
            val books = OpenLibraryApiClient.getFictionBooks()
            
            if (books.isNotEmpty()) {
                Result.success(books)
            } else {
                Result.failure(Exception(Constants.Messages.NO_BOOKS_FOUND))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Función para obtener un libro específico por su ID
     * @param bookId ID único del libro
     * @return El libro encontrado o null si no existe
     */
    suspend fun getBookById(bookId: String): Book? {
        return try {
            // En una implementación real, aquí haríamos una llamada específica
            // Por ahora, buscamos en la lista de libros populares
            val result = getPopularBooks()
            result.getOrNull()?.find { it.key == bookId }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Función para simular una búsqueda con diferentes categorías
     * @param category Categoría de libros a buscar
     * @return Lista de libros de esa categoría
     */
    suspend fun getBooksByCategory(category: String): Result<List<Book>> {
        return when (category.lowercase()) {
            "popular" -> getPopularBooks()
            "fiction", "ficción" -> getFictionBooks()
            "mystery", "misterio" -> searchBooks("mystery books")
            "romance" -> searchBooks("romance novels")
            "science fiction", "ciencia ficción" -> searchBooks("science fiction")
            "fantasy", "fantasía" -> searchBooks("fantasy books")
            else -> searchBooks(category)
        }
    }
}



