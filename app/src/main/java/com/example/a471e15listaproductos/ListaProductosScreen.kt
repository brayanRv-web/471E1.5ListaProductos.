package com.example.a471e15listaproductos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a471e15listaproductos.model.Categoria
import com.example.a471e15listaproductos.model.Producto

enum class ViewMode {
    CATALOGO, COMPRA
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaProductosScreen() {
    val categorias = remember {
        mutableStateListOf(
            Categoria("Frutas").apply {
                productos.addAll(listOf(
                    Producto("Manzana"),
                    Producto("Plátano"),
                    Producto("Naranja")
                ))
            },
            Categoria("Verduras").apply {
                productos.addAll(listOf(
                    Producto("Zanahoria"),
                    Producto("Lechuga"),
                    Producto("Tomate")
                ))
            },
            Categoria("Limpieza").apply {
                productos.addAll(listOf(
                    Producto("Jabón"),
                    Producto("Detergente"),
                    Producto("Desinfectante")
                ))
            }
        )
    }

    var viewMode by remember { mutableStateOf(ViewMode.CATALOGO) }
    var categoriaSeleccionada by remember { mutableIntStateOf(0) }
    var nuevoProducto by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color(0xFF212121), // Fondo oscuro
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF333333),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = { 
                    Text(
                        if (viewMode == ViewMode.CATALOGO) "Catálogo de Artículos" 
                        else "Lista de Compra"
                    ) 
                },
                actions = {
                    if (viewMode == ViewMode.CATALOGO) {
                        Button(
                            onClick = { viewMode = ViewMode.COMPRA },
                            colors = ButtonDefaults.buttonColors(contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Filtrar")
                        }
                    } else {
                        IconButton(onClick = { viewMode = ViewMode.CATALOGO }) {
                            Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Volver al catálogo")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {

            if (viewMode == ViewMode.CATALOGO) {
                /* --------- MODO CATÁLOGO --------- */
                
                TabRow(
                    selectedTabIndex = categoriaSeleccionada,
                    containerColor = Color(0xFF333333),
                    contentColor = Color.White
                ) {
                    categorias.forEachIndexed { index, categoria ->
                        Tab(
                            selected = categoriaSeleccionada == index,
                            onClick = { categoriaSeleccionada = index },
                            text = { Text(categoria.nombre, color = Color.White) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val categoriaActual = categorias[categoriaSeleccionada]

                // Agregar Producto
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = nuevoProducto,
                        onValueChange = { nuevoProducto = it },
                        label = { Text("Nuevo artículo", color = Color.White) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.LightGray,
                            focusedLabelColor = Color.White,
                            unfocusedLabelColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (nuevoProducto.isNotBlank()) {
                            categoriaActual.productos.add(Producto(nuevoProducto))
                            nuevoProducto = ""
                        }
                    }) {
                        Text("Añadir")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Selecciona para tu compra:", fontWeight = FontWeight.Bold, color = Color.White)

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(categoriaActual.productos) { producto ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = producto.seleccionado,
                                onCheckedChange = { isChecked ->
                                    val index = categoriaActual.productos.indexOf(producto)
                                    if (index != -1) {
                                        categoriaActual.productos[index] = producto.copy(seleccionado = isChecked)
                                    }
                                },
                                colors = CheckboxDefaults.colors(uncheckedColor = Color.White)
                            )
                            Text(producto.nombre, modifier = Modifier.weight(1f), color = Color.White)
                            IconButton(onClick = { categoriaActual.productos.remove(producto) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.LightGray)
                            }
                        }
                    }
                }

            } else {
                /* --------- MODO COMPRA (FILTRADO) --------- */

                // Obtener todos los seleccionados de todas las categorías
                val todosLosSeleccionados = categorias.flatMap { cat -> 
                    cat.productos.filter { it.seleccionado } 
                }

                if (todosLosSeleccionados.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay productos seleccionados", color = Color.LightGray)
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(todosLosSeleccionados) { producto ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            ) {
                                Checkbox(
                                    checked = producto.comprado,
                                    onCheckedChange = { isChecked ->
                                        // Actualizar en la categoría original
                                        categorias.forEach { cat ->
                                            val index = cat.productos.indexOf(producto)
                                            if (index != -1) {
                                                cat.productos[index] = producto.copy(comprado = isChecked)
                                            }
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(uncheckedColor = Color.White)
                                )
                                Text(
                                    text = producto.nombre,
                                    fontSize = 18.sp,
                                    textDecoration = if (producto.comprado) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (producto.comprado) Color.LightGray else Color.White
                                )
                            }
                        }
                    }
                }
                
                Button(
                    onClick = { viewMode = ViewMode.CATALOGO },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Text("Volver al Catálogo")
                }
            }
        }
    }
}
