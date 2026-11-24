package com.example.aquacheck.viewmodel

import com.example.aquacheck.MainDispatcherRule
import com.example.aquacheck.model.local.dao.*
import com.example.aquacheck.model.local.entities.*
import com.example.aquacheck.model.repository.AquaCheckRepository
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Suite de pruebas unitarias para [ChecklistViewModel].
 *
 * Valida rigurosamente las 4 reglas de negocio obligatorias del checklist,
 * la integración con el Semáforo de Seguridad y el bloqueo de aprobación.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ChecklistViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AquaCheckRepository>(relaxed = true)
    private val planDao = mockk<ImmersionPlanDao>(relaxed = true)
    private val templateItemDao = mockk<TemplateItemDao>(relaxed = true)
    private val userDao = mockk<UserDao>(relaxed = true)
    private val checklistRecordDao = mockk<ChecklistRecordDao>(relaxed = true)
    private val checklistAnswerDao = mockk<ChecklistAnswerDao>(relaxed = true)

    private val supervisorUser = User(
        id = 1,
        name = "Carlos Mendoza",
        role = UserRole.SUPERVISOR,
        email = "carlos.mendoza@aquachile.cl"
    )

    private val diverUser = User(
        id = 2,
        name = "Pedro Pablo Gómez",
        role = UserRole.BUZO,
        rut = "17.892.341-2",
        age = 29,
        effortTestValid = true,
        preOccupationalExamValid = true,
        calbucoSchoolScore = 90,
        preventiveSurveyPassed = true,
        bmi = 24.0
    )

    private val testPlan = ImmersionPlan(
        id = 10,
        date = "2026-11-17",
        location = "Jaula 104",
        assignedEquipment = "Equipo liviano",
        workType = "Inspección de Mallas",
        immersionLevel = ImmersionLevel.INTERMEDIO,
        navyApproved = true,
        durationMinutes = 45,
        tableRecommendations = "DIRECTEMAR",
        templateId = 1,
        status = ImmersionStatus.PLANIFICADA,
        supervisorId = 1,
        diverIds = "2"
    )

    private val criticalItem = TemplateItem(
        id = 101,
        templateId = 1,
        questionText = "Maleta de aire en superficie con presión nominal",
        requiresPhoto = true,
        importanceLevel = ImportanceLevel.CRITICO_BLOQUEANTE,
        equipmentType = CriticalEquipmentType.MALETA_AIRE
    )

    private val standardItem = TemplateItem(
        id = 102,
        templateId = 1,
        questionText = "Linterna de buceo submarino operativa",
        requiresPhoto = false,
        importanceLevel = ImportanceLevel.ALERTA_AMARILLA,
        equipmentType = CriticalEquipmentType.NONE
    )

    private lateinit var viewModel: ChecklistViewModel

    @Before
    fun setUp() {
        every { repository.immersionPlanDao } returns planDao
        every { repository.templateItemDao } returns templateItemDao
        every { repository.userDao } returns userDao
        every { repository.checklistRecordDao } returns checklistRecordDao
        every { repository.checklistAnswerDao } returns checklistAnswerDao

        coEvery { planDao.getById(10) } returns testPlan
        coEvery { templateItemDao.getByTemplateId(1) } returns flowOf(listOf(criticalItem, standardItem))
        coEvery { userDao.getById(2) } returns diverUser
        coEvery { userDao.getAll() } returns flowOf(listOf(supervisorUser, diverUser))

        viewModel = ChecklistViewModel(repository, 10, ChecklistType.PRE, supervisorUser)
    }

    @Test
    fun `cuando hay preguntas sin responder validateChecklist retorna false y reporta error`() {
        val isValid = viewModel.validateChecklist()

        assertFalse(isValid)
        assertNotNull(viewModel.validationErrorMessage.value)
        assertTrue(viewModel.validationErrorMessage.value!!.contains("Debe evaluar todos los ítems"))
    }

    @Test
    fun `cuando item rechazado no tiene justificacion ni foto validateChecklist retorna false`() {
        viewModel.updateAnswer(criticalItem.id, AnswerStatus.RECHAZADO)
        viewModel.updateAnswer(standardItem.id, AnswerStatus.APROBADO)

        val isValid = viewModel.validateChecklist()

        assertFalse(isValid)
        assertTrue(viewModel.validationErrorMessage.value!!.contains("deben incluir una observación escrita o evidencia"))
    }

    @Test
    fun `cuando no se acepta la declaracion de responsabilidad validateChecklist retorna false`() {
        viewModel.updateAnswer(criticalItem.id, AnswerStatus.APROBADO)
        viewModel.setPhotoUri(criticalItem.id, "content://foto_maleta")
        viewModel.updateAnswer(standardItem.id, AnswerStatus.APROBADO)
        viewModel.setResponsibilityAccepted(false)

        val isValid = viewModel.validateChecklist()

        assertFalse(isValid)
        assertTrue(viewModel.validationErrorMessage.value!!.contains("declaración jurada de responsabilidad"))
    }

    @Test
    fun `cuando semaforo esta bloqueado en ROJO confirmChecklist retorna false y no guarda en BD`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.trafficLightEvaluation.collect()
        }
        viewModel.updateAnswer(criticalItem.id, AnswerStatus.RECHAZADO)
        viewModel.setObservation(criticalItem.id, "Manómetro roto")
        viewModel.setPhotoUri(criticalItem.id, "content://foto_defecto")
        viewModel.updateAnswer(standardItem.id, AnswerStatus.APROBADO)
        viewModel.setResponsibilityAccepted(true)

        val result = viewModel.confirmChecklist()

        assertFalse(result)
        assertTrue(viewModel.validationErrorMessage.value!!.contains("CERTIFICACIÓN BLOQUEADA"))
        coVerify(exactly = 0) { checklistRecordDao.insert(any()) }
    }

    @Test
    fun `cuando todos los parametros cumplen y semaforo es VERDE confirmChecklist persiste en BD`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.trafficLightEvaluation.collect()
        }
        viewModel.updateAnswer(criticalItem.id, AnswerStatus.APROBADO)
        viewModel.setPhotoUri(criticalItem.id, "content://foto_ok")
        viewModel.updateAnswer(standardItem.id, AnswerStatus.APROBADO)
        viewModel.setResponsibilityAccepted(true)

        coEvery { checklistRecordDao.insert(any()) } returns 100L
        coEvery { checklistAnswerDao.insertAll(any()) } just Runs
        coEvery { planDao.updateStatus(10, ImmersionStatus.EN_CURSO) } just Runs

        val result = viewModel.confirmChecklist()

        assertTrue(result)
        coVerify(exactly = 1) { checklistRecordDao.insert(any()) }
        coVerify(exactly = 1) { checklistAnswerDao.insertAll(any()) }

        viewModel.onConfirmHandled()
        assertFalse(viewModel.checklistConfirmed.value)
    }

    @Test
    fun `setBaselineComparisonNotes, setSignatures y clearValidationErrorMessage actualizan estado`() {
        viewModel.setBaselineComparisonNotes(criticalItem.id, "Sin desgaste vs línea base")
        assertEquals("Sin desgaste vs línea base", viewModel.answers.value[criticalItem.id]?.baselineComparisonNotes)

        viewModel.setSupervisorSignature("Supervisor Firma")
        viewModel.setDiverSignature("Buzo Firma")
        assertEquals("Supervisor Firma", viewModel.supervisorSignature.value)
        assertEquals("Buzo Firma", viewModel.diverSignature.value)

        viewModel.validateChecklist()
        assertNotNull(viewModel.validationErrorMessage.value)
        viewModel.clearValidationErrorMessage()
        assertNull(viewModel.validationErrorMessage.value)
    }

    @Test
    fun `validateChecklist bloquea cuando falta evidencia obligatoria o firmas`() {
        // Caso 1: falta evidencia en item con requiresPhoto = true
        viewModel.updateAnswer(criticalItem.id, AnswerStatus.APROBADO)
        viewModel.updateAnswer(standardItem.id, AnswerStatus.APROBADO)
        assertFalse(viewModel.validateChecklist())
        assertNotNull(viewModel.answers.value[criticalItem.id]?.observationError)

        // Caso 2: falta firma de supervisor
        viewModel.setPhotoUri(criticalItem.id, "content://foto_ok")
        viewModel.setSupervisorSignature("")
        assertFalse(viewModel.validateChecklist())
        assertNotNull(viewModel.supervisorSignatureError.value)

        // Caso 3: falta firma de buzo
        viewModel.setSupervisorSignature("Carlos")
        viewModel.setDiverSignature("")
        assertFalse(viewModel.validateChecklist())
        assertNotNull(viewModel.diverSignatureError.value)
    }

    @Test
    fun `setPhotoBitmap registra bitmap y ruta persistida opcional`() {
        val mockBitmap = mockk<android.graphics.Bitmap>(relaxed = true)
        viewModel.setPhotoBitmap(criticalItem.id, mockBitmap, null)
        assertEquals(mockBitmap, viewModel.answers.value[criticalItem.id]?.photoBitmap)
        assertTrue(viewModel.answers.value[criticalItem.id]?.mockImageUri?.startsWith("camera_capture_") == true)

        viewModel.setPhotoBitmap(criticalItem.id, mockBitmap, "/storage/evidencia.jpg")
        assertEquals("/storage/evidencia.jpg", viewModel.answers.value[criticalItem.id]?.mockImageUri)
    }

    @Test
    fun `cuando plan tiene diverIds vacio usa defaultDiverId y permite setObservation`() = runTest {
        val planSinBuzos = testPlan.copy(diverIds = "")
        coEvery { planDao.getById(10) } returns planSinBuzos
        coEvery { userDao.getById(1) } returns diverUser

        val vm = ChecklistViewModel(repository, 10, ChecklistType.PRE, supervisorUser, defaultDiverId = 1)
        assertEquals(1, vm.assignedDivers.value.size)
        assertTrue(vm.diverSignature.value.contains(diverUser.name))

        vm.setObservation(standardItem.id, "Observación menor")
        assertEquals("Observación menor", vm.answers.value[standardItem.id]?.observation)
    }

    @Test
    fun `Factory crea ChecklistViewModel y falla con clase desconocida`() {
        val factory = ChecklistViewModel.Factory(repository, 10, ChecklistType.PRE, supervisorUser)
        val created = factory.create(ChecklistViewModel::class.java)
        assertEquals(supervisorUser, created.loggedInUser)

        try {
            factory.create(DummyViewModel::class.java)
            org.junit.Assert.fail("Debió lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Unknown ViewModel class"))
        }
    }

    private class DummyViewModel : androidx.lifecycle.ViewModel()
}
