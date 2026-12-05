package com.example.ui.parent

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockOpen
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyMascot
import com.example.ui.theme.KidyDeepPurple
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySunnyYellow

@Composable
fun TimesUpScreen(
    onParentUnlockClick: () -> Unit
) {
    val strings = LocalStrings.current

    // Prevent escaping Time's Up via system Back button
    BackHandler(enabled = true) { /* Locked until parent unlocks via PIN */ }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF312E81), Color(0xFF4C1D95), Color(0xFF1E1B4B))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        KidyMascot(size = 156.dp, isSleepy = true)
        Spacer(modifier = Modifier.height(24.dp))
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = KidyPureWhite.copy(alpha = 0.96f),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = strings.timesUpTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = KidyDeepPurple,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = strings.timesUpBody,
                    style = MaterialTheme.typography.bodyLarge,
                    color = KidyInkDark,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = onParentUnlockClick,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KidySunnyYellow,
                contentColor = KidyInkDark
            ),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("times_up_parent_unlock")
        ) {
            Icon(Icons.Rounded.LockOpen, contentDescription = null)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text(
                text = strings.parentUnlock,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)
            )
        }
    }
}
