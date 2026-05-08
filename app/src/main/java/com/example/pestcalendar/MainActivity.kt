package com.example.pestcalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pestcalendar.ui.PestCalendarApp
import com.example.pestcalendar.ui.theme.PestCalendarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PestCalendarTheme {
                PestCalendarApp()
            }
        }
    }
}
