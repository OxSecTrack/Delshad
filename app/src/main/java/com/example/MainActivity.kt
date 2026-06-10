package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.AppDatabase
import com.example.data.SteelRepository
import com.example.ui.InventoryViewModel
import com.example.ui.InventoryViewModelFactory
import com.example.ui.MainInventoryAppScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize local SQLite database and repository pattern
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = SteelRepository(database.inventoryDao())
        
        // Instantiate ViewModel with appropriate context repository injection
        val viewModel: InventoryViewModel by viewModels {
            InventoryViewModelFactory(repository)
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainInventoryAppScreen(viewModel = viewModel)
            }
        }
    }
}
