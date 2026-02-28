package com.example.multibankgroupinterviewproject

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.multibankgroupinterviewproject.ui.theme.MultibankGroupInterviewProjectTheme
import com.example.multibankgroupinterviewproject.ui.navigation.AppNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d("MainActivity", "onCreate: $this, savedInstanceState=$savedInstanceState")
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MultibankGroupInterviewProjectTheme {
                AppNavHost()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("MainActivity", "onStart: $this")
    }

    override fun onResume() {
        super.onResume()
        Log.d("MainActivity", "onResume: $this")
    }

    override fun onPause() {
        super.onPause()
        Log.d("MainActivity", "onPause: $this")
    }

    override fun onStop() {
        super.onStop()
        Log.d("MainActivity", "onStop: $this")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("MainActivity", "onDestroy: $this")
    }
}
