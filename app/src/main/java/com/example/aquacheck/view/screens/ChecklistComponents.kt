package com.example.aquacheck.view.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.aquacheck.model.domain.TrafficLightColor
import com.example.aquacheck.model.domain.TrafficLightEvaluation
import com.example.aquacheck.model.local.entities.CriticalEquipmentType
import com.example.aquacheck.utils.EvidenceFileManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.ui.theme.aquaColors
import com.example.aquacheck.ui.theme.aquaTextFieldColors
import com.example.aquacheck.viewmodel.DraftAnswer

/**
 * Componentes de interfaz de usuario de soporte para el módulo de Checklist Digital de Seguridad.
 *
 * Desacoplados de [ChecklistScreen.kt] para cumplir con el Principio de Responsabilidad Única (SRP),
 * manteniendo la pantalla principal enfocada en la orquestación del flujo, los launchers multimedia
 * y la persistencia en el ViewModel.
 * Consumen exclusivamente tokens de [MaterialTheme.colorScheme] y [MaterialTheme.aquaColors].
 */

// ─── Encabezado del checklist ─────────────────────────────────────────────────

/**
 * Tarjeta superior que resume los metadatos de la inmersión a chequear.
 */
@Composable
fun ChecklistHeader(plan: ImmersionPlan, title: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        shape    = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text       = title,
                style      = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color      = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text  = "📍 ${plan.location}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text  = "⚙️ ${plan.workType}  ·  ${plan.immersionLevel.displayName()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text  = "⏱ Duración estimada: ${plan.durationMinutes} min",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

// ─── Ítem individual del checklist ────────────────────────────────────────────

/**
 * Tarjeta individual que representa una pregunta de seguridad [TemplateItem].
 * Permite seleccionar el estado (Aprobado, Rechazado, Observación), ingresar justificación
 * técnica obligatoria y adjuntar evidencia nativa (cámara o galería).
 */
@Composable
fun ChecklistItemCard(
    index              : Int,
    item               : TemplateItem,
    draft              : DraftAnswer?,
    fieldColors        : TextFieldColors = aquaTextFieldColors(),
    planId             : Int = 0,
    supervisorName     : String = "Supervisor de Turno",
    onStatusSelect     : (AnswerStatus) -> Unit,
    onObservationChange: (String) -> Unit,
    onBaselineNotesChange: (String) -> Unit = {},
    onPickPhoto        : () -> Unit,
    onTakePhoto        : () -> Unit
) {
    val hasError = draft?.observationError != null

    val borderColor = when {
        hasError                                  -> MaterialTheme.colorScheme.error
        draft?.status == AnswerStatus.APROBADO    -> MaterialTheme.aquaColors.success
        draft?.status == AnswerStatus.RECHAZADO   -> MaterialTheme.colorScheme.error
        draft?.status == AnswerStatus.OBSERVACION -> MaterialTheme.aquaColors.warning
        else                                      -> MaterialTheme.colorScheme.outline
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        border   = BorderStroke(width = 1.dp, color = borderColor),
        colors   = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {

            // Enunciado de la pregunta
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text       = "$index.",
                    style      = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color      = MaterialTheme.colorScheme.primary,
                    modifier   = Modifier.width(24.dp)
                )
                Text(
                    text  = item.questionText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(10.dp))

            // Chips de estado (selección exclusiva - Sin alphas sueltos)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnswerStatus.entries.forEach { status ->
                    val isSelected = draft?.status == status
                    val (label, containerColor, contentColor, chipBorderColor) = when (status) {
                        AnswerStatus.APROBADO -> Quadruple(
                            "Aprobado",
                            MaterialTheme.aquaColors.successContainer,
                            MaterialTheme.aquaColors.onSuccessContainer,
                            MaterialTheme.aquaColors.success
                        )
                        AnswerStatus.RECHAZADO -> Quadruple(
                            "Rechazado",
                            MaterialTheme.colorScheme.errorContainer,
                            MaterialTheme.colorScheme.onErrorContainer,
                            MaterialTheme.colorScheme.error
                        )
                        AnswerStatus.OBSERVACION -> Quadruple(
                            "Observación",
                            MaterialTheme.aquaColors.warningContainer,
                            MaterialTheme.aquaColors.onWarningContainer,
                            MaterialTheme.aquaColors.warning
                        )
                    }

                    FilterChip(
                        selected = isSelected,
                        onClick  = { onStatusSelect(status) },
                        label    = {
                            Text(
                                text       = label,
                                style      = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor   = containerColor,
                            selectedLabelColor       = contentColor,
                            selectedLeadingIconColor = contentColor,
                            containerColor           = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor               = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border   = FilterChipDefaults.filterChipBorder(
                            enabled             = true,
                            selected            = isSelected,
                            borderColor         = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = chipBorderColor
                        )
                    )
                }
            }

            // ── Campo de Observación / Justificación ─────────────────────────
            val requiresJustification = draft?.status == AnswerStatus.RECHAZADO ||
                    draft?.status == AnswerStatus.OBSERVACION ||
                    item.requiresPhoto

            if (requiresJustification || !draft?.observation.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value          = draft?.observation ?: "",
                    onValueChange  = onObservationChange,
                    label          = { Text("Observación o Justificación Técnica") },
                    placeholder    = { Text("Describa el motivo o detalle de la condición observada...") },
                    modifier       = Modifier.fillMaxWidth(),
                    singleLine     = false,
                    maxLines       = 3,
                    isError        = draft?.observationError != null,
                    supportingText = {
                        draft?.observationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    colors         = fieldColors
                )
            }

            // ── Sección de evidencia fotográfica (Recursos Nativos) ───────────
            val hasEvidence = draft?.photoBitmap != null || !draft?.mockImageUri.isNullOrBlank()
            if (item.requiresPhoto || hasEvidence) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(Modifier.height(8.dp))

                if (hasEvidence) {
                    // Indicador visual en successContainer: evidencia capturada y vinculada
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.aquaColors.successContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier          = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector        = Icons.Default.Check,
                                    contentDescription = "Foto adjuntada",
                                    tint               = MaterialTheme.aquaColors.onSuccessContainer,
                                    modifier           = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))

                                if (draft?.photoBitmap != null) {
                                    Image(
                                        bitmap             = draft.photoBitmap.asImageBitmap(),
                                        contentDescription = "Miniatura evidencia cámara",
                                        modifier           = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(6.dp)),
                                        contentScale       = ContentScale.Crop
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text       = "Cámara Nativa (Bitmap)",
                                            style      = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color      = MaterialTheme.aquaColors.onSuccessContainer
                                        )
                                        Text(
                                            text       = draft.mockImageUri ?: "captura_camara.jpg",
                                            style      = MaterialTheme.typography.bodySmall,
                                            color      = MaterialTheme.aquaColors.onSuccessContainer,
                                            maxLines   = 1,
                                            overflow   = TextOverflow.Ellipsis
                                        )
                                    }
                                } else {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text       = "Photo Picker (Galería)",
                                            style      = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color      = MaterialTheme.aquaColors.onSuccessContainer
                                        )
                                        Text(
                                            text       = draft?.mockImageUri ?: "",
                                            style      = MaterialTheme.typography.bodySmall,
                                            color      = MaterialTheme.aquaColors.onSuccessContainer,
                                            maxLines   = 1,
                                            overflow   = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            // Opciones para cambiar o reintentar la evidencia
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    onClick        = onTakePhoto,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text  = "Reintentar Foto",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                TextButton(
                                    onClick        = onPickPhoto,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text  = "Cambiar de Galería",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Botones interactivos para captura nativa de evidencia
                    Column {
                        if (item.requiresPhoto) {
                            Text(
                                text       = "⚠️ Este ítem requiere evidencia fotográfica obligatoria",
                                style      = MaterialTheme.typography.labelSmall,
                                color      = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier              = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick        = onTakePhoto,
                                colors         = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor   = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                shape          = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier       = Modifier.weight(1f)
                            ) {
                                Text("📷  Tomar Foto", style = MaterialTheme.typography.labelSmall)
                            }

                            Button(
                                onClick        = onPickPhoto,
                                colors         = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor   = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape          = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier       = Modifier.weight(1f)
                            ) {
                                Text("🖼️  Galería", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // ── Comparador Visual con Línea Base (Equipos Críticos Sprint 12) ──
            val isCriticalEquipment = item.equipmentType != CriticalEquipmentType.NONE || item.baselineImageUri != null
            if (isCriticalEquipment) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Spacer(Modifier.height(8.dp))

                var isExpanded by remember { mutableStateOf(false) }

                Surface(
                    onClick = { isExpanded = !isExpanded },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Compare,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Comparar con Línea Base (Inspección Previa)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isExpanded) {
                    Spacer(Modifier.height(8.dp))
                    BaselineComparisonCard(
                        item = item,
                        draft = draft,
                        planId = planId,
                        supervisorName = supervisorName,
                        fieldColors = fieldColors,
                        onBaselineNotesChange = onBaselineNotesChange
                    )
                }
            }
        }
    }
}

// ─── Comparador Visual Lado a Lado de Línea Base (Sprint 12) ──────────────────

/**
 * Componente que muestra en formato lado a lado la referencia de línea base técnica
 * frente a la evidencia fotográfica capturada en terreno antes del zarpe.
 */
@Composable
fun BaselineComparisonCard(
    item: TemplateItem,
    draft: DraftAnswer?,
    planId: Int,
    supervisorName: String,
    fieldColors: TextFieldColors,
    onBaselineNotesChange: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val savedBitmap = remember(draft?.mockImageUri) {
        draft?.mockImageUri?.let { path ->
            EvidenceFileManager.loadBitmapFromFile(path)
        }
    }
    val actualBitmap = draft?.photoBitmap ?: savedBitmap

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "🔎 Comparación Técnica de Conformidad (Zarpe)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))

            // Fila lado a lado (2 Columnas)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Columna 1: Referencia Línea Base
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "1. Línea Base (Fábrica)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))

                    EquipmentVectorIllustration(
                        equipmentType = item.equipmentType,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                    )

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = getBaselineSpecs(item.equipmentType),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = androidx.compose.ui.unit.TextUnit(10f, androidx.compose.ui.unit.TextUnitType.Sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Columna 2: Evidencia Actual de Zarpe
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "2. Zarpe Actual",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (actualBitmap != null) MaterialTheme.aquaColors.success else MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(6.dp))

                    if (actualBitmap != null) {
                        Image(
                            bitmap = actualBitmap.asImageBitmap(),
                            contentDescription = "Evidencia en terreno",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Sin foto de zarpe",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    // Metadatos Forenses Impresos
                    Text(
                        text = "Faena: #$planId • Eq: ${item.equipmentType.name.replace("_", " ")}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = androidx.compose.ui.unit.TextUnit(9.5f, androidx.compose.ui.unit.TextUnitType.Sp),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Resp: $supervisorName",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = androidx.compose.ui.unit.TextUnit(9.5f, androidx.compose.ui.unit.TextUnitType.Sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Campo para notas de comparación de línea base
            OutlinedTextField(
                value = draft?.baselineComparisonNotes ?: "",
                onValueChange = onBaselineNotesChange,
                label = { Text("Observaciones / Desviaciones frente a Línea Base") },
                placeholder = { Text("Ej: Desgaste superficial menor en protector; manómetro concuerda con calibración...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLines = 2,
                colors = fieldColors
            )
        }
    }
}

/**
 * Representación técnica vectorial local de un equipo crítico en estado óptimo.
 */
@Composable
fun EquipmentVectorIllustration(
    equipmentType: CriticalEquipmentType,
    modifier: Modifier = Modifier
) {
    val (icon, label, bgColor) = when (equipmentType) {
        CriticalEquipmentType.MALETA_AIRE -> Triple(
            Icons.Default.Air,
            "Maleta Suministro Aire",
            MaterialTheme.colorScheme.secondaryContainer
        )
        CriticalEquipmentType.FILTROS_COMPRESOR -> Triple(
            Icons.Default.Build,
            "Filtros Coalescentes",
            MaterialTheme.colorScheme.secondaryContainer
        )
        CriticalEquipmentType.ALETAS -> Triple(
            Icons.Default.Speed,
            "Aletas y Sujeciones",
            MaterialTheme.colorScheme.secondaryContainer
        )
        CriticalEquipmentType.DISPOSITIVO_CENSUS -> Triple(
            Icons.Default.Speed,
            "Computador Census",
            MaterialTheme.colorScheme.secondaryContainer
        )
        else -> Triple(
            Icons.Default.CheckCircle,
            "Equipo Estándar",
            MaterialTheme.colorScheme.surfaceVariant
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bgColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "✓ ESTADO ÓPTIMO",
                style = MaterialTheme.typography.labelSmall,
                fontSize = androidx.compose.ui.unit.TextUnit(9f, androidx.compose.ui.unit.TextUnitType.Sp),
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.aquaColors.success
            )
        }
    }
}

private fun getBaselineSpecs(equipmentType: CriticalEquipmentType): String = when (equipmentType) {
    CriticalEquipmentType.MALETA_AIRE ->
        "Presión de reserva: 200-220 bar. Manómetros certificados. Sellos O-Ring sin cortes."
    CriticalEquipmentType.FILTROS_COMPRESOR ->
        "Filtro desecante activo. Sin condensación visible. Válvula de alivio operativa."
    CriticalEquipmentType.ALETAS ->
        "Pala de polímero íntegra. Tiras elásticas y hebillas de zafado rápido conformes."
    CriticalEquipmentType.DISPOSITIVO_CENSUS ->
        "Batería > 80%. Registro de 1 muestra/segundo habilitado. Límite de alarma: 9 m/min."
    else ->
        "Equipo verificado conforme a directiva técnica DIRECTEMAR."
}

// ─── Tarjeta de Certificación y Declaración Jurada DIRECTEMAR ─────────────────

/**
 * Tarjeta de certificación digital y declaración jurada obligatoria según DIRECTEMAR.
 */
@Composable
fun ChecklistCertificationCard(
    supervisorSignature    : String,
    diverSignature         : String,
    responsibilityAccepted : Boolean,
    responsibilityError    : String?,
    supervisorSigError     : String?,
    diverSigError          : String?,
    onResponsibilityChange : (Boolean) -> Unit,
    isBlocked              : Boolean = false,
    onConfirm              : () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        border   = if (supervisorSigError != null || diverSigError != null || responsibilityError != null) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.error)
        } else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text       = "✍️ Certificación y Autorización de Faena (DIRECTEMAR)",
                style      = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color      = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text  = "Firma digital automática vinculada a la sesión activa y dotación de buceo asignada:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.height(14.dp))

            // Credencial digital del Supervisor a cargo
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier          = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector        = Icons.Default.CheckCircle,
                        contentDescription = "Firma digital",
                        tint               = MaterialTheme.aquaColors.success,
                        modifier           = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text       = "Supervisor a Cargo (Firma Digital Automática)",
                            style      = MaterialTheme.typography.labelSmall,
                            color      = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text       = supervisorSignature.ifBlank { "Sesión no autenticada" },
                            style      = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color      = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text       = "Identidad certificada mediante cuenta activa en el sistema",
                            style      = MaterialTheme.typography.bodySmall,
                            color      = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Credencial digital de la Dotación de Buzo(s) Asignada
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier          = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector        = Icons.Default.Person,
                        contentDescription = "Dotación de buzos",
                        tint               = MaterialTheme.colorScheme.primary,
                        modifier           = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text       = "Dotación de Buzo(s) Evaluado(s)",
                            style      = MaterialTheme.typography.labelSmall,
                            color      = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text       = diverSignature.ifBlank { "Sin buzos asignados" },
                            style      = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color      = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text       = "Personal asignado registrado en la base de datos de la inmersión",
                            style      = MaterialTheme.typography.bodySmall,
                            color      = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(12.dp))

            // Declaración jurada de responsabilidad del Supervisor
            Row(
                verticalAlignment = Alignment.Top,
                modifier          = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked         = responsibilityAccepted,
                    onCheckedChange = onResponsibilityChange,
                    colors          = CheckboxDefaults.colors(
                        checkedColor   = MaterialTheme.colorScheme.primary,
                        uncheckedColor = if (responsibilityError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text  = "Como Supervisor a cargo acreditado por DIRECTEMAR, declaro bajo fe de juramento que he verificado personalmente cada ítem de seguridad, el equipamiento y las condiciones de acuerdo al Manual de Buceo Seguro, autorizando formalmente la faena.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (responsibilityError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }

            if (responsibilityError != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text     = "⚠️ $responsibilityError",
                    style    = MaterialTheme.typography.labelSmall,
                    color    = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 44.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick  = onConfirm,
                enabled  = !isBlocked,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape    = RoundedCornerShape(10.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor          = if (isBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    disabledContainerColor  = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor    = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Icon(
                    imageVector        = if (isBlocked) Icons.Default.Error else Icons.Default.Check,
                    contentDescription = null,
                    modifier           = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text       = if (isBlocked) "Aprobación Bloqueada (Semáforo Rojo)" else "Aprobar y Certificar Faena",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/** Helper interno para empaquetar cuatro valores en la lógica de estados de FilterChip */
private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private data class TrafficLightStyle(
    val containerColor: androidx.compose.ui.graphics.Color,
    val contentColor: androidx.compose.ui.graphics.Color,
    val borderColor: androidx.compose.ui.graphics.Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val titleText: String,
    val badgeText: String
)

/**
 * Tarjeta interactiva del Semáforo de Seguridad en Faenas de Buceo.
 *
 * Muestra el estado del cálculo automático ([TrafficLightEvaluation]) en tiempo real:
 * - Color de alerta y contenedor semántico (VERDE, AMARILLO, ROJO).
 * - Indicador de bloqueo de certificación.
 * - Auditoría de evaluación (supervisor a cargo y marca temporal).
 * - Desglose de motivos técnicos y médicos que sustentan la decisión.
 *
 * @param evaluation Resultado emitido por el motor de reglas de seguridad.
 * @param modifier Modificador de diseño opcional.
 */
@Composable
fun SafetyTrafficLightCard(
    evaluation: TrafficLightEvaluation,
    modifier: Modifier = Modifier
) {
    val style = when (evaluation.color) {
        TrafficLightColor.VERDE -> TrafficLightStyle(
            containerColor = MaterialTheme.aquaColors.successContainer,
            contentColor = MaterialTheme.aquaColors.onSuccessContainer,
            borderColor = MaterialTheme.aquaColors.success,
            icon = Icons.Default.CheckCircle,
            titleText = "SEMÁFORO: CONDICIÓN SEGURA",
            badgeText = "OPERACIÓN APTA"
        )
        TrafficLightColor.AMARILLO -> TrafficLightStyle(
            containerColor = MaterialTheme.aquaColors.warningContainer,
            contentColor = MaterialTheme.aquaColors.onWarningContainer,
            borderColor = MaterialTheme.aquaColors.warning,
            icon = Icons.Default.Warning,
            titleText = "SEMÁFORO: PRECAUCIÓN PREVENTIVA",
            badgeText = "REQUIERE ATENCIÓN"
        )
        TrafficLightColor.ROJO -> TrafficLightStyle(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            borderColor = MaterialTheme.colorScheme.error,
            icon = Icons.Default.Error,
            titleText = "SEMÁFORO: INMERSIÓN BLOQUEADA",
            badgeText = "CERTIFICACIÓN DENEGADA"
        )
    }

    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val timeFormatted = timeFormat.format(Date(evaluation.evaluatedAtTimestamp))

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, style.borderColor),
        colors = CardDefaults.outlinedCardColors(containerColor = style.containerColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = style.icon,
                        contentDescription = null,
                        tint = style.borderColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = style.titleText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = style.contentColor
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = style.borderColor,
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Text(
                        text = style.badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (evaluation.color == TrafficLightColor.AMARILLO) MaterialTheme.aquaColors.onWarning else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Evaluador: ${evaluation.validatorName} • Auditado: $timeFormatted",
                style = MaterialTheme.typography.labelSmall,
                color = style.contentColor.copy(alpha = 0.85f)
            )

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = style.borderColor.copy(alpha = 0.35f))
            Spacer(Modifier.height(8.dp))

            Text(
                text = "Dictamen del Motor de Seguridad:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = style.contentColor
            )

            Spacer(Modifier.height(4.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                evaluation.reasons.forEach { reason ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = if (evaluation.isApprovalBlocked) "✖ " else "• ",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = style.borderColor
                        )
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = style.contentColor
                        )
                    }
                }
            }
        }
    }
}
