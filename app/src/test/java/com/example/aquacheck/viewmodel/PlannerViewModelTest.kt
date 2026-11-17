package com.example.aquacheck.viewmodel

import com.example.aquacheck.MainDispatcherRule
import com.example.aquacheck.model.local.dao.ImmersionPlanDao
import com.example.aquacheck.model.local.dao.TemplateDao
import com.example.aquacheck.model.local.dao.UserDao
import com.example.aquacheck.model.local.entities.*
import com.example.aquacheck.model.repository.AquaCheckRepository
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
    }
}
