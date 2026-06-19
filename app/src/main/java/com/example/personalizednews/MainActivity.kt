package com.example.personalizednews

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.personalizednews.ui.NewsApp
import com.example.personalizednews.ui.NewsViewModel
import com.example.personalizednews.ui.NewsViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as NewsApplication).container

        setContent {
            MaterialTheme {
                val viewModel: NewsViewModel = viewModel(
                    factory = NewsViewModelFactory(container.repository)
                )
                NewsApp(viewModel)
            }
        }
    }
}
