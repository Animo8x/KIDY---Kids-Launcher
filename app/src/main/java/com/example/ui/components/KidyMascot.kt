package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.preferences.KidyCharacterConfig
import com.example.data.preferences.KidyEyeStyle
import com.example.data.preferences.KidyOutfit
import com.example.ui.theme.LocalKidyCharacter
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

enum class KidyMood {
    HAPPY,
    WAVING_BIG,
    DANCING,
    SLEEPY,
    DIZZY,
    STARRY_EYED
}

/**
 * Fully customizable animated cartoon mascot "KIDY".
 * Automatically reads LocalKidyCharacter so customizations (body color, eyes, outfit)
 * apply consistently across Home, Right-Edge Peek, Games, Calculator, Music, Camera, and Gallery.
 */
@Composable
fun KidyMascot(
    modifier: Modifier = Modifier,
    size: Dp = 110.dp,
    isSleepy: Boolean = false,
    mood: KidyMood = if (isSleepy) KidyMood.SLEEPY else KidyMood.HAPPY,
    characterConfig: KidyCharacterConfig = LocalKidyCharacter.current,
    onTap: (() -> Unit)? = null
) {
    val activeMood = if (isSleepy) KidyMood.SLEEPY else mood
    var tappedBounce by remember { mutableStateOf(false) }
    var isBlinking by remember { mutableStateOf(false) }

    val lightColor = Color(characterConfig.bodyColor.lightHex)
    val mainColor = Color(characterConfig.bodyColor.mainHex)
    val darkColor = Color(characterConfig.bodyColor.darkHex)
    val outlineColor = Color(characterConfig.bodyColor.outlineHex)
    val bellyColor = Color(characterConfig.bodyColor.bellyHex)

    val infiniteTransition = rememberInfiniteTransition(label = "kidy_idle")
    val floatAmplitude = when (activeMood) {
        KidyMood.DANCING -> 8f
        KidyMood.WAVING_BIG -> 6f
        else -> 4f
    }
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -floatAmplitude,
        targetValue = floatAmplitude,
        animationSpec = infiniteRepeatable(
            animation = tween(if (activeMood == KidyMood.DANCING) 500 else 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kidy_float"
    )
    val waveAngle by infiniteTransition.animateFloat(
        initialValue = if (activeMood == KidyMood.WAVING_BIG) -32f else -14f,
        targetValue = if (activeMood == KidyMood.WAVING_BIG) 28f else 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (activeMood == KidyMood.WAVING_BIG) 360 else 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kidy_wave"
    )
    val danceTilt by infiniteTransition.animateFloat(
        initialValue = if (activeMood == KidyMood.DANCING) -10f else 0f,
        targetValue = if (activeMood == KidyMood.DANCING) 10f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kidy_dance_tilt"
    )

    val tapScale by animateFloatAsState(
        targetValue = if (tappedBounce) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.38f, stiffness = 420f),
        label = "kidy_tap_scale"
    )

    LaunchedEffect(tappedBounce) {
        if (tappedBounce) {
            delay(320)
            tappedBounce = false
        }
    }

    LaunchedEffect(activeMood, characterConfig.eyeStyle) {
        while (activeMood != KidyMood.SLEEPY &&
            activeMood != KidyMood.DIZZY &&
            characterConfig.eyeStyle != KidyEyeStyle.COOL_SHADES
        ) {
            delay(2900)
            isBlinking = true
            delay(150)
            isBlinking = false
        }
    }

    val clickableModifier = if (onTap != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Button
        ) {
            tappedBounce = true
            onTap()
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .size(size)
            .then(clickableModifier)
            .semantics { contentDescription = "KIDY character" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f + floatOffset * (h / 110f) + h * 0.03f
        val r = (minOf(w, h) * 0.32f) * tapScale

        rotate(degrees = danceTilt, pivot = Offset(cx, cy)) {
            // Soft shadow under KIDY
            drawOval(
                color = darkColor.copy(alpha = 0.18f),
                topLeft = Offset(cx - r * 0.72f, cy + r * 0.94f),
                size = Size(r * 1.44f, r * 0.28f)
            )

            // Back capes for Superhero / Royal outfits
            if (characterConfig.outfit == KidyOutfit.SUPERHERO || characterConfig.outfit == KidyOutfit.ROYAL) {
                val capeColor = if (characterConfig.outfit == KidyOutfit.SUPERHERO) {
                    Color(0xFFEF4444)
                } else {
                    Color(0xFF7C3AED)
                }
                val capePath = Path().apply {
                    moveTo(cx - r * 0.65f, cy - r * 0.15f)
                    lineTo(cx - r * 1.24f, cy + r * 0.85f)
                    lineTo(cx + r * 1.24f, cy + r * 0.85f)
                    lineTo(cx + r * 0.65f, cy - r * 0.15f)
                    close()
                }
                drawPath(path = capePath, color = capeColor)
            }

            // Cute horns / tufts (hidden under Astronaut helmet or Top Hat)
            if (characterConfig.outfit != KidyOutfit.DAPPER) {
                drawCircle(
                    color = darkColor,
                    radius = r * 0.16f,
                    center = Offset(cx - r * 0.62f, cy - r * 0.78f)
                )
                drawCircle(
                    color = darkColor,
                    radius = r * 0.16f,
                    center = Offset(cx + r * 0.62f, cy - r * 0.78f)
                )
            }

            // Left arm
            val armColor = if (characterConfig.outfit == KidyOutfit.ASTRONAUT) Color(0xFFF1F5F9) else mainColor
            val leftArmAngle = if (activeMood == KidyMood.DANCING || tappedBounce) 35f else -18f
            rotate(degrees = leftArmAngle, pivot = Offset(cx - r * 0.85f, cy + r * 0.05f)) {
                drawRoundRect(
                    color = armColor,
                    topLeft = Offset(cx - r * 1.18f, cy - if (activeMood == KidyMood.DANCING) r * 0.2f else 0f),
                    size = Size(r * 0.42f, r * 0.24f),
                    cornerRadius = CornerRadius(r * 0.2f, r * 0.2f)
                )
            }

            // Right arm (waving!)
            val activeWave = if (activeMood == KidyMood.SLEEPY) -12f else waveAngle
            val armLift = if (activeMood == KidyMood.WAVING_BIG) -r * 0.46f else -r * 0.18f
            rotate(degrees = activeWave, pivot = Offset(cx + r * 0.85f, cy + r * 0.05f)) {
                drawRoundRect(
                    color = armColor,
                    topLeft = Offset(cx + r * 0.74f, cy + armLift),
                    size = Size(r * 0.48f, r * 0.25f),
                    cornerRadius = CornerRadius(r * 0.2f, r * 0.2f)
                )
            }

            // Feet
            val footColor = if (characterConfig.outfit == KidyOutfit.ASTRONAUT) Color(0xFF94A3B8) else darkColor
            drawRoundRect(
                color = footColor,
                topLeft = Offset(cx - r * 0.56f, cy + r * 0.78f),
                size = Size(r * 0.4f, r * 0.24f),
                cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
            )
            drawRoundRect(
                color = footColor,
                topLeft = Offset(cx + r * 0.16f, cy + r * 0.78f),
                size = Size(r * 0.4f, r * 0.24f),
                cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
            )

            // Main spherical body with custom color gradient
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lightColor, mainColor, darkColor),
                    center = Offset(cx - r * 0.25f, cy - r * 0.3f),
                    radius = r * 1.3f
                ),
                radius = r,
                center = Offset(cx, cy)
            )

            drawCircle(
                color = outlineColor,
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = r * 0.06f)
            )

            // Belly patch (Astronaut gets white space suit chest!)
            drawOval(
                color = if (characterConfig.outfit == KidyOutfit.ASTRONAUT) Color.White else bellyColor,
                topLeft = Offset(cx - r * 0.56f, cy + r * 0.14f),
                size = Size(r * 1.12f, r * 0.72f)
            )

            // Outfit Belly Emblem / Bowtie
            when (characterConfig.outfit) {
                KidyOutfit.CLASSIC_STAR, KidyOutfit.ROYAL -> {
                    drawStar(Offset(cx, cy + r * 0.48f), r * 0.22f, Color(0xFFFFD54F), Color(0xFFF59E0B), r * 0.03f)
                }
                KidyOutfit.SUPERHERO -> {
                    // Golden Shield + Lightning Bolt
                    val shield = Path().apply {
                        moveTo(cx - r * 0.22f, cy + r * 0.30f)
                        lineTo(cx + r * 0.22f, cy + r * 0.30f)
                        lineTo(cx + r * 0.18f, cy + r * 0.56f)
                        lineTo(cx, cy + r * 0.72f)
                        lineTo(cx - r * 0.18f, cy + r * 0.56f)
                        close()
                    }
                    drawPath(shield, Color(0xFFEF4444))
                    drawPath(shield, Color(0xFFFFD54F), style = Stroke(width = r * 0.04f))
                    drawStar(Offset(cx, cy + r * 0.49f), r * 0.13f, Color(0xFFFFD54F), Color(0xFFF59E0B), r * 0.02f)
                }
                KidyOutfit.ASTRONAUT -> {
                    // Space Suit Belt & Control Panel
                    drawRoundRect(
                        color = Color(0xFF0284C7),
                        topLeft = Offset(cx - r * 0.26f, cy + r * 0.34f),
                        size = Size(r * 0.52f, r * 0.28f),
                        cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
                    )
                    drawCircle(Color(0xFFFFD54F), radius = r * 0.06f, center = Offset(cx - r * 0.10f, cy + r * 0.48f))
                    drawCircle(Color(0xFF34D399), radius = r * 0.06f, center = Offset(cx + r * 0.10f, cy + r * 0.48f))
                }
                KidyOutfit.DAPPER -> {
                    // Cute Coral Bowtie
                    val bow = Path().apply {
                        moveTo(cx, cy + r * 0.36f)
                        lineTo(cx - r * 0.28f, cy + r * 0.22f)
                        lineTo(cx - r * 0.28f, cy + r * 0.50f)
                        close()
                        moveTo(cx, cy + r * 0.36f)
                        lineTo(cx + r * 0.28f, cy + r * 0.22f)
                        lineTo(cx + r * 0.28f, cy + r * 0.50f)
                        close()
                    }
                    drawPath(bow, Color(0xFFFF6B8B))
                    drawCircle(Color(0xFFFFD54F), radius = r * 0.08f, center = Offset(cx, cy + r * 0.36f))
                }
                KidyOutfit.FLOWER_CHILD -> {
                    // Cute Heart Emblem
                    drawCircle(Color(0xFFFF6B8B), radius = r * 0.11f, center = Offset(cx - r * 0.09f, cy + r * 0.42f))
                    drawCircle(Color(0xFFFF6B8B), radius = r * 0.11f, center = Offset(cx + r * 0.09f, cy + r * 0.42f))
                    val heartTip = Path().apply {
                        moveTo(cx - r * 0.20f, cy + r * 0.46f)
                        lineTo(cx + r * 0.20f, cy + r * 0.46f)
                        lineTo(cx, cy + r * 0.68f)
                        close()
                    }
                    drawPath(heartTip, Color(0xFFFF6B8B))
                }
            }

            // Superhero Domino Eye Mask
            if (characterConfig.outfit == KidyOutfit.SUPERHERO && activeMood != KidyMood.SLEEPY) {
                drawRoundRect(
                    color = Color(0xFFEF4444),
                    topLeft = Offset(cx - r * 0.64f, cy - r * 0.40f),
                    size = Size(r * 1.28f, r * 0.36f),
                    cornerRadius = CornerRadius(r * 0.18f, r * 0.18f)
                )
            }

            // Rosy cheeks
            drawOval(
                color = Color(0x99FF7B9C),
                topLeft = Offset(cx - r * 0.68f, cy - r * 0.02f),
                size = Size(r * 0.26f, r * 0.15f)
            )
            drawOval(
                color = Color(0x99FF7B9C),
                topLeft = Offset(cx + r * 0.42f, cy - r * 0.02f),
                size = Size(r * 0.26f, r * 0.15f)
            )

            // Eyes (respects transient SLEEPY/DIZZY/STARRY_EYED reactions AND customized KidyEyeStyle!)
            val leftEye = Offset(cx - r * 0.34f, cy - r * 0.22f)
            val rightEye = Offset(cx + r * 0.34f, cy - r * 0.22f)
            when {
                activeMood == KidyMood.SLEEPY || isBlinking -> {
                    drawClosedEyes(leftEye, rightEye, r)
                }
                activeMood == KidyMood.DIZZY -> {
                    listOf(leftEye, rightEye).forEach { eye ->
                        drawCircle(color = Color.White, radius = r * 0.19f, center = eye)
                        drawLine(Color(0xFF0F172A), Offset(eye.x - r * 0.09f, eye.y - r * 0.09f), Offset(eye.x + r * 0.09f, eye.y + r * 0.09f), r * 0.06f, StrokeCap.Round)
                        drawLine(Color(0xFF0F172A), Offset(eye.x + r * 0.09f, eye.y - r * 0.09f), Offset(eye.x - r * 0.09f, eye.y + r * 0.09f), r * 0.06f, StrokeCap.Round)
                    }
                }
                activeMood == KidyMood.STARRY_EYED || characterConfig.eyeStyle == KidyEyeStyle.STARRY -> {
                    listOf(leftEye, rightEye).forEach { eye ->
                        drawCircle(color = Color.White, radius = r * 0.21f, center = eye)
                        drawStar(eye, r * 0.16f, Color(0xFFFFB300), Color(0xFFD97706), r * 0.02f)
                    }
                }
                characterConfig.eyeStyle == KidyEyeStyle.COOL_SHADES -> {
                    // Cool Sunglasses
                    drawRoundRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(leftEye.x - r * 0.24f, leftEye.y - r * 0.16f),
                        size = Size(r * 0.48f, r * 0.30f),
                        cornerRadius = CornerRadius(r * 0.10f, r * 0.10f)
                    )
                    drawRoundRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(rightEye.x - r * 0.24f, rightEye.y - r * 0.16f),
                        size = Size(r * 0.48f, r * 0.30f),
                        cornerRadius = CornerRadius(r * 0.10f, r * 0.10f)
                    )
                    drawLine(Color(0xFFFFD54F), Offset(leftEye.x + r * 0.22f, leftEye.y - r * 0.04f), Offset(rightEye.x - r * 0.22f, rightEye.y - r * 0.04f), r * 0.06f)
                    drawLine(Color.White.copy(alpha = 0.7f), Offset(leftEye.x - r * 0.14f, leftEye.y - r * 0.08f), Offset(leftEye.x - r * 0.02f, leftEye.y + r * 0.06f), r * 0.04f, StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = 0.7f), Offset(rightEye.x - r * 0.14f, rightEye.y - r * 0.08f), Offset(rightEye.x - r * 0.02f, rightEye.y + r * 0.06f), r * 0.04f, StrokeCap.Round)
                }
                characterConfig.eyeStyle == KidyEyeStyle.HAPPY_ARCS -> {
                    val stroke = Stroke(width = r * 0.075f, cap = StrokeCap.Round)
                    listOf(leftEye, rightEye).forEach { eye ->
                        drawArc(
                            color = Color(0xFF0F172A),
                            startAngle = 195f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(eye.x - r * 0.16f, eye.y - r * 0.10f),
                            size = Size(r * 0.32f, r * 0.22f),
                            style = stroke
                        )
                    }
                }
                characterConfig.eyeStyle == KidyEyeStyle.WINK -> {
                    // Left glossy eye, right playful wink
                    drawCircle(color = Color.White, radius = r * 0.20f, center = leftEye)
                    drawCircle(color = Color(0xFF0F172A), radius = r * 0.13f, center = leftEye)
                    drawCircle(color = Color.White, radius = r * 0.05f, center = Offset(leftEye.x - r * 0.045f, leftEye.y - r * 0.045f))
                    drawArc(
                        color = Color(0xFF0F172A),
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(rightEye.x - r * 0.16f, rightEye.y - r * 0.10f),
                        size = Size(r * 0.32f, r * 0.22f),
                        style = Stroke(width = r * 0.075f, cap = StrokeCap.Round)
                    )
                }
                else -> {
                    listOf(leftEye, rightEye).forEach { eye ->
                        drawCircle(color = Color.White, radius = r * 0.20f, center = eye)
                        drawCircle(color = Color(0xFF0F172A), radius = r * 0.13f, center = eye)
                        drawCircle(
                            color = Color.White,
                            radius = r * 0.05f,
                            center = Offset(eye.x - r * 0.045f, eye.y - r * 0.045f)
                        )
                    }
                }
            }

            // Mouth
            when (activeMood) {
                KidyMood.SLEEPY -> {
                    drawCircle(color = Color(0xFF0F172A), radius = r * 0.06f, center = Offset(cx, cy - r * 0.01f))
                }
                KidyMood.DIZZY -> {
                    drawCircle(color = Color(0xFF0F172A), radius = r * 0.09f, center = Offset(cx, cy + r * 0.02f), style = Stroke(width = r * 0.05f))
                }
                KidyMood.WAVING_BIG, KidyMood.DANCING, KidyMood.STARRY_EYED -> {
                    drawArc(
                        color = Color(0xFF0F172A),
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - r * 0.22f, cy - r * 0.06f),
                        size = Size(r * 0.44f, r * 0.24f)
                    )
                    drawArc(
                        color = Color(0xFFFF6B8B),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = true,
                        topLeft = Offset(cx - r * 0.14f, cy + r * 0.02f),
                        size = Size(r * 0.28f, r * 0.12f)
                    )
                }
                else -> {
                    drawArc(
                        color = Color(0xFF0F172A),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.18f, cy - r * 0.10f),
                        size = Size(r * 0.36f, r * 0.20f),
                        style = Stroke(width = r * 0.065f, cap = StrokeCap.Round)
                    )
                }
            }

            // Headwear & Overlays (Sleepy cap overrides hat when sleeping; otherwise outfit headwear!)
            if (activeMood == KidyMood.SLEEPY) {
                val capPath = Path().apply {
                    moveTo(cx - r * 0.55f, cy - r * 0.65f)
                    lineTo(cx + r * 0.55f, cy - r * 0.65f)
                    lineTo(cx + r * 0.1f, cy - r * 1.35f)
                    close()
                }
                drawPath(path = capPath, color = Color(0xFFA78BFA))
                drawCircle(color = Color(0xFFFFD54F), radius = r * 0.11f, center = Offset(cx + r * 0.1f, cy - r * 1.35f))
            } else {
                when (characterConfig.outfit) {
                    KidyOutfit.ROYAL -> {
                        val crownBaseY = cy - r * 0.78f
                        val crown = Path().apply {
                            moveTo(cx - r * 0.44f, crownBaseY)
                            lineTo(cx - r * 0.50f, crownBaseY - r * 0.40f)
                            lineTo(cx - r * 0.22f, crownBaseY - r * 0.18f)
                            lineTo(cx, crownBaseY - r * 0.50f)
                            lineTo(cx + r * 0.22f, crownBaseY - r * 0.18f)
                            lineTo(cx + r * 0.50f, crownBaseY - r * 0.40f)
                            lineTo(cx + r * 0.44f, crownBaseY)
                            close()
                        }
                        drawPath(crown, Color(0xFFFFD54F))
                        drawPath(crown, Color(0xFFD97706), style = Stroke(width = r * 0.04f))
                        drawCircle(Color(0xFF38BDF8), radius = r * 0.07f, center = Offset(cx, crownBaseY - r * 0.16f))
                    }
                    KidyOutfit.ASTRONAUT -> {
                        // Glass helmet bubble ring around head
                        drawCircle(
                            color = Color(0x30BAE6FD),
                            radius = r * 1.12f,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = Color(0xCCFFFFFF),
                            radius = r * 1.12f,
                            center = Offset(cx, cy),
                            style = Stroke(width = r * 0.06f)
                        )
                    }
                    KidyOutfit.DAPPER -> {
                        // Stylish Top Hat
                        val brimY = cy - r * 0.82f
                        drawRoundRect(
                            color = Color(0xFF1E293B),
                            topLeft = Offset(cx - r * 0.62f, brimY),
                            size = Size(r * 1.24f, r * 0.16f),
                            cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
                        )
                        drawRoundRect(
                            color = Color(0xFF334155),
                            topLeft = Offset(cx - r * 0.40f, brimY - r * 0.54f),
                            size = Size(r * 0.80f, r * 0.56f),
                            cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
                        )
                        drawRect(
                            color = Color(0xFFFFD54F),
                            topLeft = Offset(cx - r * 0.40f, brimY - r * 0.12f),
                            size = Size(r * 0.80f, r * 0.12f)
                        )
                    }
                    KidyOutfit.FLOWER_CHILD -> {
                        val flowerColors = listOf(Color(0xFFFF6B8B), Color(0xFFFFD54F), Color(0xFFA78BFA))
                        listOf(-0.44f, 0f, 0.44f).forEachIndexed { idx, xOff ->
                            val fx = cx + r * xOff
                            val fy = cy - r * (0.86f - kotlin.math.abs(xOff) * 0.25f)
                            val petalColor = flowerColors[idx % flowerColors.size]
                            for (p in 0 until 5) {
                                val ang = Math.toRadians((p * 72).toDouble())
                                drawCircle(
                                    color = petalColor,
                                    radius = r * 0.09f,
                                    center = Offset(fx + (r * 0.10f * cos(ang)).toFloat(), fy + (r * 0.10f * sin(ang)).toFloat())
                                )
                            }
                            drawCircle(Color(0xFFFEF08A), radius = r * 0.07f, center = Offset(fx, fy))
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
}

private fun DrawScope.drawClosedEyes(leftEye: Offset, rightEye: Offset, r: Float) {
    val stroke = Stroke(width = r * 0.07f, cap = StrokeCap.Round)
    listOf(leftEye, rightEye).forEach { eye ->
        drawArc(
            color = Color(0xFF0F172A),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(eye.x - r * 0.14f, eye.y - r * 0.06f),
            size = Size(r * 0.28f, r * 0.18f),
            style = stroke
        )
    }
}

private fun DrawScope.drawStar(
    center: Offset,
    outerR: Float,
    fillColor: Color,
    strokeColor: Color,
    strokeWidth: Float
) {
    val starPath = Path()
    val innerR = outerR * 0.45f
    for (i in 0 until 10) {
        val angle = Math.toRadians((-90 + i * 36).toDouble())
        val rad = if (i % 2 == 0) outerR else innerR
        val px = center.x + (rad * cos(angle)).toFloat()
        val py = center.y + (rad * sin(angle)).toFloat()
        if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
    }
    starPath.close()
    drawPath(path = starPath, color = fillColor)
    drawPath(path = starPath, color = strokeColor, style = Stroke(width = strokeWidth))
}
