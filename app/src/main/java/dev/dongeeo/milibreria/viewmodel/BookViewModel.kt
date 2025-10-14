package dev.dongeeo.milibreria.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.dongeeo.milibreria.model.Book
import dev.dongeeo.milibreria.model.BookGoogleBooks
import dev.dongeeo.milibreria.repository.BookRepository
import dev.dongeeo.milibreria.repository.GoogleBooksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel que maneja el estado de la UI relacionado con libros
 * 
 * Patrón MVVM: Esta clase se encarga de la lógica de negocio y el estado
 * La UI (Compose) observa estos estados y se actualiza automáticamente
 */
class BookViewModel : ViewModel() {
    
    // Repositorio para obtener datos de libros
    private val repository = BookRepository()
    
    // Estados privados que solo el ViewModel puede modificar
    private val _books = MutableStateFlow<List<Book>>(emptyList())
    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _selectedBook = MutableStateFlow<Book?>(null)
    
    // Estados públicos que la UI puede observar (solo lectura)
    val books: StateFlow<List<Book>> = _books.asStateFlow()
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    val selectedBook: StateFlow<Book?> = _selectedBook.asStateFlow()
    
    /**
     * Función para cargar libros populares cuando se abre la app
     * Se ejecuta automáticamente al crear el ViewModel
     */
    init {
        loadPopularBooks()
    }
    
    /**
     * Función para cargar libros populares
     * Muestra un indicador de carga y maneja errores
     */
    fun loadPopularBooks() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            repository.getPopularBooks()
                .onSuccess { bookList ->
                    _books.value = bookList
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.message ?: "Error desconocido"
                }
            
            _isLoading.value = false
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
            
            repository.searchBooks(query)
                .onSuccess { bookList ->
                    _books.value = bookList
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.message ?: "Error en la búsqueda"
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
            
            repository.getBooksByCategory(category)
                .onSuccess { bookList ->
                    _books.value = bookList
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.message ?: "Error al cargar categoría"
                }
            
            _isLoading.value = false
        }
    }
    
    /**
     * Función para seleccionar un libro (cuando el usuario hace clic)
     * @param book El libro seleccionado
     */
    fun selectBook(book: Book) {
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
            val book = repository.getBookById(bookId)
            _selectedBook.value = book
        }
    }
}
