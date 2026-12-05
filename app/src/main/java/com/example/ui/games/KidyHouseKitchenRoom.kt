package com.example.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlinx.coroutines.delay

@Composable
fun KidyHouseKitchenRoom(
    petState: KidyPetState,
    soundsEnabled: Boolean,
    onFeedFood: (KidyFoodItem) -> Unit,
    onShowTiredWarning: () -> Unit
) {
    val strings = LocalStrings.current
    var fridgeOpen by remember { mutableStateOf(false) }
    var lastEatenFood by remember { mutableStateOf<KidyFoodItem?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var chompAnim by remember { mutableStateOf(false) }

    val mascotScale by animateFloatAsState(
        targetValue = if (chompAnim) 1.10f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        label = "kitchen_chomp"
    )

    LaunchedEffect(chompAnim) {
        if (chompAnim) {
            delay(480L)
            chompAnim = false
        }
    }

    LaunchedEffect(statusText) {
        if (statusText != null) {
            delay(2200L)
            statusText = null
            lastEatenFood = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(KidyHousePalette.KitchenTop, KidyHousePalette.KitchenWall)
                )
            )
    ) {
        // Cozy Kitchen Backdrop Illustration: Window, Wall Trim & Floor
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val floorY = h * 0.62f

            // Floor
            drawRect(
                color = KidyHousePalette.KitchenFloor,
                topLeft = Offset(0f, floorY),
                size = Size(w, h - floorY)
            )
            // Soft baseboard trim
            drawRect(
                color = Color(0xFFD3BE9F),
                topLeft = Offset(0f, floorY - 10f),
                size = Size(w, 12f)
            )

            // Kitchen Window (top-left area)
            val winW = w * 0.30f
            val winH = h * 0.18f
            val winX = w * 0.08f
            val winY = h * 0.07f
            drawRoundRect(
                color = Color(0xFFD8ECF8),
                topLeft = Offset(winX, winY),
                size = Size(winW, winH),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = Color(0xFFC7A882),
                topLeft = Offset(winX, winY),
                size = Size(winW, winH),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 7f)
            )
            drawLine(
                color = Color(0xFFC7A882),
                start = Offset(winX + winW / 2f, winY),
                end = Offset(winX + winW / 2f, winY + winH),
                strokeWidth = 5f
            )
            drawLine(
                color = Color(0xFFC7A882),
                start = Offset(winX, winY + winH / 2f),
                end = Offset(winX + winW, winY + winH / 2f),
                strokeWidth = 5f
            )
        }

        // Main Kitchen Stage: Seated KIDY at Chair & Table + Interactive Fridge beside him
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Subtle floating speech feedback
            AnimatedVisibility(visible = statusText != null || petState.isTired) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = KidyPureWhite.copy(alpha = 0.94f),
                    border = BorderStroke(
                        1.5.dp,
                        if (petState.isTired) Color(0xFFEF4444) else KidyHousePalette.KitchenAccent
                    ),
                    shadowElevation = 3.dp
                ) {
                    Text(
                        text = statusText ?: if (petState.isTired) strings.houseTiredSorry else "",
                        style = MaterialTheme.typography.titleMedium,
                        color = KidyInkDark,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.55f))

            // Scene Row: KIDY sitting on Chair behind Table  |  Interactive Fridge on the side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                // Chair + Seated KIDY + Dining Table + Plate
                Box(
                    modifier = Modifier.width(210.dp).height(245.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Chair Backrest behind KIDY
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
                            .size(width = 112.dp, height = 118.dp)
                            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
                            .background(Color(0xFFC89B6E))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xFFD6AD84))
                        )
                    }

                    // Customized KIDY seated on the chair!
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-24).dp)
                            .scale(mascotScale)
                    ) {
                        KidyMascot(
                            size = 132.dp,
                            isSleepy = petState.isSleeping || petState.isTired,
                            mood = when {
                                petState.isSleeping || petState.isTired -> KidyMood.SLEEPY
                                chompAnim -> KidyMood.DANCING
                                else -> KidyMood.HAPPY
                            },
                            onTap = {
                                if (petState.isTired || petState.isSleeping) {
                                    onShowTiredWarning()
                                } else {
                                    KidySoundEffects.playHappyChime(soundsEnabled)
                                }
                            }
                        )
                    }

                    // Dining Table + Plate in front of KIDY
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        // Plate with current food emoji
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = KidyPureWhite,
                            border = BorderStroke(2.dp, Color(0xFFD9E2EC)),
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(width = 76.dp, height = 30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = lastEatenFood?.emoji ?: "🍽️",
                                    fontSize = 18.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        // Wooden Table Top
                        Box(
                            modifier = Modifier
                                .width(196.dp)
                                .height(22.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFB88352))
                        )
                        // Table Legs
                        Row(
                            modifier = Modifier.width(156.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(54.dp)
                                    .background(Color(0xFF9F6D40))
                            )
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(54.dp)
                                    .background(Color(0xFF9F6D40))
                            )
                        }
                    }
                }

                // Interactive Fridge standing right next to KIDY's table
                Surface(
                    onClick = {
                        KidySoundEffects.playFridgeOpen(soundsEnabled)
                        fridgeOpen = !fridgeOpen
                    },
                    shape = RoundedCornerShape(24.dp),
                    color = if (fridgeOpen) Color(0xFFE7F5FA) else Color(0xFFFDFEFF),
                    border = BorderStroke(
                        2.5.dp,
                        if (fridgeOpen) KidyHousePalette.KitchenAccent else Color(0xFFCBD5E1)
                    ),
                    shadowElevation = 5.dp,
                    modifier = Modifier
                        .width(110.dp)
                        .height(198.dp)
                        .testTag("kitchen_fridge_button")
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Freezer section
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFE8F2F8),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(6.dp)
                                        .height(24.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xFF94A3B8))
                                )
                            }
                        }

                        // Fridge body with icon + handle
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Kitchen,
                                contentDescription = strings.houseFridgeTitle,
                                tint = KidyHousePalette.KitchenAccent,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "15 🍎",
                                style = MaterialTheme.typography.labelLarge,
                                color = KidyInkDark,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFF94A3B8))
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!fridgeOpen) {
                Surface(
                    onClick = {
                        KidySoundEffects.playFridgeOpen(soundsEnabled)
                        fridgeOpen = true
                    },
                    shape = RoundedCornerShape(22.dp),
                    color = KidyPureWhite.copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, KidyHousePalette.KitchenAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("kitchen_open_fridge_hint")
                ) {
                    Text(
                        text = strings.houseFridgeOpenHint,
                        style = MaterialTheme.typography.titleMedium,
                        color = KidyInkDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(0.35f))
            }

            // Expandable 15-Food Fridge Tray
            AnimatedVisibility(
                visible = fridgeOpen,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = KidyPureWhite.copy(alpha = 0.96f),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(235.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.houseFridgeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = KidyInkDark,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { fridgeOpen = false },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = KidyInkDark)
                            }
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 86.dp),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        ) {
                            items(KidyFridgeFoods, key = { it.id }) { food ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0xFFFDF8F0),
                                    border = BorderStroke(1.dp, Color(0xFFEDDDC8)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            if (petState.isTired || petState.isSleeping) {
                                                onShowTiredWarning()
                                            } else if (petState.hunger >= 99.5f) {
                                                KidySoundEffects.playPeekBoop(soundsEnabled)
                                                statusText = strings.houseAlreadyFull
                                            } else {
                                                lastEatenFood = food
                                                chompAnim = true
                                                statusText = "${strings.houseYumMessage} +${food.hungerGain.toInt()}"
                                                KidySoundEffects.playEatChomp(soundsEnabled)
                                                onFeedFood(food)
                                            }
                                        }
                                        .testTag("fridge_food_${food.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(food.emoji, fontSize = 26.sp)
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = food.localizedName(strings.language),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KidyInkDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
