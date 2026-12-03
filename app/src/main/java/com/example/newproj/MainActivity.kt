package com.example.newproj

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.newproj.ui.screens.WishListScreen
import com.example.newproj.ui.theme.WishListTheme
import com.example.newproj.viewmodel.WishListViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: WishListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WishListTheme {
                WishListScreen(viewModel = viewModel)
            }
        }
    }
}
