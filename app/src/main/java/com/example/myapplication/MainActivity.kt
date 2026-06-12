package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.myapplication.data.OnboardingStore
import com.example.myapplication.ui.home.HomeScreen
import com.example.myapplication.ui.home.HomeViewModel
import com.example.myapplication.ui.onboarding.OnboardingScreen
import com.example.myapplication.ui.onboarding.OnboardingViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val onboardingStore = OnboardingStore(applicationContext)
        val onboardingViewModel = OnboardingViewModel(onboardingStore)
        val homeViewModel = HomeViewModel(application)

        enableEdgeToEdge()
        setContent {
            var isOnboarded by remember { mutableStateOf<Boolean?>(null) }

            // Reactive collection of profile onboarding status
            LaunchedEffect(Unit) {
                onboardingStore.userProfileFlow.collect { profile ->
                    isOnboarded = profile.isOnboarded
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0B0813))
            ) {
                when (isOnboarded) {
                    null -> {
                        // Ambient Splash Loading
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF8B5CF6))
                        }
                    }
                    false -> {
                        OnboardingScreen(viewModel = onboardingViewModel) {
                            isOnboarded = true
                        }
                    }
                    true -> {
                        HomeScreen(viewModel = homeViewModel)
                    }
                }
            }
        }
    }
}
