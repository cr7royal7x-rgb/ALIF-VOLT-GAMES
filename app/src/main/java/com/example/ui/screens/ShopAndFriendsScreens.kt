package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.data.GameCatalog
import com.example.data.PlayerState
import com.example.ui.components.ChessPieceIcon
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.formatNumber
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.ChessGreenBright
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalGoldBright
import com.example.viewmodel.RoyalChessViewModel

private enum class ShopCategory(val labelBn: String) {
    AVATARS("Avatars"),
    FRAMES("Frames"),
    BOARDS("Boards"),
    PIECES("Pieces"),
    BOOSTS("Boosts")
}

@Composable
fun ShopTabContent(
    state: PlayerState,
    viewModel: RoyalChessViewModel,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(ShopCategory.BOARDS) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            Text(
                text = "Shop",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = IvoryText
            )
            Text(
                text = "Unlock board themes, piece sets, avatars & frames using Coins",
                style = MaterialTheme.typography.bodySmall,
                color = ParchmentMuted
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShopCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.labelBn, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChessGreen,
                        selectedLabelColor = Color.White,
                        containerColor = ObsidianSurface,
                        labelColor = ParchmentMuted
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedCategory == cat,
                        borderColor = ObsidianBorder,
                        selectedBorderColor = ChessGreenBright
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedCategory) {
                ShopCategory.AVATARS -> items(GameCatalog.avatars, key = { it.id }) { item ->
                    val owned = item.id in state.ownedAvatars
                    val equipped = state.selectedAvatarId == item.id
                    ShopRowCard(
                        title = item.nameBn,
                        subtitle = if (owned) "Owned" else "Profile avatar",
                        priceCoins = item.priceCoins,
                        owned = owned,
                        equipped = equipped,
                        canAfford = state.coins >= item.priceCoins,
                        onAction = {
                            if (owned) viewModel.equipAvatar(item.id)
                            else viewModel.buyAvatar(item)
                        },
                        preview = { FramedAvatar(item.id, state.selectedFrameId, size = 48.dp) }
                    )
                }

                ShopCategory.FRAMES -> items(GameCatalog.frames, key = { it.id }) { item ->
                    val owned = item.id in state.ownedFrames
                    val equipped = state.selectedFrameId == item.id
                    ShopRowCard(
                        title = item.nameBn,
                        subtitle = if (owned) "Owned" else "Avatar border frame",
                        priceCoins = item.priceCoins,
                        owned = owned,
                        equipped = equipped,
                        canAfford = state.coins >= item.priceCoins,
                        onAction = {
                            if (owned) viewModel.equipFrame(item.id)
                            else viewModel.buyFrame(item)
                        },
                        preview = { FramedAvatar(state.selectedAvatarId, item.id, size = 48.dp) }
                    )
                }

                ShopCategory.BOARDS -> items(GameCatalog.boards, key = { it.id }) { item ->
                    val owned = item.id in state.ownedBoards
                    val equipped = state.selectedBoardId == item.id
                    ShopRowCard(
                        title = item.nameBn,
                        subtitle = if (owned) "Owned" else "8×8 board theme",
                        priceCoins = item.priceCoins,
                        owned = owned,
                        equipped = equipped,
                        canAfford = state.coins >= item.priceCoins,
                        onAction = {
                            if (owned) viewModel.equipBoard(item.id)
                            else viewModel.buyBoard(item)
                        },
                        preview = { BoardSwatchPreview(item.lightSquare, item.darkSquare, item.borderColor) }
                    )
                }

                ShopCategory.PIECES -> items(GameCatalog.pieceSets, key = { it.id }) { item ->
                    val owned = item.id in state.ownedPieceSets
                    val equipped = state.selectedPieceSetId == item.id
                    ShopRowCard(
                        title = item.nameBn,
                        subtitle = if (owned) "Owned" else "Chess piece style",
                        priceCoins = item.priceCoins,
                        owned = owned,
                        equipped = equipped,
                        canAfford = state.coins >= item.priceCoins,
                        onAction = {
                            if (owned) viewModel.equipPieceSet(item.id)
                            else viewModel.buyPieceSet(item)
                        },
                        preview = {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF739552))
                                    .padding(4.dp)
                            ) {
                                ChessPieceIcon(PieceType.KING, PieceColor.WHITE, item, size = 22.dp)
                                ChessPieceIcon(PieceType.KNIGHT, PieceColor.BLACK, item, size = 22.dp)
                            }
                        }
                    )
                }

                ShopCategory.BOOSTS -> {
                    item {
                        ShopRowCard(
                            title = "+${GameCatalog.UNDO_PACK_QTY} Undo Pack",
                            subtitle = "Owned: ${state.undosCount} · Take back a move in matches",
                            priceCoins = GameCatalog.UNDO_PACK_PRICE,
                            owned = false,
                            equipped = false,
                            canAfford = state.coins >= GameCatalog.UNDO_PACK_PRICE,
                            onAction = viewModel::buyUndoPack,
                            preview = {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0x2881B64C))
                                ) {
                                    Icon(Icons.Rounded.Replay, "Undo", tint = ChessGreenBright)
                                }
                            }
                        )
                    }
                    item {
                        ShopRowCard(
                            title = "GM Hints Are Free!",
                            subtitle = "Tap the lightbulb inside any match anytime",
                            priceCoins = 0,
                            owned = true,
                            equipped = true,
                            canAfford = true,
                            onAction = {},
                            preview = {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0x28E5B54F))
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, "Hint", tint = RoyalGoldBright)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BoardSwatchPreview(light: Color, dark: Color, border: Color) {
    Column(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.5.dp, border, RoundedCornerShape(8.dp))
    ) {
        Row(modifier = Modifier.weight(1f)) {
            Box(Modifier.weight(1f).fillMaxSize().background(light))
            Box(Modifier.weight(1f).fillMaxSize().background(dark))
        }
        Row(modifier = Modifier.weight(1f)) {
            Box(Modifier.weight(1f).fillMaxSize().background(dark))
            Box(Modifier.weight(1f).fillMaxSize().background(light))
        }
    }
}

@Composable
private fun ShopRowCard(
    title: String,
    subtitle: String,
    priceCoins: Int,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit,
    preview: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurface)
            .border(
                1.dp,
                if (equipped) ChessGreen else ObsidianBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        preview()
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = IvoryText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ParchmentMuted
            )
        }
        Spacer(modifier = Modifier.width(8.dp))

        when {
            equipped -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ChessGreen.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Check, "Active", tint = ChessGreenBright, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Active", style = MaterialTheme.typography.labelMedium, color = ChessGreenBright)
                }
            }
            owned -> {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ObsidianSurfaceElevated)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(8.dp))
                        .clickable(onClick = onAction)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text("Use", style = MaterialTheme.typography.labelMedium, color = IvoryText)
                }
            }
            else -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (canAfford) ChessGreen else ObsidianSurfaceElevated)
                        .clickable(enabled = canAfford, onClick = onAction)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = "Coins",
                        tint = if (canAfford) RoyalGoldBright else ParchmentMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatNumber(priceCoins),
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (canAfford) Color.White else ParchmentMuted
                    )
                }
            }
        }
    }
}

@Composable
fun FriendsTabContent(
    state: PlayerState,
    viewModel: RoyalChessViewModel,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var searchId by remember { mutableStateOf("") }
    var friendName by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Friends",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = IvoryText
            )
            Text(
                text = "Add friends by Player ID for quick local challenges",
                style = MaterialTheme.typography.bodySmall,
                color = ParchmentMuted
            )
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Your Player ID", style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                    Text(
                        text = state.playerId,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = IvoryText
                    )
                }
                IconButton(
                    onClick = { clipboard.setText(AnnotatedString(state.playerId)) },
                    modifier = Modifier.testTag("copy_player_id_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, "Copy ID", tint = ChessGreenBright)
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianSurfaceElevated)
                    .padding(12.dp)
            ) {
                Icon(Icons.Rounded.Info, "Info", tint = ParchmentMuted, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Cross-device online play needs cloud setup. Local pass-and-play works anytime.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ParchmentMuted
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchId,
                    onValueChange = { searchId = it.uppercase().take(12) },
                    label = { Text("Player ID (e.g., RC-482190)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = ParchmentMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChessGreen,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText,
                        focusedLabelColor = ChessGreenBright,
                        unfocusedLabelColor = ParchmentMuted
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("friend_id_input")
                )
                OutlinedTextField(
                    value = friendName,
                    onValueChange = { friendName = it.take(18) },
                    label = { Text("Friend Name (optional)") },
                    leadingIcon = { Icon(Icons.Rounded.PersonAdd, null, tint = ParchmentMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChessGreen,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText,
                        focusedLabelColor = ChessGreenBright,
                        unfocusedLabelColor = ParchmentMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                GoldPrimaryButton(
                    text = "Add Friend",
                    onClick = {
                        viewModel.addFriend(searchId, friendName)
                        searchId = ""
                        friendName = ""
                    },
                    enabled = searchId.trim().length >= 4,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "add_friend_button"
                )
            }
        }

        if (state.friends.isEmpty()) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = ParchmentMuted.copy(alpha = 0.45f),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No friends added yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = ParchmentMuted
                    )
                }
            }
        } else {
            items(state.friends, key = { it.playerId }) { friend ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurface)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    FramedAvatar(friend.avatarId, friend.frameId, size = 44.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(friend.displayName, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Text(
                            text = "${friend.playerId} · ${friend.rating}",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            color = ParchmentMuted
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ChessGreen)
                            .clickable { viewModel.startFriendLocalChallenge(friend) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.SportsEsports, "Play", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Play", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                    IconButton(onClick = { viewModel.removeFriend(friend.playerId) }) {
                        Icon(Icons.Rounded.DeleteOutline, "Remove", tint = CrimsonRuby)
                    }
                }
            }
        }
    }
}
