# Mi Librería - Design

## Arquitectura General
### Patrón Arquitectónico
**Model-View (MV)** - Arquitectura simple ideal para proyectos de bootcamp que separa claramente los datos (Model) de la presentación (View), facilitando el entendimiento para desarrolladores junior.

### Capas del Sistema
- **UI:** Pantallas con Jetpack Compose (@Composable functions) que muestran la información al usuario
- **ViewModel:** Maneja el estado de la UI y la lógica de negocio usando MVVM pattern
- **Model:** Clases de datos (BookGoogleBooks, Author) y servicios para obtener información de la API
- **Repository:** Capa de datos que maneja las llamadas a la API de Google Books

## Modelos de Datos
```kotlin
// Clase que representa un libro de Google Books API
data class BookGoogleBooks(
    val id: String,              // ID único del libro
    val title: String,           // Título del libro
    val authors: List<String>,   // Lista de autores
    val description: String,     // Descripción del libro
    val thumbnail: String,       // URL de la portada pequeña
    val imageUrl: String,        // URL de la portada grande
    val publishedDate: String,   // Fecha de publicación
    val publisher: String,       // Editorial
    val categories: List<String>, // Géneros/categorías
    val pageCount: Int,          // Número de páginas
    val language: String,        // Idioma del libro
    val previewLink: String,     // Enlace de vista previa
    val buyLink: String?         // Enlace de compra (opcional)
)

// Clase que representa un autor
data class Author(
    val name: String,            // Nombre del autor
    val biography: String,       // Biografía breve
    val photoUrl: String         // URL de la foto del autor
)
```

## Flujo de Navegación
```
Bottom Navigation:
├── HomeScreen (Lista de libros con categorías)
│   └── BookDetailScreen (Detalles del libro)
├── FavoritesScreen (Libros favoritos guardados)
└── CartScreen (Carrito de compras)
```

## Componentes Principales

### MainActivity
**Responsabilidad:** Host principal de la aplicación que contiene el NavigationHost
**Dependencias:** Jetpack Compose, Navigation Component
**Funciones:** Configurar la navegación principal de la app

### HomeScreen (@Composable)
**Responsabilidad:** Mostrar la lista principal de libros usando LazyColumn
**Dependencias:** BookViewModel, API de Open Library
**Estados:** Loading, Success, Error

### BookDetailScreen (@Composable)
**Responsabilidad:** Mostrar información detallada de un libro específico
**Dependencias:** BookViewModel, Navigation arguments
**Funciones:** Mostrar detalles completos del libro seleccionado

### BookCard (@Composable)
**Responsabilidad:** Mostrar cada libro individual en la lista de forma reutilizable
**Dependencias:** Clase Book, Coil para imágenes
**Interacciones:** Clic para navegar a detalles, botón agregar al carrito

## Decisiones Técnicas

### Base de Datos
**Tipo:** SharedPreferences (para el carrito de compras)
**Esquema:** 
- `cart_items` - Lista de libros en el carrito
- `favorite_books` - Lista de libros favoritos del usuario

### Networking
**Cliente HTTP:** Retrofit 2 (biblioteca estándar para llamadas HTTP)
**Serialización:** Gson (convierte JSON a objetos Kotlin automáticamente)
**URL Base:** `https://www.googleapis.com/books/v1/volumes`

### UI Framework
**Tecnología:** Jetpack Compose con Material Design 3 Components
**Theming:** Material Design 3 (última versión de Google)
**Colores:** Basados en la identidad de la librería (#009fe3 y #312783)
**Estados:** Usando State y MutableState para manejo reactivo de UI

### Gestión de Imágenes
**Biblioteca:** Coil (biblioteca nativa de Kotlin para Compose)
**Fallback:** Imagen placeholder cuando no hay portada disponible
**Performance:** Carga asíncrona y cache automático

## Estructura de Archivos
```
app/src/main/
├── java/dev/dongeeo/milibreria/
│   ├── MainActivity.kt              # Host principal con NavigationHost
│   ├── ui/
│   │   ├── screens/
│   │   │   ├── HomeScreen.kt        # Pantalla principal con lista de libros
│   │   │   ├── BookDetailScreen.kt  # Pantalla de detalles del libro
│   │   │   └── CartScreen.kt        # Pantalla del carrito de compras
│   │   ├── components/
│   │   │   ├── BookCard.kt          # Componente reutilizable para mostrar libros
│   │   │   ├── LoadingIndicator.kt  # Componente de carga
│   │   │   └── ErrorMessage.kt      # Componente para mostrar errores
│   │   ├── theme/
│   │   │   ├── Color.kt             # Colores de la aplicación
│   │   │   ├── Theme.kt             # Tema principal de Material Design
│   │   │   └── Type.kt              # Tipografías
│   │   └── navigation/
│   │       └── Navigation.kt        # Configuración de navegación
│   ├── viewmodel/
│   │   ├── BookViewModel.kt         # ViewModel para manejo de estado
│   │   └── CartViewModel.kt         # ViewModel para el carrito
│   ├── model/
│   │   ├── Book.kt                  # Clase de datos para libros
│   │   ├── Author.kt                # Clase de datos para autores
│   │   └── ApiResponse.kt           # Respuestas de la API
│   ├── repository/
│   │   └── BookRepository.kt        # Repositorio para manejo de datos
│   ├── service/
│   │   └── OpenLibraryService.kt    # Servicio para llamadas a la API
│   └── utils/
│       └── Constants.kt             # Constantes de la aplicación
├── res/
│   ├── values/
│   │   ├── strings.xml              # Textos de la aplicación
│   │   └── themes.xml               # Temas básicos (si es necesario)
│   └── drawable/
│       ├── ic_book.xml              # Icono de libro
│       ├── ic_cart.xml              # Icono de carrito
│       └── placeholder_book.xml     # Imagen placeholder para libros
└── AndroidManifest.xml              # Configuración de la aplicación
```

## Diagramas de Flujo

### Flujo de Búsqueda de Libros
```
Usuario abre app → HomeScreen → ViewModel → Repository → API → Mostrar en LazyColumn
```

### Flujo de Detalles del Libro
```
Usuario hace clic en libro → Navigation con argumentos → BookDetailScreen → Mostrar detalles completos
```

### Flujo de Carrito de Compras
```
Usuario hace clic "Agregar al carrito" → ViewModel → SharedPreferences → Mostrar confirmación
```

---
**Desarrollador:** Giorgio Interdonato Palacios  
**GitHub:** @DonGeeo87
