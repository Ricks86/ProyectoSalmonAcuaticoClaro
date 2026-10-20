package com.example.clase8.ui
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.clase8.viewmodel.OrdenViewModel

// 11. Indica que esta función construye una interfaz Compose.
@Composable
fun OrdenScreen(vm: OrdenViewModel = viewModel()) {

    // 12. Observamos los cambios del ViewModel.
    val ordenes by vm.ordenes.collectAsStateWithLifecycle()
    val busqueda by vm.busqueda.collectAsStateWithLifecycle()
    val filtro by vm.filtro.collectAsStateWithLifecycle()
    val seleccionada by vm.seleccionada.collectAsStateWithLifecycle()

    // 13. Scaffold administra el espacio de la pantalla.
    Scaffold { padding ->

        // Column organiza los componentes verticalmente.
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // 14. Si existe una orden seleccionada, mostramos detalle.
            if (seleccionada != null) {

                // !! indica que sabemos que no es null.
                val orden = seleccionada!!

                Text(
                    "Detalle de orden",
                    style = MaterialTheme.typography.headlineSmall
                )

                // Mostramos los datos de la orden.
                Text("Título: ${orden.titulo}")
                Text("Ubicación: ${orden.ubicacion}")
                Text("Estado: ${orden.estado}")
                Text("Descripción: ${orden.descripcion}")

                // Volvemos al listado quitando la selección.
                Button(
                    onClick = { vm.seleccionada.value = null }
                ) {
                    Text("Volver")
                }

            } else {

                // 15. Si no hay selección, mostramos el listado.
                Text(
                    "Listado de órdenes",
                    style = MaterialTheme.typography.headlineSmall
                )

                // 16. Campo para buscar por título.
                OutlinedTextField(
                    value = busqueda,

                    // Cada cambio ejecuta la función buscar().
                    onValueChange = { vm.buscar(it) },

                    label = { Text("Buscar orden") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // 17. Filtros desplazables horizontalmente.
                Row(
                    modifier = Modifier.horizontalScroll(
                        rememberScrollState()
                    ),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    // Creamos automáticamente cuatro filtros.
                    listOf(
                        "Todos", "Pendiente",
                        "En proceso", "Finalizada"
                    ).forEach { estado ->

                        FilterChip(
                            // Marca el filtro actualmente seleccionado.
                            selected = filtro == estado,

                            // Ejecuta la función filtrar() al presionar.
                            onClick = { vm.filtrar(estado) },

                            label = { Text(estado) }
                        )
                    }
                }

                // 18. LazyColumn muestra los registros de la lista.
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    // items recorre las órdenes visibles.
                    items(
                        items = ordenes,
                        key = { it.id }
                    ) { orden ->

                        // 19. Card representa una orden.
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {

                                    // Guardamos la orden seleccionada.
                                    vm.seleccionada.value = orden
                                }
                        ) {

                            // Organizamos los datos dentro de la tarjeta.
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    orden.titulo,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text("Ubicación: ${orden.ubicacion}")
                                Text("Estado: ${orden.estado}")
                            }
                        }
                    }
                }
            }
        }
    }
}