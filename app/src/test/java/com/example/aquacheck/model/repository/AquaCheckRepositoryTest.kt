package com.example.aquacheck.model.repository

import com.example.aquacheck.model.local.AquaCheckDatabase
import com.example.aquacheck.model.local.dao.*
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

/**
 * Suite de pruebas unitarias para [AquaCheckRepository].
 *
 * Valida la delegación adecuada hacia los DAOs de Room y la siembra
 * condicional de datos iniciales.
 */
class AquaCheckRepositoryTest {

    private val db = mockk<AquaCheckDatabase>(relaxed = true)
    private val userDao = mockk<UserDao>(relaxed = true)
    private val templateDao = mockk<TemplateDao>(relaxed = true)
    private val templateItemDao = mockk<TemplateItemDao>(relaxed = true)
    private val immersionPlanDao = mockk<ImmersionPlanDao>(relaxed = true)
    private val checklistRecordDao = mockk<ChecklistRecordDao>(relaxed = true)
    private val checklistAnswerDao = mockk<ChecklistAnswerDao>(relaxed = true)
    private val postDiveLogDao = mockk<PostDiveLogDao>(relaxed = true)
    private val safetyAlertDao = mockk<SafetyAlertDao>(relaxed = true)

    private lateinit var repository: AquaCheckRepository

    @Before
    fun setUp() {
        every { db.userDao() } returns userDao
        every { db.templateDao() } returns templateDao
        every { db.templateItemDao() } returns templateItemDao
        every { db.immersionPlanDao() } returns immersionPlanDao
        every { db.checklistRecordDao() } returns checklistRecordDao
        every { db.checklistAnswerDao() } returns checklistAnswerDao
        every { db.postDiveLogDao() } returns postDiveLogDao
        every { db.safetyAlertDao() } returns safetyAlertDao

        repository = AquaCheckRepository(db)
    }

    @Test
    fun `authenticate delega la consulta al userDao`() = runTest {
        val user = User(1, "Carlos Mendoza", UserRole.SUPERVISOR, email = "carlos@aquachile.cl")
        coEvery { userDao.authenticate("carlos@aquachile.cl", "123") } returns user

        val result = repository.authenticate("carlos@aquachile.cl", "123")

        assertNotNull(result)
        assertEquals("Carlos Mendoza", result?.name)
        coVerify(exactly = 1) { userDao.authenticate("carlos@aquachile.cl", "123") }
    }

    @Test
    fun `updateUser delega la actualizacion al userDao`() = runTest {
        val user = User(2, "Pedro Gómez", UserRole.BUZO)
        coEvery { userDao.update(user) } just Runs

        repository.updateUser(user)

        coVerify(exactly = 1) { userDao.update(user) }
    }

    @Test
    fun `populateInitialData siembra datos cuando la base de datos esta vacia`() = runTest {
        coEvery { userDao.count() } returns 0
        coEvery { templateDao.count() } returns 0
        coEvery { templateItemDao.count() } returns 0
        coEvery { immersionPlanDao.count() } returns 0

        repository.populateInitialData()

        coVerify { userDao.insertAll(any()) }
        coVerify { templateDao.insert(any()) }
        coVerify { templateItemDao.insertAll(any()) }
        coVerify { immersionPlanDao.insertAll(any()) }
    }

    @Test
    fun `populateInitialData no siembra datos si la base de datos ya contiene registros`() = runTest {
        coEvery { userDao.count() } returns 5
        coEvery { templateDao.count() } returns 2
        coEvery { templateItemDao.count() } returns 20
        coEvery { immersionPlanDao.count() } returns 3

        repository.populateInitialData()

        coVerify(exactly = 0) { userDao.insertAll(any()) }
        coVerify(exactly = 0) { templateDao.insert(any()) }
    }
}
