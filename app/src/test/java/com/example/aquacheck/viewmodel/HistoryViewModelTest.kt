package com.example.aquacheck.viewmodel

import com.example.aquacheck.MainDispatcherRule
import com.example.aquacheck.model.local.dao.ChecklistRecordDao
import com.example.aquacheck.model.local.dao.ImmersionPlanDao
import com.example.aquacheck.model.local.entities.*
import com.example.aquacheck.model.repository.AquaCheckRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Suite de pruebas unitarias para [HistoryViewModel].
 *
 * Valida el filtrado reactivo del operador `combine` (búsqueda y estado)
 * y el control de acceso basado en roles (RBAC).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AquaCheckRepository>(relaxed = true)
    private val planDao = mockk<ImmersionPlanDao>(relaxed = true)
    private val recordDao = mockk<ChecklistRecordDao>(relaxed = true)

    private val supervisor = User(1, "Carlos Mendoza", UserRole.SUPERVISOR)
    private val buzo = User(2, "Pedro Pablo Gómez", UserRole.BUZO)

    private val plan1 = ImmersionPlan(
        id = 1,
        date = "2026-11-17",
        location = "Jaula 104 - Seno Skyring",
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

    private val plan2 = ImmersionPlan(
        id = 2,
        date = "2026-11-16",
        location = "Jaula 201 - Seno de Reloncaví",
        assignedEquipment = "Compresor",
        workType = "Limpieza de Loínas",
        immersionLevel = ImmersionLevel.BASICO,
        navyApproved = true,
        durationMinutes = 30,
        tableRecommendations = "DIRECTEMAR",
        templateId = 1,
        status = ImmersionStatus.FINALIZADA,
        supervisorId = 1,
        diverIds = "5" // Otro buzo asignado
    )

    @Before
    fun setUp() {
        every { repository.immersionPlanDao } returns planDao
        every { repository.checklistRecordDao } returns recordDao

        coEvery { planDao.getAll() } returns flowOf(listOf(plan1, plan2))
        coEvery { recordDao.getAll() } returns flowOf(emptyList())
    }

    @Test
    fun `cuando rol es SUPERVISOR se listan todas las inmersiones del centro`() = runTest {
        val viewModel = HistoryViewModel(repository, supervisor)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.entries.collect()
        }

        val entries = viewModel.entries.value
        assertEquals(2, entries.size)
    }

    @Test
    fun `cuando rol es BUZO solo se listan faenas donde este asignado`() = runTest {
        val viewModel = HistoryViewModel(repository, buzo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.entries.collect()
        }

        val entries = viewModel.entries.value
        assertEquals(1, entries.size)
        assertEquals("Jaula 104 - Seno Skyring", entries.first().plan.location)
    }

    @Test
    fun `cuando se aplica texto de busqueda se filtran reactivamente las faenas`() = runTest {
        val viewModel = HistoryViewModel(repository, supervisor)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.entries.collect()
        }

        viewModel.onSearchQueryChange("Loínas")

        val entries = viewModel.entries.value
        assertEquals(1, entries.size)
        assertTrue(entries.first().plan.workType.contains("Loínas"))
    }

    @Test
    fun `cuando se filtra por estado FINALIZADA solo se muestran faenas concluidas`() = runTest {
        val viewModel = HistoryViewModel(repository, supervisor)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.entries.collect()
        }

        viewModel.onStatusFilterChange(ImmersionStatus.FINALIZADA)

        val entries = viewModel.entries.value
        assertEquals(1, entries.size)
        assertEquals(ImmersionStatus.FINALIZADA, entries.first().plan.status)
    }
}
