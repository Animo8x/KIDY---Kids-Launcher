package com.example.ui.apps

import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.AllowedAppEntity
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyAppTopBar
import com.example.ui.components.KidyMascot
import com.example.ui.components.KidyMood
import com.example.ui.home.KidyExternalAppTile
import com.example.ui.theme.KidyCoral
import com.example.ui.theme.KidyDeepSky
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySoftCloud
import com.example.ui.theme.LocalKidyCharacter
import kotlinx.coroutines.launch

@Composable
fun KidyGamesScreen(
    games: List<AllowedAppEntity>,
    loadAppIcon: (String) -> Drawable?,
    onOpenKidyHouse: () -> Unit,
    onLaunchGame: (AllowedAppEntity) -> Boolean,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val character = LocalKidyCharacter.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = KidySoftCloud,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            KidyAppTopBar(
                title = strings.appGames,
                accentColor = KidyCoral,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = strings.gamesBuiltInTitle,
                style = MaterialTheme.typography.titleMedium,
                color = KidyInkDark.copy(alpha = 0.78f),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )

            // Featured Built-In Virtual Pet Game: KIDY House (منزل كيدي)
            Surface(
                onClick = onOpenKidyHouse,
                shape = RoundedCornerShape(28.dp),
                color = KidyPureWhite,
                shadowElevation = 5.dp,
                border = BorderStroke(2.dp, Color(character.bodyColor.mainHex).copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("game_kidy_house_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(character.bodyColor.bellyHex)
                    ) {
                        KidyMascot(
                            size = 96.dp,
                            mood = KidyMood.WAVING_BIG,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.houseTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = KidyInkDark,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.houseCardSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = KidyInkDark.copy(alpha = 0.72f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onOpenKidyHouse,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KidyDeepSky),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.housePlayNow, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = strings.gamesSubtitle,
                style = MaterialTheme.typography.titleMedium,
                color = KidyInkDark.copy(alpha = 0.78f),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )

            if (games.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = KidyPureWhite.copy(alpha = 0.9f),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.gamesEmptyMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = KidyInkDark.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 110.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    items(games, key = { it.packageName }) { game ->
                        KidyExternalAppTile(
                            entity = game,
                            iconDrawable = remember(game.packageName) {
                                loadAppIcon(game.packageName)
                            },
                            onClick = {
                                if (!onLaunchGame(game)) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(strings.appLaunchFailed)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
