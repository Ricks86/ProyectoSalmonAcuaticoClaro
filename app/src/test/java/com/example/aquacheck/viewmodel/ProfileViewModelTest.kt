package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import com.example.aquacheck.MainDispatcherRule
import com.example.aquacheck.model.local.entities.ProfileCategory
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val diverUser = User(
        id = 2,
        name = "Juan Perez",
        role = UserRole.BUZO
    )

    private val adminUser = User(
        id = 3,
        name = "Ana Morales",
        role = UserRole.PREVENCIONISTA
    )

    @Test
    fun `propiedades de perfil operativo y administrativo se inicializan segun rol`() {
        val operativeVm = ProfileViewModel(diverUser) {}
        assertEquals(UserRole.BUZO, operativeVm.userRole)
        assertEquals(ProfileCategory.OPERATIVE, operativeVm.profileCategory)
        assertEquals("Juan Perez", operativeVm.displayName.value)
        assertEquals("juan.perez@aquachile.cl", operativeVm.simulatedEmail)
        assertTrue(operativeVm.simulatedCenter.contains("Melinka"))
        assertEquals("DIR-MAR-39120-B", operativeVm.maritimeRegistration)
        assertEquals(142, operativeVm.totalLoggedDives)
        assertEquals(4, operativeVm.diverLevels.size)
        assertEquals(3, operativeVm.physicalStatusOptions.size)
        assertTrue(operativeVm.hyperbaricExamValidity.contains("2027"))
        assertTrue(operativeVm.contractStatus.contains("AquaChile"))

        val adminVm = ProfileViewModel(adminUser) {}
        assertEquals(ProfileCategory.ADMINISTRATIVE, adminVm.profileCategory)
        assertEquals(12, adminVm.completedChecklistsCount)
        assertEquals(3, adminVm.activePlansCount)
        assertEquals("98%", adminVm.approvalRate)
    }

    @Test
    fun `acciones de seleccion, guardado y logout actualizan estado correctamente`() = runTest {
        var loggedOut = false
        val vm = ProfileViewModel(diverUser) { loggedOut = true }

        vm.selectDiverLevel("Especialista")
        assertEquals("Especialista", vm.selectedDiverLevel.value)

        vm.selectPhysicalStatus("Regular")
        assertEquals("Regular", vm.selectedPhysicalStatus.value)

        assertFalse(vm.saveSuccess.value)
        vm.saveProfile()
        assertTrue(vm.saveSuccess.value)

        vm.onSaveHandled()
        assertFalse(vm.saveSuccess.value)

        vm.logout()
        assertTrue(loggedOut)
    }

    @Test
    fun `Factory crea ProfileViewModel y falla con clase desconocida`() {
        val factory = ProfileViewModel.Factory(diverUser) {}
        val created = factory.create(ProfileViewModel::class.java)
        assertEquals(diverUser, created.loggedInUser)

        try {
            factory.create(DummyViewModel::class.java)
            fail("Debió lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Unknown ViewModel class"))
        }
    }

    private class DummyViewModel : ViewModel()
}
