package com.cardmoa.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cardmoa.app.data.CardMoaRepository
import com.cardmoa.app.ui.CardMoaApp
import com.cardmoa.app.ui.theme.CardMoaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = CardMoaRepository.getInstance(applicationContext)
        setContent {
            CardMoaTheme {
                CardMoaApp(repository = repository)
            }
        }
    }
}
