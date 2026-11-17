package com.example.aquacheck.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Gestor utilitario para el almacenamiento físico y persistencia de evidencias fotográficas en disco local.
 *
 * Resuelve la pérdida de permisos temporales de [Uri] generados por el Photo Picker de Android
 * y asegura que las fotografías capturadas con la cámara persistan de forma inmutable
 * en el directorio privado de la aplicación (`context.filesDir/evidence/`).
 *
 * Cumple con los requerimientos forenses de DIRECTEMAR al estandarizar el nombre del archivo
 * con el identificador de faena, tipo de equipo y marca temporal.
 */
object EvidenceFileManager {

    private const val EVIDENCE_DIR = "evidence"

    /**
     * Obtiene o crea el directorio privado de almacenamiento de evidencias fotográficas.
     */
    fun getEvidenceDirectory(context: Context): File {
        val dir = File(context.filesDir, EVIDENCE_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * Guarda físicamente un [Bitmap] en disco con calidad JPEG del 90%.
     *
     * @param context Contexto de la aplicación.
     * @param bitmap Imagen capturada en memoria.
     * @param planId Identificador de la faena o plan de inmersión.
     * @param equipmentCode Código identificador del equipo inspeccionado (ej. "MALETA_AIRE").
     * @return Ruta absoluta del archivo persistido en disco.
     */
    fun saveBitmapEvidence(
        context: Context,
        bitmap: Bitmap,
        planId: Int,
        equipmentCode: String = "EQUIPO"
    ): String {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.getDefault()).format(Date())
        val fileName = "evidencia_plan_${planId}_${equipmentCode}_$timestamp.jpg"
        val targetFile = File(getEvidenceDirectory(context), fileName)

        FileOutputStream(targetFile).use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            outputStream.flush()
        }

        return targetFile.absolutePath
    }

    /**
     * Copia y persiste físicamente una imagen seleccionada vía [Uri] (Photo Picker)
     * al almacenamiento interno de la app, asegurando persistencia inmutable ante reinicios.
     *
     * @param context Contexto de la aplicación.
     * @param sourceUri URI temporal entregada por el selector nativo.
     * @param planId Identificador de la faena de inmersión.
     * @param equipmentCode Código identificador del equipo.
     * @return Ruta absoluta del archivo persistido en disco, o `null` si falló la copia.
     */
    fun saveUriEvidence(
        context: Context,
        sourceUri: Uri,
        planId: Int,
        equipmentCode: String = "EQUIPO"
    ): String? {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.getDefault()).format(Date())
            val fileName = "evidencia_plan_${planId}_${equipmentCode}_$timestamp.jpg"
            val targetFile = File(getEvidenceDirectory(context), fileName)

            val inputStream: InputStream? = context.contentResolver.openInputStream(sourceUri)
            inputStream?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                    output.flush()
                }
            }
            targetFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Carga un [Bitmap] desde una ruta absoluta persistida en disco.
     *
     * @param filePath Ruta del archivo en el sistema de archivos.
     * @return [Bitmap] decodificado o `null` si no existe o es ilegible.
     */
    fun loadBitmapFromFile(filePath: String): Bitmap? {
        val file = File(filePath)
        return if (file.exists() && file.canRead()) {
            BitmapFactory.decodeFile(file.absolutePath)
        } else {
            null
        }
    }
}
