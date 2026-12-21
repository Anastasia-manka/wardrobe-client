package com.example.wardrobe_client

import com.example.wardrobe_client.presentation.theme.ShugaiScreenBackground
import com.example.wardrobe_client.R
import com.example.wardrobe_client.presentation.message.AppMessage
import androidx.compose.runtime.collectAsState
import com.example.wardrobe_client.presentation.message.AppMessageHost
import com.example.wardrobe_client.presentation.MainViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.runtime.LaunchedEffect
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.wardrobe_client.presentation.navigation.AppNavGraph
import com.example.wardrobe_client.presentation.navigation.BottomNavBar
import com.example.wardrobe_client.presentation.navigation.Screen
import com.example.wardrobe_client.presentation.navigation.bottomNavItems
import com.example.wardrobe_client.presentation.theme.ShugaiBluePrimary
import com.example.wardrobe_client.presentation.theme.ShugaiTheme
import com.example.wardrobe_client.presentation.theme.ShugaiTextOnPrimary
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShugaiTheme {
                val navController = rememberNavController()
                val mainViewModel: MainViewModel = hiltViewModel()

                LaunchedEffect(Unit) {
                    mainViewModel.sessionExpired.collect {
                        mainViewModel.onSessionExpired()
                        if (navController.currentDestination?.route != Screen.Login.route) {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    }
                }
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val showBottomBar = currentRoute in bottomNavItems.map { it.route }

                val fabRoute = when (currentRoute) {
                    Screen.Clothing.route -> Screen.AddClothingItem.route
                    Screen.Outfits.route -> Screen.OutfitEditor.createRoute()
                    Screen.Trips.route -> Screen.AddTrip.route
                    else -> null
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        containerColor = ShugaiScreenBackground,
                        contentWindowInsets = WindowInsets(0),
                        bottomBar = {
                            if (showBottomBar) {
                                BottomNavBar(navController = navController)
                            }
                        },
                        floatingActionButton = {
                            if (fabRoute != null) {
                                FloatingActionButton(
                                    onClick = { navController.navigate(fabRoute!!) },
                                    containerColor = ShugaiBluePrimary,
                                    contentColor = ShugaiTextOnPrimary,
                                    shape = RoundedCornerShape(30.dp),
                                    modifier = Modifier.size(61.dp, 60.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Добавить")
                                }
                            }
                        },
                        floatingActionButtonPosition = FabPosition.End
                    ) { paddingValues ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                        ) {
                            val startDestination by mainViewModel.startDestination.collectAsState()
                            startDestination?.let { destination ->
                                AppNavGraph(
                                    navController = navController,
                                    startDestination = destination
                                )
                            }
                        }
                    }

                    val isOnline by mainViewModel.isOnline.collectAsState()

                    AppMessageHost(
                        messages = mainViewModel.messages,
                        persistentMessage = if (isOnline) null else OFFLINE_MESSAGE,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }
        }
    }
}

private val OFFLINE_MESSAGE = AppMessage(R.string.error_no_internet)
