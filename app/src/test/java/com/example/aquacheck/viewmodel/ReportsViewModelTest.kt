package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import com.example.aquacheck.MainDispatcherRule
import com.example.aquacheck.model.local.dao.ChecklistAnswerDao
import com.example.aquacheck.model.local.dao.ItemFrequency
import com.example.aquacheck.model.local.dao.TemplateItemDao
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.repository.AquaCheckRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AquaCheckRepository>(relaxed = true)
    private val checklistAnswerDao = mockk<ChecklistAnswerDao>(relaxed = true)
    private val templateItemDao = mockk<TemplateItemDao>(relaxed = true)

    @Before
    fun setUp() {
        every { repository.checklistAnswerDao } returns checklistAnswerDao
        every { repository.templateItemDao } returns templateItemDao
    }

    @Test
    fun `init calcula porcentajes y enriquece top rechazados y observados`() = runTest {
        coEvery { checklistAnswerDao.countTotal() } returns 10
        coEvery { checklistAnswerDao.countApproved() } returns 7
        coEvery { checklistAnswerDao.countRejected() } returns 2
        coEvery { checklistAnswerDao.countObservation() } returns 1
        coEvery { checklistAnswerDao.getTop3RejectedItems() } returns listOf(
            ItemFrequency(templateItemId = 1, rejectedCount = 2),
            ItemFrequency(templateItemId = 999, rejectedCount = 1)
        )
        coEvery { checklistAnswerDao.getTop3ObservedItems() } returns listOf(
            ItemFrequency(templateItemId = 2, rejectedCount = 1)
        )
        coEvery { templateItemDao.getById(1) } returns TemplateItem(
            id = 1,
            templateId = 1,
            questionText = "¿Compresor en rango?"
        )
        coEvery { templateItemDao.getById(999) } returns null
        coEvery { templateItemDao.getById(2) } returns TemplateItem(
            id = 2,
            templateId = 1,
            questionText = "¿Aletas sin fisuras?"
        )

        val vm = ReportsViewModel(repository)

        val metrics = vm.metrics.value
        assertNotNull(metrics)
        assertEquals(10, metrics!!.totalAnswers)
        assertEquals(0.7f, metrics.approvedPercent, 0.001f)
        assertEquals(0.2f, metrics.rejectedPercent, 0.001f)
        assertEquals(0.1f, metrics.observationPercent, 0.001f)

        assertEquals(1, vm.topRejected.value.size)
        assertEquals("¿Compresor en rango?", vm.topRejected.value.first().questionText)
        assertEquals(2, vm.topRejected.value.first().count)

        assertEquals(1, vm.topObserved.value.size)
        assertEquals("¿Aletas sin fisuras?", vm.topObserved.value.first().questionText)
    }

    @Test
    fun `refresh con total cero evita division por cero y retorna porcentajes en 0`() = runTest {
        coEvery { checklistAnswerDao.countTotal() } returns 0
        coEvery { checklistAnswerDao.countApproved() } returns 0
        coEvery { checklistAnswerDao.countRejected() } returns 0
        coEvery { checklistAnswerDao.countObservation() } returns 0
        coEvery { checklistAnswerDao.getTop3RejectedItems() } returns emptyList()
        coEvery { checklistAnswerDao.getTop3ObservedItems() } returns emptyList()

        val vm = ReportsViewModel(repository)
        vm.refresh()

        val metrics = vm.metrics.value!!
        assertEquals(0, metrics.totalAnswers)
        assertEquals(0f, metrics.approvedPercent, 0.001f)
        assertEquals(0f, metrics.rejectedPercent, 0.001f)
        assertEquals(0f, metrics.observationPercent, 0.001f)
    }

    @Test
    fun `Factory crea ReportsViewModel y falla con clase desconocida`() {
        val factory = ReportsViewModel.Factory(repository)
        val created = factory.create(ReportsViewModel::class.java)
        assertNotNull(created)

        try {
            factory.create(DummyViewModel::class.java)
            fail("Debió lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Unknown ViewModel class"))
        }
    }

    private class DummyViewModel : ViewModel()
}
