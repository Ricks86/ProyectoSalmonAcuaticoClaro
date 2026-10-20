package com.example.clase8.viewmodel

import androidx.lifecycle.ViewModel
import com.example.clase8.model.Orden
import kotlinx.coroutines.flow.MutableStateFlow

class ordenViewModel : ViewModel(){
    //crear lista
    private val todas = listOf(
        Orden(
            1,"Pc-Falla","W-608", "pendiente","Pc no tiene Android-Studio"
        ),
        Orden(
            2,"Pc-Falla","W-609", "proceso","Pc no tiene Android-Studio"
        ),
        Orden(
            3,"Pc-Falla","W-610", "pendiente","Pc no tiene Android-Studio"
        ),
        Orden(
            4,"Pc-Falla","W-611", "finalizada","Pc no tiene Android-Studio"
        )
    )
    //lista observable
    val ordenes = MutableStateFlow(todas)
    //para usar
    val busqueda = MutableStateFlow("")
    //valor para almacenar el filtro
    val filtro = MutableStateFlow("Todos")
    //orden selecionada  si es null
    val seleccionado = MutableStateFlow<Orden?>(null)

    fun buscar (texto: String){
        busqueda.value = texto
        //actualizar

        actualizarLista()
    }

    //funcion filtrar
    fun filtrar(estado: String){
        filtro.value= estado
        actualizarLista()
    }

    fun actualizarLista(){
        ordenes.value = todas.filter { orden ->
            orden.titulo.contains(busqueda.value, ignoreCase = true)&&
                    (filtro.value=="Todos" || orden.estado == filtro.value)

        }
    }
}