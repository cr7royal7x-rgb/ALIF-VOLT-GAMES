package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.chess.ChessDifficulty
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.data.GameCatalog
import com.example.data.PlayerState
import com.example.ui.components.ChessPieceIcon
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SoundToggleLogo
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.viewmodel.LobbyDialog
import com.example.viewmodel.LobbyTab
import com.example.viewmodel.RoyalChessViewModel

@Composable
fun LobbyDialogsHost(
    state: PlayerState,
    activeDialog: LobbyDialog,
    viewModel: RoyalChessViewModel
) {
    when (activeDialog) {
        LobbyDialog.None -> Unit
        LobbyDialog.Profile -> ProfilePopupDialog(state, viewModel)
        LobbyDialog.Settings -> LobbySettingsDialog(state, viewModel)
        LobbyDialog.FreeReward -> FreeRewardDialog(state, viewModel)
        LobbyDialog.Missions -> MissionsDialog(state, viewModel)
        LobbyDialog.Inventory -> InventoryDialog(state, viewModel)
        LobbyDialog.ComputerSetup -> ComputerDifficultyDialog(viewModel)
        LobbyDialog.PuzzlePicker -> PuzzlePickerDialog(state, viewModel)
        LobbyDialog.OnlineStatus -> OnlineDisconnectDialog(viewModel)
    }
}

@Composable
private fun RoyalDialogCard(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .border(1.2.dp, Color(0x66D9AE57), RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = RoyalGoldBright
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, "Close", tint = ParchmentMuted)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                content()
            }
        }
    }
}

@Composable
private fun ProfilePopupDialog(
    state: PlayerState,
    viewModel: RoyalChessViewModel
) {
    val clipboard = LocalClipboardManager.current
    var nameInput by remember(state.playerName) { mutableStateOf(state.playerName) }

    RoyalDialogCard(title = "Profile & Stats", onDismiss = viewModel::closeDialog) {
        Column(
            modifier = Modifier.heightIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FramedAvatar(state.selectedAvatarId, state.selectedFrameId, size = 64.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Level ${state.level} • ${state.xp}/${state.xpNeeded} XP",
                        style = MaterialTheme.typography.titleSmall,
                        color = RoyalGoldBright
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "ID: ${state.playerId}",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            color = ParchmentMuted
                        )
                        IconButton(onClick = { clipboard.setText(AnnotatedString(state.playerId)) }) {
                            Icon(Icons.Rounded.ContentCopy, "Copy", tint = RoyalGold, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Editable Name
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it.take(20) },
                    label = { Text("Your Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                GoldPrimaryButton(
                    text = "Save",
                    onClick = { viewModel.updatePlayerName(nameInput) }
                )
            }

            // Match Stats Grid: Total, Wins, Losses, Draws, Win Rate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip("Matches", "${state.totalGames}", IvoryText, Modifier.weight(1f))
                StatChip("Wins", "${state.wins}", RoyalEmerald, Modifier.weight(1f))
                StatChip("Losses", "${state.losses}", CrimsonRuby, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip("Draws", "${state.draws}", ParchmentMuted, Modifier.weight(1f))
                StatChip("Win Rate", "${state.winRatePercent}%", RoyalGoldBright, Modifier.weight(1f))
            }

            // Quick Avatar Swap (owned avatars)
            Text("Change Avatar", style = MaterialTheme.typography.titleSmall, color = IvoryText)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GameCatalog.avatars.filter { it.id in state.ownedAvatars }.forEach { av ->
                    val selected = av.id == state.selectedAvatarId
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .border(
                                width = if (selected) 2.dp else 0.dp,
                                color = if (selected) RoyalGoldBright else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { viewModel.equipAvatar(av.id) }
                            .padding(2.dp)
                    ) {
                        FramedAvatar(av.id, state.selectedFrameId, size = 48.dp)
                    }
                }
            }

            // Quick Frame Swap (owned frames)
            Text("Change Frame", style = MaterialTheme.typography.titleSmall, color = IvoryText)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GameCatalog.frames.filter { it.id in state.ownedFrames }.forEach { fr ->
                    val selected = fr.id == state.selectedFrameId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { viewModel.equipFrame(fr.id) }
                    ) {
                        FramedAvatar(state.selectedAvatarId, fr.id, size = 46.dp)
                        Text(
                            text = fr.nameBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selected) RoyalGoldBright else ParchmentMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianSurfaceElevated)
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = valueColor)
        Text(label, style = MaterialTheme.typography.bodySmall, color = ParchmentMuted, fontSize = 10.sp)
    }
}

@Composable
private fun LobbySettingsDialog(
    state: PlayerState,
    viewModel: RoyalChessViewModel
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    RoyalDialogCard(title = "Settings", onDismiss = viewModel::closeDialog) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Sound row with signature slash speaker logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurfaceElevated)
                    .clickable(onClick = viewModel::toggleSound)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                SoundToggleLogo(soundEnabled = state.soundEnabled, size = 28.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sound Effects", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    Text(
                        if (state.soundEnabled) "On" else "Muted",
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentMuted
                    )
                }
                Switch(
                    checked = state.soundEnabled,
                    onCheckedChange = { viewModel.toggleSound() },
                    colors = SwitchDefaults.colors(checkedTrackColor = RoyalGold)
                )
            }

            SettingsSwitchRow("Legal Move Highlights", state.showHintsDefault, viewModel::toggleHintsDefault)
            SettingsSwitchRow("Board Coordinates (a-h, 1-8)", state.showCoordsDefault, viewModel::toggleCoordsDefault)
            SettingsSwitchRow("Haptic Feedback", state.hapticsEnabled, viewModel::toggleHaptics)

            OutlinedButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset All Local Data", color = CrimsonRuby)
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ObsidianSurface,
            title = { Text("Reset all data?", color = IvoryText) },
            text = { Text("Your coins, level, stats, and purchased items will be cleared back to default.", color = ParchmentMuted) },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    viewModel.resetAllData()
                }) {
                    Text("Reset", color = CrimsonRuby)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = IvoryText)
                }
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurfaceElevated)
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = IvoryText, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(checkedTrackColor = RoyalGold)
        )
    }
}

@Composable
private fun FreeRewardDialog(
    state: PlayerState,
    viewModel: RoyalChessViewModel
) {
    RoyalDialogCard(title = "Free Reward & Daily Check-In", onDismiss = viewModel::closeDialog) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Log in every day to collect free Coins, Hints, and Undos!",
                style = MaterialTheme.typography.bodySmall,
                color = ParchmentMuted
            )
            LazyColumn(
                modifier = Modifier.heightIn(max = 310.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GameCatalog.dailyRewards) { reward ->
                    val claimed = reward.day <= state.dailyClaimDay && !state.canClaimDailyReward
                        || (state.canClaimDailyReward && reward.day <= state.dailyClaimDay && state.dailyClaimDay < 7)
                    val isToday = state.canClaimDailyReward && reward.day == state.nextDailyRewardDay

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isToday) Color(0x33D9AE57) else ObsidianSurfaceElevated
                            )
                            .border(
                                1.dp,
                                if (isToday) RoyalGoldBright else if (claimed) RoyalEmerald else ObsidianBorder,
                                RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(reward.labelBn, style = MaterialTheme.typography.titleMedium, color = IvoryText, modifier = Modifier.weight(1f))
                        val bonusText = buildString {
                            append("+${reward.coins} Coins")
                            if (reward.bonusHint > 0) append(" • +${reward.bonusHint} Hint")
                            if (reward.bonusUndo > 0) append(" • +${reward.bonusUndo} Undo")
                        }
                        Text(bonusText, style = MaterialTheme.typography.labelMedium, color = RoyalGoldBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        if (claimed) {
                            Icon(Icons.Rounded.CheckCircle, "Claimed", tint = RoyalEmerald, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
            GoldPrimaryButton(
                text = if (state.canClaimDailyReward) "Claim Today's Free Reward" else "Already Claimed Today",
                enabled = state.canClaimDailyReward,
                onClick = { viewModel.claimDailyReward() },
                modifier = Modifier.fillMaxWidth(),
                testTag = "claim_daily_reward_button"
            )
        }
    }
}

@Composable
private fun MissionsDialog(
    state: PlayerState,
    viewModel: RoyalChessViewModel
) {
    RoyalDialogCard(title = "Missions & Tasks", onDismiss = viewModel::closeDialog) {
        LazyColumn(
            modifier = Modifier.heightIn(max = 420.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(GameCatalog.missions, key = { it.id }) { mission ->
                val progress = state.missionProgress(mission.metric).coerceAtMost(mission.target)
                val claimed = mission.id in state.claimedMissions
                val completed = progress >= mission.target

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianSurfaceElevated)
                        .border(
                            1.dp,
                            if (completed && !claimed) RoyalGoldBright else ObsidianBorder,
                            RoundedCornerShape(16.dp)
                        )
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mission.titleBn, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                            Text(mission.descriptionBn, style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                        }
                        Text(
                            text = "+${mission.coinReward} Coins",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalGoldBright
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (progress.toFloat() / mission.target).coerceIn(0f, 1f) },
                        color = if (completed) RoyalEmerald else RoyalGold,
                        trackColor = Color(0xFF0E131D),
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$progress / ${mission.target}  •  +${mission.xpReward} XP",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = ParchmentMuted
                        )
                        when {
                            claimed -> Text("Claimed", style = MaterialTheme.typography.labelMedium, color = RoyalEmerald)
                            completed -> GoldPrimaryButton(
                                text = "Claim",
                                onClick = { viewModel.claimMission(mission) }
                            )
                            else -> Text("In Progress", style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryDialog(
    state: PlayerState,
    viewModel: RoyalChessViewModel
) {
    RoyalDialogCard(title = "Collection / Inventory", onDismiss = viewModel::closeDialog) {
        LazyColumn(
            modifier = Modifier.heightIn(max = 460.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatChip("Hints Left", "${state.hintsCount}", RoyalGoldBright, Modifier.weight(1f))
                    StatChip("Undos Left", "${state.undosCount}", RoyalEmerald, Modifier.weight(1f))
                }
            }

            item {
                Text("Your Avatars", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameCatalog.avatars.filter { it.id in state.ownedAvatars }.forEach { av ->
                        val active = state.selectedAvatarId == av.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { viewModel.equipAvatar(av.id) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .border(if (active) 2.dp else 0.dp, RoyalGoldBright, CircleShape)
                                    .padding(2.dp)
                            ) {
                                FramedAvatar(av.id, state.selectedFrameId, size = 48.dp)
                            }
                            Text(av.nameBn, style = MaterialTheme.typography.bodySmall, color = if (active) RoyalGoldBright else ParchmentMuted)
                        }
                    }
                }
            }

            item {
                Text("Your Frames", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameCatalog.frames.filter { it.id in state.ownedFrames }.forEach { fr ->
                        val active = state.selectedFrameId == fr.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { viewModel.equipFrame(fr.id) }
                        ) {
                            FramedAvatar(state.selectedAvatarId, fr.id, size = 46.dp)
                            Text(fr.nameBn, style = MaterialTheme.typography.bodySmall, color = if (active) RoyalGoldBright else ParchmentMuted)
                        }
                    }
                }
            }

            item {
                Text("Board Themes", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameCatalog.boards.filter { it.id in state.ownedBoards }.forEach { bd ->
                        val active = state.selectedBoardId == bd.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .border(if (active) 2.dp else 1.dp, if (active) RoyalGoldBright else ObsidianBorder, RoundedCornerShape(12.dp))
                                .clickable { viewModel.equipBoard(bd.id) }
                                .padding(8.dp)
                        ) {
                            BoardSwatchPreview(bd.lightSquare, bd.darkSquare, bd.borderColor)
                            Spacer(Modifier.height(4.dp))
                            Text(bd.nameBn, style = MaterialTheme.typography.bodySmall, color = if (active) RoyalGoldBright else ParchmentMuted)
                        }
                    }
                }
            }

            item {
                Text("Piece Sets", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameCatalog.pieceSets.filter { it.id in state.ownedPieceSets }.forEach { ps ->
                        val active = state.selectedPieceSetId == ps.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianSurfaceElevated)
                                .border(if (active) 2.dp else 1.dp, if (active) RoyalGoldBright else ObsidianBorder, RoundedCornerShape(12.dp))
                                .clickable { viewModel.equipPieceSet(ps.id) }
                                .padding(8.dp)
                        ) {
                            Row {
                                ChessPieceIcon(PieceType.KING, PieceColor.WHITE, ps, size = 26.dp)
                                ChessPieceIcon(PieceType.QUEEN, PieceColor.BLACK, ps, size = 26.dp)
                            }
                            Text(ps.nameBn, style = MaterialTheme.typography.bodySmall, color = if (active) RoyalGoldBright else ParchmentMuted)
                        }
                    }
                }
            }

            item {
                GoldPrimaryButton(
                    text = "Visit Shop to Unlock More",
                    onClick = {
                        viewModel.closeDialog()
                        viewModel.selectLobbyTab(LobbyTab.SHOP)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ComputerDifficultyDialog(viewModel: RoyalChessViewModel) {
    var selectedDifficulty by remember { mutableStateOf(ChessDifficulty.MEDIUM) }
    var selectedColor by remember { mutableStateOf(PieceColor.WHITE) }
    var timeSeconds by remember { mutableIntStateOf(600) }

    RoyalDialogCard(title = "Computer Match Setup", onDismiss = viewModel::closeDialog) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Choose Difficulty", style = MaterialTheme.typography.titleSmall, color = IvoryText)

            ChessDifficulty.entries.forEach { diff ->
                val selected = selectedDifficulty == diff
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Color(0x33D9AE57) else ObsidianSurfaceElevated)
                        .border(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) RoyalGoldBright else ObsidianBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { selectedDifficulty = diff }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("diff_${diff.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SmartToy,
                        contentDescription = diff.bnName,
                        tint = if (selected) RoyalGoldBright else ParchmentMuted
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${diff.bnName} (${diff.botName})", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Text("Rating ${diff.rating}", style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MonetizationOn, null, tint = RoyalGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("+${diff.coinReward}", fontFamily = JetBrainsMono, fontSize = 12.sp, color = RoyalGoldBright)
                    }
                }
            }

            Text("Play As", style = MaterialTheme.typography.titleSmall, color = IvoryText)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = selectedColor == PieceColor.WHITE,
                    onClick = { selectedColor = PieceColor.WHITE },
                    label = { Text("White (First)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = Color(0xFF1D1506)
                    )
                )
                FilterChip(
                    selected = selectedColor == PieceColor.BLACK,
                    onClick = { selectedColor = PieceColor.BLACK },
                    label = { Text("Black") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = Color(0xFF1D1506)
                    )
                )
            }

            Text("Time Control", style = MaterialTheme.typography.titleSmall, color = IvoryText)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(300 to "5 min", 600 to "10 min", 900 to "15 min").forEach { (sec, label) ->
                    FilterChip(
                        selected = timeSeconds == sec,
                        onClick = { timeSeconds = sec },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalEmerald,
                            selectedLabelColor = IvoryText
                        )
                    )
                }
            }

            GoldPrimaryButton(
                text = "Start Match",
                onClick = { viewModel.startComputerMatch(selectedDifficulty, selectedColor, timeSeconds) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "start_computer_match_button"
            )
        }
    }
}

@Composable
private fun PuzzlePickerDialog(
    state: PlayerState,
    viewModel: RoyalChessViewModel
) {
    val puzzles = remember { viewModel.getPuzzles() }
    val dateLabel = remember { viewModel.getDailyPuzzleDateLabel() }
    val solvedToday = puzzles.count { it.id in state.solvedPuzzles }

    RoyalDialogCard(title = "Daily Puzzles · $dateLabel", onDismiss = viewModel::closeDialog) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurfaceElevated)
                    .border(1.dp, Color(0x44739552), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$solvedToday / ${puzzles.size} Solved Today",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (solvedToday >= puzzles.size) RoyalEmerald else RoyalGoldBright
                    )
                    Text(
                        text = "Auto-rotates daily",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        color = ParchmentMuted
                    )
                }
                LinearProgressIndicator(
                    progress = { (solvedToday.toFloat() / puzzles.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    color = RoyalEmerald,
                    trackColor = Color(0xFF0E131D),
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(puzzles, key = { it.id }) { pz ->
                    val solved = pz.id in state.solvedPuzzles
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ObsidianSurfaceElevated)
                            .border(1.dp, if (solved) RoyalEmerald else ObsidianBorder, RoundedCornerShape(16.dp))
                            .clickable { viewModel.startPuzzle(pz) }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("puzzle_item_${pz.id}")
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(pz.titleBn, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                if (solved) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Rounded.CheckCircle, "Solved", tint = RoyalEmerald, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text("${pz.objectiveBn} • ${pz.difficultyBn}", style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                        }
                        Text("+${pz.coinReward} Coins", style = MaterialTheme.typography.labelMedium, color = RoyalGoldBright)
                    }
                }
            }
        }
    }
}

@Composable
private fun OnlineDisconnectDialog(viewModel: RoyalChessViewModel) {
    RoyalDialogCard(title = "Online Matchmaking", onDismiss = viewModel::closeDialog) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0x33D94B57))
            ) {
                Icon(Icons.Rounded.CloudOff, "Offline", tint = CrimsonRuby, modifier = Modifier.size(34.dp))
            }
            Text(
                text = "Online Server Disconnected",
                style = MaterialTheme.typography.titleLarge,
                color = IvoryText,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Live online matchmaking requires Firebase cloud setup. You can play a rated practice match against the Computer right now!",
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentMuted,
                textAlign = TextAlign.Center
            )
            GoldPrimaryButton(
                text = "Play vs Computer",
                onClick = {
                    viewModel.closeDialog()
                    viewModel.openDialog(LobbyDialog.ComputerSetup)
                },
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(onClick = viewModel::closeDialog) {
                Text("Back to Lobby", color = ParchmentMuted)
            }
        }
    }
}
