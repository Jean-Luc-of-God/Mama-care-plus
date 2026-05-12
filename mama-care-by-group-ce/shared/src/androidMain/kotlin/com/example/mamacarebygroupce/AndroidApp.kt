package com.example.mamacarebygroupce

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

object AndroidApp {
    @JvmStatic
    fun setContent(activity: ComponentActivity) {
        activity.setContent {
            App()
        }
    }
}
