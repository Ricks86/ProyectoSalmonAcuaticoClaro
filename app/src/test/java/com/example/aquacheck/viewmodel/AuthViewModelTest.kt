package com.example.aquacheck.viewmodel

import com.example.aquacheck.MainDispatcherRule
import com.example.aquacheck.data.preferences.SessionPreferences
import com.example.aquacheck.data.preferences.UserSession
import com.example.aquacheck.model.local.dao.UserDao
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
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
 * Suite de pruebas unitarias para [AuthViewModel].
 *
 * Valida el flujo completo de autenticación de usuarios, persistencia en DataStore
 * y restauración automática de sesión en alta mar.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AquaCheckRepository>(relaxed = true)
    private val userDao = mockk<UserDao>(relaxed = true)
    private val sessionPreferences = mockk<SessionPreferences>(relaxed = true)

    private val testSupervisor = User(
        id = 1,
        name = "Carlos Mendoza",
        role = UserRole.SUPERVISOR,
        email = "carlos.mendoza@aquachile.cl",
        password = "password123"
    )

    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        every { repository.userDao } returns userDao
        every { userDao.getAll() } returns flowOf(listOf(testSupervisor))
        every { sessionPreferences.userSession } returns flowOf(null)

        viewModel = AuthViewModel(repository, sessionPreferences)
    }

    @Test
    fun `loginWithCredentials con campos vacios reporta error inmediato sin consultar BD`() {
        viewModel.loginWithCredentials("", "")

        assertEquals("Por favor ingrese correo electrónico y contraseña.", viewModel.loginError.value)
        assertNull(viewModel.loggedInUser.value)
        coVerify(exactly = 0) { userDao.authenticate(any(), any()) }
    }

    @Test
    fun `loginWithCredentials con credenciales validas autentica, persiste sesion e invoca callback`() = runTest {
        coEvery { userDao.authenticate("carlos.mendoza@aquachile.cl", "password123") } returns testSupervisor
        var successCalled = false

        viewModel.loginWithCredentials("carlos.mendoza@aquachile.cl", "password123") {
            successCalled = true
        }

        assertTrue(successCalled)
        assertEquals(testSupervisor, viewModel.loggedInUser.value)
        assertNull(viewModel.loginError.value)
        coVerify(exactly = 1) { sessionPreferences.saveUserSession(testSupervisor) }
    }

    @Test
    fun `loginWithCredentials con credenciales invalidas reporta error de autenticacion`() = runTest {
        coEvery { userDao.authenticate("carlos.mendoza@aquachile.cl", "wrongpass") } returns null
        var successCalled = false

        viewModel.loginWithCredentials("carlos.mendoza@aquachile.cl", "wrongpass") {
            successCalled = true
        }

        assertFalse(successCalled)
        assertNull(viewModel.loggedInUser.value)
        assertTrue(viewModel.loginError.value!!.contains("Credenciales incorrectas"))
        coVerify(exactly = 0) { sessionPreferences.saveUserSession(any()) }

        viewModel.clearError()
        assertNull(viewModel.loginError.value)
    }

    @Test
    fun `loginWithCredentials ante excepcion de BD muestra error controlado`() = runTest {
        coEvery { userDao.authenticate(any(), any()) } throws RuntimeException("DB error")

        viewModel.loginWithCredentials("carlos.mendoza@aquachile.cl", "pass")

        assertTrue(viewModel.loginError.value!!.contains("Error al autenticar: DB error"))
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `logout remueve usuario en memoria y limpia sesion en DataStore`() = runTest {
        viewModel.login(testSupervisor)
        assertEquals(testSupervisor, viewModel.loggedInUser.value)

        viewModel.logout()

        assertNull(viewModel.loggedInUser.value)
        assertNull(viewModel.loginError.value)
        coVerify(exactly = 1) { sessionPreferences.clearSession() }
    }

    @Test
    fun `restauracion automatica de sesion persistida en init inicializa loggedInUser`() = runTest {
        val savedSession = UserSession(1, "Carlos Mendoza", UserRole.SUPERVISOR, "carlos.mendoza@aquachile.cl")
        every { sessionPreferences.userSession } returns flowOf(savedSession)
        coEvery { userDao.getById(1) } returns testSupervisor

        val restoredViewModel = AuthViewModel(repository, sessionPreferences)

        assertEquals(testSupervisor, restoredViewModel.loggedInUser.value)
        assertTrue(restoredViewModel.isSessionRestored.value)
    }

    @Test
    fun `Factory crea AuthViewModel y falla con clase desconocida`() {
        val factory = AuthViewModel.Factory(repository, sessionPreferences)
        val created = factory.create(AuthViewModel::class.java)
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
