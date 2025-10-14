# 📚 Mi Librería

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/kotlin-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![API Level](https://img.shields.io/badge/API-21%2B-brightgreen?style=for-the-badge)

Una aplicación moderna de Android para explorar y gestionar libros utilizando la API de Google Books, desarrollada con Jetpack Compose y siguiendo las mejores prácticas de Android.

## ✨ Características Principales

- 🔍 **Búsqueda Inteligente**: Encuentra libros por título, autor o categoría
- 📖 **Detalles Completos**: Información detallada de cada libro con portada
- ❤️ **Sistema de Favoritos**: Guarda tus libros preferidos localmente
- 🛒 **Carrito de Compras**: Gestiona libros para comprar después
- 🎨 **Diseño Moderno**: Interfaz intuitiva con Material Design 3
- 📱 **Navegación Fluida**: Bottom navigation entre Home/Favoritos/Carrito

## 📸 Capturas de Pantalla

| Home Screen | Detalles del Libro | Favoritos |
|-------------|-------------------|-----------|
| ![Home](https://res.cloudinary.com/dr6znho9h/image/upload/v1760484304/Captura_Mi_Libreria_v1_1_dgvqey.jpg) | ![Detalles](https://res.cloudinary.com/dr6znho9h/image/upload/v1760484304/Captura_Mi_Libreria_v1_3_vdyztc.jpg) | ![Favoritos](https://res.cloudinary.com/dr6znho9h/image/upload/v1760484304/Captura_Mi_Libreria_v1_2_ixureu.jpg) |

| Carrito | Búsqueda | Android Studio |
|---------|----------|----------------|
| ![Carrito](https://res.cloudinary.com/dr6znho9h/image/upload/v1760484304/Captura_Mi_Libreria_v1_4_xwd71c.jpg) | ![Búsqueda](https://res.cloudinary.com/dr6znho9h/image/upload/v1760484304/Captura_Mi_Libreria_v1_5_gwtjks.jpg) | ![Android Studio](https://res.cloudinary.com/dr6znho9h/image/upload/v1760484304/Android_Studio_Emulador_zntdfb.png) |

## 🛠️ Tech Stack

| Frontend | Backend | Arquitectura |
|----------|---------|--------------|
| Jetpack Compose | Retrofit 2 | MVVM Pattern |
| Material Design 3 | Google Books API | Repository Pattern |
| Coil (Imágenes) | Gson | Navigation Component |
| StateFlow | SharedPreferences | ViewModel |

## 📥 Descarga Directa

### APK Lista para Instalar
**[⬇️ Descargar MiLibreria-v1.0.apk](releases/v1.0/MiLibreria-v1.0.apk)**

- ✅ **APK firmada** y lista para instalar
- 📱 **Compatible** con Android 5.0+
- 📋 **Instrucciones** en [releases/v1.0/README.md](releases/v1.0/README.md)

## 🚀 Desarrollo

```bash
# 1. Clona el repositorio
git clone https://github.com/DonGeeo87/Mi-Libreria-App.git
cd Mi-Libreria-App

# 2. Abre en Android Studio
# File → Open → Selecciona la carpeta del proyecto

# 3. Sincroniza dependencias
# Android Studio lo hará automáticamente

# 4. Ejecuta la aplicación
# Conecta dispositivo o inicia emulador → Click Run (▶️)
```

### Requisitos
- Android Studio Hedgehog (2023.1.1) o superior
- Android SDK 21+ (Android 5.0+)
- Kotlin 1.9.0+

## 🏗️ Arquitectura

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   UI Layer      │    │  ViewModel      │    │  Repository     │
│                 │    │                 │    │                 │
│ Jetpack Compose │◄──►│ StateFlow       │◄──►│ Google Books    │
│ Material Design │    │ MVVM Pattern    │    │ API + Local     │
│ Navigation      │    │                 │    │ Storage         │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## 📁 Estructura del Proyecto

```
app/src/main/java/dev/dongeeo/milibreria/
├── MainActivity.kt                    # Host principal
├── ui/
│   ├── screens/                       # Pantallas principales
│   │   ├── HomeScreen.kt             # Lista de libros
│   │   ├── BookDetailScreen.kt       # Detalles del libro
│   │   ├── FavoritesScreen.kt        # Libros favoritos
│   │   └── CartScreen.kt             # Carrito de compras
│   ├── components/                    # Componentes reutilizables
│   │   ├── BookCard.kt               # Tarjeta de libro
│   │   └── BottomNavigationBar.kt    # Navegación inferior
│   └── theme/                        # Tema y colores
│       ├── Color.kt                  # Colores de marca
│       └── Theme.kt                  # Material Design 3
├── viewmodel/                        # ViewModels
│   ├── GoogleBooksViewModel.kt       # Estado de libros
│   ├── FavoritesViewModel.kt         # Gestión de favoritos
│   └── CartViewModel.kt              # Estado del carrito
├── model/                           # Modelos de datos
│   └── BookGoogleBooks.kt           # Modelo de libro
├── repository/                      # Capa de datos
│   └── GoogleBooksRepository.kt     # Repositorio de API
└── service/                         # Servicios
    └── GoogleBooksService.kt        # Cliente HTTP
```

## 🎨 Colores de la Marca

- **Azul Principal**: `#009fe3` - Color primario
- **Morado Secundario**: `#312783` - Color secundario
- **Material Design 3**: Sistema de diseño completo

## 🔧 Funcionalidades Técnicas

- **Gestión de Estado**: StateFlow para estados reactivos
- **Persistencia**: SharedPreferences para favoritos y carrito
- **Networking**: Retrofit con manejo de errores robusto
- **Imágenes**: Coil con cache automático y placeholders
- **Navegación**: Navigation Component con argumentos type-safe

## 📊 API de Google Books

La aplicación utiliza la API oficial de Google Books:

- **Endpoint**: `https://www.googleapis.com/books/v1/volumes`
- **Documentación**: [Google Books API](https://developers.google.com/books/docs/overview)
- **Límites**: 1000 requests/día (suficiente para desarrollo)
- **Datos**: Títulos, autores, descripciones, portadas, enlaces de compra

## 🚀 Mejoras Futuras

- [ ] Sistema de reseñas y calificaciones
- [ ] Recomendaciones basadas en IA
- [ ] Modo offline con Room Database
- [ ] Notificaciones push
- [ ] Compartir libros en redes sociales

## 👨‍💻 Desarrollador

**Giorgio Interdonato Palacios**
- GitHub: [@DonGeeo87](https://github.com/DonGeeo87)
- LinkedIn: [Giorgio Interdonato](https://linkedin.com/in/giorgio-interdonato)

---

**Desarrollado con ❤️ para el Bootcamp de Desarrollo de Aplicaciones Android**

*Esta aplicación demuestra el uso de tecnologías modernas de Android para crear una experiencia de usuario excepcional en la exploración de libros.*