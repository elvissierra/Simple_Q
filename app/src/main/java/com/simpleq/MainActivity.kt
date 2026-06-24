package com.simpleq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.simpleq.ui.navigation.SimpleQNavGraph
import com.simpleq.ui.theme.SimpleQTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SimpleQTheme {
                SimpleQNavGraph()
            }
        }
    }
}
