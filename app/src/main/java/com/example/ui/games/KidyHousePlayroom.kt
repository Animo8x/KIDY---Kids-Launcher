package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.KidyPetState
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyMascot
import com.example.ui.components.KidyMood
import com.example.ui.components.KidySoundEffects
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyPureWhite

private data class MiniGameEntry(
    val type: MiniGameType,
    val emoji: String,
    val tint: Color
)

@Composable
fun KidyHousePlayroom(
    petState: KidyPetState,
    soundsEnabled: Boolean,
    onScoreProgress: (funGain: Float, energyCost: Float) -> Boolean,
    onShowTiredWarning: () -> Unit
) {
    val strings = LocalStrings.current
    var activeGame by remember { mutableStateOf<MiniGameType?>(null) }

    val games = listOf(
        MiniGameEntry(MiniGameType.WORM, "🐛", Color(0xFFD1FAE5)),
        MiniGameEntry(MiniGameType.STAR_CATCHER, "⭐", Color(0xFFFEF3C7)),
        MiniGameEntry(MiniGameType.BUBBLE_POP, "🫧", Color(0xFFE0F2FE)),
        MiniGameEntry(MiniGameType.MEMORY_MATCH, "🃏", Color(0xFFEDE9FE)),
        MiniGameEntry(MiniGameType.KIDY_JUMP, "🏃", Color(0xFFFFEDD5)),
        MiniGameEntry(MiniGameType.TIC_TAC_TOE, "⭕", Color(0xFFFCE7F3))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(KidyHousePalette.PlayroomTop, KidyHousePalette.PlayroomWall)
                )
            )
    ) {
        val current = activeGame
        if (current == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    KidyMascot(
                        size = 86.dp,
                        isSleepy = petState.isTired || petState.isSleeping,
                        mood = if (petState.isTired || petState.isSleeping) KidyMood.SLEEPY else KidyMood.DANCING,
                        onTap = {
                            if (petState.isTired || petState.isSleeping) {
                                onShowTiredWarning()
                            } else {
                                KidySoundEffects.playHappyChime(soundsEnabled)
                            }
                        }
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = KidyPureWhite.copy(alpha = 0.94f),
                        border = BorderStroke(
                            1.5.dp,
                            if (petState.isTired) Color(0xFFEF4444) else KidyHousePalette.PlayroomAccent.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (petState.isTired || petState.isSleeping) strings.houseTiredSorry else strings.housePickMiniGame,
                            style = MaterialTheme.typography.titleMedium,
                            color = KidyInkDark,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    items(games, key = { it.type.name }) { entry ->
                        val title = when (entry.type) {
                            MiniGameType.WORM -> strings.houseGameWorm
                            MiniGameType.STAR_CATCHER -> strings.houseGameStars
                            MiniGameType.BUBBLE_POP -> strings.houseGameBubbles
                            MiniGameType.MEMORY_MATCH -> strings.houseGameMemory
                            MiniGameType.KIDY_JUMP -> strings.houseGameJump
                            MiniGameType.TIC_TAC_TOE -> strings.houseGameTicTacToe
                        }
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = KidyPureWhite,
                            border = BorderStroke(1.5.dp, entry.tint),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .clickable {
                                    if (petState.isTired || petState.isSleeping) {
                                        onShowTiredWarning()
                                    } else {
                                        KidySoundEffects.playPeekBoop(soundsEnabled)
                                        activeGame = entry.type
                                    }
                                }
                                .testTag("minigame_${entry.type.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 18.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = entry.tint,
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(entry.emoji, fontSize = 32.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = KidyInkDark,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Active Mini-Game Stage
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                Surface(
                    onClick = { activeGame = null },
                    shape = RoundedCornerShape(16.dp),
                    color = KidyPureWhite,
                    shadowElevation = 2.dp,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.houseBackToGames, tint = KidyInkDark)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.houseBackToGames, style = MaterialTheme.typography.labelLarge, color = KidyInkDark)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (current) {
                        MiniGameType.WORM -> WormMiniGame(soundsEnabled) { f, e ->
                            val ok = onScoreProgress(f, e)
                            if (!ok) {
                                activeGame = null
                                onShowTiredWarning()
                            }
                            ok
                        }
                        MiniGameType.STAR_CATCHER -> StarCatcherMiniGame(soundsEnabled) { f, e ->
                            val ok = onScoreProgress(f, e)
                            if (!ok) {
                                activeGame = null
                                onShowTiredWarning()
                            }
                            ok
                        }
                        MiniGameType.BUBBLE_POP -> BubblePopMiniGame(soundsEnabled) { f, e ->
                            val ok = onScoreProgress(f, e)
                            if (!ok) {
                                activeGame = null
                                onShowTiredWarning()
                            }
                            ok
                        }
                        MiniGameType.MEMORY_MATCH -> MemoryMatchMiniGame(soundsEnabled) { f, e ->
                            val ok = onScoreProgress(f, e)
                            if (!ok) {
                                activeGame = null
                                onShowTiredWarning()
                            }
                            ok
                        }
                        MiniGameType.KIDY_JUMP -> KidyJumpMiniGame(soundsEnabled) { f, e ->
                            val ok = onScoreProgress(f, e)
                            if (!ok) {
                                activeGame = null
                                onShowTiredWarning()
                            }
                            ok
                        }
                        MiniGameType.TIC_TAC_TOE -> TicTacToeMiniGame(soundsEnabled) { f, e ->
                            val ok = onScoreProgress(f, e)
                            if (!ok) {
                                activeGame = null
                                onShowTiredWarning()
                            }
                            ok
                        }
                    }
                }
            }
        }
    }
}
