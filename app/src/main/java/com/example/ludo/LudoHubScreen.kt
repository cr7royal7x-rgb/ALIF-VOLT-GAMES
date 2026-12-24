package com.example.ludo

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PlayerState
import com.example.ui.components.CoinPill
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.RoyalBackground
import com.example.ui.theme.ChessGreenBright
import com.example.ui.theme.CinzelDisplay
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright

@Composable
fun LudoHubScreen(
    playerState: PlayerState,
    ludoViewModel: LudoViewModel,
    onStartGame: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler { onBack() }
    }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val online by ludoViewModel.onlineState.collectAsStateWithLifecycle()

    var selectedMode by remember { mutableStateOf(LudoMode.COMPUTER) }
    var playerCount by remember { mutableIntStateOf(4) }
    var playerColor by remember { mutableStateOf(LudoColor.RED) }
    var difficulty by remember { mutableStateOf(LudoDifficulty.MEDIUM) }
    var roomCodeInput by remember { mutableStateOf("") }
    var onlineMaxPlayers by remember { mutableIntStateOf(4) }

    LaunchedEffect(selectedMode) {
        if (selectedMode == LudoMode.ONLINE) {
            ludoViewModel.onOnlineHubOpened(context)
        }
    }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Standalone Royal Ludo Top Bar
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("ludo_hub_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = IvoryText
                            )
                        }
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(RoyalGoldBright, Color(0xFFB38319))))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Casino,
                                contentDescription = "Royal Ludo Crest",
                                tint = Color(0xFF1A1303),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "ROYAL LUDO",
                            fontFamily = CinzelDisplay,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 1.6.sp,
                            color = RoyalGoldBright
                        )
                        Text(
                            text = "${playerState.playerName} · LV.${playerState.level}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    CoinPill(
                        coins = playerState.coins,
                        onAddClick = { ludoViewModel.claimDailyGift() }
                    )
                    IconButton(
                        onClick = { ludoViewModel.toggleSound() },
                        modifier = Modifier.testTag("ludo_hub_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (playerState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = "Sound",
                            tint = if (playerState.soundEnabled) RoyalGoldBright else ParchmentMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Ultra-Premium Royal Hero Showcase
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF281F10), Color(0xFF131722), Color(0xFF0D1E18))
                                )
                            )
                            .border(
                                width = 1.4.dp,
                                brush = Brush.linearGradient(
                                    listOf(RoyalGoldBright.copy(alpha = 0.85f), ObsidianBorder, ChessGreenBright.copy(alpha = 0.55f))
                                ),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_royal_ludo_icon_1798133168508),
                                contentDescription = "Royal Ludo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(
                                        width = 1.5.dp,
                                        brush = Brush.linearGradient(listOf(RoyalGoldBright, Color(0xFF8C6715))),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(ChessGreenBright)
                                    )
                                    Text(
                                        text = "LIVE ONLINE SERVER",
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 1.sp,
                                        color = ChessGreenBright
                                    )
                                }
                                Text(
                                    text = "Grand Royal Arena",
                                    fontFamily = CinzelDisplay,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp,
                                    color = IvoryText
                                )
                                Text(
                                    text = "2–4P rooms with Google Sign-In, corner 3D dice beside every player & smart AI bots.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParchmentMuted
                                )
                            }
                        }

                        // Glass stats strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x55090B10))
                                .border(1.dp, Color(0x28D4AF37), RoundedCornerShape(14.dp))
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            HubStatPill("LEVEL", "${playerState.level}", RoyalGoldBright)
                            HubStatPill("WINS", "${playerState.wins}", ChessGreenBright)
                            HubStatPill("GAMES", "${playerState.totalGames}", IvoryText)
                            HubStatPill("WIN RATE", "${playerState.winRatePercent}%", Color(0xFF79B4FF))
                        }
                    }
                }

                // Daily Free Gift Banner
                if (playerState.canClaimDailyReward) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0x33D4AF37), Color(0x221EA85B))
                                    )
                                )
                                .border(1.dp, RoyalGoldBright.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                                .clickable { ludoViewModel.claimDailyGift() }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("ludo_daily_gift_banner"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(RoyalGoldBright.copy(alpha = 0.2f))
                            ) {
                                Icon(Icons.Rounded.CardGiftcard, "Daily Gift", tint = RoyalGoldBright, modifier = Modifier.size(22.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Daily Free Gift Ready!", color = IvoryText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Tap to claim your Day ${playerState.nextDailyRewardDay} bonus coins", color = ParchmentMuted, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(RoyalGoldBright)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("CLAIM", color = Color(0xFF1A1303), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                            }
                        }
                    }
                }

                // Mode selector tabs
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LudoModeTab(
                            label = "AI Bot",
                            icon = Icons.Rounded.SmartToy,
                            selected = selectedMode == LudoMode.COMPUTER,
                            onClick = { selectedMode = LudoMode.COMPUTER },
                            modifier = Modifier.weight(1f),
                            testTag = "ludo_mode_ai"
                        )
                        LudoModeTab(
                            label = "Local",
                            icon = Icons.Rounded.Groups,
                            selected = selectedMode == LudoMode.LOCAL_PASS_PLAY,
                            onClick = { selectedMode = LudoMode.LOCAL_PASS_PLAY },
                            modifier = Modifier.weight(1f),
                            testTag = "ludo_mode_local"
                        )
                        LudoModeTab(
                            label = "Online",
                            icon = Icons.Rounded.Public,
                            selected = selectedMode == LudoMode.ONLINE,
                            onClick = { selectedMode = LudoMode.ONLINE },
                            modifier = Modifier.weight(1f),
                            testTag = "ludo_mode_online"
                        )
                    }
                }

                if (selectedMode != LudoMode.ONLINE) {
                    // Offline setup card
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(ObsidianSurface)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Players at Table",
                                style = MaterialTheme.typography.labelLarge,
                                color = ParchmentMuted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(2, 3, 4).forEach { count ->
                                    SelectableChipBox(
                                        label = "$count Players",
                                        selected = playerCount == count,
                                        onClick = { playerCount = count },
                                        modifier = Modifier.weight(1f),
                                        testTag = "ludo_players_$count"
                                    )
                                }
                            }

                            Text(
                                text = "Choose Your Color",
                                style = MaterialTheme.typography.labelLarge,
                                color = ParchmentMuted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LudoColor.entries.forEach { c ->
                                    val active = playerColor == c
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (active) c.primaryColor.copy(alpha = 0.28f) else ObsidianSurfaceElevated)
                                            .border(
                                                width = if (active) 2.dp else 1.dp,
                                                color = if (active) c.lightColor else ObsidianBorder,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { playerColor = c }
                                            .testTag("ludo_color_${c.name.lowercase()}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(c.primaryColor)
                                                .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                        )
                                    }
                                }
                            }

                            if (selectedMode == LudoMode.COMPUTER) {
                                Text(
                                    text = "Bot Difficulty",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ParchmentMuted
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LudoDifficulty.entries.forEach { diff ->
                                        SelectableChipBox(
                                            label = diff.label,
                                            selected = difficulty == diff,
                                            onClick = { difficulty = diff },
                                            modifier = Modifier.weight(1f),
                                            testTag = "ludo_diff_${diff.name.lowercase()}"
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(2.dp))
                            GoldPrimaryButton(
                                text = if (selectedMode == LudoMode.COMPUTER) "Play vs Computer" else "Start Pass & Play",
                                onClick = {
                                    ludoViewModel.startOfflineMatch(
                                        mode = selectedMode,
                                        playerCount = playerCount,
                                        playerColor = playerColor,
                                        difficulty = difficulty,
                                        onReady = onStartGame
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "ludo_start_offline_button"
                            )
                        }
                    }
                } else {
                    // Online Server Arena
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(ObsidianSurface)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (online.userUid == null) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x26D4AF37))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VerifiedUser,
                                            contentDescription = "Google Sign-In",
                                            tint = RoyalGoldBright,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Text(
                                        text = "Sign in to Play Online",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = IvoryText
                                    )
                                    Text(
                                        text = "Connect your Google account to create rooms, join friends live, and earn 150 coin online victories.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ParchmentMuted,
                                        textAlign = TextAlign.Center
                                    )
                                    if (online.errorMessage != null) {
                                        Text(
                                            text = online.errorMessage!!,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrimsonRuby,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    if (online.isBusy) {
                                        CircularProgressIndicator(color = RoyalGoldBright, modifier = Modifier.size(28.dp))
                                    } else {
                                        GoldPrimaryButton(
                                            text = "Sign in with Google",
                                            onClick = { ludoViewModel.signInWithGoogle(context) },
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "ludo_google_signin_button"
                                        )
                                    }
                                }
                            } else if (online.waitingRoom != null) {
                                val room = online.waitingRoom!!
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Waiting for Players (${room.playerUids.size}/${room.maxPlayers})",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ChessGreenBright
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(ObsidianDeep)
                                            .border(1.5.dp, RoyalGold, RoundedCornerShape(14.dp))
                                            .padding(horizontal = 24.dp, vertical = 12.dp)
                                    ) {
                                        Text(
                                            text = room.id,
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 26.sp,
                                            letterSpacing = 4.sp,
                                            color = RoyalGoldBright
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedButton(
                                            onClick = { clipboard.setText(AnnotatedString(room.id)) },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, "Copy code", modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Copy")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val send = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(
                                                        Intent.EXTRA_TEXT,
                                                        "Join my Royal Ludo table! Room Code: ${room.id}"
                                                    )
                                                }
                                                context.startActivity(Intent.createChooser(send, "Share Room Code"))
                                            },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Share, "Share code", modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Share")
                                        }
                                    }
                                    // Joined roster
                                    room.playerUids.forEachIndexed { idx, _ ->
                                        val c = LudoColor.fromName(room.playerColors.getOrElse(idx) { "RED" })
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(ObsidianSurfaceElevated)
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            FramedAvatar(
                                                avatarId = room.playerAvatars.getOrElse(idx) { "av_king" },
                                                frameId = "fr_classic",
                                                size = 34.dp
                                            )
                                            Text(
                                                text = room.playerNames.getOrElse(idx) { "Player ${idx + 1}" },
                                                color = IvoryText,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(c.primaryColor)
                                                    .border(1.5.dp, Color.White, CircleShape)
                                            )
                                        }
                                    }
                                    if (room.hostUid == online.userUid && room.playerUids.size >= 2) {
                                        GoldPrimaryButton(
                                            text = "Start Match Now",
                                            onClick = { ludoViewModel.startHostWaitingRoomNow() },
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "ludo_start_room_now"
                                        )
                                    }
                                    TextButton(onClick = { ludoViewModel.cancelWaitingRoom() }) {
                                        Text("Cancel / Leave Room", color = CrimsonRuby)
                                    }
                                }
                            } else {
                                // Signed-in lobby
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(ChessGreenBright)
                                        )
                                        Column {
                                            Text(
                                                text = online.userDisplayName ?: "Connected",
                                                color = IvoryText,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = online.userEmail.orEmpty(),
                                                color = ParchmentMuted,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    IconButton(onClick = { ludoViewModel.signOut(context) }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                                            contentDescription = "Sign out",
                                            tint = ParchmentMuted
                                        )
                                    }
                                }

                                if (online.errorMessage != null) {
                                    Text(online.errorMessage!!, color = CrimsonRuby, fontSize = 12.sp)
                                }
                                if (online.statusMessage != null) {
                                    Text(online.statusMessage!!, color = ChessGreenBright, fontSize = 12.sp)
                                }

                                // Create room size selector
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SelectableChipBox(
                                        label = "2P Duel Room",
                                        selected = onlineMaxPlayers == 2,
                                        onClick = { onlineMaxPlayers = 2 },
                                        modifier = Modifier.weight(1f),
                                        testTag = "ludo_online_2p"
                                    )
                                    SelectableChipBox(
                                        label = "4P Royal Room",
                                        selected = onlineMaxPlayers == 4,
                                        onClick = { onlineMaxPlayers = 4 },
                                        modifier = Modifier.weight(1f),
                                        testTag = "ludo_online_4p"
                                    )
                                }

                                GoldPrimaryButton(
                                    text = if (online.isBusy) "Creating..." else "Create Room Code",
                                    onClick = { ludoViewModel.createOnlineRoom(onlineMaxPlayers) },
                                    enabled = !online.isBusy,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "ludo_create_room_button"
                                )

                                // Join by 6-char code
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = roomCodeInput,
                                        onValueChange = { roomCodeInput = it.uppercase().take(6) },
                                        placeholder = { Text("Enter 6-char code", color = ParchmentMuted) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = RoyalGoldBright,
                                            unfocusedBorderColor = ObsidianBorder,
                                            focusedTextColor = IvoryText,
                                            unfocusedTextColor = IvoryText
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ludo_join_code_input")
                                    )
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ObsidianSurfaceElevated)
                                            .border(1.dp, RoyalGold, RoundedCornerShape(12.dp))
                                            .clickable(enabled = !online.isBusy && roomCodeInput.length == 6) {
                                                ludoViewModel.joinOnlineRoom(roomCodeInput)
                                            }
                                            .padding(horizontal = 18.dp)
                                            .testTag("ludo_join_code_button")
                                    ) {
                                        Text("Join", color = RoyalGoldBright, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Live open rooms
                                Text(
                                    text = "Open Live Tables (${online.openRooms.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ParchmentMuted,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                if (online.openRooms.isEmpty()) {
                                    Text(
                                        text = "No open tables yet — create a room above and share the code!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ParchmentMuted.copy(alpha = 0.78f)
                                    )
                                } else {
                                    online.openRooms.forEach { room ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(ObsidianSurfaceElevated)
                                                .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                                                .clickable { ludoViewModel.joinOnlineRoom(room.id) }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(
                                                    text = "${room.hostName}'s Table",
                                                    color = IvoryText,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Code ${room.id} · ${room.playerUids.size}/${room.maxPlayers} players",
                                                    fontFamily = JetBrainsMono,
                                                    fontSize = 11.sp,
                                                    color = ParchmentMuted
                                                )
                                            }
                                            Icon(Icons.Rounded.PlayArrow, "Join room", tint = ChessGreenBright)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun LudoModeTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0x2ED4AF37) else ObsidianSurface)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) RoyalGoldBright else ObsidianBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Icon(icon, label, tint = if (selected) RoyalGoldBright else ParchmentMuted, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = if (selected) RoyalGoldBright else IvoryText,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun SelectableChipBox(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0x28D4AF37) else ObsidianSurfaceElevated)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) RoyalGoldBright else ObsidianBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            color = if (selected) RoyalGoldBright else IvoryText,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun HubStatPill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = color
        )
        Text(
            text = label,
            fontFamily = JetBrainsMono,
            fontSize = 9.sp,
            letterSpacing = 0.8.sp,
            color = ParchmentMuted
        )
    }
}
