package com.example.a471e15listaproductos.model

import androidx.compose.runtime.mutableStateListOf

data class Producto(
    val nombre: String,
    val seleccionado: Boolean = false,
    val comprado: Boolean = false
)

data class Categoria(
    val nombre: String,
    val productos: MutableList<Producto> = mutableStateListOf()
)