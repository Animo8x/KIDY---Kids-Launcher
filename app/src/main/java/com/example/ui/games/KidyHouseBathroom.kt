package com.example.ui.games

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shower
import androidx.compose.material.icons.rounded.Soap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
fun KidyHouseBathroom(
    petState: KidyPetState,
    soundsEnabled: Boolean,
    onWashTick: (Float) -> Unit
) {
    val strings = LocalStrings.current
    var soapLevel by remember { mutableFloatStateOf(0f) } // 0..100 foam on KIDY
    var showerActive by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "shower_drops")
    val dropProgress = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drops"
    )

    // When shower is active, steadily rinse bubbles & gradually raise hygiene!
    LaunchedEffect(showerActive) {
        if (showerActive) {
            KidySoundEffects.playSplashShower(soundsEnabled)
            repeat(8) {
                delay(380L)
                val boost = if (soapLevel > 10f) 3.2f else 1.8f
                soapLevel = (soapLevel - 16f).coerceAtLeast(0f)
                onWashTick(boost)
                if (it % 2 == 1) {
                    KidySoundEffects.playSplashShower(soundsEnabled)
                }
            }
            showerActive = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(KidyHousePalette.BathroomTop, KidyHousePalette.BathroomWall)
                )
            )
    ) {
        // Subtle Bathroom Tiles + Floor + Shower Head + Bathtub
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val floorY = h * 0.66f

            // Subtle wall tile lines
            val step = 64f
            var x = 0f
            while (x < w) {
                drawLine(Color.White.copy(alpha = 0.42f), Offset(x, 0f), Offset(x, floorY), 2f)
                x += step
            }
            var y = 0f
            while (y < floorY) {
                drawLine(Color.White.copy(alpha = 0.42f), Offset(0f, y), Offset(w, y), 2f)
                y += step
            }

            // Floor
            drawRect(
                color = KidyHousePalette.BathroomFloor,
                topLeft = Offset(0f, floorY),
                size = Size(w, h - floorY)
            )

            // Shower nozzle on top center
            val cx = w / 2f
            drawRect(Color(0xFF94A3B8), Offset(cx - 7f, 0f), Size(14f, 44f))
            drawRoundRect(
                color = Color(0xFFCBD5E1),
                topLeft = Offset(cx - 40f, 38f),
                size = Size(80f, 20f),
                cornerRadius = CornerRadius(12f, 12f)
            )

            // Animated Shower Water Droplets
            if (showerActive) {
                val p = dropProgress.value
                for (row in 0..4) {
                    for (col in -2..2) {
                        val dropX = cx + col * 24f + ((row % 2) * 8f - 4f)
                        val dropY = 72f + ((row * 58f + p * 280f) % (h * 0.44f))
                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = 0.72f),
                            radius = 5f,
                            center = Offset(dropX, dropY)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Hint Banner
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = KidyPureWhite.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, KidyHousePalette.BathroomAccent.copy(alpha = 0.4f))
            ) {
                Text(
                    text = if (petState.hygiene >= 96f && soapLevel <= 5f) {
                        strings.houseSparkleClean
                    } else {
                        strings.houseCleanHint
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = KidyInkDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            // Bathtub + Customized KIDY + Soap Bubbles + Mud spots
            Box(
                modifier = Modifier
                    .width(240.dp)
                    .height(235.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-12).dp)
                ) {
                    KidyMascot(
                        size = 148.dp,
                        isSleepy = petState.isSleeping,
                        mood = when {
                            petState.isSleeping -> KidyMood.SLEEPY
                            showerActive -> KidyMood.DANCING
                            petState.hygiene >= 92f -> KidyMood.STARRY_EYED
                            else -> KidyMood.HAPPY
                        },
                        onTap = {
                            soapLevel = (soapLevel + 28f).coerceAtMost(100f)
                            KidySoundEffects.playBubblePop(soundsEnabled)
                            onWashTick(1.5f)
                        }
                    )

                    // Mud spots if hygiene < 55
                    if (petState.hygiene < 55f) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(Color(0xFF9A6B42).copy(alpha = 0.55f), 11f, Offset(size.width * 0.36f, size.height * 0.62f))
                            drawCircle(Color(0xFF9A6B42).copy(alpha = 0.48f), 8f, Offset(size.width * 0.65f, size.height * 0.55f))
                        }
                    }

                    // Fluffy white soap bubbles overlay
                    if (soapLevel > 5f) {
                        val count = ((soapLevel / 100f) * 9).toInt().coerceIn(2, 9)
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val spots = listOf(
                                Offset(0.32f, 0.36f), Offset(0.66f, 0.34f), Offset(0.50f, 0.28f),
                                Offset(0.38f, 0.54f), Offset(0.60f, 0.56f), Offset(0.49f, 0.47f),
                                Offset(0.34f, 0.68f), Offset(0.64f, 0.68f), Offset(0.48f, 0.66f)
                            )
                            spots.take(count).forEachIndexed { idx, p ->
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.88f),
                                    radius = if (idx % 2 == 0) 18f else 13f,
                                    center = Offset(size.width * p.x, size.height * p.y)
                                )
                            }
                        }
                    }

                    // Clean sparkles when spotless
                    if (petState.hygiene >= 92f && soapLevel <= 5f) {
                        Text(
                            text = "✨",
                            fontSize = 26.sp,
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                        )
                    }
                }

                // Bathtub
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Box(
                        modifier = Modifier
                            .width(226.dp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF8FAFC))
                    )
                    Box(
                        modifier = Modifier
                            .width(204.dp)
                            .height(62.dp)
                            .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
                            .background(Color(0xFFE2F1F5))
                    )
                }
            }

            // Interactive Tools: Soap Sponge & Warm Shower
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        soapLevel = (soapLevel + 32f).coerceAtMost(100f)
                        KidySoundEffects.playBubblePop(soundsEnabled)
                        onWashTick(1.8f)
                    },
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFE082),
                        contentColor = KidyInkDark
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("bathroom_soap_button")
                ) {
                    Icon(Icons.Rounded.Soap, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.houseSoapSponge,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = {
                        if (!showerActive) {
                            showerActive = true
                        }
                    },
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KidyHousePalette.BathroomAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("bathroom_shower_button")
                ) {
                    Icon(Icons.Rounded.Shower, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.houseWarmShower,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
