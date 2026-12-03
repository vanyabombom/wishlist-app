package com.example.newproj

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.newproj.notification.WishNotificationHelper
import com.example.newproj.ui.screens.WishListScreen
import com.example.newproj.ui.theme.WishListTheme
import com.example.newproj.viewmodel.WishListViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: WishListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WishNotificationHelper.ensureChannels(this)
        handleNotificationIntent(intent)

        setContent {
            WishListTheme {
                WishListScreen(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val holidayId = intent?.getLongExtra(WishNotificationHelper.EXTRA_HOLIDAY_ID, -1L) ?: -1L
        if (holidayId > 0L) {
            viewModel.selectHoliday(holidayId)
        }
    }
}
