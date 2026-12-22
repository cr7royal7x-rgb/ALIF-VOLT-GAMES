package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.online.OnlineMatch
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.ChessGreenBright
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.GoldInk
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalGoldBright
import com.example.viewmodel.LobbyDialog
import com.example.viewmodel.RoyalChessViewModel

@Composable
fun OnlineMultiplayerDialog(viewModel: RoyalChessViewModel) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val hub by viewModel.onlineHubState.collectAsStateWithLifecycle()

    var roomCodeInput by remember { mutableStateOf("") }
    var timeControl by remember { mutableIntStateOf(600) }

    LaunchedEffect(Unit) {
        viewModel.onOnlineHubOpened(context)
    }

    Dialog(
        onDismissRequest = { viewModel.closeOnlineHub() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ObsidianDeep,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Public, "Online", tint = RoyalGoldBright, modifier = Modifier.size(22.dp))
                        Text(
                            text = "Online Arena",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = IvoryText
                        )
                    }
                    IconButton(onClick = { viewModel.closeOnlineHub() }) {
                        Icon(Icons.Rounded.Close, "Close", tint = ParchmentMuted)
                    }
                }

                if (!hub.errorMessage.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x28D94B57))
                            .border(1.dp, CrimsonRuby.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = hub.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFB2B8)
                        )
                    }
                }

                val user = hub.user
                val waiting = hub.waitingRoom

                when {
                    user == null -> {
                        SignedOutOnlineCard(
                            isBusy = hub.isBusy,
                            onGoogleSignIn = { viewModel.signInOnlineWithGoogle(context) },
                            onPlayOffline = {
                                viewModel.closeOnlineHub()
                                viewModel.openDialog(LobbyDialog.ComputerSetup)
                            }
                        )
                    }

                    waiting != null -> {
                        WaitingRoomCard(
                            room = waiting,
                            isBusy = hub.isBusy,
                            onCopy = {
                                clipboard.setText(AnnotatedString(waiting.id))
                                viewModel.notifyMessage("Room code ${waiting.id} copied!")
                            },
                            onShare = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Join my Royal Chess online match! Room code: ${waiting.id}\nDownload: https://cr7royal7x-rgb.github.io/ALIF-VOLT-GAMES/"
                                    )
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Room Code"))
                            },
                            onCancel = { viewModel.cancelWaitingRoom() }
                        )
                    }

                    else -> {
                        // Signed-in account strip
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianSurfaceElevated)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, "Verified", tint = Color(0xFF3EB582), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.displayName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = IvoryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = user.email.ifBlank { "Google Account Connected" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParchmentMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { viewModel.signOutOnline(context) },
                                modifier = Modifier.testTag("online_sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, "Sign Out", tint = ParchmentMuted, modifier = Modifier.size(18.dp))
                            }
                        }

                        // Time control selector
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(300 to "5 min", 600 to "10 min", 900 to "15 min").forEach { (sec, label) ->
                                FilterChip(
                                    selected = timeControl == sec,
                                    onClick = { timeControl = sec },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ChessGreen,
                                        selectedLabelColor = GoldInk
                                    )
                                )
                            }
                        }

                        GoldPrimaryButton(
                            text = if (hub.isBusy) "Connecting..." else "Create Live Room",
                            enabled = !hub.isBusy,
                            onClick = { viewModel.createOnlineRoom(timeControl) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "online_create_room_button"
                        )

                        // Join by Room Code
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = roomCodeInput,
                                onValueChange = { roomCodeInput = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(6) },
                                label = { Text("Room Code") },
                                placeholder = { Text("e.g. K7M9QX") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ChessGreen,
                                    unfocusedBorderColor = ObsidianBorder,
                                    focusedTextColor = IvoryText,
                                    unfocusedTextColor = IvoryText,
                                    focusedLabelColor = RoyalGoldBright,
                                    unfocusedLabelColor = ParchmentMuted
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("online_room_code_input")
                            )
                            OutlinedButton(
                                onClick = { viewModel.joinOnlineRoom(roomCodeInput) },
                                enabled = !hub.isBusy && roomCodeInput.length == 6,
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("online_join_code_button")
                            ) {
                                Text("Join", color = RoyalGoldBright, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Open Tables Live List
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Open Tables (${hub.openRooms.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText
                            )
                            Text(
                                text = "Live Sync",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                color = Color(0xFF3EB582)
                            )
                        }

                        if (hub.openRooms.isEmpty()) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianSurface)
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                                    .padding(vertical = 18.dp, horizontal = 12.dp)
                            ) {
                                Text(
                                    text = "No open tables yet. Create a room and share the code with a friend!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParchmentMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.heightIn(max = 200.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(hub.openRooms, key = { it.id }) { room ->
                                    OpenRoomRow(
                                        room = room,
                                        enabled = !hub.isBusy,
                                        onJoin = { viewModel.joinOnlineRoom(room.id) }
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

@Composable
private fun SignedOutOnlineCard(
    isBusy: Boolean,
    onGoogleSignIn: () -> Unit,
    onPlayOffline: () -> Unit
) {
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
                .background(Color(0x26D4AF37))
                .border(1.dp, RoyalGoldBright.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(Icons.Rounded.Public, "Live Arena", tint = RoyalGoldBright, modifier = Modifier.size(34.dp))
        }
        Text(
            text = "Play Live Online",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = IvoryText,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Sign in with Google to create private room codes, join open tables, and play real-time chess against friends anywhere.",
            style = MaterialTheme.typography.bodyMedium,
            color = ParchmentMuted,
            textAlign = TextAlign.Center
        )
        GoldPrimaryButton(
            text = if (isBusy) "Signing in..." else "Sign in with Google",
            enabled = !isBusy,
            onClick = onGoogleSignIn,
            modifier = Modifier.fillMaxWidth(),
            testTag = "online_google_sign_in_button"
        )
        TextButton(onClick = onPlayOffline) {
            Text("Or play Bots offline", color = ParchmentMuted)
        }
    }
}

@Composable
private fun WaitingRoomCard(
    room: OnlineMatch,
    isBusy: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        CircularProgressIndicator(
            color = RoyalGoldBright,
            strokeWidth = 3.dp,
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = "Waiting for Opponent...",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = IvoryText,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Share this code with your friend to start the live match immediately:",
            style = MaterialTheme.typography.bodySmall,
            color = ParchmentMuted,
            textAlign = TextAlign.Center
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianSurface)
                .border(1.5.dp, RoyalGoldBright.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = room.id,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                letterSpacing = 6.sp,
                color = RoyalGoldBright
            )
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onCopy, modifier = Modifier.testTag("copy_room_code_button")) {
                Icon(Icons.Rounded.ContentCopy, "Copy code", tint = IvoryText)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GoldPrimaryButton(
                text = "Share Code",
                onClick = onShare,
                modifier = Modifier.weight(1f),
                testTag = "share_room_code_button"
            )
            OutlinedButton(
                onClick = onCancel,
                enabled = !isBusy,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("cancel_room_button")
            ) {
                Text("Cancel", color = CrimsonRuby)
            }
        }
    }
}

@Composable
private fun OpenRoomRow(
    room: OnlineMatch,
    enabled: Boolean,
    onJoin: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onJoin)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("open_room_${room.id}")
    ) {
        FramedAvatar(room.hostAvatarId, "fr_royal_gold", size = 36.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = room.hostName.ifBlank { "Player" },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = IvoryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Code ${room.id} · ${if (room.timeControlSeconds > 0) "${room.timeControlSeconds / 60} min" else "Untimed"}",
                fontFamily = JetBrainsMono,
                fontSize = 10.sp,
                color = ParchmentMuted
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(ChessGreen)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Add, "Join", tint = GoldInk, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(2.dp))
                Text("Join", color = GoldInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
