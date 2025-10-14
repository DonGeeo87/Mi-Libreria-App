package dev.dongeeo.milibreria.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.dongeeo.milibreria.model.BookGoogleBooks
import dev.dongeeo.milibreria.repository.GoogleBooksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel que maneja el estado de la UI relacionado con libros usando Google Books API
 * 
 * Patrón MVVM: Esta clase se encarga de la lógica de negocio y el estado
 * La UI (Compose) observa estos estados y se actualiza automáticamente
 */
class GoogleBooksViewModel(
    private val googleBooksRepository: GoogleBooksRepository
) : ViewModel() {
    
    companion object {
        private const val TAG = "GoogleBooksViewModel"
    }
    
    // Estados privados que solo el ViewModel puede modificar
    private val _books = MutableStateFlow<List<BookGoogleBooks>>(emptyList())
    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _selectedBook = MutableStateFlow<BookGoogleBooks?>(null)
    
    // Estados públicos que la UI puede observar (solo lectura)
    val books: StateFlow<List<BookGoogleBooks>> = _books.asStateFlow()
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    val selectedBook: StateFlow<BookGoogleBooks?> = _selectedBook.asStateFlow()
    
    /**
     * Función para cargar libros populares cuando se abre la app
     * Se ejecuta automáticamente al crear el ViewModel
     */
    init {
        // No cargar automáticamente aquí para evitar duplicados
        // Se cargará desde la UI cuando sea necesario
    }
    
    /**
     * Función para cargar libros populares en español
     * Muestra un indicador de carga y maneja errores
     */
    fun loadPopularBooks() {
        Log.d(TAG, "loadPopularBooks() iniciado")
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            Log.d(TAG, "Estado de carga: true")
            
            try {
                Log.d(TAG, "Intentando obtener libros populares...")
                val bookList = googleBooksRepository.getPopularBooks()
                Log.d(TAG, "Libros obtenidos de la API: ${bookList.size}")
                
                if (bookList.isEmpty()) {
                    Log.d(TAG, "No hay libros de la API, usando libros de ejemplo")
                    // Si no hay libros de la API, usamos libros de ejemplo
                    val sampleBooks = googleBooksRepository.getSampleBooks()
                    Log.d(TAG, "Libros de ejemplo cargados: ${sampleBooks.size}")
                    _books.value = sampleBooks
                } else {
                    Log.d(TAG, "Usando libros de la API")
                    _books.value = bookList
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al cargar libros: ${e.message}", e)
                _errorMessage.value = "Error al cargar libros: ${e.message}"
                // En caso de error, mostramos libros de ejemplo
                val sampleBooks = googleBooksRepository.getSampleBooks()
                Log.d(TAG, "Usando libros de ejemplo por error: ${sampleBooks.size}")
                _books.value = sampleBooks
            }
            
            _isLoading.value = false
            Log.d(TAG, "Estado de carga: false, libros totales: ${_books.value.size}")
        }
    }
    
    /**
     * Función para cargar el top de libros más vendidos
     * Combina múltiples búsquedas para obtener más variedad y aleatoriza los resultados
     */
    fun loadTopSellingBooks() {
        Log.d(TAG, "loadTopSellingBooks() iniciado")
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            Log.d(TAG, "Estado de carga: true")
            
            try {
                Log.d(TAG, "Intentando obtener top de libros más vendidos...")
                
                // Combinamos múltiples búsquedas para obtener más libros
                val topBooks = mutableListOf<BookGoogleBooks>()
                
                // Búsquedas variadas específicamente en español
                val searches = listOf(
                    "bestsellers español 2024",
                    "bestsellers español 2025",
                    "novelas en español",
                    "libros más vendidos Chile",
                    "best sellers en español",
                    "libros populares en Chile",
                    "libros populares en argentina",
                    "libros populares en México",
                    "libros populares en Perú",
                    "libros populares en España",
                    "lo más vendido",
                    "lo más popular",
                    
                )
                
                // Seleccionar solo 1 búsqueda para optimizar velocidad
                val selectedSearches = searches.shuffled().take(1)
                
                selectedSearches.forEach { query ->
                    try {
                        val books = googleBooksRepository.searchBooks(query)
                        topBooks.addAll(books)
                        Log.d(TAG, "Búsqueda '$query' devolvió ${books.size} libros")
                    } catch (e: Exception) {
                        Log.w(TAG, "Error en búsqueda: $query", e)
                    }
                }
                
                // Remover duplicados, aleatorizar y tomar los primeros 15
                val uniqueBooks = topBooks
                    .distinctBy { it.key }
                    .shuffled()
                    .take(15)
                
                Log.d(TAG, "Top libros únicos cargados: ${uniqueBooks.size}")
                _books.value = uniqueBooks
                
            } catch (e: Exception) {
                Log.e(TAG, "Error cargando top libros", e)
                _errorMessage.value = "Error al cargar top de libros: ${e.message}"
                // Usar libros de ejemplo como fallback
                val sampleBooks = googleBooksRepository.getSampleBooks()
                Log.d(TAG, "Usando libros de ejemplo por error en top: ${sampleBooks.size}")
                _books.value = sampleBooks
            } finally {
                _isLoading.value = false
                Log.d(TAG, "Estado de carga: false")
            }
        }
    }
    
    /**
     * Función para buscar libros por texto
     * @param query Texto de búsqueda (título, autor, etc.)
     */
    fun searchBooks(query: String) {
        if (query.isBlank()) {
            // Si la búsqueda está vacía, cargamos libros populares
            loadPopularBooks()
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val bookList = googleBooksRepository.searchBooks(query)
                _books.value = bookList
            } catch (e: Exception) {
                _errorMessage.value = "Error en la búsqueda: ${e.message}"
                // En caso de error, mantenemos los libros actuales
            }
            
            _isLoading.value = false
        }
    }
    
    /**
     * Función para cargar libros por categoría
     * @param category Categoría de libros (ficción, misterio, etc.)
     */
    fun loadBooksByCategory(category: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val bookList = googleBooksRepository.getBooksByCategory(category)
                _books.value = bookList
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar categoría: ${e.message}"
                // En caso de error, mantenemos los libros actuales
            }
            
            _isLoading.value = false
        }
    }
    
    /**
     * Función para cargar libros por autor
     * @param author Nombre del autor
     */
    fun loadBooksByAuthor(author: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val bookList = googleBooksRepository.getBooksByAuthor(author)
                _books.value = bookList
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar libros del autor: ${e.message}"
                // En caso de error, mantenemos los libros actuales
            }
            
            _isLoading.value = false
        }
    }
    
    /**
     * Función para cargar los libros más nuevos
     */
    fun loadLatestBooks() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val bookList = googleBooksRepository.getLatestBooks()
                _books.value = bookList
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar libros nuevos: ${e.message}"
                // En caso de error, mantenemos los libros actuales
            }
            
            _isLoading.value = false
        }
    }
    
    /**
     * Función para seleccionar un libro (cuando el usuario hace clic)
     * @param book El libro seleccionado
     */
    fun selectBook(book: BookGoogleBooks) {
        _selectedBook.value = book
    }
    
    /**
     * Función para limpiar el mensaje de error
     * Se llama cuando el usuario cierra el mensaje de error
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Función para recargar los libros actuales
     * Útil para pull-to-refresh
     */
    fun refreshBooks() {
        loadPopularBooks()
    }
    
    /**
     * Función para obtener un libro específico por ID
     * @param bookId ID único del libro
     */
    fun getBookById(bookId: String) {
        viewModelScope.launch {
            try {
                val book = googleBooksRepository.getBookById(bookId)
                if (book != null) {
                    _selectedBook.value = book
                } else {
                    _errorMessage.value = "Libro no encontrado"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar libro: ${e.message}"
            }
        }
    }
    
    /**
     * Función para obtener libros de ejemplo cuando no hay conexión
     */
    fun loadSampleBooks() {
        _books.value = googleBooksRepository.getSampleBooks()
    }
}
