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
import androidx.compose.foundation.shape.CircleShape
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
import com.example.viewmodel.RoyalChessViewModel

private enum class ShopCategory(val labelBn: String) {
    AVATARS("অ্যাভাটার"),
    FRAMES("ফ্রেম"),
    BOARDS("বোর্ড"),
    PIECES("গুটি"),
    BOOSTS("হিন্ট/আনডু")
}

@Composable
fun ShopTabContent(
    state: PlayerState,
    viewModel: RoyalChessViewModel,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(ShopCategory.AVATARS) }

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            Text(
                text = "রয়্যাল শপ",
                style = MaterialTheme.typography.headlineMedium,
                color = RoyalGoldBright
            )
            Text(
                text = "শুধুমাত্র কয়েন দিয়ে অ্যাভাটার, ফ্রেম, বোর্ড, গুটি ও হিন্ট/আনডু কিনুন",
                style = MaterialTheme.typography.bodySmall,
                color = ParchmentMuted
            )
        }

        // Category Filter Chips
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
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = Color(0xFF1D1506),
                        containerColor = ObsidianSurface,
                        labelColor = ParchmentMuted
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedCategory == cat,
                        borderColor = ObsidianBorder,
                        selectedBorderColor = RoyalGoldBright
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
                        subtitle = if (owned) "সংগ্রহে আছে" else "নতুন প্রোফাইল অ্যাভাটার",
                        priceCoins = item.priceCoins,
                        owned = owned,
                        equipped = equipped,
                        canAfford = state.coins >= item.priceCoins,
                        onAction = {
                            if (owned) viewModel.equipAvatar(item.id)
                            else viewModel.buyAvatar(item)
                        },
                        preview = {
                            FramedAvatar(item.id, state.selectedFrameId, size = 50.dp)
                        }
                    )
                }

                ShopCategory.FRAMES -> items(GameCatalog.frames, key = { it.id }) { item ->
                    val owned = item.id in state.ownedFrames
                    val equipped = state.selectedFrameId == item.id
                    ShopRowCard(
                        title = item.nameBn,
                        subtitle = if (owned) "সংগ্রহে আছে" else "অ্যাভাটারের চারপাশের রাজকীয় ফ্রেম",
                        priceCoins = item.priceCoins,
                        owned = owned,
                        equipped = equipped,
                        canAfford = state.coins >= item.priceCoins,
                        onAction = {
                            if (owned) viewModel.equipFrame(item.id)
                            else viewModel.buyFrame(item)
                        },
                        preview = {
                            FramedAvatar(state.selectedAvatarId, item.id, size = 50.dp)
                        }
                    )
                }

                ShopCategory.BOARDS -> items(GameCatalog.boards, key = { it.id }) { item ->
                    val owned = item.id in state.ownedBoards
                    val equipped = state.selectedBoardId == item.id
                    ShopRowCard(
                        title = item.nameBn,
                        subtitle = if (owned) "সংগ্রহে আছে" else "৮×৮ চেস বোর্ড থিম",
                        priceCoins = item.priceCoins,
                        owned = owned,
                        equipped = equipped,
                        canAfford = state.coins >= item.priceCoins,
                        onAction = {
                            if (owned) viewModel.equipBoard(item.id)
                            else viewModel.buyBoard(item)
                        },
                        preview = {
                            BoardSwatchPreview(item.lightSquare, item.darkSquare, item.borderColor)
                        }
                    )
                }

                ShopCategory.PIECES -> items(GameCatalog.pieceSets, key = { it.id }) { item ->
                    val owned = item.id in state.ownedPieceSets
                    val equipped = state.selectedPieceSetId == item.id
                    ShopRowCard(
                        title = item.nameBn,
                        subtitle = if (owned) "সংগ্রহে আছে" else "কাস্টম গুটির ডিজাইন সেট",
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
                                    .background(Color(0xFF283044))
                                    .padding(4.dp)
                            ) {
                                ChessPieceIcon(PieceType.KING, PieceColor.WHITE, item, size = 24.dp)
                                ChessPieceIcon(PieceType.KNIGHT, PieceColor.BLACK, item, size = 24.dp)
                            }
                        }
                    )
                }

                ShopCategory.BOOSTS -> {
                    item {
                        ShopRowCard(
                            title = "+${GameCatalog.HINT_PACK_QTY} হিন্ট প্যাক",
                            subtitle = "বর্তমান হিন্ট: ${state.hintsCount} টি • সেরা চাল হাইলাইট করে",
                            priceCoins = GameCatalog.HINT_PACK_PRICE,
                            owned = false,
                            equipped = false,
                            canAfford = state.coins >= GameCatalog.HINT_PACK_PRICE,
                            onAction = viewModel::buyHintPack,
                            preview = {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0x33D9AE57))
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, "হিন্ট", tint = RoyalGoldBright)
                                }
                            }
                        )
                    }
                    item {
                        ShopRowCard(
                            title = "+${GameCatalog.UNDO_PACK_QTY} আনডু প্যাক",
                            subtitle = "বর্তমান আনডু: ${state.undosCount} টি • ভুল চাল পেছনে নিন",
                            priceCoins = GameCatalog.UNDO_PACK_PRICE,
                            owned = false,
                            equipped = false,
                            canAfford = state.coins >= GameCatalog.UNDO_PACK_PRICE,
                            onAction = viewModel::buyUndoPack,
                            preview = {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0x332D9D78))
                                ) {
                                    Icon(Icons.Rounded.Replay, "আনডু", tint = RoyalEmerald)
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
            .size(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(2.dp, border, RoundedCornerShape(10.dp))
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
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianSurface)
            .border(
                1.dp,
                if (equipped) RoyalGoldBright else ObsidianBorder,
                RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        preview()
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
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
                        .clip(RoundedCornerShape(50))
                        .background(RoyalEmerald.copy(alpha = 0.22f))
                        .border(1.dp, RoyalEmerald, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(Icons.Rounded.Check, "সেট", tint = RoyalEmerald, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("চালু", style = MaterialTheme.typography.labelMedium, color = RoyalEmerald)
                }
            }
            owned -> {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ObsidianSurfaceElevated)
                        .border(1.dp, RoyalGold, RoundedCornerShape(50))
                        .clickable(onClick = onAction)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("ব্যবহার", style = MaterialTheme.typography.labelMedium, color = RoyalGoldBright)
                }
            }
            else -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (canAfford) RoyalGold else ObsidianSurfaceElevated)
                        .clickable(enabled = canAfford, onClick = onAction)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = "কয়েন",
                        tint = if (canAfford) Color(0xFF1D1506) else ParchmentMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatNumber(priceCoins),
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (canAfford) Color(0xFF1D1506) else ParchmentMuted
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
                text = "বন্ধু ও চ্যালেঞ্জ",
                style = MaterialTheme.typography.headlineMedium,
                color = RoyalGoldBright
            )
            Text(
                text = "প্লেয়ার আইডি দিয়ে বন্ধু যোগ করুন ও একই ফোনে চ্যালেঞ্জ করুন",
                style = MaterialTheme.typography.bodySmall,
                color = ParchmentMuted
            )
        }

        // My Player ID Card
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xDD1A2233))
                    .border(1.dp, Color(0x55D9AE57), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("আপনার প্লেয়ার আইডি", style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                    Text(
                        text = state.playerId,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = RoyalGoldBright
                    )
                }
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(state.playerId))
                    },
                    modifier = Modifier.testTag("copy_player_id_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, "আইডি কপি করুন", tint = RoyalGoldBright)
                }
            }
        }

        // Offline notice (Firebase declined)
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x264A8FE7))
                    .border(1.dp, Color(0x554A8FE7), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Icon(Icons.Rounded.Info, "তথ্য", tint = Color(0xFF7CB6FF), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "লাইভ অনলাইন ইনভাইট চালু করতে Firebase প্রয়োজন। এখন আপনি বন্ধুদের আইডি সেভ করে লোকাল ভার্সাস চ্যালেঞ্জ খেলতে পারবেন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText
                )
            }
        }

        // Search & Add Friend Box
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchId,
                    onValueChange = { searchId = it.uppercase().take(12) },
                    label = { Text("প্লেয়ার আইডি (যেমন: RC-482190)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = RoyalGold) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText,
                        focusedLabelColor = RoyalGoldBright,
                        unfocusedLabelColor = ParchmentMuted
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("friend_id_input")
                )
                OutlinedTextField(
                    value = friendName,
                    onValueChange = { friendName = it.take(18) },
                    label = { Text("বন্ধুর নাম (ঐচ্ছিক)") },
                    leadingIcon = { Icon(Icons.Rounded.PersonAdd, null, tint = RoyalEmerald) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText,
                        focusedLabelColor = RoyalGoldBright,
                        unfocusedLabelColor = ParchmentMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                GoldPrimaryButton(
                    text = "বন্ধু যোগ করুন",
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

        // Saved Friends List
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
                        tint = ParchmentMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "এখনো কোনো বন্ধু যোগ করা হয়নি",
                        style = MaterialTheme.typography.titleMedium,
                        color = ParchmentMuted
                    )
                    Text(
                        text = "উপরে প্লেয়ার আইডি লিখে আপনার প্রথম বন্ধু যোগ করুন!",
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentMuted.copy(alpha = 0.8f)
                    )
                }
            }
        } else {
            items(state.friends, key = { it.playerId }) { friend ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianSurface)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    FramedAvatar(friend.avatarId, friend.frameId, size = 46.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(friend.displayName, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Text(
                            text = "${friend.playerId} • রেটিং ${friend.rating}",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = ParchmentMuted
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(RoyalEmerald)
                            .clickable { viewModel.startFriendLocalChallenge(friend) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.SportsEsports, "চ্যালেঞ্জ", tint = IvoryText, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("চ্যালেঞ্জ", style = MaterialTheme.typography.labelMedium, color = IvoryText)
                    }
                    IconButton(onClick = { viewModel.removeFriend(friend.playerId) }) {
                        Icon(Icons.Rounded.DeleteOutline, "মুছুন", tint = CrimsonRuby)
                    }
                }
            }
        }
    }
}
