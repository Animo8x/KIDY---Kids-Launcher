package com.example.ui.games

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.theme.LocalKidyCharacter
import kotlin.math.ceil

@Composable
fun KidyHouseBedroom(
    petState: KidyPetState,
    soundsEnabled: Boolean,
    onToggleSleep: () -> Unit
) {
    val strings = LocalStrings.current
    val character = LocalKidyCharacter.current
    val isNight = petState.isSleeping

    val infiniteTransition = rememberInfiniteTransition(label = "bedroom_zzz")
    val zzzFloat = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -22f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zzz_y"
    )

    // Remaining minutes to reach 100% at 15 min full cycle (900 seconds = 100 points => 9 sec/point)
    val remainingPoints = (100f - petState.sleepScore).coerceAtLeast(0f)
    val remainingMinutes = ceil((remainingPoints * 9f) / 60f).toInt().coerceAtLeast(0)

    val topBg = if (isNight) KidyHousePalette.BedroomNightTop else KidyHousePalette.BedroomDayTop
    val wallBg = if (isNight) KidyHousePalette.BedroomNightWall else KidyHousePalette.BedroomDayWall
    val floorBg = if (isNight) KidyHousePalette.BedroomNightFloor else KidyHousePalette.BedroomDayFloor

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(topBg, wallBg)))
    ) {
        // Bedroom Window + Moon/Stars + Floor
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val floorY = h * 0.64f

            drawRect(
                color = floorBg,
                topLeft = Offset(0f, floorY),
                size = Size(w, h - floorY)
            )

            // Window
            val winW = w * 0.34f
            val winH = h * 0.20f
            val winX = w * 0.10f
            val winY = h * 0.08f
            drawRoundRect(
                color = if (isNight) Color(0xFF141B33) else Color(0xFFD6EEFC),
                topLeft = Offset(winX, winY),
                size = Size(winW, winH),
                cornerRadius = CornerRadius(20f, 20f)
            )
            if (isNight) {
                // Crescent Moon & quiet stars
                drawCircle(
                    color = Color(0xFFFDE68A),
                    radius = 18f,
                    center = Offset(winX + winW * 0.35f, winY + winH * 0.42f)
                )
                drawCircle(
                    color = Color(0xFF141B33),
                    radius = 15f,
                    center = Offset(winX + winW * 0.41f, winY + winH * 0.37f)
                )
                drawCircle(Color.White.copy(alpha = 0.8f), 3f, Offset(winX + winW * 0.72f, winY + winH * 0.28f))
                drawCircle(Color.White.copy(alpha = 0.7f), 2.5f, Offset(winX + winW * 0.80f, winY + winH * 0.65f))
                drawCircle(Color.White.copy(alpha = 0.6f), 2.5f, Offset(winX + winW * 0.22f, winY + winH * 0.72f))
            } else {
                drawCircle(
                    color = Color(0xFFFCD34D),
                    radius = 20f,
                    center = Offset(winX + winW * 0.70f, winY + winH * 0.36f)
                )
            }
            drawRoundRect(
                color = if (isNight) Color(0xFF4C5982) else Color(0xFFC5BBE6),
                topLeft = Offset(winX, winY),
                size = Size(winW, winH),
                cornerRadius = CornerRadius(20f, 20f),
                style = Stroke(width = 7f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Status Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (isNight) Color(0xFF2B385B) else KidyPureWhite.copy(alpha = 0.94f),
                border = BorderStroke(
                    1.5.dp,
                    if (isNight) Color(0xFF5A6B9C) else KidyHousePalette.BedroomAccent.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isNight) strings.houseSleepingStatus else strings.houseAwakeRested,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isNight) Color.White else KidyInkDark,
                        textAlign = TextAlign.Center
                    )
                    if (isNight && remainingPoints > 0.5f) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.houseSleepRemaining(remainingMinutes),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFDE68A)
                        )
                    }
                }
            }

            // Bedside Lamp + Cozy Bed with Customized KIDY tucked under blanket
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                // Interactive Bed & KIDY
                Box(
                    modifier = Modifier
                        .width(230.dp)
                        .height(225.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Bed Headboard
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 24.dp)
                            .size(width = 200.dp, height = 104.dp)
                            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                            .background(if (isNight) Color(0xFF475577) else Color(0xFFB5A7DC))
                    )

                    // Pillow
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-24).dp)
                            .size(width = 132.dp, height = 50.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFFF8FAFC))
                    )

                    // Customized KIDY resting in bed
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-14).dp)
                    ) {
                        KidyMascot(
                            size = 132.dp,
                            isSleepy = isNight || petState.isTired,
                            mood = if (isNight || petState.isTired) KidyMood.SLEEPY else KidyMood.HAPPY,
                            onTap = {
                                KidySoundEffects.playLullabyNote(soundsEnabled)
                                onToggleSleep()
                            }
                        )
                    }

                    // Floating Zzz when sleeping
                    if (isNight) {
                        Text(
                            text = "Zzz 💤",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 18.dp, top = 6.dp)
                                .offset(y = zzzFloat.value.dp)
                        )
                    }

                    // Cozy Blanket over lower half of KIDY
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 24.dp)
                            .size(width = 210.dp, height = 78.dp)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                            .background(Color(character.bodyColor.mainHex).copy(alpha = 0.85f))
                    ) {
                        // Blanket fold rim
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(Color.White.copy(alpha = 0.65f))
                        )
                    }

                    // Bed Frame Base
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(width = 220.dp, height = 28.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isNight) Color(0xFF3A4664) else Color(0xFF9E8ECA))
                    )
                }

                // Interactive Bedside Lamp (Tap to turn night/sleep ON or OFF!)
                Surface(
                    onClick = {
                        KidySoundEffects.playLullabyNote(soundsEnabled)
                        onToggleSleep()
                    },
                    shape = RoundedCornerShape(22.dp),
                    color = if (isNight) Color(0xFF2B385B) else KidyPureWhite.copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, if (isNight) Color(0xFF5A6B9C) else Color(0xFFD8D3EC)),
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("bedroom_lamp_button")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isNight) Color(0xFF3C4D7A) else Color(0xFFFEF3C7))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = strings.houseLightSwitch,
                                tint = if (isNight) Color(0xFF94A3B8) else Color(0xFFF59E0B),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.houseLightSwitch,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isNight) Color.White else KidyInkDark
                        )
                    }
                }
            }

            // Sleep / Wake Action Button
            Button(
                onClick = {
                    KidySoundEffects.playLullabyNote(soundsEnabled)
                    onToggleSleep()
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isNight) Color(0xFFFDE68A) else KidyHousePalette.BedroomAccent,
                    contentColor = if (isNight) KidyInkDark else Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("bedroom_sleep_toggle")
            ) {
                Icon(
                    imageVector = if (isNight) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isNight) strings.houseWakeUp else strings.houseSleepNow,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
