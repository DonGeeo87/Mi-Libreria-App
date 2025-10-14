package dev.dongeeo.milibreria.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dev.dongeeo.milibreria.model.Book
import dev.dongeeo.milibreria.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel que maneja el estado del carrito de compras
 * 
 * Esta clase se encarga de:
 * - Agregar y quitar libros del carrito
 * - Guardar el carrito en SharedPreferences (almacenamiento local)
 * - Calcular el total del carrito
 * - Notificar cambios a la UI
 */
class CartViewModel : ViewModel() {
    
    // Estados privados del carrito
    private val _cartItems = MutableStateFlow<List<Book>>(emptyList())
    private val _cartTotal = MutableStateFlow(0.0)
    private val _cartMessage = MutableStateFlow<String?>(null)
    
    // Estados públicos que la UI puede observar
    val cartItems: StateFlow<List<Book>> = _cartItems.asStateFlow()
    val cartTotal: StateFlow<Double> = _cartTotal.asStateFlow()
    val cartMessage: StateFlow<String?> = _cartMessage.asStateFlow()
    
    // Variables para SharedPreferences
    private lateinit var sharedPreferences: SharedPreferences
    private val gson = Gson()
    
    /**
     * Función para inicializar el ViewModel con el contexto
     * @param context Contexto de la aplicación
     */
    fun initialize(context: Context) {
        sharedPreferences = context.getSharedPreferences(
            Constants.Preferences.PREFS_NAME,
            Context.MODE_PRIVATE
        )
        
        // Cargamos el carrito guardado
        loadCartFromPreferences()
    }
    
    /**
     * Función para agregar un libro al carrito
     * @param book Libro a agregar
     */
    fun addToCart(book: Book) {
        viewModelScope.launch {
            // Verificamos si el libro ya está en el carrito
            if (!_cartItems.value.contains(book)) {
                val updatedCart = _cartItems.value + book
                _cartItems.value = updatedCart
                
                // Guardamos en SharedPreferences
                saveCartToPreferences()
                
                // Calculamos el nuevo total
                calculateTotal()
                
                // Mostramos mensaje de confirmación
                _cartMessage.value = Constants.Messages.ADDED_TO_CART
                
                // Limpiamos el mensaje después de 2 segundos
                kotlinx.coroutines.delay(2000)
                _cartMessage.value = null
            }
        }
    }
    
    /**
     * Función para quitar un libro del carrito
     * @param book Libro a quitar
     */
    fun removeFromCart(book: Book) {
        viewModelScope.launch {
            val updatedCart = _cartItems.value.filter { it != book }
            _cartItems.value = updatedCart
            
            // Guardamos en SharedPreferences
            saveCartToPreferences()
            
            // Calculamos el nuevo total
            calculateTotal()
            
            // Mostramos mensaje de confirmación
            _cartMessage.value = Constants.Messages.REMOVED_FROM_CART
            
            // Limpiamos el mensaje después de 2 segundos
            kotlinx.coroutines.delay(2000)
            _cartMessage.value = null
        }
    }
    
    /**
     * Función para limpiar todo el carrito
     */
    fun clearCart() {
        viewModelScope.launch {
            _cartItems.value = emptyList()
            saveCartToPreferences()
            calculateTotal()
        }
    }
    
    /**
     * Función para verificar si un libro está en el carrito
     * @param book Libro a verificar
     * @return true si está en el carrito, false si no
     */
    fun isBookInCart(book: Book): Boolean {
        return _cartItems.value.contains(book)
    }
    
    /**
     * Función para obtener la cantidad de items en el carrito
     * @return Número de libros en el carrito
     */
    fun getCartItemCount(): Int {
        return _cartItems.value.size
    }
    
    /**
     * Función privada para calcular el total del carrito
     */
    private fun calculateTotal() {
        val total = _cartItems.value.sumOf { it.price }
        _cartTotal.value = total
    }
    
    /**
     * Función privada para guardar el carrito en SharedPreferences
     */
    private fun saveCartToPreferences() {
        if (::sharedPreferences.isInitialized) {
            val cartJson = gson.toJson(_cartItems.value)
            sharedPreferences.edit()
                .putString(Constants.Preferences.KEY_CART_ITEMS, cartJson)
                .apply()
        }
    }
    
    /**
     * Función privada para cargar el carrito desde SharedPreferences
     */
    private fun loadCartFromPreferences() {
        if (::sharedPreferences.isInitialized) {
            val cartJson = sharedPreferences.getString(
                Constants.Preferences.KEY_CART_ITEMS,
                null
            )
            
            if (cartJson != null) {
                try {
                    val type = object : TypeToken<List<Book>>() {}.type
                    val savedCart: List<Book> = gson.fromJson(cartJson, type)
                    _cartItems.value = savedCart
                    calculateTotal()
                } catch (e: Exception) {
                    // Si hay error al cargar, empezamos con carrito vacío
                    _cartItems.value = emptyList()
                }
            }
        }
    }
    
    /**
     * Función para limpiar el mensaje del carrito
     */
    fun clearCartMessage() {
        _cartMessage.value = null
    }
    
    /**
     * Función para obtener el total formateado del carrito
     * @return String con el total formateado (ej: "$125.000 CLP")
     */
    fun getFormattedTotal(): String {
        return "$${String.format("%,.0f", _cartTotal.value)} CLP"
    }
}



