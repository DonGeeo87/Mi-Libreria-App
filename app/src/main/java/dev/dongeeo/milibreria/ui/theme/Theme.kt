package dev.dongeeo.milibreria.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Esquema de colores para el tema claro
 * Usamos los colores de la marca de la librería
 */
private val LightColorScheme = lightColorScheme(
    primary = LibreriaBrown,                   // Color primario (café biblioteca)
    onPrimary = TextOnPrimary,                 // Texto sobre color primario
    primaryContainer = LibreriaLightBrown,     // Contenedor primario (café claro)
    onPrimaryContainer = TextPrimary,          // Texto sobre contenedor primario
    
    secondary = LibreriaGold,                  // Color secundario (dorado acentos)
    onSecondary = LibreriaDarkBrown,           // Texto sobre color secundario
    secondaryContainer = LibreriaCream,        // Contenedor secundario (crema)
    onSecondaryContainer = TextPrimary,        // Texto sobre contenedor secundario
    
    tertiary = CartAccent,                     // Color terciario (naranja del carrito)
    onTertiary = TextOnPrimary,                // Texto sobre color terciario
    
    background = BackgroundLight,              // Fondo principal
    onBackground = TextPrimary,                // Texto sobre fondo
    
    surface = SurfaceLight,                    // Superficie (tarjetas, etc.)
    onSurface = TextPrimary,                   // Texto sobre superficie
    
    surfaceVariant = Border,                   // Variante de superficie (bordes)
    onSurfaceVariant = TextSecondary,          // Texto sobre variante de superficie
    
    error = Error,                             // Color de error
    onError = TextOnPrimary,                   // Texto sobre error
    
    outline = Border,                          // Contornos
    outlineVariant = Border                    // Contornos variantes
)

/**
 * Esquema de colores para el tema oscuro
 * Versión oscura de los colores de la marca
 */
private val DarkColorScheme = darkColorScheme(
    primary = LibreriaLightBrown,              // Color primario (café claro)
    onPrimary = TextPrimary,                   // Texto sobre color primario
    primaryContainer = LibreriaDarkBrown,      // Contenedor primario (café oscuro)
    onPrimaryContainer = TextOnPrimary,        // Texto sobre contenedor primario
    
    secondary = LibreriaGold,                  // Color secundario (dorado)
    onSecondary = TextPrimary,                 // Texto sobre color secundario
    secondaryContainer = LibreriaBrownDark,    // Contenedor secundario (café oscuro)
    onSecondaryContainer = TextOnPrimary,      // Texto sobre contenedor secundario
    
    tertiary = CartAccent,                     // Color terciario (naranja del carrito)
    onTertiary = TextPrimary,                  // Texto sobre color terciario
    
    background = BackgroundDark,               // Fondo principal
    onBackground = TextOnPrimary,              // Texto sobre fondo
    
    surface = SurfaceDark,                     // Superficie (tarjetas, etc.)
    onSurface = TextOnPrimary,                 // Texto sobre superficie
    
    surfaceVariant = Border,                   // Variante de superficie (bordes)
    onSurfaceVariant = TextSecondary,          // Texto sobre variante de superficie
    
    error = Error,                             // Color de error
    onError = TextOnPrimary,                   // Texto sobre error
    
    outline = Border,                          // Contornos
    outlineVariant = Border                    // Contornos variantes
)

/**
 * Función principal del tema de la aplicación
 * 
 * @param darkTheme Si debe usar tema oscuro (por defecto sigue el sistema)
 * @param dynamicColor Si debe usar colores dinámicos de Android 12+ (por defecto false para mantener marca)
 * @param content Contenido de la aplicación
 */
@Composable
fun MiLibreriaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Deshabilitamos dynamic color para mantener nuestra identidad de marca
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}