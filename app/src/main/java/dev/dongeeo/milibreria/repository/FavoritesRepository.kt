package dev.dongeeo.milibreria.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dev.dongeeo.milibreria.model.BookGoogleBooks
import dev.dongeeo.milibreria.utils.Constants

/**
 * Repositorio para manejar los libros favoritos del usuario
 * Utiliza SharedPreferences para persistir los datos localmente
 * 
 * Funcionalidades:
 * - Agregar libro a favoritos
 * - Eliminar libro de favoritos
 * - Obtener lista de favoritos
 * - Verificar si un libro es favorito
 * - Limpiar todos los favoritos
 */
class FavoritesRepository(context: Context) {
    
    companion object {
        private const val TAG = "FavoritesRepository"
    }
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences(Constants.Preferences.PREFS_NAME, Context.MODE_PRIVATE)
    
    private val gson = Gson()
    
    /**
     * Agrega un libro a la lista de favoritos
     * @param book Libro a agregar
     */
    fun addFavorite(book: BookGoogleBooks) {
        Log.d(TAG, "Agregando libro a favoritos: ${book.title}")
        
        val currentFavorites = getFavorites().toMutableList()
        
        // Verificar si el libro ya está en favoritos
        if (!currentFavorites.any { it.key == book.key }) {
            currentFavorites.add(book)
            saveFavorites(currentFavorites)
            Log.d(TAG, "Libro agregado exitosamente. Total favoritos: ${currentFavorites.size}")
        } else {
            Log.d(TAG, "El libro ya está en favoritos")
        }
    }
    
    /**
     * Elimina un libro de la lista de favoritos
     * @param bookKey ID único del libro
     */
    fun removeFavorite(bookKey: String) {
        Log.d(TAG, "Eliminando libro de favoritos: $bookKey")
        
        val currentFavorites = getFavorites().toMutableList()
        val removed = currentFavorites.removeAll { it.key == bookKey }
        
        if (removed) {
            saveFavorites(currentFavorites)
            Log.d(TAG, "Libro eliminado exitosamente. Total favoritos: ${currentFavorites.size}")
        } else {
            Log.d(TAG, "El libro no estaba en favoritos")
        }
    }
    
    /**
     * Obtiene la lista completa de libros favoritos
     * @return Lista de libros favoritos
     */
    fun getFavorites(): List<BookGoogleBooks> {
        return try {
            val favoritesJson = sharedPreferences.getString(Constants.Preferences.KEY_FAVORITE_BOOKS, null)
            
            if (favoritesJson.isNullOrBlank()) {
                Log.d(TAG, "No hay favoritos guardados")
                emptyList()
            } else {
                val type = object : TypeToken<List<BookGoogleBooks>>() {}.type
                val favorites = gson.fromJson<List<BookGoogleBooks>>(favoritesJson, type)
                Log.d(TAG, "Favoritos cargados: ${favorites.size}")
                favorites
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al cargar favoritos: ${e.message}", e)
            emptyList()
        }
    }
    
    /**
     * Verifica si un libro está en la lista de favoritos
     * @param bookKey ID único del libro
     * @return true si el libro es favorito, false en caso contrario
     */
    fun isFavorite(bookKey: String): Boolean {
        val favorites = getFavorites()
        val isFav = favorites.any { it.key == bookKey }
        Log.d(TAG, "Verificando si es favorito '$bookKey': $isFav")
        return isFav
    }
    
    /**
     * Limpia todos los libros favoritos
     */
    fun clearFavorites() {
        Log.d(TAG, "Limpiando todos los favoritos")
        sharedPreferences.edit()
            .remove(Constants.Preferences.KEY_FAVORITE_BOOKS)
            .apply()
        Log.d(TAG, "Favoritos limpiados exitosamente")
    }
    
    /**
     * Obtiene el número total de favoritos
     * @return Cantidad de libros favoritos
     */
    fun getFavoritesCount(): Int {
        return getFavorites().size
    }
    
    /**
     * Guarda la lista de favoritos en SharedPreferences
     * @param favorites Lista de libros favoritos
     */
    private fun saveFavorites(favorites: List<BookGoogleBooks>) {
        try {
            val favoritesJson = gson.toJson(favorites)
            sharedPreferences.edit()
                .putString(Constants.Preferences.KEY_FAVORITE_BOOKS, favoritesJson)
                .apply()
            Log.d(TAG, "Favoritos guardados exitosamente: ${favorites.size} libros")
        } catch (e: Exception) {
            Log.e(TAG, "Error al guardar favoritos: ${e.message}", e)
        }
    }
    
    /**
     * Busca libros favoritos por título o autor
     * @param query Término de búsqueda
     * @return Lista de favoritos que coinciden con la búsqueda
     */
    fun searchFavorites(query: String): List<BookGoogleBooks> {
        if (query.isBlank()) {
            return getFavorites()
        }
        
        val favorites = getFavorites()
        val searchQuery = query.lowercase().trim()
        
        return favorites.filter { book ->
            book.title.lowercase().contains(searchQuery) ||
            book.author.lowercase().contains(searchQuery) ||
            book.categories.any { category -> 
                category.lowercase().contains(searchQuery) 
            }
        }
    }
}

