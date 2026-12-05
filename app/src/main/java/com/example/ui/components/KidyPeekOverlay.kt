package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.LocalKidyCharacter
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay

/**
 * Every 30 seconds, KIDY playfully peeks out from the physical RIGHT edge of the
 * screen, raises his hand and waves, shares a funny outfit-themed greeting, and slides back out.
 */
@Composable
fun KidyRightEdgePeekOverlay(
    soundsEnabled: Boolean,
    enabled: Boolean = true
) {
    val strings = LocalStrings.current
    val character = LocalKidyCharacter.current
    val peekMessages = remember(strings, character.outfit) {
        strings.outfitPeekMessages[character.outfit] ?: strings.kidyPeekMessages
    }
    val appLayoutDirection = if (strings.language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    var isPeeking by remember { mutableStateOf(false) }
    var messageIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(enabled, character.outfit) {
        if (!enabled) {
            isPeeking = false
            return@LaunchedEffect
        }
        while (true) {
            // Every 30 seconds = 30,000 ms
            delay(30_000L)
            messageIndex = (messageIndex + 1) % peekMessages.size
            isPeeking = true
            KidySoundEffects.playPeekBoop(soundsEnabled)
            delay(5_500L)
            isPeeking = false
        }
    }

    // Force LTR container so Alignment.CenterEnd is ALWAYS the physical right edge of the screen
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.CenterEnd
        ) {
            AnimatedVisibility(
                visible = isPeeking,
                enter = slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(550)
                ) + fadeIn(tween(300)),
                exit = slideOutHorizontally(
                    targetOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(500)
                ) + fadeOut(tween(300))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 0.dp)
                ) {
                    // Speech bubble keeps user's language direction (RTL for Arabic, LTR for English)
                    CompositionLocalProvider(LocalLayoutDirection provides appLayoutDirection) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = KidyPureWhite.copy(alpha = 0.96f),
                            shadowElevation = 8.dp,
                            border = BorderStroke(2.5.dp, Color(character.bodyColor.mainHex)),
                            modifier = Modifier.widthIn(max = 215.dp)
                        ) {
                            Text(
                                text = peekMessages[messageIndex % peekMessages.size],
                                style = MaterialTheme.typography.titleMedium,
                                color = KidyInkDark,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // KIDY peeking playfully from the right edge with waving arm
                    Box(
                        modifier = Modifier
                            .offset(x = 22.dp)
                            .rotate(-18f)
                    ) {
                        KidyMascot(
                            size = 112.dp,
                            mood = KidyMood.WAVING_BIG,
                            onTap = {
                                KidySoundEffects.playHappyChime(soundsEnabled)
                                isPeeking = false
                            }
                        )
                    }
                }
            }
        }
    }
}
