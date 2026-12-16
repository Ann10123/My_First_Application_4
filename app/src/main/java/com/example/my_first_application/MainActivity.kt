package com.example.my_first_application

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.example.my_first_application.ui.navigation.AppDestinations
import com.example.my_first_application.ui.screens.FeedScreen
import com.example.my_first_application.ui.screens.MessageScreen
import com.example.my_first_application.ui.screens.ProfileScreen
import com.example.my_first_application.ui.screens.SavedScreen
import com.example.my_first_application.ui.screens.SettingsScreen
import com.example.my_first_application.ui.theme.My_First_ApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            My_First_ApplicationTheme {
                My_First_ApplicationApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun My_First_ApplicationApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.FEED) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painterResource(it.icon),
                            contentDescription = it.label,
                            modifier = Modifier.size(28.dp)
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            val screenModifier = Modifier.padding(innerPadding)
            when (currentDestination) {
                AppDestinations.FEED -> FeedScreen(screenModifier)
                AppDestinations.MESSAGES -> MessageScreen(screenModifier)
                AppDestinations.SAVED -> SavedScreen(screenModifier)
                AppDestinations.PROFILE -> ProfileScreen(screenModifier)
                AppDestinations.SETTINGS -> SettingsScreen(screenModifier)
            }
        }
    }
}