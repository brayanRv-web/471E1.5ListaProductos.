package com.example.a471e15listaproductos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.a471e15listaproductos.ui.theme._471E15ListaProductosTheme

class ListaProductosActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            _471E15ListaProductosTheme {
                ListaProductosScreen()
            }
        }
    }
}