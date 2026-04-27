// app/src/main/java/com/example/dailytaskmanager/MainActivity.kt
package com.example.dailytaskmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.dailytaskmanager.presentation.navigation.AppNavigation
import com.example.dailytaskmanager.ui.theme.DailyTaskManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DailyTaskManagerTheme {
                AppNavigation()
            }
        }
    }
}