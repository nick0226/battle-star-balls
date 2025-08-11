package com.game.application.presentation.screens.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.game.application.R
import com.game.application.domain.model.GameStats
import com.game.application.domain.model.User
import com.game.application.presentation.common.AppBackground
import com.game.application.presentation.navigation.BottomNavItem
import com.game.application.presentation.screens.profile.ProfileScreen
import com.game.application.presentation.screens.rules.RulesScreen
import com.game.application.presentation.screens.stats.StatsScreen
import com.game.application.ui.theme.ButtonShape
import org.koin.androidx.compose.koinViewModel

@Composable
fun MainScreen(
    onNavigateToGame: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: MainViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    LaunchedEffect(uiState.user) {
        if (uiState.user == null && !uiState.isLoading) {
            onNavigateToLogin()
        }
    }

    Scaffold(
        bottomBar = { BottomNavigationBar(navController = navController) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            AppBackground {
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    NavigationGraph(
                        navController = navController,
                        user = uiState.user,
                        gameStats = uiState.gameStats,
                        onNavigateToGame = onNavigateToGame,
                        onLogout = { viewModel.logout() }
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Rules,
        BottomNavItem.Stats,
        BottomNavItem.Profile
    )
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.title,
                        modifier = Modifier.size(24.dp),
                        tint = Color.Unspecified
                    )
                },
                label = { Text(item.title) },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        navController.graph.startDestinationRoute?.let { route ->
                            popUpTo(route) {
                                saveState = true
                            }
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

@Composable
fun NavigationGraph(
    navController: NavHostController,
    user: User?,
    gameStats: GameStats?,
    onNavigateToGame: () -> Unit,
    onLogout: () -> Unit
) {
    NavHost(navController, startDestination = BottomNavItem.Home.route) {
        composable(BottomNavItem.Home.route) {
            HomeScreen(user = user, onNavigateToGame = onNavigateToGame)
        }
        composable(BottomNavItem.Rules.route) {
            RulesScreen()
        }
        composable(BottomNavItem.Stats.route) {
            StatsScreen(gameStats = gameStats)
        }
        composable(BottomNavItem.Profile.route) {
            ProfileScreen(user = user, onLogout = onLogout)
        }
    }
}

@Composable
fun HomeScreen(user: User?, onNavigateToGame: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            modifier = Modifier
                .size(300.dp),
            contentDescription = "Application Logo"
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Welcome, ${user?.nickname ?: "Guest"}!",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onNavigateToGame,
            shape = ButtonShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Play Game", fontSize = 18.sp)
        }
    }
}
