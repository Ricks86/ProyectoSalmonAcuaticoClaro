package com.example.aquacheck

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Regla de prueba JUnit para reemplazar [Dispatchers.Main] durante la ejecución de pruebas unitarias.
 *
 * Permite que los ViewModels que utilizan [androidx.lifecycle.viewModelScope] y flujos reactivos
 * de Corrutinas se ejecuten de forma determinista y sin bloqueos de hilos en entorno JVM.
 *
 * @param testDispatcher Despachador de corrutinas para pruebas (por defecto [UnconfinedTestDispatcher]).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
