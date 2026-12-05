package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyMascot
import com.example.ui.components.KidyMood
import com.example.ui.components.KidySoundEffects
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.LocalKidyCharacter
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.random.Random

private data class MemoryCard(
    val id: Int,
    val emoji: String,
    val revealed: Boolean = false,
    val matched: Boolean = false
)

@Composable
fun MemoryMatchMiniGame(
    soundsEnabled: Boolean,
    onScoreProgress: (funGain: Float, energyCost: Float) -> Boolean
) {
    val strings = LocalStrings.current
    val emojis = listOf("🐶", "🐱", "🐰", "🦊", "🐼", "🦁")
    var cards by remember {
        mutableStateOf(
            (emojis + emojis).shuffled().mapIndexed { idx, e -> MemoryCard(idx, e) }
        )
    }
    var firstIndex by remember { mutableStateOf<Int?>(null) }
    var locked by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }

    fun resetMemory() {
        cards = (emojis + emojis).shuffled().mapIndexed { idx, e -> MemoryCard(idx, e) }
        firstIndex = null
        locked = false
    }

    val allMatched = cards.all { it.matched }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.houseScoreLabel(score), style = MaterialTheme.typography.titleMedium, color = KidyInkDark)
            if (allMatched) {
                Button(onClick = { resetMemory() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.housePlayAgain)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            itemsIndexed(cards, key = { _, item -> item.id }) { index, card ->
                val isShown = card.revealed || card.matched
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = when {
                        card.matched -> Color(0xFFD1FAE5)
                        isShown -> KidyPureWhite
                        else -> Color(0xFF93C5FD)
                    },
                    border = BorderStroke(1.5.dp, Color.White),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .aspectRatio(0.95f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = !locked && !isShown) {
                            val updated = cards.toMutableList()
                            updated[index] = card.copy(revealed = true)
                            cards = updated
                            val first = firstIndex
                            if (first == null) {
                                firstIndex = index
                                KidySoundEffects.playPeekBoop(soundsEnabled)
                            } else {
                                locked = true
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isShown) card.emoji else "❓",
                            fontSize = if (isShown) 30.sp else 24.sp
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(locked) {
        if (locked) {
            val revealedIndices = cards.mapIndexedNotNull { i, c -> if (c.revealed && !c.matched) i else null }
            if (revealedIndices.size == 2) {
                val a = revealedIndices[0]
                val b = revealedIndices[1]
                if (cards[a].emoji == cards[b].emoji) {
                    KidySoundEffects.playGamePoint(soundsEnabled)
                    cards = cards.mapIndexed { i, c ->
                        if (i == a || i == b) c.copy(matched = true, revealed = false) else c
                    }
                    score += 1
                    onScoreProgress(4.0f, 1.5f)
                } else {
                    delay(620L)
                    cards = cards.mapIndexed { i, c ->
                        if (i == a || i == b) c.copy(revealed = false) else c
                    }
                }
            }
            firstIndex = null
            locked = false
        }
    }
}

@Composable
fun KidyJumpMiniGame(
    soundsEnabled: Boolean,
    onScoreProgress: (funGain: Float, energyCost: Float) -> Boolean
) {
    val strings = LocalStrings.current
    var jumpHeightNorm by remember { mutableFloatStateOf(0f) } // 0 = ground, >0 = air
    var velocity by remember { mutableFloatStateOf(0f) }
    var obstacleX by remember { mutableFloatStateOf(1.1f) }
    var score by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }

    fun resetJump() {
        jumpHeightNorm = 0f
        velocity = 0f
        obstacleX = 1.1f
        score = 0
        gameOver = false
    }

    LaunchedEffect(gameOver) {
        while (!gameOver) {
            delay(28L)
            // Physics update
            if (jumpHeightNorm > 0f || velocity != 0f) {
                jumpHeightNorm += velocity
                velocity -= 0.0085f
                if (jumpHeightNorm <= 0f) {
                    jumpHeightNorm = 0f
                    velocity = 0f
                }
            }

            // Move obstacle left
            val prevX = obstacleX
            obstacleX -= 0.022f
            if (prevX >= 0.24f && obstacleX < 0.24f && jumpHeightNorm > 0.14f) {
                // Cleared block!
                score += 1
                KidySoundEffects.playGamePoint(soundsEnabled)
                if (!onScoreProgress(2.8f, 1.4f)) {
                    gameOver = true
                }
            }
            // Collision check near KIDY (x ~ 0.24)
            if (obstacleX in 0.16f..0.32f && jumpHeightNorm < 0.14f) {
                gameOver = true
                KidySoundEffects.playTiredRefusal(soundsEnabled)
            }
            if (obstacleX < -0.15f) {
                obstacleX = 1.05f + Random.nextFloat() * 0.25f
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(strings.houseScoreLabel(score), style = MaterialTheme.typography.titleMedium, color = KidyInkDark)
            Text(strings.houseTapToJump, style = MaterialTheme.typography.labelLarge, color = KidyInkDark.copy(alpha = 0.7f))
        }
        Spacer(modifier = Modifier.height(6.dp))

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFEAF6FC))
                .pointerInput(gameOver) {
                    detectTapGestures {
                        if (!gameOver && jumpHeightNorm <= 0.01f) {
                            velocity = 0.095f
                            KidySoundEffects.playPeekBoop(soundsEnabled)
                        }
                    }
                }
        ) {
            val density = LocalDensity.current
            val heightPx = with(density) { maxHeight.toPx() }
            val widthPx = with(density) { maxWidth.toPx() }
            val groundY = heightPx * 0.78f

            Canvas(modifier = Modifier.fillMaxSize()) {
                // Grass ground
                drawRect(
                    color = Color(0xFFA7F3D0),
                    topLeft = Offset(0f, groundY),
                    size = Size(size.width, size.height - groundY)
                )
                // Toy block obstacle
                val obsPxX = obstacleX * size.width
                drawRoundRect(
                    color = Color(0xFFF59E0B),
                    topLeft = Offset(obsPxX - 24f, groundY - 56f),
                    size = Size(48f, 56f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }

            // Customized KIDY running & jumping!
            val kidyOffsetY = (groundY - (jumpHeightNorm * heightPx * 0.75f)).roundToInt() - with(density) { 82.dp.toPx() }.roundToInt()
            val kidyOffsetX = (widthPx * 0.14f).roundToInt()
            Box(
                modifier = Modifier.offset { IntOffset(kidyOffsetX, kidyOffsetY) }
            ) {
                KidyMascot(
                    size = 84.dp,
                    mood = if (jumpHeightNorm > 0.05f) KidyMood.DANCING else KidyMood.HAPPY
                )
            }

            if (gameOver) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = KidyPureWhite.copy(alpha = 0.94f),
                    shadowElevation = 6.dp,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(strings.houseScoreLabel(score), style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = { resetJump() }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.housePlayAgain)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TicTacToeMiniGame(
    soundsEnabled: Boolean,
    onScoreProgress: (funGain: Float, energyCost: Float) -> Boolean
) {
    val strings = LocalStrings.current
    val character = LocalKidyCharacter.current
    // 0 = empty, 1 = child (⭐), 2 = KIDY (💙)
    var board by remember { mutableStateOf(List(9) { 0 }) }
    var kidyThinking by remember { mutableStateOf(false) }

    fun checkWinner(b: List<Int>): Int? {
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (line in lines) {
            val v = b[line[0]]
            if (v != 0 && v == b[line[1]] && v == b[line[2]]) return v
        }
        return if (b.none { it == 0 }) 0 else null
    }

    val winner = checkWinner(board)

    LaunchedEffect(kidyThinking) {
        if (kidyThinking && winner == null) {
            delay(420L)
            val empty = board.mapIndexedNotNull { idx, v -> if (v == 0) idx else null }
            if (empty.isNotEmpty()) {
                val move = empty.random()
                val next = board.toMutableList()
                next[move] = 2
                board = next
                KidySoundEffects.playPeekBoop(soundsEnabled)
                val res = checkWinner(next)
                if (res != null) {
                    KidySoundEffects.playGamePoint(soundsEnabled)
                    onScoreProgress(if (res == 1) 7f else 5f, 2f)
                }
            }
            kidyThinking = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = when (winner) {
                1 -> strings.houseYouWin
                2 -> strings.houseKidyWins
                0 -> strings.houseDraw
                else -> strings.houseGameTicTacToe
            },
            style = MaterialTheme.typography.headlineMedium,
            color = KidyInkDark
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (r in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val v = board[idx]
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = when (v) {
                                1 -> Color(0xFFFEF3C7)
                                2 -> Color(character.bodyColor.bellyHex)
                                else -> KidyPureWhite
                            },
                            border = BorderStroke(2.dp, Color(character.bodyColor.mainHex).copy(alpha = 0.45f)),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(enabled = v == 0 && !kidyThinking && winner == null) {
                                    val next = board.toMutableList()
                                    next[idx] = 1
                                    board = next
                                    KidySoundEffects.playGamePoint(soundsEnabled)
                                    val res = checkWinner(next)
                                    if (res != null) {
                                        onScoreProgress(if (res == 1) 7f else 5f, 2f)
                                    } else {
                                        kidyThinking = true
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = when (v) {
                                        1 -> "⭐"
                                        2 -> "💙"
                                        else -> ""
                                    },
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                board = List(9) { 0 }
                kidyThinking = false
            },
            shape = RoundedCornerShape(20.dp)
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.housePlayAgain)
        }
    }
}
