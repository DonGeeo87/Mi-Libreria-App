package dev.dongeeo.milibreria.model

/**
 * Clase que representa un libro con toda su información
 * Esta clase se usa para almacenar los datos de cada libro que obtenemos de la API
 * 
 * @param title Título del libro (ej: "El Señor de los Anillos")
 * @param author Nombre del autor (ej: "J.R.R. Tolkien")
 * @param description Descripción del libro (resumen o sinopsis)
 * @param coverUrl URL de la imagen de portada del libro
 * @param publishYear Año en que se publicó el libro por primera vez
 * @param isbn Código ISBN único del libro (identificador internacional)
 * @param price Precio del libro en pesos chilenos (CLP)
 * @param key Identificador único en Open Library (ej: "OL27448W")
 * @param subject Lista de temas o categorías del libro
 */
data class Book(
    val title: String = "",           // Título del libro
    val author: String = "",          // Nombre del autor
    val description: String = "",     // Descripción del libro
    val coverUrl: String = "",        // URL de la portada del libro
    val publishYear: Int = 0,         // Año de publicación
    val isbn: String = "",            // Código ISBN único del libro
    val price: Double = 0.0,          // Precio en pesos chilenos
    val key: String = "",             // ID único en Open Library
    val subject: List<String> = emptyList() // Temas del libro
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
        return coverUrl.isNotEmpty()
    }
    
    /**
     * Función que obtiene la URL completa de la portada
     * Open Library usa un formato específico para las URLs de portadas
     * @return URL completa para cargar la imagen
     */
    fun getFullCoverUrl(): String {
        return if (coverUrl.isNotEmpty()) {
            "https://covers.openlibrary.org/b/id/${coverUrl}-M.jpg"
        } else {
            "" // Si no hay portada, devolvemos string vacío
        }
    }
}



