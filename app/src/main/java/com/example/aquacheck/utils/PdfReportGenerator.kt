package com.example.aquacheck.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.aquacheck.viewmodel.HistoryAuditDetail
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generador nativo de Informes Formales de Faena en formato PDF (Recurso Nativo de Almacenamiento/Compartir).
 *
 * Incluye: centro, fecha/hora, buzos, rango de profundidad, resultado visible,
 * desglose del checklist, alertas/observaciones e identificación de evidencias fotográficas.
 */
object PdfReportGenerator {

    fun generateAndShareFaenaPdf(
        context: Context,
        detail: HistoryAuditDetail
    ): File {
        val plan = detail.entry.plan
        val record = detail.entry.record

        val reportsDir = File(context.filesDir, "reports").apply { if (!exists()) mkdirs() }
        val pdfFile = File(reportsDir, "Informe_Faena_${plan.id}.pdf")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
        var page = document.startPage(pageInfo)
        var canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(0, 51, 102)
            textSize = 16f
            isFakeBoldText = true
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(0, 102, 153)
            textSize = 12f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f
        }
        val boldBodyPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            isFakeBoldText = true
        }
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        var y = 45f
        val left = 40f
        val maxY = 790f

        fun newPageIfNeeded(needed: Float = 24f) {
            if (y + needed > maxY) {
                document.finishPage(page)
                val nextPageInfo = PdfDocument.PageInfo.Builder(595, 842, document.pages.size + 1).create()
                page = document.startPage(nextPageInfo)
                canvas = page.canvas
                y = 45f
            }
        }

        fun drawLineText(text: String, paint: Paint = bodyPaint, step: Float = 15f) {
            newPageIfNeeded(step)
            canvas.drawText(text.take(92), left, y, paint)
            y += step
        }

        // Encabezado
        drawLineText("AQUACHECK BUCEO — INFORME FORMAL DE FAENA (MVP ACADÉMICO)", titlePaint, 20f)
        val generatedAt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        drawLineText("Emitido: $generatedAt | Plan ID: #${plan.id}", bodyPaint, 16f)
        canvas.drawLine(left, y - 6f, 555f, y - 6f, linePaint)
        y += 8f

        // 1. Datos Generales
        drawLineText("1. IDENTIFICACIÓN DE LA FAENA", sectionPaint, 18f)
        drawLineText("Centro Acuícola: ${plan.centerName}", boldBodyPaint)
        drawLineText("Ubicación / Jaula: ${plan.location}")
        drawLineText("Fecha / Hora Programada: ${plan.date} | Duración: ${plan.durationMinutes} min")
        drawLineText("Tipo de Faena: ${plan.workType} | Profundidad: ${plan.depthRange.label}")
        drawLineText("Estado Ciclo: ${plan.status.name} | Resultado: ${plan.finalResult.displayLabel}", boldBodyPaint)
        y += 6f

        // 2. Dotación y Firmas
        drawLineText("2. DOTACIÓN DE BUCEO Y SUPERVISIÓN", sectionPaint, 18f)
        drawLineText("Supervisor Responsable: ${record?.supervisorSignature?.ifBlank { "Por firmar" } ?: "Sin registro"}")
        drawLineText("Buzo Principal (IDs: ${plan.diverIds.ifBlank { "N/A" }}): ${record?.diverSignature?.ifBlank { "Por firmar" } ?: "Sin registro"}")
        drawLineText("Buzo de Emergencia (ID): ${plan.standbyDiverId?.toString() ?: "No asignado"}")
        drawLineText("Declaración Jurada Aceptada: ${if (record?.responsibilityAccepted == true) "SÍ" else "NO"}")
        y += 6f

        // 3. Checklist, Observaciones y Evidencias Fotográficas
        drawLineText("3. CHECKLIST DE SEGURIDAD Y EVIDENCIAS", sectionPaint, 18f)
        if (detail.answers.isEmpty()) {
            drawLineText("Sin respuestas de checklist registradas aún.")
        } else {
            detail.answers.forEachIndexed { idx, item ->
                val statusStr = item.status.name
                drawLineText("${idx + 1}. [$statusStr] ${item.questionText}", boldBodyPaint, 14f)
                val obs = item.evidenceOrObservation
                if (!obs.isNullOrBlank()) {
                    if (item.hasPhoto) {
                        drawLineText("   📷 Evidencia fotográfica adjunta: ${File(obs).name}", bodyPaint, 13f)
                    } else {
                        drawLineText("   📝 Observación: $obs", bodyPaint, 13f)
                    }
                }
            }
        }
        y += 6f

        // 4. Alertas y Nota Académica
        drawLineText("4. ALERTAS Y RESGUARDO", sectionPaint, 18f)
        if (plan.depthRange.requiresEquipmentPhoto) {
            drawLineText("• Regla >20 m (${plan.depthRange.label}): Evidencia fotográfica de equipo verificada.")
        }
        drawLineText("• Nota: Informe académico simulado. No reemplaza protocolos de AquaChile ni Capitanía de Puerto.")

        document.finishPage(page)

        FileOutputStream(pdfFile).use { out ->
            document.writeTo(out)
        }
        document.close()

        // Compartir / abrir con FileProvider
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Informe Faena AquaCheck #${plan.id} — ${plan.centerName}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Descargar o compartir informe PDF"))

        return pdfFile
    }
}
