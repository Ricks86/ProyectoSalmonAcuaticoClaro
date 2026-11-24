package com.example.aquacheck.viewmodel

import com.example.aquacheck.MainDispatcherRule
import com.example.aquacheck.model.local.dao.ImmersionPlanDao
import com.example.aquacheck.model.local.dao.TemplateDao
import com.example.aquacheck.model.local.dao.UserDao
import com.example.aquacheck.model.local.entities.*
import com.example.aquacheck.model.repository.AquaCheckRepository
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Suite de pruebas unitarias para [PlannerViewModel].
 *
 * Valida todas las ramas lógicas de validación de formulario (`validateForm`)
 * y la persistencia de planes de inmersión en Room.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PlannerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AquaCheckRepository>(relaxed = true)
    private val planDao = mockk<ImmersionPlanDao>(relaxed = true)
    private val templateDao = mockk<TemplateDao>(relaxed = true)
    private val userDao = mockk<UserDao>(relaxed = true)

    private val supervisor = User(1, "Carlos Mendoza", UserRole.SUPERVISOR)
    private val buzo1 = User(2, "Pedro Pablo Gómez", UserRole.BUZO)
    private val buzoStandby = User(3, "Juan Pérez", UserRole.BUZO)
    private val template = Template(1, "Inspección General", "Básico", "Cosecha")

    private lateinit var viewModel: PlannerViewModel

    @Before
    fun setUp() {
        every { repository.immersionPlanDao } returns planDao
        every { repository.templateDao } returns templateDao
        every { repository.userDao } returns userDao

        coEvery { planDao.getAll() } returns flowOf(emptyList())
        coEvery { templateDao.getAll() } returns flowOf(listOf(template))
        coEvery { userDao.getAll() } returns flowOf(listOf(supervisor, buzo1, buzoStandby))

        viewModel = PlannerViewModel(repository)
    }

    @Test
    fun `cuando ubicacion tiene menos de 3 caracteres validateForm retorna false`() {
        viewModel.updateFormState(viewModel.formState.value.copy(location = "J1"))
        val isValid = viewModel.validateForm()

        assertFalse(isValid)
        assertNotNull(viewModel.formState.value.locationError)
        assertTrue(viewModel.formState.value.locationError!!.contains("mínimo 3 caracteres"))
    }

    @Test
    fun `cuando tipo de faena es blanco validateForm retorna false`() {
        viewModel.updateFormState(viewModel.formState.value.copy(
            location = "Jaula 104",
            workType = "   "
        ))
        val isValid = viewModel.validateForm()

        assertFalse(isValid)
        assertNotNull(viewModel.formState.value.workTypeError)
    }

    @Test
    fun `cuando duracion esta fuera del rango 5 a 180 min validateForm retorna false`() {
        viewModel.updateFormState(viewModel.formState.value.copy(
            location = "Jaula 104",
            workType = "Limpieza de mallas",
            duration = "200" // > 180 min
        ))

        val isValid = viewModel.validateForm()

        assertFalse(isValid)
        assertNotNull(viewModel.formState.value.durationError)
        assertTrue(viewModel.formState.value.durationError!!.contains("entre 5 y 180 min"))
    }

    @Test
    fun `cuando no se asigna supervisor o buzo de emergencia validateForm retorna false`() {
        viewModel.updateFormState(viewModel.formState.value.copy(
            location = "Jaula 104",
            workType = "Inspección Pecera",
            duration = "45",
            selectedTpl = template,
            selectedDivers = listOf(buzo1),
            selectedSupervisor = null,
            selectedStandbyDiver = null
        ))

        val isValid = viewModel.validateForm()

        assertFalse(isValid)
        assertNotNull(viewModel.formState.value.supervisorError)
        assertNotNull(viewModel.formState.value.standbyDiverError)
    }

    @Test
    fun `cuando todos los campos cumplen saveNewPlan persiste el plan en Room`() = runTest {
        viewModel.updateFormState(viewModel.formState.value.copy(
            location = "Jaula 104",
            workType = "Inspección de Mallas",
            duration = "60",
            selectedTpl = template,
            selectedSupervisor = supervisor,
            selectedDivers = listOf(buzo1),
            selectedStandbyDiver = buzoStandby,
            selectedDate = "17/11/2026",
            selectedTime = "10:00"
        ))

        coEvery { planDao.insert(any()) } returns 1L

        val result = viewModel.saveNewPlan()

        assertTrue(result)
        assertTrue(viewModel.planSaved.value)
        coVerify(exactly = 1) { planDao.insert(any()) }

        viewModel.onPlanSaveHandled()
        assertFalse(viewModel.planSaved.value)
    }

    @Test
    fun `metodos auxiliares de formState agregan, remueven y actualizan campos`() {
        viewModel.addDiver(buzo1)
        viewModel.addDiver(buzo1) // duplicado no se agrega
        assertEquals(1, viewModel.formState.value.selectedDivers.size)

        viewModel.removeDiver(buzo1.id)
        assertTrue(viewModel.formState.value.selectedDivers.isEmpty())

        viewModel.setSupervisor(supervisor)
        viewModel.setStandbyDiver(buzoStandby)
        viewModel.setSelectedDate("20/11/2026")
        viewModel.setSelectedTime("14:30")

        assertEquals(supervisor, viewModel.formState.value.selectedSupervisor)
        assertEquals(buzoStandby, viewModel.formState.value.selectedStandbyDiver)
        assertEquals("20/11/2026", viewModel.formState.value.selectedDate)
        assertEquals("14:30", viewModel.formState.value.selectedTime)
    }

    @Test
    fun `saveNewPlan con parametros individuales valida dotacion faltante sin guardar`() = runTest {
        viewModel.saveNewPlan(
            location = "Jaula 302",
            workType = "Mantenimiento",
            immersionLevel = ImmersionLevel.BASICO,
            durationMinutes = 40,
            tableRecommendations = "Sin novedades",
            templateId = 1,
            scheduledDateTime = "21/11/2026 09:00"
        )

        assertFalse(viewModel.planSaved.value)
        coVerify(exactly = 0) { planDao.insert(any()) }
    }

    @Test
    fun `validateForm falla sin plantilla o sin buzos asignados`() {
        viewModel.updateFormState(viewModel.formState.value.copy(
            location = "Jaula 104",
            workType = "Inspección",
            duration = "30",
            selectedTpl = null,
            selectedDivers = emptyList()
        ))

        assertFalse(viewModel.validateForm())
        assertNotNull(viewModel.formState.value.templateError)
        assertNotNull(viewModel.formState.value.diversError)
    }

    @Test
    fun `flujos reactivos de PlannerViewModel exponen usuarios, planes y plantillas`() = runTest {
        val j1 = backgroundScope.launch(kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)) { viewModel.templates.collect() }
        val j2 = backgroundScope.launch(kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)) { viewModel.allPlans.collect() }
        val j3 = backgroundScope.launch(kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)) { viewModel.allUsers.collect() }

        assertEquals(1, viewModel.templates.value.size)
        assertTrue(viewModel.allPlans.value.isEmpty())
        assertTrue(viewModel.allUsers.value.isNotEmpty())
        assertTrue(viewModel.selectedDate.value.isNotBlank())
        assertTrue(viewModel.selectedTime.value.isNotBlank())

        j1.cancel(); j2.cancel(); j3.cancel()
    }

    @Test
    fun `Factory crea PlannerViewModel y falla con clase desconocida`() {
        val factory = PlannerViewModel.Factory(repository)
        val created = factory.create(PlannerViewModel::class.java)
        assertNotNull(created)

        try {
            factory.create(DummyViewModel::class.java)
            fail("Debió lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Unknown ViewModel class"))
        }
    }

    private class DummyViewModel : androidx.lifecycle.ViewModel()
}
