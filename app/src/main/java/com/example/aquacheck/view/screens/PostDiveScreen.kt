package com.example.aquacheck.view.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquacheck.model.domain.TelemetryValidationResult
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.ui.theme.aquaColors
import com.example.aquacheck.ui.theme.aquaTextFieldColors
import com.example.aquacheck.viewmodel.PostDiveViewModel

/**
 * Pantalla oficial de Bitácora Post-Inmersión y Registro Telemétrico de Descompresión.
 *
 * Exige el registro y certificación de los parámetros reales de fondo (profundidad, tiempo y velocidades de ascenso/descenso),
 * evaluando en vivo los límites de 24 m/min (descenso) y 9 m/min (ascenso).
 *
 * @param viewModel ViewModel encargado de la lógica y persistencia de la bitácora.
 * @param onNavigateBack Callback para regresar a la vista anterior.
 * @param onFinish Callback invocado cuando la bitácora es guardada y certificada exitosamente.
 * @param isDarkTheme Estado del tema visual actual.
 * @param onToggleTheme Callback para alternar entre Modo Sol y Modo Bodega.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDiveScreen(
    viewModel: PostDiveViewModel,
    onNavigateBack: () -> Unit,
    onFinish: () -> Unit,
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {}
) {
    val plan by viewModel.plan.collectAsState()
    val primaryDiver by viewModel.primaryDiver.collectAsState()
    val depthText by viewModel.depthText.collectAsState()
    val bottomTimeText by viewModel.bottomTimeText.collectAsState()
    val descentSpeedText by viewModel.descentSpeedText.collectAsState()
    val ascentSpeedText by viewModel.ascentSpeedText.collectAsState()
    val observationsText by viewModel.observationsText.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val telemetryEval by viewModel.telemetryEvaluation.collectAsState()

    var showSimDialog by remember { mutableStateOf(false) }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            onFinish()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Bitácora Post-Inmersión",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Auditoría Hiperbárica DIRECTEMAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkTheme) "Modo Sol" else "Modo Bodega",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── 1. Resumen de Faena ──────────────────────────────────────────
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Datos de la Faena #${plan?.id ?: 0} • ${plan?.location ?: "Ubicación en Centro"}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Buzo Asignado: ${primaryDiver?.name ?: "Buzo no asignado"} (RUT: ${primaryDiver?.rut?.ifBlank { "N/A" } ?: "N/A"})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Certificador: ${viewModel.loggedInUser.name} (${viewModel.loggedInUser.role.displayName()})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ── 2. Botón de Importación Telemétrica Census ─────────────────────
            OutlinedButton(
                onClick = { showSimDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Sensors,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "📡 Importar Telemetría Dispositivo Census",
                    fontWeight = FontWeight.Bold
                )
            }

            // ── 3. Banner de Evaluación Telemétrica en Tiempo Real ───────────
            TelemetryEvaluationBanner(evaluation = telemetryEval)

            // ── 4. Formulario de Parámetros de Fondo ─────────────────────────
            val fieldColors = aquaTextFieldColors()

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Lecturas de Profundidad y Descompresión",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = depthText,
                            onValueChange = { viewModel.depthText.value = it },
                            label = { Text("Profundidad Máx (m)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            colors = fieldColors
                        )

                        OutlinedTextField(
                            value = bottomTimeText,
                            onValueChange = { viewModel.bottomTimeText.value = it },
                            label = { Text("Tiempo Fondo (min)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = fieldColors
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                    // Velocidades con límites normativos impresos
                    OutlinedTextField(
                        value = descentSpeedText,
                        onValueChange = { viewModel.descentSpeedText.value = it },
                        label = { Text("Velocidad Descenso (m/min) • Límite: 24 m/min") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = telemetryEval.hasDescentViolation,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )

                    OutlinedTextField(
                        value = ascentSpeedText,
                        onValueChange = { viewModel.ascentSpeedText.value = it },
                        label = { Text("Velocidad Ascenso (m/min) • Límite Crítico: 9 m/min") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = telemetryEval.hasAscentViolation,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )

                    OutlinedTextField(
                        value = observationsText,
                        onValueChange = { viewModel.observationsText.value = it },
                        label = { Text("Observaciones / Novedades en Descompresión") },
                        placeholder = { Text("Condiciones de marea, visibilidad, comportamiento de paradas...") },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )
                }
            }

            // Error de Validación si existe
            errorMessage?.let { error ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⚠️ $error",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── 5. Botón CTA Principal: Guardar y Certificar ─────────────────
            Button(
                onClick = { viewModel.savePostDiveLog(onSuccess = onFinish) },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (telemetryEval.hasAscentViolation) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (telemetryEval.hasAscentViolation) "Registrar con Alerta Crítica Inborrable" else "Firmar y Certificar Bitácora Post-Inmersión",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }

    // Diálogo Selector de Simulación de Telemetría Census
    if (showSimDialog) {
        AlertDialog(
            onDismissRequest = { showSimDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Sensors,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Dispositivo Census #CN-8841",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Seleccione el perfil telemétrico que desea sincronizar para la demostración:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        onClick = {
                            viewModel.importCensusTelemetry(simulateViolation = false)
                            showSimDialog = false
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.aquaColors.successContainer,
                        border = BorderStroke(1.dp, MaterialTheme.aquaColors.success),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "✓ Perfil Conforme (Seguro)",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.aquaColors.onSuccessContainer
                            )
                            Text(
                                text = "Prof: 26.0m • Fondo: 35min • Desc: 18.0 m/min • Asc: 8.2 m/min (< 9 m/min)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.aquaColors.onSuccessContainer
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            viewModel.importCensusTelemetry(simulateViolation = true)
                            showSimDialog = false
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "⚠️ Perfil con Violación de Ascenso (> 9 m/min)",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Prof: 31.5m • Fondo: 45min • Desc: 20.5 m/min • Asc: 14.2 m/min (Dispara Alerta Inborrable)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSimDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

/**
 * Banner informativo del estado de la descompresión.
 */
@Composable
private fun TelemetryEvaluationBanner(evaluation: TelemetryValidationResult) {
    val isSafe = evaluation.isValid

    val containerColor = if (isSafe) MaterialTheme.aquaColors.successContainer else MaterialTheme.colorScheme.errorContainer
    val contentColor = if (isSafe) MaterialTheme.aquaColors.onSuccessContainer else MaterialTheme.colorScheme.onErrorContainer
    val borderColor = if (isSafe) MaterialTheme.aquaColors.success else MaterialTheme.colorScheme.error
    val icon = if (isSafe) Icons.Default.CheckCircle else Icons.Default.Warning

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = borderColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = if (isSafe) "Perfil Descompresivo Conforme (Seguro)" else "ALERTA: Violación de Límites Hiperbáricos",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Spacer(Modifier.height(4.dp))
                if (isSafe) {
                    Text(
                        text = "Velocidades dentro de los rangos seguros (Descenso ≤ 24 m/min, Ascenso ≤ 9 m/min).",
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor
                    )
                } else {
                    evaluation.violations.forEach { violation ->
                        Text(
                            text = "• $violation",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Normativa DIRECTEMAR: Esta infracción generará una alerta inborrable auditada para el Jefe de Centro.",
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor
                    )
                }
            }
        }
    }
}
