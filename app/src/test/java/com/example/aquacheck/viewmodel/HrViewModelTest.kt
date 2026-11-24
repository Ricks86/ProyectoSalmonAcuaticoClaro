package com.example.aquacheck.viewmodel

import com.example.aquacheck.MainDispatcherRule
import com.example.aquacheck.model.local.dao.TemplateDao
import com.example.aquacheck.model.local.dao.TemplateItemDao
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
 * Suite de pruebas unitarias para [HrViewModel].
 *
 * Valida la creación y edición de parámetros dinámicos con criticidad [ImportanceLevel]
 * y la actualización de antecedentes médicos/operativos de buzos para el Semáforo de Seguridad.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HrViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AquaCheckRepository>(relaxed = true)
    private val templateDao = mockk<TemplateDao>(relaxed = true)
    private val templateItemDao = mockk<TemplateItemDao>(relaxed = true)
    private val userDao = mockk<UserDao>(relaxed = true)

    private val testDiver = User(
        id = 2,
        name = "Pedro Pablo Gómez",
        role = UserRole.BUZO,
        rut = "17.892.341-2",
        age = 30,
        effortTestValid = true,
        preOccupationalExamValid = true,
        calbucoSchoolScore = 90
    )

    private lateinit var viewModel: HrViewModel

    @Before
    fun setUp() {
        every { repository.templateDao } returns templateDao
        every { repository.templateItemDao } returns templateItemDao
        every { repository.userDao } returns userDao

        every { templateDao.getAll() } returns flowOf(emptyList())
        every { templateItemDao.getAll() } returns flowOf(emptyList())
        every { userDao.getDivers() } returns flowOf(listOf(testDiver))

        viewModel = HrViewModel(repository)
    }

    @Test
    fun `createTemplateItem con descripcion vacia reporta error sin persistir en DAO`() {
        viewModel.createTemplateItem(
            templateId = 1,
            description = "   ",
            importanceLevel = ImportanceLevel.CRITICO_BLOQUEANTE,
            requiresObservation = true,
            requiresPhoto = true,
            equipmentType = CriticalEquipmentType.MALETA_AIRE
        )

        assertEquals("La descripción del parámetro no puede estar vacía.", viewModel.actionFeedback.value)
        coVerify(exactly = 0) { templateItemDao.insert(any()) }
    }

    @Test
    fun `createTemplateItem con datos validos persiste en DAO y emite feedback de exito`() = runTest {
        coEvery { templateItemDao.insert(any()) } just Runs

        viewModel.createTemplateItem(
            templateId = 1,
            description = "Presión de primera etapa dentro de rango (140-160 psi)",
            importanceLevel = ImportanceLevel.CRITICO_BLOQUEANTE,
            requiresObservation = false,
            requiresPhoto = true,
            equipmentType = CriticalEquipmentType.MALETA_AIRE
        )

        assertTrue(viewModel.actionFeedback.value!!.contains("Presión de primera etapa"))
        coVerify(exactly = 1) {
            templateItemDao.insert(match {
                it.templateId == 1 &&
                        it.importanceLevel == ImportanceLevel.CRITICO_BLOQUEANTE &&
                        it.equipmentType == CriticalEquipmentType.MALETA_AIRE
            })
        }
    }

    @Test
    fun `deleteTemplateItem invoca DAO y actualiza feedback`() = runTest {
        val itemToDelete = TemplateItem(
            id = 50,
            templateId = 1,
            questionText = "Parámetro a eliminar",
            importanceLevel = ImportanceLevel.INFORMATIVO,
            equipmentType = CriticalEquipmentType.NONE
        )
        coEvery { templateItemDao.delete(itemToDelete) } just Runs

        viewModel.deleteTemplateItem(itemToDelete)

        assertEquals("Parámetro eliminado correctamente.", viewModel.actionFeedback.value)
        coVerify(exactly = 1) { templateItemDao.delete(itemToDelete) }
    }

    @Test
    fun `updateDiverProfile persiste cambios medicos en DAO y emite feedback`() = runTest {
        val updatedDiver = testDiver.copy(age = 46, effortTestValid = false)
        coEvery { userDao.update(updatedDiver) } just Runs

        viewModel.updateDiverProfile(updatedDiver)

        assertTrue(viewModel.actionFeedback.value!!.contains("Pedro Pablo Gómez"))
        coVerify(exactly = 1) { userDao.update(updatedDiver) }
    }

    @Test
    fun `clearFeedback limpia el mensaje de accion`() {
        viewModel.createTemplateItem(1, "", ImportanceLevel.INFORMATIVO, false, false, CriticalEquipmentType.NONE)
        assertNotNull(viewModel.actionFeedback.value)

        viewModel.clearFeedback()

        assertNull(viewModel.actionFeedback.value)
    }

    @Test
    fun `Factory crea HrViewModel y falla con clase desconocida`() {
        val factory = HrViewModel.Factory(repository)
        val created = factory.create(HrViewModel::class.java)
        assertNotNull(created)

        try {
            factory.create(DummyViewModel::class.java)
            fail("Debió lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Unknown ViewModel class"))
        }
    }

    @Test
    fun `createTemplate valida campos y clona parametros seleccionados`() = runTest {
        viewModel.createTemplate("", "Comercial", "Pre-Inmersión", listOf(1))
        assertTrue(viewModel.actionFeedback.value!!.contains("título"))

        viewModel.createTemplate("Plantilla Nueva", "Comercial", "Pre-Inmersión", emptyList())
        assertTrue(viewModel.actionFeedback.value!!.contains("al menos un parámetro"))

        val templateDao = mockk<com.example.aquacheck.model.local.dao.TemplateDao>(relaxed = true)
        every { repository.templateDao } returns templateDao
        coEvery { templateDao.insert(any()) } returns 5L
        coEvery { templateItemDao.insert(any()) } just Runs

        val sourceItem = TemplateItem(id = 10, templateId = 1, questionText = "¿Filtro OK?")
        every { templateItemDao.getAll() } returns kotlinx.coroutines.flow.flowOf(listOf(sourceItem))
        val vm = HrViewModel(repository)
        val job = backgroundScope.launch(kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)) {
            vm.templateItems.collect {}
        }

        vm.createTemplate("Plantilla Post-Buceo", "Comercial", "Post-Inmersión", listOf(10))

        coVerify(exactly = 1) { templateDao.insert(match { it.title == "Plantilla Post-Buceo" }) }
        coVerify(exactly = 1) { templateItemDao.insert(match { it.templateId == 5 && it.questionText == "¿Filtro OK?" }) }
        assertTrue(vm.actionFeedback.value!!.contains("Plantilla 'Plantilla Post-Buceo' creada"))
        job.cancel()
    }

    private class DummyViewModel : androidx.lifecycle.ViewModel()
}
