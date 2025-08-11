package com.game.application.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.game.application.R

sealed class BottomNavItem(
    val route: String,
    val title: String,
    @DrawableRes val iconRes: Int
) {
    data object Home : BottomNavItem("home", "Home", R.drawable.game_play)
    data object Rules : BottomNavItem("rules", "Rules", R.drawable.game_rules)
    data object Stats : BottomNavItem("stats", "Stats", R.drawable.game_stats)
    data object Profile : BottomNavItem("profile", "Profile", R.drawable.game_profile_user)
}