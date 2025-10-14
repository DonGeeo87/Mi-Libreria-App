# Mi Librería - Requirements

## Objetivo Principal
Desarrollar una aplicación móvil Android para una librería online que permita a los usuarios explorar libros, agregar libros a su carrito de compras, ver detalles de cada libro y navegar entre distintas categorías. La aplicación debe ser intuitiva, fácil de usar y visualmente atractiva, integrando la API de Google Books para obtener datos reales de libros.

## Funcionalidades Core
- [x] Explorar libros desde la API de Google Books
- [x] Mostrar lista de libros con Jetpack Compose (LazyColumn)
- [x] Ver detalles completos de cada libro
- [x] Agregar libros al carrito de compras
- [x] Navegación entre pantallas con Navigation Component
- [x] Top de libros más populares
- [x] Búsqueda de libros por título/autor
- [x] Categorías de libros predefinidas
- [x] Sistema de favoritos persistente
- [x] Bottom navigation bar (Home/Favoritos/Carrito)

## Casos de Uso
### Usuario Final
- Como usuario de la app, quiero ver una lista de libros para poder explorar opciones
- Como usuario, quiero ver los detalles de un libro para decidir si lo quiero comprar
- Como usuario, quiero agregar libros a mi carrito para comprarlos después
- Como usuario, quiero buscar libros específicos para encontrar lo que necesito
- Como usuario, quiero ver los libros más populares para descubrir nuevas lecturas

### Desarrollador (Giorgio)
- Como desarrollador, quiero que el código esté bien documentado para que cualquier persona lo entienda
- Como desarrollador, quiero usar la API de Google Books para obtener datos reales de libros
- Como desarrollador, quiero seguir las mejores prácticas de Android para crear una app profesional

## Restricciones Técnicas
- Plataforma: Android nativo
- Tecnologías obligatorias: Android Studio, Kotlin, Jetpack Compose
- API externa: Google Books API
- Versión mínima de Android: API 21 (Android 5.0)
- Elementos UI requeridos: LazyColumn, AsyncImage, Text, Button, Navigation Component

## Criterios de Aceptación
- [x] La app muestra una lista de libros obtenidos de la API de Google Books
- [x] Cada libro muestra portada (Coil), título y descripción (Compose)
- [x] Hay un botón para agregar al carrito en cada libro
- [x] La navegación funciona correctamente entre pantallas usando Navigation Component
- [x] Los datos del libro se pasan correctamente a la pantalla de detalles
- [x] El código está completamente documentado para nivel trainee
- [x] La app es visualmente atractiva y sigue las guías de diseño Android
- [x] El proyecto está en GitHub con README.md completo
- [x] Sistema de favoritos funcional con persistencia
- [x] Bottom navigation entre Home/Favoritos/Carrito

## Métricas de Éxito
- La app se ejecuta sin errores en dispositivos Android
- Los usuarios pueden navegar intuitivamente entre pantallas
- Los datos de libros se cargan correctamente desde la API
- El código es comprensible para desarrolladores junior

## Riesgos y Suposiciones
- Riesgo: La API de Google Books puede tener limitaciones de velocidad
- Riesgo: Algunos libros pueden no tener portadas disponibles
- Suposición: Los usuarios tienen conexión a internet estable
- Suposición: Los usuarios están familiarizados con el concepto de carrito de compras

## Cambios de Implementación

**Cambio de API:** Se utilizó Google Books API en lugar de Open Library por mejor documentación, datos más confiables y estructura JSON más clara.

**Mejoras Adicionales Implementadas:**
- Sistema de favoritos persistente con SharedPreferences
- Bottom navigation bar (Home/Favoritos/Carrito)
- Categorías predefinidas y búsqueda mejorada
- UI mejorada con cards visuales y Material Design 3
- Gestión de estado reactivo con StateFlow
- Carga de imágenes optimizada con Coil

## Referencias Externas
- [Google Books API](https://developers.google.com/books/docs/overview)
- [Android Developer Guidelines](https://developer.android.com/guide)
- [Material Design Guidelines](https://material.io/design)

---
**Desarrollador:** Giorgio Interdonato Palacios  
**GitHub:** @DonGeeo87
