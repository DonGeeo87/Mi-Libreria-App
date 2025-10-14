package dev.dongeeo.milibreria.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.dongeeo.milibreria.model.BookGoogleBooks
import dev.dongeeo.milibreria.repository.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel que maneja el estado de los libros favoritos
 * Utiliza el patrón MVVM para separar la lógica de negocio de la UI
 * 
 * Funcionalidades:
 * - Observar cambios en la lista de favoritos
 * - Agregar/eliminar libros de favoritos
 * - Verificar si un libro es favorito
 * - Buscar en favoritos
 * - Limpiar todos los favoritos
 */
class FavoritesViewModel(
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {
    
    companion object {
        private const val TAG = "FavoritesViewModel"
    }
    
    // Estado privado que solo el ViewModel puede modificar
    private val _favorites = MutableStateFlow<List<BookGoogleBooks>>(emptyList())
    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    
    // Estados públicos que la UI puede observar (solo lectura)
    val favorites: StateFlow<List<BookGoogleBooks>> = _favorites.asStateFlow()
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    /**
     * Inicialización del ViewModel
     * Carga los favoritos guardados al crear la instancia
     */
    init {
        Log.d(TAG, "FavoritesViewModel inicializado")
        loadFavorites()
    }
    
    /**
     * Carga los libros favoritos desde el repositorio
     * Se ejecuta automáticamente al inicializar el ViewModel
     */
    fun loadFavorites() {
        Log.d(TAG, "Cargando favoritos...")
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val favoriteBooks = favoritesRepository.getFavorites()
                _favorites.value = favoriteBooks
                Log.d(TAG, "Favoritos cargados: ${favoriteBooks.size}")
            } catch (e: Exception) {
                Log.e(TAG, "Error al cargar favoritos: ${e.message}", e)
                _errorMessage.value = "Error al cargar favoritos: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Agrega un libro a la lista de favoritos con actualización optimista
     * @param book Libro a agregar
     */
    fun addFavorite(book: BookGoogleBooks) {
        Log.d(TAG, "Agregando favorito: ${book.title}")
        
        // Actualización optimista - actualizar UI inmediatamente
        _favorites.value = _favorites.value + book
        
        viewModelScope.launch {
            try {
                favoritesRepository.addFavorite(book)
                Log.d(TAG, "Favorito agregado exitosamente")
            } catch (e: Exception) {
                Log.e(TAG, "Error al agregar favorito: ${e.message}", e)
                // Revertir cambio si falla
                _favorites.value = _favorites.value.filter { it.key != book.key }
                _errorMessage.value = "Error al agregar favorito: ${e.message}"
            }
        }
    }
    
    /**
     * Elimina un libro de la lista de favoritos con actualización optimista
     * @param bookKey ID único del libro
     */
    fun removeFavorite(bookKey: String) {
        Log.d(TAG, "Eliminando favorito: $bookKey")
        
        // Guardar el libro por si necesitamos revertir
        val removedBook = _favorites.value.find { it.key == bookKey }
        
        // Actualización optimista - actualizar UI inmediatamente
        _favorites.value = _favorites.value.filter { it.key != bookKey }
        
        viewModelScope.launch {
            try {
                favoritesRepository.removeFavorite(bookKey)
                Log.d(TAG, "Favorito eliminado exitosamente")
            } catch (e: Exception) {
                Log.e(TAG, "Error al eliminar favorito: ${e.message}", e)
                // Revertir cambio si falla
                if (removedBook != null) {
                    _favorites.value = _favorites.value + removedBook
                }
                _errorMessage.value = "Error al eliminar favorito: ${e.message}"
            }
        }
    }
    
    /**
     * Verifica si un libro está en la lista de favoritos
     * Usa el estado en memoria para respuesta inmediata
     * @param bookKey ID único del libro
     * @return true si el libro es favorito, false en caso contrario
     */
    fun isFavorite(bookKey: String): Boolean {
        return _favorites.value.any { it.key == bookKey }
    }
    
    /**
     * Limpia todos los libros favoritos
     */
    fun clearFavorites() {
        Log.d(TAG, "Limpiando todos los favoritos")
        viewModelScope.launch {
            try {
                favoritesRepository.clearFavorites()
                _favorites.value = emptyList()
                Log.d(TAG, "Favoritos limpiados exitosamente")
            } catch (e: Exception) {
                Log.e(TAG, "Error al limpiar favoritos: ${e.message}", e)
                _errorMessage.value = "Error al limpiar favoritos: ${e.message}"
            }
        }
    }
    
    /**
     * Busca libros favoritos por término de búsqueda
     * @param query Término de búsqueda
     * @return Lista de favoritos que coinciden con la búsqueda
     */
    fun searchFavorites(query: String) {
        Log.d(TAG, "Buscando en favoritos: $query")
        viewModelScope.launch {
            try {
                val searchResults = favoritesRepository.searchFavorites(query)
                _favorites.value = searchResults
                Log.d(TAG, "Búsqueda completada: ${searchResults.size} resultados")
            } catch (e: Exception) {
                Log.e(TAG, "Error en búsqueda de favoritos: ${e.message}", e)
                _errorMessage.value = "Error en la búsqueda: ${e.message}"
            }
        }
    }
    
    /**
     * Obtiene el número total de favoritos
     * @return Cantidad de libros favoritos
     */
    fun getFavoritesCount(): Int {
        return favoritesRepository.getFavoritesCount()
    }
    
    /**
     * Limpia el mensaje de error
     * Se llama cuando el usuario cierra el mensaje de error
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Actualiza la lista de favoritos
     * Útil para refrescar después de cambios externos
     */
    fun refreshFavorites() {
        loadFavorites()
    }
    
    /**
     * Obtiene un libro favorito por su ID
     * @param bookKey ID único del libro
     * @return Libro favorito o null si no se encuentra
     */
    fun getFavoriteById(bookKey: String): BookGoogleBooks? {
        return _favorites.value.find { it.key == bookKey }
    }
    
    /**
     * Verifica si la lista de favoritos está vacía
     * @return true si no hay favoritos, false en caso contrario
     */
    fun isEmpty(): Boolean {
        return _favorites.value.isEmpty()
    }
}

