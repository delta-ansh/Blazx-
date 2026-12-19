package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.JeeDatabase
import com.example.data.repository.JeeRepository
import com.example.ui.JeeCompanionApp
import com.example.ui.JeeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = JeeDatabase.getInstance(applicationContext)
        val repository = JeeRepository(database.jeeDao())
        val viewModel = ViewModelProvider(
            this,
            JeeViewModel.Factory(repository)
        )[JeeViewModel::class.java]

        setContent {
            JeeCompanionApp(viewModel = viewModel)
        }
    }
}
