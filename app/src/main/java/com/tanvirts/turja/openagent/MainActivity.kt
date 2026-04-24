package com.tanvirts.turja.openagent

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import com.tanvirts.turja.openagent.core.datastore.UserPreferencesRepository
import com.tanvirts.turja.openagent.feature.home.HomeRoute
import com.tanvirts.turja.openagent.feature.onboarding.OnboardingRoute
import com.tanvirts.turja.openagent.navigation.OpenAgentBottomBar
import com.tanvirts.turja.openagent.navigation.OpenAgentNavHost
import com.tanvirts.turja.openagent.ui.theme.OpenAgentTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var preferencesRepository: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OpenAgentTheme {
                val navController = rememberNavController()
                val preferences by preferencesRepository.userPreferences.collectAsState(
                    initial = null
                )
                val startDestination = remember(preferences) {
                    if (preferences == null) HomeRoute
                    else if (preferences!!.onboardingCompleted) HomeRoute
                    else OnboardingRoute
                }

                if (preferences == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else {
                    Log.d("MainActivity", "Preferences loaded: onboarding=${preferences!!.onboardingCompleted}, startDest=$startDestination")
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            OpenAgentBottomBar(navController = navController)
                        },
                    ) { padding ->
                        OpenAgentNavHost(
                            navController = navController,
                            startDestination = startDestination,
                            modifier = Modifier.padding(padding),
                        )
                    }
                }
            }
        }
    }
}
