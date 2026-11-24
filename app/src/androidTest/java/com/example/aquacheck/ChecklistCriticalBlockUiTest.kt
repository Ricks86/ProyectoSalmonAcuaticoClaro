package com.example.aquacheck

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.example.aquacheck.model.domain.SafetyAnswerInput
import com.example.aquacheck.model.domain.SafetyTrafficLightEngine
import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.CriticalEquipmentType
import com.example.aquacheck.model.local.entities.ImportanceLevel
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.aquaTextFieldColors
import com.example.aquacheck.view.screens.ChecklistCertificationCard
import com.example.aquacheck.view.screens.ChecklistItemCard
import com.example.aquacheck.view.screens.SafetyTrafficLightCard
import com.example.aquacheck.viewmodel.DraftAnswer
import org.junit.Rule
import org.junit.Test

/**
 * Prueba instrumentada de interfaz de usuario (Compose UI Test) para el indicador IE 3.2.1.
 *
 * Verifica que ante la selección del estado "Rechazado" en un equipo crítico:
 * 1. El Semáforo de Seguridad reaccione en tiempo real mostrando la alerta en ROJO ("SEMÁFORO: INMERSIÓN BLOQUEADA").
 * 2. El botón oficial de certificación quede inhabilitado ([assertIsNotEnabled]), impidiendo la autorización del zarpe.
 */
class ChecklistCriticalBlockUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun cuandoEquipoCriticoEsRechazado_muestraAlertaRojaYSemaforoDeshabilitaBotonDeAprobacion() {
        composeTestRule.setContent {
            AquaCheckTheme(darkTheme = true) {
                TestChecklistHarness()
            }
        }

        // 1. Simular la interacción del Supervisor: pulsar chip "Rechazado" en el equipo crítico
        composeTestRule
            .onNodeWithText("Rechazado")
            .performClick()

        // 2. Verificar que se muestre en pantalla el banner de alerta crítica del Semáforo ROJO
        composeTestRule
            .onNodeWithText("SEMÁFORO: INMERSIÓN BLOQUEADA")
            .assertIsDisplayed()

        // 3. Verificar que el botón de certificar faena quede estrictamente deshabilitado
        composeTestRule
            .onNodeWithText("Aprobación Bloqueada (Semáforo Rojo)")
            .performScrollTo()
            .assertIsDisplayed()
            .assertIsNotEnabled()
    }
}

/**
 * Contenedor reactivo de prueba que enlaza el [SafetyTrafficLightEngine] con los componentes UI.
 */
@Composable
private fun TestChecklistHarness() {
    val engine = remember { SafetyTrafficLightEngine() }

    val diver = remember {
        User(
            id = 1,
            name = "Pedro Pablo Gómez",
            role = UserRole.BUZO,
            rut = "17.892.341-2",
            age = 29,
            effortTestValid = true,
            preOccupationalExamValid = true,
            calbucoSchoolScore = 90,
            preventiveSurveyPassed = true
        )
    }

    val criticalItem = remember {
        TemplateItem(
            id = 101,
            templateId = 1,
            questionText = "Presión de maleta de reserva en superficie",
            requiresPhoto = true,
            importanceLevel = ImportanceLevel.CRITICO_BLOQUEANTE,
            equipmentType = CriticalEquipmentType.MALETA_AIRE
        )
    }

    var selectedStatus by remember { mutableStateOf<AnswerStatus?>(null) }
    var observationText by remember { mutableStateOf("") }
    var hasPhoto by remember { mutableStateOf(false) }
    var responsibilityAccepted by remember { mutableStateOf(true) }

    // Evaluación en tiempo real del semáforo
    val answersMap = remember(selectedStatus, hasPhoto, observationText) {
        if (selectedStatus != null) {
            mapOf(
                criticalItem.id to SafetyAnswerInput(
                    itemId = criticalItem.id,
                    status = selectedStatus,
                    hasPhoto = hasPhoto,
                    observation = observationText
                )
            )
        } else emptyMap()
    }

    val evaluation = remember(answersMap) {
        engine.evaluateSafety(
            divers = listOf(diver),
            items = listOf(criticalItem),
            answers = answersMap,
            supervisorName = "Carlos Mendoza"
        )
    }

    val draft = DraftAnswer(
        itemId = criticalItem.id,
        status = selectedStatus,
        observation = observationText
    )

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Banner del semáforo reactivo
        SafetyTrafficLightCard(evaluation = evaluation)

        Spacer(Modifier.height(14.dp))

        // Tarjeta del ítem crítico de seguridad
        ChecklistItemCard(
            index = 1,
            item = criticalItem,
            draft = draft,
            fieldColors = aquaTextFieldColors(),
            planId = 1,
            supervisorName = "Carlos Mendoza",
            onStatusSelect = { selectedStatus = it },
            onObservationChange = { observationText = it },
            onBaselineNotesChange = {},
            onPickPhoto = { hasPhoto = true },
            onTakePhoto = { hasPhoto = true }
        )

        Spacer(Modifier.height(14.dp))

        // Tarjeta de certificación con botón bloqueable
        ChecklistCertificationCard(
            supervisorSignature = "Carlos Mendoza (Supervisor)",
            diverSignature = "Pedro Pablo Gómez (Buzo)",
            responsibilityAccepted = responsibilityAccepted,
            responsibilityError = null,
            supervisorSigError = null,
            diverSigError = null,
            onResponsibilityChange = { responsibilityAccepted = it },
            isBlocked = evaluation.isApprovalBlocked,
            onConfirm = {}
        )
    }
}
