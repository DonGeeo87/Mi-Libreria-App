package dev.dongeeo.milibreria.model

/**
 * Modelo de datos que representa un libro compatible con Google Books API
 * Extiende la funcionalidad del modelo Book original para trabajar con Google Books
 * 
 * Esta clase usa el patrón "data class" de Kotlin, que automáticamente genera:
 * - equals() y hashCode()
 * - toString()
 * - copy()
 * - componentN() para destructuring
 */
data class BookGoogleBooks(
    // Información básica del libro
    val title: String = "",                      // Título del libro
    val author: String = "",                     // Autor principal (formato legible)
    val description: String = "",                // Descripción del libro
    
    // Identificadores únicos
    val key: String = "",                        // ID único del libro (Google Books ID)
    val isbn: String = "",                       // Código ISBN principal
    val isbnList: List<String> = emptyList(),    // Lista de códigos ISBN
    
    // Información de publicación
    val publishYear: Int = 0,                    // Año de publicación
    val publisher: String = "",                  // Editorial
    
    // Imágenes de portada
    val coverUrl: String = "",                   // URL de la portada (mediana)
    val thumbnailUrl: String = "",               // URL de la miniatura
    val smallThumbnailUrl: String = "",          // URL de la miniatura pequeña
    val largeCoverUrl: String = "",              // URL de la portada grande
    
    // Información adicional
    val categories: List<String> = emptyList(),  // Categorías del libro
    val language: String = "",                   // Idioma del libro
    val pageCount: Int = 0,                      // Número de páginas
    
    // Links útiles
    val previewLink: String = "",                // Link de vista previa
    val infoLink: String = "",                   // Link de información
    val canonicalVolumeLink: String = "",        // Link canónico del volumen
    
    // Información de precios (para el carrito)
    val price: Double = 0.0                      // Precio del libro en pesos chilenos
) {
    /**
     * Función que genera un precio aleatorio para el libro
     * En una app real, este precio vendría de una base de datos
     * @return Precio aleatorio entre $5.000 y $50.000 CLP
     */
    fun generateRandomPrice(): Double {
        return (5000..50000).random().toDouble()
    }
    
    /**
     * Función que formatea el precio para mostrarlo al usuario
     * @return String con el precio formateado (ej: "$25.000 CLP")
     */
    fun getFormattedPrice(): String {
        return "$${String.format("%,.0f", price)} CLP"
    }
    
    /**
     * Función que verifica si el libro tiene portada
     * @return true si tiene URL de portada, false si no
     */
    fun hasCover(): Boolean {
        return coverUrl.isNotEmpty() || thumbnailUrl.isNotEmpty()
    }
    
    /**
     * Función que obtiene la mejor URL de portada disponible
     * Prioriza: coverUrl > largeCoverUrl > thumbnailUrl > smallThumbnailUrl
     * @return URL completa para cargar la imagen
     */
    fun getFullCoverUrl(): String {
        return when {
            coverUrl.isNotEmpty() -> coverUrl
            largeCoverUrl.isNotEmpty() -> largeCoverUrl
            thumbnailUrl.isNotEmpty() -> thumbnailUrl
            smallThumbnailUrl.isNotEmpty() -> smallThumbnailUrl
            else -> ""
        }
    }
    
    /**
     * Función que obtiene la mejor URL de miniatura disponible
     * @return URL de miniatura o string vacío si no hay
     */
    fun getBestThumbnailUrl(): String {
        return thumbnailUrl.ifEmpty { smallThumbnailUrl }
    }
    
    /**
     * Función que obtiene el autor formateado
     * @return String con el autor o "Autor desconocido" si no hay
     */
    fun getAuthorFormatted(): String {
        return author.ifEmpty { "Autor desconocido" }
    }
    
    /**
     * Función que obtiene el año formateado
     * @return String con el año o "Año desconocido" si no hay
     */
    fun getYearFormatted(): String {
        return if (publishYear > 0) publishYear.toString() else "Año desconocido"
    }
    
    /**
     * Función que obtiene las categorías formateadas
     * @return String con las categorías separadas por comas
     */
    fun getCategoriesFormatted(): String {
        return categories.joinToString(", ")
    }
    
    /**
     * Función que obtiene la descripción truncada
     * @param maxLength Longitud máxima de la descripción
     * @return String con la descripción truncada
     */
    fun getDescriptionTruncated(maxLength: Int = 150): String {
        return if (description.length <= maxLength) {
            description
        } else {
            description.take(maxLength) + "..."
        }
    }
}

/**
 * Función de extensión para convertir GoogleBookItem a BookGoogleBooks
 * @param googleBookItem Item de Google Books API
 * @return BookGoogleBooks con los datos convertidos
 */
fun GoogleBookItem.toBookGoogleBooks(): BookGoogleBooks {
    val volumeInfo = this.volumeInfo
    
    // Extraer ISBN principal (priorizar ISBN_13 sobre ISBN_10)
    val isbn = volumeInfo.industryIdentifiers?.find { it.type == "ISBN_13" }?.identifier
        ?: volumeInfo.industryIdentifiers?.find { it.type == "ISBN_10" }?.identifier
        ?: ""
    
    // Lista completa de ISBNs
    val isbnList = volumeInfo.industryIdentifiers?.map { it.identifier } ?: emptyList()
    
    // Extraer año de publicación
    val year = volumeInfo.publishedDate?.let { dateStr ->
        try {
            // Intentar extraer año de diferentes formatos (YYYY, YYYY-MM, YYYY-MM-DD)
            dateStr.split("-")[0].toInt()
        } catch (e: Exception) {
            0
        }
    } ?: 0
    
    // Obtener URLs de imágenes y mejorarlas para mejor calidad
    val imageLinks = volumeInfo.imageLinks
    val originalThumbnail = imageLinks?.thumbnail ?: ""
    val coverUrl = improveImageUrl(imageLinks?.medium ?: imageLinks?.large ?: "")
    val thumbnailUrl = improveImageUrl(originalThumbnail)
    val smallThumbnailUrl = improveImageUrl(imageLinks?.smallThumbnail ?: "")
    val largeCoverUrl = improveImageUrl(imageLinks?.large ?: imageLinks?.extraLarge ?: "")
    
    // Debug: Log de URLs de imágenes
    android.util.Log.d("BookGoogleBooks", "Libro: ${volumeInfo.title}")
    android.util.Log.d("BookGoogleBooks", "URL original thumbnail: $originalThumbnail")
    android.util.Log.d("BookGoogleBooks", "URL mejorada thumbnail: $thumbnailUrl")
    android.util.Log.d("BookGoogleBooks", "URL cover: $coverUrl")
    
    // Obtener autor principal
    val author = volumeInfo.authors?.firstOrNull() ?: ""
    
    return BookGoogleBooks(
        title = volumeInfo.title,
        author = author,
        description = volumeInfo.description ?: "",
        key = this.id,
        isbn = isbn,
        isbnList = isbnList,
        publishYear = year,
        publisher = volumeInfo.publisher ?: "",
        coverUrl = coverUrl,
        thumbnailUrl = thumbnailUrl,
        smallThumbnailUrl = smallThumbnailUrl,
        largeCoverUrl = largeCoverUrl,
        categories = volumeInfo.categories ?: emptyList(),
        language = volumeInfo.language ?: "",
        pageCount = volumeInfo.pageCount ?: 0,
        previewLink = volumeInfo.previewLink ?: "",
        infoLink = volumeInfo.infoLink ?: "",
        canonicalVolumeLink = volumeInfo.canonicalVolumeLink ?: "",
        price = generatePriceFromIsbn(isbn) // Precio fijo basado en ISBN
    )
}

/**
 * Función helper para mejorar las URLs de imágenes de Google Books
 * Google Books API devuelve URLs con parámetros que pueden mejorarse
 * @param originalUrl URL original de Google Books
 * @return URL mejorada o vacía si no hay URL
 */
private fun improveImageUrl(originalUrl: String): String {
    if (originalUrl.isEmpty()) return ""
    
    return try {
        // Cambiar http a https para mayor compatibilidad
        val httpsUrl = originalUrl.replace("http://", "https://")
        
        // Remover parámetros de zoom pequeño y agregar zoom mayor
        val withoutParams = httpsUrl.split("&edge=curl")[0]
        
        if (withoutParams.contains("zoom=")) {
            // Cambiar zoom=1 a zoom=3 para mejor calidad
            withoutParams.replace("zoom=1", "zoom=3")
        } else {
            withoutParams
        }
    } catch (e: Exception) {
        // Si hay error, devolver URL original
        originalUrl
    }
}

/**
 * Función helper para generar un precio fijo basado en el ISBN
 * Esto evita que el precio cambie cada vez que se accede al objeto
 * @param isbn ISBN del libro
 * @return Precio fijo en CLP
 */
private fun generatePriceFromIsbn(isbn: String): Double {
    return if (isbn.isNotEmpty()) {
        // Usar el hashCode del ISBN para generar un precio consistente
        val hash = isbn.hashCode().toLong()
        val absHash = Math.abs(hash)
        val price = 5000 + (absHash % 45000)
        price.toDouble()
    } else {
        // Si no hay ISBN, usar un precio por defecto
        15000.0
    }
}

/**
 * Función de extensión para filtrar libros de calidad
 * Excluye libros sin autor, sin descripción o sin portada
 * Incluye filtro básico para preferir contenido en español
 * @return Lista filtrada de libros con información completa
 */
fun List<BookGoogleBooks>.filterQualityBooks(): List<BookGoogleBooks> {
    return this.filter { book ->
        val hasAuthor = book.author.isNotEmpty() && book.author != "Autor desconocido"
        val hasDescription = book.description.isNotEmpty()
        val hasCover = book.thumbnailUrl.isNotEmpty()
        
        // Filtro básico para preferir contenido en español
        val isLikelySpanish = book.description.contains("español") || 
                            book.description.contains("latino") || 
                            book.description.contains("España") ||
                            book.description.contains("Chile") ||
                            book.author.contains("García") ||
                            book.author.contains("Allende") ||
                            book.author.contains("Vargas") ||
                            book.author.contains("Fuentes") ||
                            book.author.contains("Borges") ||
                            book.author.contains("Paz") ||
                            book.title.contains("español") ||
                            book.title.contains("latino")
        
        hasAuthor && hasDescription && hasCover && (isLikelySpanish || book.author.isNotEmpty())
    }
}
