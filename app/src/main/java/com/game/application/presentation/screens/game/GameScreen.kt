package com.game.application.presentation.screens.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.game.application.R
import org.koin.androidx.compose.koinViewModel

@Composable
fun GameScreen(
    onNavigateBack: () -> Unit,
    viewModel: GameViewModel = koinViewModel()
) {
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val density = LocalDensity.current
    val context = LocalContext.current

    val shipImage = ImageBitmap.imageResource(context.resources, R.drawable.base_ship)
    val rocketImage = ImageBitmap.imageResource(context.resources, R.drawable.rocket)
    val backgroundImage = ImageBitmap.imageResource(context.resources, R.drawable.background)
    val targetImages = remember {
        mapOf(
            TargetColor.BLUE to ImageBitmap.imageResource(context.resources, R.drawable.rainbow_blue),
            TargetColor.GREEN to ImageBitmap.imageResource(context.resources, R.drawable.rainbow_green),
            TargetColor.ORANGE to ImageBitmap.imageResource(context.resources, R.drawable.rainbow_orange),
            TargetColor.PURPLE to ImageBitmap.imageResource(context.resources, R.drawable.rainbow_purple),
            TargetColor.RED to ImageBitmap.imageResource(context.resources, R.drawable.rainbow_red),
            TargetColor.YELLOW to ImageBitmap.imageResource(context.resources, R.drawable.rainbow_yellow)
        )
    }
    
    LaunchedEffect(Unit) {
        viewModel.resetGameState()
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        GameTopBar(
            score = gameState.score,
            state = gameState,
            isPlaying = gameState.isPlaying,
            isPaused = gameState.isPaused,
            onStartGame = { viewModel.startGame() },
            onPauseGame = { viewModel.pauseGame() },
            onRestartGame = { viewModel.restartGame() },
            onNavigateBack = {
                viewModel.resetGameState()
                onNavigateBack()
            }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            GameCanvas(
                gameState = gameState,
                shipImage = shipImage,
                rocketImage = rocketImage,
                backgroundImage = backgroundImage,
                targetImages = targetImages,
                onSizeChanged = { size ->
                    viewModel.initializeGame(
                        screenWidth = with(density) { size.width.toDp().value * density.density },
                        screenHeight = with(density) { size.height.toDp().value * density.density }
                    )
                },
                onShipMove = { direction ->
                    viewModel.moveShip(direction)
                }
            )

            if (gameState.gameOver) {
                GameOverScreen(
                    score = gameState.score,
                    gameOverReason = gameState.gameOverReason,
                    onRestartGame = { viewModel.restartGame() },
                    onNavigateBack = {
                        viewModel.resetGameState()
                        onNavigateBack()
                    }
                )
            }
        }
    }
}

@Composable
private fun CustomImageButton(
    resourceId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String?
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Image(
            painter = painterResource(id = resourceId),
            contentDescription = contentDescription,
            modifier = Modifier.size(40.dp)
        )
    }
}

@Composable
private fun GameTopBar(
    score: Int,
    state: GameState,
    isPlaying: Boolean,
    isPaused: Boolean,
    onStartGame: () -> Unit,
    onPauseGame: () -> Unit,
    onRestartGame: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "You Score: $score",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Rockets: ${state.rockets.size}, Targets: ${state.targets.size}",
                    color = Color.Cyan,
                    fontSize = 10.sp
                )
                Text(
                    text = "💥 Targets need 2 hits",
                    color = Color.Yellow,
                    fontSize = 12.sp
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val (iconRes, onClickAction, description) = when {
                    !isPlaying -> Triple(R.drawable.play_btn, onStartGame, "Start Game")
                    isPaused -> Triple(R.drawable.play_btn, onPauseGame, "Resume Game")
                    else -> Triple(R.drawable.pause_btn, onPauseGame, "Pause Game")
                }

                CustomImageButton(
                    resourceId = iconRes,
                    onClick = onClickAction,
                    contentDescription = description
                )

                CustomImageButton(
                    resourceId = R.drawable.btn_restart,
                    onClick = onRestartGame,
                    contentDescription = "Restart Game"
                )

                CustomImageButton(
                    resourceId = R.drawable.btn_exit,
                    onClick = onNavigateBack,
                    contentDescription = "Exit Game"
                )
            }
        }
    }
}

@Composable
private fun GameCanvas(
    gameState: GameState,
    shipImage: ImageBitmap,
    rocketImage: ImageBitmap,
    backgroundImage: ImageBitmap,
    targetImages: Map<TargetColor, ImageBitmap>,
    onSizeChanged: (IntSize) -> Unit,
    onShipMove: (Float) -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }
    var lastDragX by remember { mutableFloatStateOf(0f) }
    
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged(onSizeChanged)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        lastDragX = offset.x
                    },
                    onDragEnd = {
                        isDragging = false
                    }
                ) { _, dragAmount ->
                    if (isDragging) {
                        onShipMove(dragAmount.x * 0.5f)
                    }
                }
            }
    ) {
        drawGame(gameState, shipImage, rocketImage, backgroundImage, targetImages)
    }
}

private fun DrawScope.drawGame(
    gameState: GameState,
    shipImage: ImageBitmap,
    rocketImage: ImageBitmap,
    backgroundImage: ImageBitmap,
    targetImages: Map<TargetColor, ImageBitmap>
) {
    drawImage(
        image = backgroundImage,
        dstOffset = androidx.compose.ui.unit.IntOffset(0, 0),
        dstSize = IntSize(
            size.width.toInt(),
            size.height.toInt()
        )
    )

    drawShip(gameState.ship, shipImage)

    gameState.rockets.forEach { rocket ->
        drawRocket(rocket, rocketImage)
    }

    gameState.targets.forEach { target ->
        targetImages[target.color]?.let { image ->
            drawTarget(target, image)
        }
    }
}

private fun DrawScope.drawShip(ship: Ship, shipImage: ImageBitmap) {
    drawImage(
        image = shipImage,
        dstOffset = androidx.compose.ui.unit.IntOffset(
            ship.position.x.toInt(),
            ship.position.y.toInt()
        ),
        dstSize = IntSize(
            ship.size.toInt(),
            ship.size.toInt()
        )
    )
}

private fun DrawScope.drawRocket(rocket: Rocket, rocketImage: ImageBitmap) {
    drawImage(
        image = rocketImage,
        dstOffset = androidx.compose.ui.unit.IntOffset(
            (rocket.position.x - rocket.size / 2f).toInt(),
            (rocket.position.y - rocket.size / 2f).toInt()
        ),
        dstSize = IntSize(
            rocket.size.toInt(),
            rocket.size.toInt()
        )
    )
}

private fun DrawScope.drawTarget(target: Target, targetImage: ImageBitmap) {
    drawImage(
        image = targetImage,
        dstOffset = androidx.compose.ui.unit.IntOffset(
            (target.position.x - target.size / 2f).toInt(),
            (target.position.y - target.size / 2f).toInt()
        ),
        dstSize = IntSize(
            target.size.toInt(),
            target.size.toInt()
        )
    )
}

@Composable
private fun GameOverScreen(
    score: Int,
    gameOverReason: GameOverReason,
    onRestartGame: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val reasonText: String = when (gameOverReason) {
        GameOverReason.SHIP_COLLISION -> "💥 Your ship was destroyed!"
        GameOverReason.TARGET_REACHED_BOTTOM -> "⚠️ The enemy broke through the defenses!"
        GameOverReason.NONE -> ""
    }

    val scrim = Brush.verticalGradient(
        colors = listOf(
            Color.Black.copy(alpha = 0.85f),
            Color.Black.copy(alpha = 0.75f)
        )
    )
    val cardShape = RoundedCornerShape(24.dp)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.tertiary
        )
    )

    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scrim),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(24.dp)
                .border(BorderStroke(2.dp, borderBrush), cardShape)
                .clip(cardShape)
                .scale(pulse),
            shape = cardShape,
            elevation = CardDefaults.cardElevation(10.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f)
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 28.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "GAME OVER",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Score: $score",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
                )
                if (reasonText.isNotEmpty()) {
                    Text(
                        text = reasonText,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "✨", fontSize = 20.sp)
                    Text(text = "🚀", fontSize = 20.sp)
                    Text(text = "🌌", fontSize = 20.sp)
                    Text(text = "⭐", fontSize = 20.sp)
                }

                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onRestartGame,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(text = "Play Again")
                    }
                    OutlinedButton(
                        onClick = onNavigateBack,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.secondary
                        ),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
                    ) {
                        Text(text = "Main Menu")
                    }
                }
            }
        }
    }
}
