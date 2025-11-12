package com.example.goldemtime1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.goldemtime1.navigation.NavGraph
import com.example.goldemtime1.ui.theme.GoldemTime1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            GoldemTime1Theme {
                // La lógica de creación de ViewModels y el manejo del estado ahora
                // reside dentro del NavGraph, que es una práctica más limpia.
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    // Simplemente llamamos al NavGraph. Él se encarga de todo lo demás.
    NavGraph(navController = navController)
}
