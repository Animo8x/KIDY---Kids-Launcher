package com.example.ui.games

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bathtub
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.preferences.KidyPetState
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyAppTopBar
import com.example.ui.components.KidyMascot
import com.example.ui.components.KidyMood
import com.example.ui.components.KidySoundEffects
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyPureWhite

@Composable
fun KidyHouseScreen(
    petState: KidyPetState,
    soundsEnabled: Boolean,
    onUpdatePetState: ((KidyPetState) -> KidyPetState) -> Unit,
    onFlushPetState: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    var currentRoom by remember {
        mutableStateOf(
            HouseRoom.entries.firstOrNull { it.name == petState.currentRoomId } ?: HouseRoom.KITCHEN
        )
    }
    var showTiredDialog by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onFlushPetState()
        onDispose { onFlushPetState() }
    }

    fun selectRoom(room: HouseRoom) {
        KidySoundEffects.playPeekBoop(soundsEnabled)
        currentRoom = room
        onUpdatePetState { it.copy(currentRoomId = room.name) }
    }

    val roomAccent = when (currentRoom) {
        HouseRoom.KITCHEN -> KidyHousePalette.KitchenAccent
        HouseRoom.PLAYROOM -> KidyHousePalette.PlayroomAccent
        HouseRoom.BEDROOM -> KidyHousePalette.BedroomAccent
        HouseRoom.BATHROOM -> KidyHousePalette.BathroomAccent
    }

    val roomSubtitle = when (currentRoom) {
        HouseRoom.KITCHEN -> strings.houseRoomKitchen
        HouseRoom.PLAYROOM -> strings.houseRoomPlayroom
        HouseRoom.BEDROOM -> strings.houseRoomBedroom
        HouseRoom.BATHROOM -> strings.houseRoomBathroom
    }

    fun triggerTiredWarning() {
        KidySoundEffects.playTiredRefusal(soundsEnabled)
        showTiredDialog = true
    }

    Scaffold(
        containerColor = Color(0xFFF6F8FA),
        topBar = {
            KidyAppTopBar(
                title = "${strings.houseTitle} • $roomSubtitle",
                accentColor = roomAccent,
                onBack = onBack
            )
        },
        bottomBar = {
            Surface(
                color = KidyPureWhite,
                shadowElevation = 8.dp,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    RoomTabButton(
                        label = strings.houseRoomKitchen,
                        icon = Icons.Rounded.Restaurant,
                        selected = currentRoom == HouseRoom.KITCHEN,
                        accent = KidyHousePalette.KitchenAccent,
                        testTag = "house_tab_kitchen",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectRoom(HouseRoom.KITCHEN)
                    }
                    RoomTabButton(
                        label = strings.houseRoomPlayroom,
                        icon = Icons.Rounded.SportsEsports,
                        selected = currentRoom == HouseRoom.PLAYROOM,
                        accent = KidyHousePalette.PlayroomAccent,
                        testTag = "house_tab_playroom",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectRoom(HouseRoom.PLAYROOM)
                    }
                    RoomTabButton(
                        label = strings.houseRoomBedroom,
                        icon = Icons.Rounded.Bedtime,
                        selected = currentRoom == HouseRoom.BEDROOM,
                        accent = KidyHousePalette.BedroomAccent,
                        testTag = "house_tab_bedroom",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectRoom(HouseRoom.BEDROOM)
                    }
                    RoomTabButton(
                        label = strings.houseRoomBathroom,
                        icon = Icons.Rounded.Bathtub,
                        selected = currentRoom == HouseRoom.BATHROOM,
                        accent = KidyHousePalette.BathroomAccent,
                        testTag = "house_tab_bathroom",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectRoom(HouseRoom.BATHROOM)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 4 Care Health Bars (0..100%)
            Surface(
                color = KidyPureWhite,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMeterPill(
                        label = strings.houseStatFood,
                        value = petState.hunger,
                        icon = Icons.Rounded.Restaurant,
                        color = KidyHousePalette.KitchenAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatMeterPill(
                        label = strings.houseStatFun,
                        value = petState.funScore,
                        icon = Icons.Rounded.SportsEsports,
                        color = KidyHousePalette.PlayroomAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatMeterPill(
                        label = strings.houseStatSleep,
                        value = petState.sleepScore,
                        icon = Icons.Rounded.Bedtime,
                        color = KidyHousePalette.BedroomAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatMeterPill(
                        label = strings.houseStatClean,
                        value = petState.hygiene,
                        icon = Icons.Rounded.Bathtub,
                        color = KidyHousePalette.BathroomAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Auto-save & low-health need banner
            val urgentNeed = when {
                petState.isTired && !petState.isSleeping -> strings.houseNeedSleep
                petState.hunger < 30f -> strings.houseNeedFood
                petState.hygiene < 30f -> strings.houseNeedClean
                petState.funScore < 30f -> strings.houseNeedFun
                else -> null
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF1F5F9))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = urgentNeed ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFB91C1C),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = strings.houseAutoSavedBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF047857),
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Room Stage
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Crossfade(targetState = currentRoom, label = "house_room_crossfade") { room ->
                    when (room) {
                        HouseRoom.KITCHEN -> {
                            KidyHouseKitchenRoom(
                                petState = petState,
                                soundsEnabled = soundsEnabled,
                                onFeedFood = { food ->
                                    onUpdatePetState { s ->
                                        s.copy(
                                            hunger = (s.hunger + food.hungerGain).coerceAtMost(100f),
                                            funScore = (s.funScore + food.funBonus).coerceAtMost(100f),
                                            hygiene = (s.hygiene - 1.0f).coerceAtLeast(0f)
                                        )
                                    }
                                },
                                onShowTiredWarning = { triggerTiredWarning() }
                            )
                        }
                        HouseRoom.PLAYROOM -> {
                            KidyHousePlayroom(
                                petState = petState,
                                soundsEnabled = soundsEnabled,
                                onScoreProgress = { funGain, energyCost ->
                                    var canContinue = true
                                    onUpdatePetState { s ->
                                        if (s.isTired || s.isSleeping) {
                                            canContinue = false
                                            s
                                        } else {
                                            val nextSleep = (s.sleepScore - energyCost).coerceAtLeast(0f)
                                            if (nextSleep < 20f) {
                                                canContinue = false
                                            }
                                            s.copy(
                                                funScore = (s.funScore + funGain).coerceAtMost(100f),
                                                sleepScore = nextSleep,
                                                hunger = (s.hunger - energyCost * 0.55f).coerceAtLeast(0f),
                                                hygiene = (s.hygiene - energyCost * 0.35f).coerceAtLeast(0f)
                                            )
                                        }
                                    }
                                    canContinue
                                },
                                onShowTiredWarning = { triggerTiredWarning() }
                            )
                        }
                        HouseRoom.BEDROOM -> {
                            KidyHouseBedroom(
                                petState = petState,
                                soundsEnabled = soundsEnabled,
                                onToggleSleep = {
                                    onUpdatePetState { s ->
                                        s.copy(isSleeping = !s.isSleeping)
                                    }
                                }
                            )
                        }
                        HouseRoom.BATHROOM -> {
                            KidyHouseBathroom(
                                petState = petState,
                                soundsEnabled = soundsEnabled,
                                onWashTick = { cleanBoost ->
                                    onUpdatePetState { s ->
                                        s.copy(
                                            hygiene = (s.hygiene + cleanBoost).coerceAtMost(100f),
                                            funScore = (s.funScore + 0.5f).coerceAtMost(100f)
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTiredDialog) {
        AlertDialog(
            onDismissRequest = { showTiredDialog = false },
            containerColor = KidyPureWhite,
            shape = RoundedCornerShape(28.dp),
            icon = {
                KidyMascot(size = 96.dp, isSleepy = true, mood = KidyMood.SLEEPY)
            },
            title = {
                Text(
                    text = strings.houseTiredSorry,
                    style = MaterialTheme.typography.headlineMedium,
                    color = KidyInkDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTiredDialog = false
                        selectRoom(HouseRoom.BEDROOM)
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KidyHousePalette.BedroomAccent)
                ) {
                    Icon(Icons.Rounded.Bedtime, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.houseGoToBed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTiredDialog = false }) {
                    Text(strings.close)
                }
            }
        )
    }
}

@Composable
private fun StatMeterPill(
    label: String,
    value: Float,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0f, 100f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped / 100f,
        label = "stat_progress"
    )
    val isLow = clamped < 20f
    val activeColor = if (isLow) Color(0xFFEF4444) else color

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = activeColor.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, activeColor.copy(alpha = if (isLow) 0.55f else 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = activeColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${clamped.toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = KidyInkDark
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                color = activeColor,
                trackColor = Color.White,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = KidyInkDark.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RoomTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else Color.Transparent,
        modifier = modifier
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) accent else Color(0xFF64748B),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accent else Color(0xFF64748B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
