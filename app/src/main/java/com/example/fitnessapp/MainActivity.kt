package com.example.fitnessapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.fitnessapp.navigation.AppNavHost
import com.example.fitnessapp.ui.theme.FitnessAppTheme
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.example.fitnessapp.data.FitnessDatabase
import kotlinx.coroutines.launch
import com.example.fitnessapp.ktor.*
import kotlin.coroutines.cancellation.CancellationException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = FitnessDatabase.getDatabase(this)



        enableEdgeToEdge()
        setContent {
            FitnessAppTheme {
                AppNavHost(rememberNavController())
            }
        }
    }
}