package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import com.example.aquacheck.MainDispatcherRule
import com.example.aquacheck.model.local.dao.ImmersionPlanDao
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.network.ExternalMarineWeatherClient
import com.example.aquacheck.model.network.LiveMarineContext
import com.example.aquacheck.model.repository.AquaCheckRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AquaCheckRepository>(relaxed = true)
    private val immersionPlanDao = mockk<ImmersionPlanDao>(relaxed = true)

    private val supervisor = User(
        id = 1,
        name = "Carlos Mendoza",
        role = UserRole.SUPERVISOR
    )

    private val planned = ImmersionPlan(
        id = 1,
        date = "2026-11-24",
        location = "Centro Melinka - Jaula 101",
        assignedEquipment = "Compresor Bauer + Census",
        workType = "Inspección de Redes",
        immersionLevel = com.example.aquacheck.model.local.entities.ImmersionLevel.INTERMEDIO,
        navyApproved = true,
        durationMinutes = 40,
        tableRecommendations = "DIRECTEMAR",
        templateId = 1,
        status = ImmersionStatus.PLANIFICADA,
        supervisorId = 1
    )

    private val active = planned.copy(id = 2, status = ImmersionStatus.EN_CURSO)
    private val finished = planned.copy(id = 3, status = ImmersionStatus.FINALIZADA)

    @Before
    fun setUp() {
        mockkObject(ExternalMarineWeatherClient)
        coEvery { ExternalMarineWeatherClient.fetchLiveMarineContext() } returns LiveMarineContext(
            temperatureStr = "11.5 °C",
            windSpeedStr = "14 km/h",
            weatherConditionStr = "Despejado",
            waveHeightStr = "0.4 m",
            isLive = true,
            sourceDescription = "Open-Meteo Marine API (Mock)"
        )

        every { repository.immersionPlanDao } returns immersionPlanDao
        every { immersionPlanDao.getAll() } returns flowOf(listOf(planned, active, finished))
        every { immersionPlanDao.getByStatus(ImmersionStatus.PLANIFICADA) } returns flowOf(listOf(planned))
        every { immersionPlanDao.getByStatus(ImmersionStatus.EN_CURSO) } returns flowOf(listOf(active))
        every { immersionPlanDao.getByStatus(ImmersionStatus.FINALIZADA) } returns flowOf(listOf(finished))
    }

    @After
    fun tearDown() {
        unmockkObject(ExternalMarineWeatherClient)
    }

    @Test
    fun `init carga condiciones climaticas en vivo y expone flujos por estado`() = runTest {
        val vm = DashboardViewModel(repository, supervisor)

        val j1 = launch(UnconfinedTestDispatcher(testScheduler)) { vm.allPlans.collect() }
        val j2 = launch(UnconfinedTestDispatcher(testScheduler)) { vm.plannedPlans.collect() }
        val j3 = launch(UnconfinedTestDispatcher(testScheduler)) { vm.activePlans.collect() }
        val j4 = launch(UnconfinedTestDispatcher(testScheduler)) { vm.finishedPlans.collect() }

        assertEquals(UserRole.SUPERVISOR, vm.userRole)
        assertEquals("98.4%", vm.complianceRate)
        assertEquals(14, vm.photoEvidenceCount)
        assertTrue(vm.standbyDiverStatus.isReady)
        assertEquals("Carlos Miranda", vm.standbyDiverStatus.diverName)

        assertEquals(3, vm.allPlans.value.size)
        assertEquals(1, vm.plannedPlans.value.size)
        assertEquals(1, vm.activePlans.value.size)
        assertEquals(1, vm.finishedPlans.value.size)

        val env = vm.environmentalConditions.value
        assertTrue(env.isLive)
        assertEquals("11.5 °C", env.waterTemp)
        assertEquals("14 km/h", env.windSpeed)
        assertEquals("Despejado", env.weatherCondition)
        assertEquals("0.4 m", env.waveHeight)
        assertEquals("Open-Meteo Marine API (Mock)", env.source)

        j1.cancel()
        j2.cancel()
        j3.cancel()
        j4.cancel()
    }

    @Test
    fun `Factory crea DashboardViewModel y falla con clase desconocida`() {
        val factory = DashboardViewModel.Factory(repository, supervisor)
        val created = factory.create(DashboardViewModel::class.java)
        assertEquals(supervisor, created.loggedInUser)

        try {
            factory.create(DummyViewModel::class.java)
            fail("Debió lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Unknown ViewModel class"))
        }
    }

    private class DummyViewModel : ViewModel()
}
