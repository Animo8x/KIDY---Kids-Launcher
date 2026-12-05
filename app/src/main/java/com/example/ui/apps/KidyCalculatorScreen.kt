package com.example.ui.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyAppTopBar
import com.example.ui.components.KidyMascot
import com.example.ui.components.KidyMood
import com.example.ui.components.KidySoundEffects
import com.example.ui.theme.KidyCoral
import com.example.ui.theme.KidyDeepSky
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyInkMuted
import com.example.ui.theme.KidyMint
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySoftCloud
import com.example.ui.theme.KidySunnyYellow
import kotlinx.coroutines.delay
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun KidyCalculatorScreen(
    soundsEnabled: Boolean,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    var currentInput by remember { mutableStateOf("0") }
    var previousValue by remember { mutableStateOf<BigDecimal?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var mascotMood by remember { mutableStateOf(KidyMood.HAPPY) }
    var reactionQuote by remember { mutableStateOf<String?>(null) }
    var calcCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(mascotMood) {
        if (mascotMood != KidyMood.HAPPY) {
            delay(2400L)
            mascotMood = KidyMood.HAPPY
        }
    }

    fun formatDecimal(bd: BigDecimal): String {
        val stripped = bd.stripTrailingZeros()
        return stripped.toPlainString()
    }

    fun compute(a: BigDecimal, b: BigDecimal, op: String): BigDecimal? {
        return when (op) {
            "+" -> a.add(b)
            "-" -> a.subtract(b)
            "×" -> a.multiply(b)
            "÷" -> if (b.compareTo(BigDecimal.ZERO) == 0) null else a.divide(b, 6, RoundingMode.HALF_UP)
            else -> b
        }
    }

    fun onDigit(d: String) {
        errorMessage = null
        reactionQuote = null
        if (resetOnNextDigit || currentInput == "0") {
            currentInput = if (d == ".") "0." else d
            resetOnNextDigit = false
        } else if (d == "." && currentInput.contains(".")) {
            return
        } else {
            if (currentInput.length < 12) {
                currentInput += d
            }
        }
    }

    fun onOperator(op: String) {
        errorMessage = null
        reactionQuote = null
        val cur = currentInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
        if (previousValue != null && pendingOp != null && !resetOnNextDigit) {
            val res = compute(previousValue!!, cur, pendingOp!!)
            if (res == null) {
                errorMessage = strings.calcFunnyZero
                mascotMood = KidyMood.DIZZY
                previousValue = null
                pendingOp = null
                currentInput = "0"
                resetOnNextDigit = true
                return
            }
            previousValue = res
            currentInput = formatDecimal(res)
        } else {
            previousValue = cur
        }
        pendingOp = op
        resetOnNextDigit = true
    }

    fun onEquals() {
        val prev = previousValue ?: return
        val op = pendingOp ?: return
        val cur = currentInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val res = compute(prev, cur, op)
        if (res == null) {
            errorMessage = strings.calcFunnyZero
            mascotMood = KidyMood.DIZZY
            currentInput = "0"
        } else {
            currentInput = formatDecimal(res)
            mascotMood = KidyMood.STARRY_EYED
            calcCount += 1
            if (strings.calcFunnyResultMessages.isNotEmpty()) {
                reactionQuote = strings.calcFunnyResultMessages[calcCount % strings.calcFunnyResultMessages.size]
            }
            KidySoundEffects.playHappyChime(soundsEnabled)
        }
        previousValue = null
        pendingOp = null
        resetOnNextDigit = true
    }

    fun onClear() {
        currentInput = "0"
        previousValue = null
        pendingOp = null
        resetOnNextDigit = false
        errorMessage = null
        reactionQuote = null
        mascotMood = KidyMood.HAPPY
    }

    fun onBackspace() {
        errorMessage = null
        if (resetOnNextDigit) {
            currentInput = "0"
            resetOnNextDigit = false
        } else {
            currentInput = if (currentInput.length <= 1) "0" else currentInput.dropLast(1)
        }
    }

    Scaffold(
        containerColor = KidySoftCloud,
        topBar = {
            KidyAppTopBar(
                title = strings.calcTitle,
                accentColor = Color(0xFF2563EB),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Playful Display with reacting KIDY buddy
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = KidyPureWhite,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.30f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    KidyMascot(
                        size = 80.dp,
                        mood = mascotMood,
                        onTap = {
                            mascotMood = KidyMood.DANCING
                            KidySoundEffects.playPeekBoop(soundsEnabled)
                        }
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 10.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.End
                    ) {
                        val expressionHint = if (previousValue != null && pendingOp != null) {
                            "${formatDecimal(previousValue!!)} $pendingOp"
                        } else ""
                        if (expressionHint.isNotEmpty()) {
                            Text(
                                text = expressionHint,
                                style = MaterialTheme.typography.titleMedium,
                                color = KidyInkMuted
                            )
                        } else if (reactionQuote != null && errorMessage == null) {
                            Text(
                                text = reactionQuote!!,
                                style = MaterialTheme.typography.labelLarge,
                                color = KidyDeepSky
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = errorMessage ?: currentInput,
                            fontSize = if (errorMessage != null) 18.sp else 42.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (errorMessage != null) KidyCoral else KidyInkDark,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("calculator_display")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val rows = listOf(
                listOf("C", "⌫", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "=")
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.70f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { key ->
                            val isEquals = key == "="
                            val isOp = key in listOf("÷", "×", "-", "+", "%")
                            val isAction = key in listOf("C", "⌫")
                            val bg = when {
                                isEquals -> KidyMint
                                isOp -> KidySunnyYellow
                                isAction -> KidyCoral
                                else -> KidyPureWhite
                            }
                            val fg = if (isEquals || isAction) KidyPureWhite else KidyInkDark
                            val span = if (key == "0") 2f else 1f

                            Surface(
                                onClick = {
                                    KidySoundEffects.playPeekBoop(soundsEnabled)
                                    when (key) {
                                        "C" -> onClear()
                                        "⌫" -> onBackspace()
                                        "%" -> {
                                            val cur = currentInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
                                            currentInput = formatDecimal(cur.divide(BigDecimal(100)))
                                        }
                                        "÷", "×", "-", "+" -> onOperator(key)
                                        "=" -> onEquals()
                                        else -> onDigit(key)
                                    }
                                },
                                shape = RoundedCornerShape(24.dp),
                                color = bg,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .weight(span)
                                    .fillMaxSize()
                                    .minimumInteractiveComponentSize()
                                    .testTag("calc_btn_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = key,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = fg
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
