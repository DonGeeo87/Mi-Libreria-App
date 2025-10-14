package dev.dongeeo.milibreria.utils

/**
 * Archivo que contiene todas las constantes de la aplicación
 * Es una buena práctica tener todas las constantes en un solo lugar
 * para facilitar el mantenimiento y evitar errores
 */
object Constants {
    
    /**
     * URLs y endpoints de la API de Google Books
     */
    object Api {
        // URL base de la API de Google Books
        const val BASE_URL = "https://www.googleapis.com/books/v1/"
        
        // Endpoint para buscar libros
        const val SEARCH_ENDPOINT = "volumes"
        
        // API Key de Google Books
        // Para obtener tu propia API Key:
        // 1. Ir a https://console.cloud.google.com/
        // 2. Crear nuevo proyecto o seleccionar existente
        // 3. Activar "Books API" en la biblioteca de APIs
        // 4. Crear credenciales → Clave de API
        // 5. Copiar la clave y pegarla aquí
        const val API_KEY = "AIzaSyAGzmtwfIclHE6F_-gDGXSC6pEs0L4V2zY"
        
        // Parámetros por defecto para las búsquedas
        const val DEFAULT_SEARCH_QUERY = "libros en español"     // Búsqueda por defecto
        const val DEFAULT_MAX_RESULTS = 20                       // Cantidad de libros por página
        const val DEFAULT_LANG_RESTRICT = "es"                   // Restricción de idioma (español)
    }
    
    /**
     * Constantes para SharedPreferences (almacenamiento local)
     */
    object Preferences {
        const val PREFS_NAME = "MiLibreriaPrefs"       // Nombre del archivo de preferencias
        const val KEY_CART_ITEMS = "cart_items"        // Clave para guardar items del carrito
        const val KEY_FAVORITE_BOOKS = "favorite_books" // Clave para libros favoritos
    }
    
    /**
     * Constantes para la navegación entre pantallas
     */
    object Navigation {
        const val HOME_ROUTE = "home"                  // Ruta de la pantalla principal
        const val BOOK_DETAIL_ROUTE = "book_detail"    // Ruta de detalles del libro
        const val CART_ROUTE = "cart"                  // Ruta del carrito
        const val FAVORITES_ROUTE = "favorites"        // Ruta de favoritos
        
        // Parámetros que se pasan entre pantallas
        const val BOOK_ID_PARAM = "book_id"            // ID del libro seleccionado
        const val BOOK_TITLE_PARAM = "book_title"      // Título del libro
    }
    
    /**
     * Constantes para la UI y diseño
     */
    object UI {
        // Tiempos de animación (en milisegundos)
        const val ANIMATION_DURATION_SHORT = 300L      // Animación corta
        const val ANIMATION_DURATION_LONG = 500L       // Animación larga
        
        // Espaciado estándar (en dp)
        const val PADDING_SMALL = 8                    // Padding pequeño
        const val PADDING_MEDIUM = 16                  // Padding mediano
        const val PADDING_LARGE = 24                   // Padding grande
        
        // Altura de elementos
        const val BOOK_CARD_HEIGHT = 120               // Altura de la tarjeta del libro
        const val COVER_IMAGE_SIZE = 80                // Tamaño de la imagen de portada
    }
    
    /**
     * Mensajes de error y estados
     */
    object Messages {
        const val ERROR_NETWORK = "Error de conexión. Verifica tu internet."
        const val ERROR_API = "Error al cargar los libros. Intenta nuevamente."
        const val ERROR_GENERIC = "Algo salió mal. Por favor, intenta de nuevo."
        const val LOADING_BOOKS = "Cargando libros..."
        const val NO_BOOKS_FOUND = "No se encontraron libros."
        const val ADDED_TO_CART = "Libro agregado al carrito"
        const val REMOVED_FROM_CART = "Libro eliminado del carrito"
    }
    
    /**
     * Configuración de la aplicación
     */
    object App {
        const val APP_NAME = "Mi Librería"             // Nombre de la aplicación
        const val VERSION = "1.0.0"                    // Versión de la app
        const val DEVELOPER = "Giorgio Interdonato"    // Desarrollador
    }
    
    /**
     * Utilidades para formateo
     */
    object Format {
        /**
         * Formatea un precio en formato chileno (ej: $1.000 CLP)
         */
        fun formatPrice(price: Double): String {
            val formattedPrice = String.format("%,.0f", price)
            return "$$formattedPrice CLP"
        }
    }
}
