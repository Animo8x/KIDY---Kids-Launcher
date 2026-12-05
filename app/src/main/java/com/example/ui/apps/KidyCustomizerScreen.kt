package com.example.ui.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.KidyBodyColor
import com.example.data.preferences.KidyCharacterConfig
import com.example.data.preferences.KidyEyeStyle
import com.example.data.preferences.KidyOutfit
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyAppTopBar
import com.example.ui.components.KidyMascot
import com.example.ui.components.KidyMood
import com.example.ui.components.KidySoundEffects
import com.example.ui.theme.KidyCoral
import com.example.ui.theme.KidyDeepPurple
import com.example.ui.theme.KidyDeepSky
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyLavender
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySoftCloud
import com.example.ui.theme.KidySoftPurple
import com.example.ui.theme.KidySunnyYellow
import kotlinx.coroutines.delay

private enum class CustomizerTab {
    COLOR, EYES, OUTFIT
}

@Composable
fun KidyCustomizerScreen(
    characterConfig: KidyCharacterConfig,
    soundsEnabled: Boolean,
    onUpdateCharacter: (KidyCharacterConfig) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableStateOf(CustomizerTab.COLOR) }
    var stageMood by remember { mutableStateOf(KidyMood.HAPPY) }

    LaunchedEffect(stageMood) {
        if (stageMood != KidyMood.HAPPY) {
            delay(2000L)
            stageMood = KidyMood.HAPPY
        }
    }

    Scaffold(
        containerColor = KidySoftCloud,
        topBar = {
            KidyAppTopBar(
                title = strings.customizerTitle,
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live Character Stage
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = KidyPureWhite,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(characterConfig.bodyColor.bellyHex),
                                    KidyPureWhite
                                )
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        KidyMascot(
                            size = 160.dp,
                            mood = stageMood,
                            characterConfig = characterConfig,
                            onTap = {
                                stageMood = KidyMood.DANCING
                                KidySoundEffects.playHappyChime(soundsEnabled)
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.customizerSavedNote,
                            style = MaterialTheme.typography.labelLarge,
                            color = KidyDeepSky,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val next = KidyCharacterConfig(
                                    bodyColor = KidyBodyColor.entries.random(),
                                    eyeStyle = KidyEyeStyle.entries.random(),
                                    outfit = KidyOutfit.entries.random()
                                )
                                onUpdateCharacter(next)
                                stageMood = KidyMood.WAVING_BIG
                                KidySoundEffects.playHappyChime(soundsEnabled)
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KidySunnyYellow,
                                contentColor = KidyInkDark
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("customizer_randomize_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.customizerRandomize, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Category Pills: Color / Eyes / Outfit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val tabs = listOf(
                    Triple(CustomizerTab.COLOR, strings.customizerTabColor, Icons.Rounded.ColorLens),
                    Triple(CustomizerTab.EYES, strings.customizerTabEyes, Icons.Rounded.Visibility),
                    Triple(CustomizerTab.OUTFIT, strings.customizerTabOutfit, Icons.Rounded.Checkroom)
                )
                tabs.forEach { (tab, label, icon) ->
                    val selected = selectedTab == tab
                    Surface(
                        onClick = { selectedTab = tab },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) KidyLavender else KidyPureWhite,
                        shadowElevation = if (selected) 4.dp else 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("customizer_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (selected) KidyPureWhite else KidyInkDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) KidyPureWhite else KidyInkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Options Grid
            when (selectedTab) {
                CustomizerTab.COLOR -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 110.dp),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        items(KidyBodyColor.entries, key = { it.id }) { colorItem ->
                            val selected = characterConfig.bodyColor == colorItem
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = KidyPureWhite,
                                shadowElevation = if (selected) 5.dp else 2.dp,
                                border = BorderStroke(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) KidyDeepPurple else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable {
                                        onUpdateCharacter(characterConfig.copy(bodyColor = colorItem))
                                        stageMood = KidyMood.DANCING
                                        KidySoundEffects.playPeekBoop(soundsEnabled)
                                    }
                                    .testTag("color_option_${colorItem.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Color(colorItem.mainHex))
                                            .border(2.dp, Color(colorItem.outlineHex), CircleShape)
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = strings.bodyColorNames[colorItem] ?: colorItem.id,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = KidyInkDark,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                CustomizerTab.EYES -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 130.dp),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        items(KidyEyeStyle.entries, key = { it.id }) { eyeItem ->
                            val selected = characterConfig.eyeStyle == eyeItem
                            val previewEmoji = when (eyeItem) {
                                KidyEyeStyle.CLASSIC -> "👀"
                                KidyEyeStyle.WINK -> "😉"
                                KidyEyeStyle.STARRY -> "🤩"
                                KidyEyeStyle.HAPPY_ARCS -> "😄"
                                KidyEyeStyle.COOL_SHADES -> "😎"
                            }
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = if (selected) KidySoftPurple else KidyPureWhite,
                                shadowElevation = if (selected) 5.dp else 2.dp,
                                border = BorderStroke(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) KidyDeepPurple else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable {
                                        onUpdateCharacter(characterConfig.copy(eyeStyle = eyeItem))
                                        stageMood = KidyMood.WAVING_BIG
                                        KidySoundEffects.playPeekBoop(soundsEnabled)
                                    }
                                    .testTag("eye_option_${eyeItem.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(previewEmoji, fontSize = 32.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = strings.eyeStyleNames[eyeItem] ?: eyeItem.id,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = KidyInkDark,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                CustomizerTab.OUTFIT -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 130.dp),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        items(KidyOutfit.entries, key = { it.id }) { outfitItem ->
                            val selected = characterConfig.outfit == outfitItem
                            val outfitEmoji = when (outfitItem) {
                                KidyOutfit.CLASSIC_STAR -> "⭐"
                                KidyOutfit.SUPERHERO -> "🦸"
                                KidyOutfit.ASTRONAUT -> "🚀"
                                KidyOutfit.ROYAL -> "👑"
                                KidyOutfit.DAPPER -> "🎩"
                                KidyOutfit.FLOWER_CHILD -> "🌸"
                            }
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = if (selected) KidySoftPurple else KidyPureWhite,
                                shadowElevation = if (selected) 5.dp else 2.dp,
                                border = BorderStroke(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) KidyDeepPurple else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable {
                                        onUpdateCharacter(characterConfig.copy(outfit = outfitItem))
                                        stageMood = KidyMood.DANCING
                                        KidySoundEffects.playHappyChime(soundsEnabled)
                                    }
                                    .testTag("outfit_option_${outfitItem.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(outfitEmoji, fontSize = 32.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = strings.outfitNames[outfitItem] ?: outfitItem.id,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = KidyInkDark,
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
