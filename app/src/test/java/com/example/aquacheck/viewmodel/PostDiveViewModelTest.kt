package com.example.aquacheck.viewmodel

import com.example.aquacheck.MainDispatcherRule
import com.example.aquacheck.model.local.dao.ImmersionPlanDao
import com.example.aquacheck.model.local.dao.PostDiveLogDao
import com.example.aquacheck.model.local.dao.SafetyAlertDao
import com.example.aquacheck.model.local.dao.UserDao
import com.example.aquacheck.model.local.entities.*
import com.example.aquacheck.model.repository.AquaCheckRepository
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Suite de pruebas unitarias para [PostDiveViewModel].
 *
 * Valida la auditoría telemétrica post-inmersión y la generación automática
 * de alertas inborrables ante excesos de velocidad de descenso (> 24 m/min) o ascenso (> 9 m/min).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PostDiveViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AquaCheckRepository>(relaxed = true)
    private val planDao = mockk<ImmersionPlanDao>(relaxed = true)
    private val userDao = mockk<UserDao>(relaxed = true)
    private val postDiveLogDao = mockk<PostDiveLogDao>(relaxed = true)
    private val safetyAlertDao = mockk<SafetyAlertDao>(relaxed = true)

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
        rut = "17.892.341-2"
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
        status = ImmersionStatus.EN_CURSO,
        supervisorId = 1,
        diverIds = "2"
    )

    private lateinit var viewModel: PostDiveViewModel

    @Before
    fun setUp() {
        every { repository.immersionPlanDao } returns planDao
        every { repository.userDao } returns userDao
        every { repository.postDiveLogDao } returns postDiveLogDao
        every { repository.safetyAlertDao } returns safetyAlertDao

        coEvery { planDao.getById(10) } returns testPlan
        coEvery { userDao.getById(2) } returns diverUser
        coEvery { postDiveLogDao.getByPlanId(10) } returns null

        viewModel = PostDiveViewModel(repository, 10, supervisorUser)
    }

    @Test
    fun `cuando parametros telemétricos son conformes el registro se guarda sin alertas`() = runTest {
        viewModel.depthText.value = "25.0"
        viewModel.bottomTimeText.value = "40"
        viewModel.descentSpeedText.value = "18.0" // Seguro (<= 24.0)
        viewModel.ascentSpeedText.value = "7.5"   // Seguro (<= 9.0)

        val logSlot = slot<PostDiveLog>()
        coEvery { postDiveLogDao.insert(capture(logSlot)) } returns 1L

        var callbackCalled = false
        viewModel.savePostDiveLog { callbackCalled = true }

        assertTrue(viewModel.saveSuccess.value)
        assertTrue(callbackCalled)
        assertFalse(logSlot.captured.hasSpeedViolation)
        assertEquals(25.0, logSlot.captured.maxDepthMeters, 0.01)
        assertEquals(7.5, logSlot.captured.maxAscentSpeedMMin, 0.01)

        // Verificar que NO se generó ninguna alerta crítica
        coVerify(exactly = 0) { safetyAlertDao.insert(any()) }
        coVerify(exactly = 1) { planDao.updateStatus(10, ImmersionStatus.FINALIZADA) }
    }

    @Test
    fun `cuando velocidad de ascenso supera 9 m por minuto se genera alerta critica inborrable`() = runTest {
        viewModel.depthText.value = "30.0"
        viewModel.bottomTimeText.value = "45"
        viewModel.descentSpeedText.value = "16.0"
        viewModel.ascentSpeedText.value = "12.8" // Infracción crítica (> 9.0)

        val logSlot = slot<PostDiveLog>()
        val alertSlot = slot<SafetyAlert>()
        coEvery { postDiveLogDao.insert(capture(logSlot)) } returns 1L
        coEvery { safetyAlertDao.insert(capture(alertSlot)) } returns 1L

        viewModel.savePostDiveLog()

        assertTrue(viewModel.saveSuccess.value)
        assertTrue(logSlot.captured.hasSpeedViolation)

        // Verificar inserción obligatoria de la alerta
        coVerify(exactly = 1) { safetyAlertDao.insert(any()) }
        assertEquals("EXCESO_VELOCIDAD_ASCENSO", alertSlot.captured.alertType)
        assertEquals("CRITICA", alertSlot.captured.severity)
        assertTrue(alertSlot.captured.message.contains("12.8 m/min"))
    }

    @Test
    fun `cuando velocidad de descenso supera 24 m por minuto se genera alerta de seguridad`() = runTest {
        viewModel.depthText.value = "35.0"
        viewModel.bottomTimeText.value = "40"
        viewModel.descentSpeedText.value = "26.5" // Infracción (> 24.0)
        viewModel.ascentSpeedText.value = "8.0"   // Seguro

        val alertSlot = slot<SafetyAlert>()
        coEvery { safetyAlertDao.insert(capture(alertSlot)) } returns 1L

        viewModel.savePostDiveLog()

        coVerify(exactly = 1) { safetyAlertDao.insert(any()) }
        assertEquals("EXCESO_VELOCIDAD_DESCENSO", alertSlot.captured.alertType)
        assertEquals("ALTA", alertSlot.captured.severity)
        assertTrue(alertSlot.captured.message.contains("26.5 m/min"))
    }

    @Test
    fun `importCensusTelemetry con simulacion de violacion actualiza campos con exceso de ascenso`() {
        viewModel.importCensusTelemetry(simulateViolation = true)

        assertEquals("DISPOSITIVO_CENSUS", viewModel.dataSourceText.value)
        assertEquals("31.5", viewModel.depthText.value)
        assertEquals("14.2", viewModel.ascentSpeedText.value)
        assertTrue(viewModel.observationsText.value.contains("Dispositivo Census"))
    }

    @Test
    fun `cuando campos telemétricos contienen texto no numerico se notifica error sin guardar`() {
        viewModel.depthText.value = "profundo"
        viewModel.savePostDiveLog()

        assertFalse(viewModel.saveSuccess.value)
        assertNotNull(viewModel.errorMessage.value)
        assertTrue(viewModel.errorMessage.value!!.contains("valores numéricos válidos"))
        coVerify(exactly = 0) { postDiveLogDao.insert(any()) }
    }

    @Test
    fun `importCensusTelemetry sin violacion y telemetryEvaluation reactiva`() = runTest {
        val job = backgroundScope.launch(kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)) {
            viewModel.telemetryEvaluation.collect {}
        }
        viewModel.importCensusTelemetry(simulateViolation = false)

        assertEquals("26.0", viewModel.depthText.value)
        assertEquals("18.0", viewModel.descentSpeedText.value)
        assertEquals("8.2", viewModel.ascentSpeedText.value)
        assertFalse(viewModel.telemetryEvaluation.value.hasAscentViolation)
        assertFalse(viewModel.telemetryEvaluation.value.hasDescentViolation)

        viewModel.ascentSpeedText.value = "12.0"
        assertTrue(viewModel.telemetryEvaluation.value.hasAscentViolation)
        job.cancel()
    }

    @Test
    fun `Factory crea PostDiveViewModel y falla con clase desconocida`() {
        val factory = PostDiveViewModel.Factory(repository, 1, supervisorUser)
        val created = factory.create(PostDiveViewModel::class.java)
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
