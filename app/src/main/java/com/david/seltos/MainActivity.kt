package com.david.seltos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.david.seltos.data.GarageRepository
import com.david.seltos.ui.AssistantViewModel
import com.david.seltos.ui.SeltosApp
import com.david.seltos.ui.theme.SeltosTheme

class MainActivity : ComponentActivity() {
    private val assistant: AssistantViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val repository = GarageRepository(this)
        setContent {
            SeltosTheme {
                SeltosApp(repository = repository, assistant = assistant)
            }
        }
    }
}
