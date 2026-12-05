package com.example.ui.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.theme.KidyDeepPurple
import com.example.ui.theme.KidyDeepSky
import com.example.ui.theme.KidyErrorRed
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyInkMuted
import com.example.ui.theme.KidyLavender
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySoftPurple

@Composable
fun PinGateDialog(
    hasPinSet: Boolean,
    onVerifyPin: (String) -> Boolean,
    onCreatePin: (String) -> Unit,
    onSwitchLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    val strings = LocalStrings.current
    var entered by remember { mutableStateOf("") }
    var firstCreatedPin by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val title = when {
        !hasPinSet && firstCreatedPin == null -> strings.createPinTitle
        !hasPinSet && firstCreatedPin != null -> strings.confirmPinTitle
        else -> strings.enterPinTitle
    }

    fun onDigitPressed(digit: String) {
        if (entered.length >= 4) return
        errorMsg = null
        val updated = entered + digit
        entered = updated
        if (updated.length == 4) {
            if (!hasPinSet) {
                if (firstCreatedPin == null) {
                    firstCreatedPin = updated
                    entered = ""
                } else if (firstCreatedPin == updated) {
                    onCreatePin(updated)
                    onSuccess()
                } else {
                    errorMsg = strings.pinMismatch
                    firstCreatedPin = null
                    entered = ""
                }
            } else {
                if (onVerifyPin(updated)) {
                    onSuccess()
                } else {
                    errorMsg = strings.wrongPin
                    entered = ""
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = KidyPureWhite,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            val next = if (strings.language == AppLanguage.ARABIC) {
                                AppLanguage.ENGLISH
                            } else {
                                AppLanguage.ARABIC
                            }
                            onSwitchLanguage(next)
                        }
                    ) {
                        Text(
                            text = if (strings.language == AppLanguage.ARABIC) "EN" else "عربي",
                            style = MaterialTheme.typography.labelLarge,
                            color = KidyDeepSky
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = KidyInkMuted
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(KidySoftPurple)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = KidyDeepPurple,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = KidyInkDark,
                    textAlign = TextAlign.Center
                )
                if (!hasPinSet && firstCreatedPin == null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.createPinSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KidyInkMuted,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 4 PIN Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        val filled = index < entered.length
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (filled) KidyDeepPurple else Color.Transparent)
                                .border(2.dp, if (filled) KidyDeepPurple else KidyLavender, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.labelLarge,
                        color = KidyErrorRed,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Spacer(modifier = Modifier.height(18.dp))
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Numeric Keypad
                val keypadRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("", "0", "DEL")
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    keypadRows.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            row.forEach { key ->
                                when (key) {
                                    "" -> Spacer(modifier = Modifier.size(64.dp))
                                    "DEL" -> {
                                        Surface(
                                            onClick = {
                                                if (entered.isNotEmpty()) {
                                                    entered = entered.dropLast(1)
                                                }
                                            },
                                            shape = CircleShape,
                                            color = Color(0xFFF1F5F9),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(64.dp)
                                                .testTag("pin_key_backspace")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                                    contentDescription = strings.back,
                                                    tint = KidyInkDark
                                                )
                                            }
                                        }
                                    }
                                    else -> {
                                        Surface(
                                            onClick = { onDigitPressed(key) },
                                            shape = CircleShape,
                                            color = Color(0xFFF5F3FF),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(64.dp)
                                                .testTag("pin_key_$key")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = key,
                                                    fontSize = 24.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = KidyInkDark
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
    }
}
