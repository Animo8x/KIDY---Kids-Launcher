package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalStrings
import com.example.ui.components.KidySoundEffects
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.LocalKidyCharacter
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

private data class GridPos(val x: Int, val y: Int)

private enum class WormDir { UP, DOWN, LEFT, RIGHT }

@Composable
fun WormMiniGame(
    soundsEnabled: Boolean,
    onScoreProgress: (funGain: Float, energyCost: Float) -> Boolean
) {
    val strings = LocalStrings.current
    val character = LocalKidyCharacter.current
    val gridSize = 10

    var worm by remember { mutableStateOf(listOf(GridPos(5, 5), GridPos(4, 5), GridPos(3, 5))) }
    var dir by remember { mutableStateOf(WormDir.RIGHT) }
    var nextDir by remember { mutableStateOf(WormDir.RIGHT) }
    var food by remember { mutableStateOf(GridPos(7, 3)) }
    var score by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }

    fun resetGame() {
        worm = listOf(GridPos(5, 5), GridPos(4, 5), GridPos(3, 5))
        dir = WormDir.RIGHT
        nextDir = WormDir.RIGHT
        food = GridPos(Random.nextInt(gridSize), Random.nextInt(gridSize))
        score = 0
        gameOver = false
    }

    LaunchedEffect(gameOver) {
        while (!gameOver) {
            delay(320L)
            dir = nextDir
            val head = worm.first()
            val rawNext = when (dir) {
                WormDir.UP -> GridPos(head.x, (head.y - 1 + gridSize) % gridSize)
                WormDir.DOWN -> GridPos(head.x, (head.y + 1) % gridSize)
                WormDir.LEFT -> GridPos((head.x - 1 + gridSize) % gridSize, head.y)
                WormDir.RIGHT -> GridPos((head.x + 1) % gridSize, head.y)
            }
            if (worm.dropLast(1).contains(rawNext)) {
                gameOver = true
                KidySoundEffects.playTiredRefusal(soundsEnabled)
            } else {
                val ate = rawNext == food
                val grown = if (ate) listOf(rawNext) + worm else listOf(rawNext) + worm.dropLast(1)
                worm = grown
                if (ate) {
                    score += 1
                    KidySoundEffects.playGamePoint(soundsEnabled)
                    val openCells = buildList {
                        for (x in 0 until gridSize) for (y in 0 until gridSize) {
                            val p = GridPos(x, y)
                            if (p !in grown) add(p)
                        }
                    }
                    if (openCells.isNotEmpty()) {
                        food = openCells.random()
                    }
                    if (!onScoreProgress(3.2f, 1.6f)) {
                        gameOver = true
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = strings.houseScoreLabel(score),
            style = MaterialTheme.typography.titleMedium,
            color = KidyInkDark
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 6.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFFE9F5EC))
                .pointerInput(Unit) {
                    detectDragGestures { _, drag ->
                        if (abs(drag.x) > abs(drag.y)) {
                            if (drag.x > 12 && dir != WormDir.LEFT) nextDir = WormDir.RIGHT
                            else if (drag.x < -12 && dir != WormDir.RIGHT) nextDir = WormDir.LEFT
                        } else {
                            if (drag.y > 12 && dir != WormDir.UP) nextDir = WormDir.DOWN
                            else if (drag.y < -12 && dir != WormDir.DOWN) nextDir = WormDir.UP
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                val cellW = size.width / gridSize
                val cellH = size.height / gridSize
                // Subtle grid dots
                for (gx in 0 until gridSize) {
                    for (gy in 0 until gridSize) {
                        drawCircle(
                            color = Color(0xFFD2E8D8),
                            radius = 2.5f,
                            center = Offset((gx + 0.5f) * cellW, (gy + 0.5f) * cellH)
                        )
                    }
                }
                // Apple food
                val fx = (food.x + 0.5f) * cellW
                val fy = (food.y + 0.5f) * cellH
                drawCircle(color = Color(0xFFEF4444), radius = cellW * 0.36f, center = Offset(fx, fy))
                drawCircle(color = Color(0xFF22C55E), radius = cellW * 0.12f, center = Offset(fx + cellW * 0.1f, fy - cellH * 0.34f))

                // Worm segments
                worm.forEachIndexed { idx, seg ->
                    val cx = (seg.x + 0.5f) * cellW
                    val cy = (seg.y + 0.5f) * cellH
                    val radius = if (idx == 0) cellW * 0.43f else cellW * 0.36f
                    drawCircle(
                        color = if (idx == 0) Color(character.bodyColor.darkHex) else Color(character.bodyColor.mainHex),
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                    if (idx == 0) {
                        drawCircle(Color.White, radius * 0.22f, Offset(cx - radius * 0.3f, cy - radius * 0.2f))
                        drawCircle(Color.White, radius * 0.22f, Offset(cx + radius * 0.3f, cy - radius * 0.2f))
                    }
                }
            }

            if (gameOver) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = KidyPureWhite.copy(alpha = 0.94f),
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(strings.houseScoreLabel(score), style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = { resetGame() }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.housePlayAgain)
                        }
                    }
                }
            }
        }

        // Physical D-Pad in LTR so Left is always Left and Right is always Right
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    onClick = { if (dir != WormDir.DOWN) nextDir = WormDir.UP },
                    shape = CircleShape,
                    color = KidyPureWhite,
                    shadowElevation = 3.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Up", tint = KidyInkDark)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                    Surface(
                        onClick = { if (dir != WormDir.RIGHT) nextDir = WormDir.LEFT },
                        shape = CircleShape,
                        color = KidyPureWhite,
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Left", tint = KidyInkDark)
                        }
                    }
                    Surface(
                        onClick = { if (dir != WormDir.LEFT) nextDir = WormDir.RIGHT },
                        shape = CircleShape,
                        color = KidyPureWhite,
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Right", tint = KidyInkDark)
                        }
                    }
                }
                Surface(
                    onClick = { if (dir != WormDir.UP) nextDir = WormDir.DOWN },
                    shape = CircleShape,
                    color = KidyPureWhite,
                    shadowElevation = 3.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Down", tint = KidyInkDark)
                    }
                }
            }
        }
    }
}

private data class FallingStar(
    val id: Int,
    val xNorm: Float,
    val yNorm: Float,
    val speed: Float
)

@Composable
fun StarCatcherMiniGame(
    soundsEnabled: Boolean,
    onScoreProgress: (funGain: Float, energyCost: Float) -> Boolean
) {
    val strings = LocalStrings.current
    val character = LocalKidyCharacter.current
    var basketX by remember { mutableFloatStateOf(0.5f) }
    var stars by remember { mutableStateOf(listOf(FallingStar(1, 0.3f, 0.05f, 0.015f))) }
    var score by remember { mutableIntStateOf(0) }
    var nextId by remember { mutableIntStateOf(2) }
    var active by remember { mutableStateOf(true) }

    LaunchedEffect(active) {
        var tick = 0
        while (active) {
            delay(40L)
            tick++
            val updated = mutableListOf<FallingStar>()
            for (s in stars) {
                val ny = s.yNorm + s.speed
                if (ny in 0.80f..0.92f && abs(s.xNorm - basketX) < 0.14f) {
                    score += 1
                    KidySoundEffects.playGamePoint(soundsEnabled)
                    if (!onScoreProgress(2.5f, 1.3f)) {
                        active = false
                    }
                } else if (ny < 1.02f) {
                    updated.add(s.copy(yNorm = ny))
                }
            }
            if (tick % 22 == 0) {
                updated.add(
                    FallingStar(
                        id = nextId++,
                        xNorm = 0.12f + Random.nextFloat() * 0.76f,
                        yNorm = 0f,
                        speed = 0.014f + Random.nextFloat() * 0.008f
                    )
                )
            }
            stars = updated
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = strings.houseScoreLabel(score),
            style = MaterialTheme.typography.titleMedium,
            color = KidyInkDark
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1F2A44))
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        basketX = (basketX + dragAmount.x / size.width.toFloat()).coerceIn(0.12f, 0.88f)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        basketX = (pos.x / size.width.toFloat()).coerceIn(0.12f, 0.88f)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Falling 5-point stars
                stars.forEach { star ->
                    val cx = star.xNorm * w
                    val cy = star.yNorm * h
                    val rOuter = 24f
                    val rInner = 11f
                    val starPath = Path()
                    for (i in 0 until 10) {
                        val angle = Math.toRadians((i * 36 - 90).toDouble())
                        val r = if (i % 2 == 0) rOuter else rInner
                        val px = cx + (r * kotlin.math.cos(angle)).toFloat()
                        val py = cy + (r * kotlin.math.sin(angle)).toFloat()
                        if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                    }
                    starPath.close()
                    drawPath(starPath, color = Color(0xFFFDE047))
                }

                // Basket colored with KIDY's customized color!
                val bw = w * 0.22f
                val bx = basketX * w - bw / 2f
                val by = h * 0.84f
                drawRoundRect(
                    color = Color(character.bodyColor.mainHex),
                    topLeft = Offset(bx, by),
                    size = Size(bw, 34f),
                    cornerRadius = CornerRadius(16f, 16f)
                )
            }
        }
    }
}

private data class PopBubble(
    val id: Int,
    val xNorm: Float,
    val yNorm: Float,
    val radius: Float,
    val color: Color
)

@Composable
fun BubblePopMiniGame(
    soundsEnabled: Boolean,
    onScoreProgress: (funGain: Float, energyCost: Float) -> Boolean
) {
    val strings = LocalStrings.current
    val palette = listOf(Color(0xFF7DD3FC), Color(0xFFA7F3D0), Color(0xFFFDE68A), Color(0xFFFBCFE8), Color(0xFFDDD6FE))
    var bubbles by remember { mutableStateOf(emptyList<PopBubble>()) }
    var score by remember { mutableIntStateOf(0) }
    var nextId by remember { mutableIntStateOf(1) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var active by remember { mutableStateOf(true) }

    LaunchedEffect(active) {
        var tick = 0
        while (active) {
            delay(45L)
            tick++
            val moved = bubbles.mapNotNull { b ->
                val ny = b.yNorm - 0.011f
                if (ny < -0.08f) null else b.copy(yNorm = ny)
            }.toMutableList()
            if (tick % 14 == 0 && moved.size < 8) {
                moved.add(
                    PopBubble(
                        id = nextId++,
                        xNorm = 0.14f + Random.nextFloat() * 0.72f,
                        yNorm = 1.02f,
                        radius = 36f + Random.nextFloat() * 20f,
                        color = palette.random()
                    )
                )
            }
            bubbles = moved
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = strings.houseScoreLabel(score),
            style = MaterialTheme.typography.titleMedium,
            color = KidyInkDark
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFEAF6FA))
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (canvasSize.width <= 0 || canvasSize.height <= 0) return@detectTapGestures
                        val hit = bubbles.lastOrNull { b ->
                            val bx = b.xNorm * canvasSize.width
                            val by = b.yNorm * canvasSize.height
                            hypot(offset.x - bx, offset.y - by) <= b.radius * 1.45f
                        }
                        if (hit != null) {
                            bubbles = bubbles.filterNot { it.id == hit.id }
                            score += 1
                            KidySoundEffects.playBubblePop(soundsEnabled)
                            if (!onScoreProgress(2.2f, 1.1f)) {
                                active = false
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                bubbles.forEach { b ->
                    val center = Offset(b.xNorm * size.width, b.yNorm * size.height)
                    drawCircle(color = b.color.copy(alpha = 0.78f), radius = b.radius, center = center)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.7f),
                        radius = b.radius * 0.28f,
                        center = Offset(center.x - b.radius * 0.32f, center.y - b.radius * 0.32f)
                    )
                }
            }
        }
    }
}
