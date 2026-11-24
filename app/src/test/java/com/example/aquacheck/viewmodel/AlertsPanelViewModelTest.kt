package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import com.example.aquacheck.MainDispatcherRule
import com.example.aquacheck.model.local.dao.SafetyAlertDao
import com.example.aquacheck.model.local.entities.SafetyAlert
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.repository.AquaCheckRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AlertsPanelViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AquaCheckRepository>(relaxed = true)
    private val safetyAlertDao = mockk<SafetyAlertDao>(relaxed = true)

    private val chiefUser = User(
        id = 10,
        name = "Roberto Silva",
        role = UserRole.JEFE_DE_CENTRO
    )

    private lateinit var viewModel: AlertsPanelViewModel

    @Before
    fun setUp() {
        every { repository.safetyAlertDao } returns safetyAlertDao
        every { safetyAlertDao.getAll() } returns flowOf(
            listOf(
                SafetyAlert(
                    id = 1,
                    immersionPlanId = 5,
                    alertType = "ASCENSO_RAPIDO",
                    severity = "CRITICA",
                    message = "Velocidad de ascenso 12 m/min excede límite de 9 m/min",
                    responsibleUser = "Dispositivo Census"
                )
            )
        )
        every { safetyAlertDao.observePendingCount() } returns flowOf(1)

        viewModel = AlertsPanelViewModel(repository, chiefUser)
    }

    @Test
    fun `allAlerts y pendingCount exponen flujos de alertas desde DAO`() = runTest {
        val job1 = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.allAlerts.collect() }
        val job2 = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.pendingCount.collect() }

        assertEquals(1, viewModel.allAlerts.value.size)
        assertEquals("ASCENSO_RAPIDO", viewModel.allAlerts.value.first().alertType)
        assertEquals(1, viewModel.pendingCount.value)

        job1.cancel()
        job2.cancel()
    }

    @Test
    fun `markAlertAsReviewed actualiza DAO y emite feedback positivo`() = runTest {
        coEvery { safetyAlertDao.markAsReviewed(1, any(), any()) } returns Unit

        viewModel.markAlertAsReviewed(1)

        coVerify(exactly = 1) {
            safetyAlertDao.markAsReviewed(
                alertId = 1,
                reviewedBy = match { it.contains("Roberto Silva") },
                timestamp = any()
            )
        }
        assertTrue(viewModel.actionFeedback.value!!.contains("Alerta #1 marcada como revisada"))

        viewModel.clearFeedback()
        assertNull(viewModel.actionFeedback.value)
    }

    @Test
    fun `markAlertAsReviewed captura excepcion y emite mensaje de error`() = runTest {
        coEvery { safetyAlertDao.markAsReviewed(99, any(), any()) } throws RuntimeException("DB lock")

        viewModel.markAlertAsReviewed(99)

        assertTrue(viewModel.actionFeedback.value!!.contains("Error al registrar revisión: DB lock"))
    }

    @Test
    fun `Factory crea AlertsPanelViewModel y falla con clase desconocida`() {
        val factory = AlertsPanelViewModel.Factory(repository, chiefUser)
        val created = factory.create(AlertsPanelViewModel::class.java)
        assertEquals(chiefUser, created.loggedInUser)

        try {
            factory.create(DummyViewModel::class.java)
            org.junit.Assert.fail("Debió lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Unknown ViewModel class"))
        }
    }

    private class DummyViewModel : ViewModel()
}
