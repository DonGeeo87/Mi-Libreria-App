package dev.dongeeo.milibreria.model

/**
 * Modelos de datos para la API de Google Books
 * Estos modelos representan la estructura de respuesta de Google Books API
 */

/**
 * Respuesta principal de la API de Google Books
 * Contiene la lista de libros encontrados y metadatos de la búsqueda
 */
data class GoogleBooksResponse(
    val kind: String,                    // Tipo de respuesta ("books#volumes")
    val totalItems: Int,                 // Total de libros encontrados
    val items: List<GoogleBookItem>?     // Lista de libros (puede ser null si no hay resultados)
)

/**
 * Item individual de un libro en la respuesta de Google Books
 * Cada item contiene información completa del volumen
 */
data class GoogleBookItem(
    val kind: String,                    // Tipo de item ("books#volume")
    val id: String,                      // ID único del libro
    val etag: String,                    // ETag para caché
    val selfLink: String,                // Link a este volumen
    val volumeInfo: GoogleVolumeInfo,    // Información principal del libro
    val saleInfo: GoogleSaleInfo?,       // Información de venta (opcional)
    val accessInfo: GoogleAccessInfo?,   // Información de acceso (opcional)
    val searchInfo: GoogleSearchInfo?    // Información de búsqueda (opcional)
)

/**
 * Información principal del volumen/libro
 * Contiene todos los metadatos del libro
 */
data class GoogleVolumeInfo(
    val title: String,                           // Título del libro
    val subtitle: String?,                       // Subtítulo (opcional)
    val authors: List<String>?,                  // Lista de autores
    val publisher: String?,                      // Editorial
    val publishedDate: String?,                  // Fecha de publicación
    val description: String?,                    // Descripción del libro
    val industryIdentifiers: List<GoogleIndustryIdentifier>?, // ISBN y otros identificadores
    val pageCount: Int?,                         // Número de páginas
    val dimensions: GoogleDimensions?,           // Dimensiones del libro
    val printType: String?,                      // Tipo de impresión
    val categories: List<String>?,               // Categorías/géneros
    val maturityRating: String?,                 // Clasificación por edad
    val allowAnonLogging: Boolean?,              // Permite logging anónimo
    val contentVersion: String?,                 // Versión del contenido
    val panelizationSummary: GooglePanelizationSummary?, // Resumen de panelización
    val imageLinks: GoogleImageLinks?,           // Links a imágenes (portadas)
    val language: String?,                       // Idioma del libro
    val previewLink: String?,                    // Link de vista previa
    val infoLink: String?,                       // Link de información
    val canonicalVolumeLink: String?             // Link canónico del volumen
)

/**
 * Información de venta del libro
 */
data class GoogleSaleInfo(
    val country: String?,                        // País de venta
    val saleability: String?,                    // Disponibilidad de venta
    val isEbook: Boolean?,                       // Si es libro electrónico
    val listPrice: GooglePrice?,                 // Precio de lista
    val retailPrice: GooglePrice?,               // Precio de venta al público
    val buyLink: String?,                        // Link de compra
    val offers: List<GoogleOffer>?               // Ofertas disponibles
)

/**
 * Información de acceso al libro
 */
data class GoogleAccessInfo(
    val country: String?,                        // País de acceso
    val viewability: String?,                    // Visibilidad del libro
    val embeddable: Boolean?,                    // Si se puede embebir
    val publicDomain: Boolean?,                  // Si es dominio público
    val textToSpeechPermission: String?,         // Permiso de texto a voz
    val epub: GoogleDownloadLink?,               // Link de descarga EPUB
    val pdf: GoogleDownloadLink?,                // Link de descarga PDF
    val webReaderLink: String?,                  // Link del lector web
    val accessViewStatus: String?,               // Estado de acceso
    val quoteSharingAllowed: Boolean?            // Si se permite compartir citas
)

/**
 * Información de búsqueda
 */
data class GoogleSearchInfo(
    val textSnippet: String?                     // Fragmento de texto encontrado
)

/**
 * Identificador de industria (ISBN, etc.)
 */
data class GoogleIndustryIdentifier(
    val type: String,                            // Tipo de identificador (ISBN_10, ISBN_13, etc.)
    val identifier: String                       // Valor del identificador
)

/**
 * Dimensiones del libro
 */
data class GoogleDimensions(
    val height: String?,                         // Altura
    val width: String?,                          // Ancho
    val thickness: String?                       // Grosor
)

/**
 * Resumen de panelización
 */
data class GooglePanelizationSummary(
    val containsEpubBubbles: Boolean?,           // Contiene burbujas EPUB
    val containsImageBubbles: Boolean?           // Contiene burbujas de imagen
)

/**
 * Links a imágenes del libro
 */
data class GoogleImageLinks(
    val smallThumbnail: String?,                 // Miniatura pequeña
    val thumbnail: String?,                      // Miniatura
    val small: String?,                          // Imagen pequeña
    val medium: String?,                         // Imagen mediana
    val large: String?,                          // Imagen grande
    val extraLarge: String?                      // Imagen extra grande
)

/**
 * Precio del libro
 */
data class GooglePrice(
    val amount: Double?,                         // Cantidad del precio
    val currencyCode: String?                    // Código de moneda (USD, EUR, etc.)
)

/**
 * Oferta del libro
 */
data class GoogleOffer(
    val finskyOfferType: Int?,                   // Tipo de oferta
    val listPrice: GooglePrice?,                 // Precio de lista
    val retailPrice: GooglePrice?                // Precio de venta
)

/**
 * Link de descarga
 */
data class GoogleDownloadLink(
    val isAvailable: Boolean?,                   // Si está disponible
    val downloadLink: String?,                   // Link de descarga
    val acsTokenLink: String?                    // Link del token ACS
)



