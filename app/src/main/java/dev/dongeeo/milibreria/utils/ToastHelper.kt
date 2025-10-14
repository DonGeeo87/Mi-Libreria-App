package dev.dongeeo.milibreria.utils

import android.content.Context
import android.widget.Toast

/**
 * Objeto helper para mostrar notificaciones Toast de forma consistente
 * en toda la aplicación
 */
object ToastHelper {
    
    /**
     * Muestra un mensaje de éxito al usuario
     * @param context Contexto de la aplicación
     * @param message Mensaje a mostrar
     */
    fun showSuccess(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
    
    /**
     * Muestra un mensaje de error al usuario
     * @param context Contexto de la aplicación
     * @param message Mensaje de error a mostrar
     */
    fun showError(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
    
    /**
     * Muestra un mensaje informativo al usuario
     * @param context Contexto de la aplicación
     * @param message Mensaje informativo a mostrar
     */
    fun showInfo(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}


