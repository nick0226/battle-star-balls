package com.game.application.presentation.screens.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.game.application.R
import com.game.application.presentation.common.AppBackground
import com.game.application.ui.components.animations.BattleStarBallsWithAnimatedBorder
import org.koin.androidx.compose.koinViewModel

@Composable
fun SplashScreen(
    onNavigateToNext: (String) -> Unit,
    viewModel: SplashViewModel = koinViewModel()
) {
    val navigationEvent by viewModel.navigationEvent.collectAsStateWithLifecycle()

    LaunchedEffect(navigationEvent) {
        navigationEvent?.let {
            onNavigateToNext(it)
            viewModel.onNavigated()
        }
    }

    AppBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BattleStarBallsWithAnimatedBorder(
                        radius = 150.dp,
                        dotGlowImage = painterResource(id = R.drawable.ellipse_2),
                        dotCoreImage = painterResource(id = R.drawable.ellipse_1),
                        imageSize = 40.dp
                    )

                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        modifier = Modifier.size(300.dp),
                        contentDescription = "Application Logo"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Battle Star Balls",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
} 