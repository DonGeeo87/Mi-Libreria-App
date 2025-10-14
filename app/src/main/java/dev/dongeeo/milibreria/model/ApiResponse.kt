package dev.dongeeo.milibreria.model

/**
 * Clase que representa la respuesta completa de la API de Open Library
 * Esta clase se usa para convertir el JSON que recibimos de la API en objetos Kotlin
 * 
 * @param numFound Número total de libros encontrados en la búsqueda
 * @param start Posición de inicio de los resultados (para paginación)
 * @param docs Lista de documentos (libros) que devuelve la API
 */
data class ApiResponse(
    val numFound: Int = 0,           // Total de libros encontrados
    val start: Int = 0,              // Posición de inicio
    val docs: List<ApiBook> = emptyList() // Lista de libros de la API
)

/**
 * Clase que representa un libro tal como viene de la API de Open Library
 * Los nombres de las propiedades coinciden exactamente con el JSON de la API
 * 
 * @param title Título del libro
 * @param author_name Lista de nombres de autores
 * @param first_publish_year Año de primera publicación
 * @param cover_i ID de la portada en Open Library
 * @param key Identificador único del libro
 * @param subject Lista de temas del libro
 * @param isbn Lista de códigos ISBN del libro
 */
data class ApiBook(
    val title: String = "",
    val author_name: List<String> = emptyList(),
    val first_publish_year: Int = 0,
    val cover_i: Int = 0,
    val key: String = "",
    val subject: List<String> = emptyList(),
    val isbn: List<String> = emptyList()
) {
    /**
     * Función que convierte un ApiBook a nuestro modelo Book
     * Esto nos permite transformar los datos de la API a nuestro formato interno
     * @return Objeto Book con los datos convertidos
     */
    fun toBook(): Book {
        return Book(
            title = title,
            author = author_name.firstOrNull() ?: "Autor desconocido",
            publishYear = first_publish_year,
            coverUrl = if (cover_i > 0) cover_i.toString() else "",
            key = key,
            subject = subject,
            isbn = isbn.firstOrNull() ?: "",
            price = (5000..50000).random().toDouble(), // Precio aleatorio para demo
            description = generateDescription() // Generamos descripción automáticamente
        )
    }
    
    /**
     * Función privada que genera una descripción automática para el libro
     * En una app real, esto vendría de la API o de una base de datos
     * @return Descripción generada automáticamente
     */
    private fun generateDescription(): String {
        val author = author_name.firstOrNull() ?: "este autor"
        val year = if (first_publish_year > 0) first_publish_year else "desconocido"
        
        return "Una obra maestra de $author, publicada en $year. " +
                "Este libro forma parte de nuestra colección especial y es perfecto " +
                "para lectores que disfrutan de historias cautivadoras y bien escritas."
    }
}



