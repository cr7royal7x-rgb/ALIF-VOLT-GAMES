package com.example.ui.screens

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.data.GameCatalog
import com.example.data.PlayerState
import com.example.ui.components.CoinPill
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.RedNotificationDot
import com.example.ui.components.RoyalBackground
import com.example.ui.components.RoyalCrestLogo
import com.example.ui.components.drawChessPiece
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.ChessGreenBright
import com.example.ui.theme.CinzelDisplay
import com.example.ui.theme.GoldInk
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalPurple
import com.example.viewmodel.LobbyDialog
import com.example.viewmodel.LobbyTab
import com.example.viewmodel.RoyalChessViewModel

@Composable
fun LobbyScreen(
    state: PlayerState,
    activeTab: LobbyTab,
    activeDialog: LobbyDialog,
    viewModel: RoyalChessViewModel,
    onBackToArena: (() -> Unit)? = null
) {
    if (activeTab != LobbyTab.HOME && activeDialog == LobbyDialog.None) {
        BackHandler { viewModel.selectLobbyTab(LobbyTab.HOME) }
    } else if (onBackToArena != null && activeDialog == LobbyDialog.None) {
        BackHandler { onBackToArena() }
    }

    val dailyPuzzles = remember { viewModel.getPuzzles() }
    val solvedToday = remember(state.solvedPuzzles, dailyPuzzles) {
        dailyPuzzles.count { it.id in state.solvedPuzzles }
    }

    RoyalBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                LobbyBottomBar(
                    activeTab = activeTab,
                    onSelectTab = viewModel::selectLobbyTab
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LobbyTopBar(
                    state = state,
                    onBackClick = onBackToArena,
                    onProfileClick = { viewModel.openDialog(LobbyDialog.Profile) },
                    onShopClick = { viewModel.selectLobbyTab(LobbyTab.SHOP) },
                    onSettingsClick = { viewModel.openDialog(LobbyDialog.Settings) },
                    modifier = Modifier.widthIn(max = 600.dp)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (activeTab) {
                        LobbyTab.HOME -> LobbyHomeContent(
                            state = state,
                            solvedToday = solvedToday,
                            dailyTotal = dailyPuzzles.size,
                            onFreeReward = { viewModel.openDialog(LobbyDialog.FreeReward) },
                            onMissions = { viewModel.openDialog(LobbyDialog.Missions) },
                            onInventory = { viewModel.openDialog(LobbyDialog.Inventory) },
                            onComputerClick = { viewModel.openDialog(LobbyDialog.ComputerSetup) },
                            onOnlineClick = { viewModel.openDialog(LobbyDialog.OnlineStatus) },
                            onFriendsClick = { viewModel.selectLobbyTab(LobbyTab.FRIENDS) },
                            onTwoPlayerClick = { viewModel.startTwoPlayerMatch() },
                            onPuzzlesClick = { viewModel.openDialog(LobbyDialog.PuzzlePicker) },
                            onLudoClick = { viewModel.openLudoHub() },
                            modifier = Modifier.widthIn(max = 600.dp)
                        )

                        LobbyTab.SHOP -> ShopTabContent(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier.widthIn(max = 600.dp)
                        )

                        LobbyTab.FRIENDS -> FriendsTabContent(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier.widthIn(max = 600.dp)
                        )
                    }
                }
            }
        }
    }

    LobbyDialogsHost(
        state = state,
        activeDialog = activeDialog,
        viewModel = viewModel
    )
}

@Composable
private fun LobbyTopBar(
    state: PlayerState,
    onBackClick: (() -> Unit)?,
    onProfileClick: () -> Unit,
    onShopClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (onBackClick != null) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.testTag("chess_lobby_back_to_arena")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Royal Arena",
                    tint = RoyalGoldBright
                )
            }
        }
        // Left: clean brand + profile trigger
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onProfileClick)
                .padding(end = 8.dp, top = 2.dp, bottom = 2.dp)
                .testTag("profile_card_button")
        ) {
            FramedAvatar(
                avatarId = state.selectedAvatarId,
                frameId = state.selectedFrameId,
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.playerName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "LV.${state.level}",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChessGreenBright
                    )
                    Box(
                        modifier = Modifier
                            .width(68.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(ObsidianSurfaceElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(state.xpProgress.coerceAtLeast(0.08f))
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(ChessGreen)
                        )
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CoinPill(coins = state.coins, onAddClick = onShopClick)
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("lobby_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = ParchmentMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun LobbyHomeContent(
    state: PlayerState,
    solvedToday: Int,
    dailyTotal: Int,
    onFreeReward: () -> Unit,
    onMissions: () -> Unit,
    onInventory: () -> Unit,
    onComputerClick: () -> Unit,
    onOnlineClick: () -> Unit,
    onFriendsClick: () -> Unit,
    onTwoPlayerClick: () -> Unit,
    onPuzzlesClick: () -> Unit,
    onLudoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBoard = GameCatalog.boardById(state.selectedBoardId)
    val activePieces = GameCatalog.pieceSetById(state.selectedPieceSetId)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand Identity Strip
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_royal_chess_emblem_1798135269224),
                    contentDescription = "Royal Chess Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .border(1.dp, RoyalGoldBright.copy(alpha = 0.6f), RoundedCornerShape(13.dp))
                )
                Column {
                    Text(
                        text = "ROYAL CHESS",
                        fontFamily = CinzelDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        letterSpacing = 1.8.sp,
                        color = IvoryText
                    )
                    Text(
                        text = "AlifVolt Games",
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentMuted
                    )
                }
            }
        }

        // Hero Play Card (clean Chess.com aesthetic with live mini board preview + 3D green CTA)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Crisp live miniature board preview using equipped theme & Neo pieces
                    Canvas(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                    ) {
                        val cell = size.width / 4f
                        for (r in 0..3) {
                            for (c in 0..3) {
                                val isLight = (r + c) % 2 == 0
                                drawRect(
                                    color = if (isLight) activeBoard.lightSquare else activeBoard.darkSquare,
                                    topLeft = Offset(c * cell, r * cell),
                                    size = Size(cell, cell)
                                )
                            }
                        }
                        // Highlight diagonal move
                        drawRect(color = activeBoard.highlightLastMove, topLeft = Offset(cell, 2 * cell), size = Size(cell, cell))
                        drawRect(color = activeBoard.highlightLastMove, topLeft = Offset(2 * cell, cell), size = Size(cell, cell))
                        drawChessPiece(PieceType.KING, PieceColor.BLACK, activePieces, Offset(2 * cell, 0f), cell)
                        drawChessPiece(PieceType.KNIGHT, PieceColor.WHITE, activePieces, Offset(2 * cell, cell), cell)
                        drawChessPiece(PieceType.PAWN, PieceColor.BLACK, activePieces, Offset(0f, cell), cell)
                        drawChessPiece(PieceType.QUEEN, PieceColor.WHITE, activePieces, Offset(cell, 3 * cell), cell)
                        drawChessPiece(PieceType.ROOK, PieceColor.WHITE, activePieces, Offset(3 * cell, 3 * cell), cell)
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.SmartToy, null, tint = ChessGreenBright, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Play vs Computer",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = IvoryText
                            )
                        }
                        Text(
                            text = "Smooth drag & drop, real wooden sounds, and smart bots from Beginner to Master.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentMuted
                        )
                    }
                }

                GoldPrimaryButton(
                    text = "Play Computer",
                    onClick = onComputerClick,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "mode_computer_button"
                )
            }
        }

        // Featured Royal Ludo Launch Card (Online Server · AI · Local 2-4P)
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_royal_ludo_button")
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF231B0E), Color(0xFF171B26), Color(0xFF112019))
                        )
                    )
                    .border(
                        width = 1.25.dp,
                        brush = Brush.horizontalGradient(listOf(RoyalGoldBright.copy(alpha = 0.72f), ChessGreenBright.copy(alpha = 0.45f))),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable(onClick = onLudoClick)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_royal_ludo_icon_1798133168508),
                    contentDescription = "Royal Ludo Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, RoyalGoldBright.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Royal Ludo",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = IvoryText
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(ChessGreenBright.copy(alpha = 0.22f))
                                .padding(horizontal = 7.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "NEW",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = ChessGreenBright
                            )
                        }
                    }
                    Text(
                        text = "Live Online 2-4P rooms, Smart AI & Pass & Play with shared coins.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentMuted
                    )
                }
                Icon(Icons.Rounded.ChevronRight, "Open Royal Ludo", tint = RoyalGoldBright)
            }
        }

        // Daily Puzzles Featured Row
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_puzzles_button")
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                    .clickable(onClick = onPuzzlesClick)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x28E5B54F))
                ) {
                    Icon(Icons.Rounded.Extension, "Puzzles", tint = RoyalGoldBright, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Puzzles",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = IvoryText
                    )
                    Text(
                        text = "$solvedToday / $dailyTotal solved today · Auto-rotates daily",
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentMuted
                    )
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = ParchmentMuted)
            }
        }

        // Clean 3-column Mode Strip: 2 Players | Friends | Online
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompactModeTile(
                    title = "Pass & Play",
                    subtitle = "2 Players",
                    icon = Icons.Rounded.Groups,
                    accent = ChessGreenBright,
                    onClick = onTwoPlayerClick,
                    modifier = Modifier.weight(1f),
                    testTag = "mode_two_player_button"
                )
                CompactModeTile(
                    title = "Friends",
                    subtitle = "Challenge",
                    icon = Icons.Rounded.People,
                    accent = RoyalPurple,
                    onClick = onFriendsClick,
                    modifier = Modifier.weight(1f),
                    testTag = "mode_friends_button"
                )
                CompactModeTile(
                    title = "Online",
                    subtitle = "Offline Notice",
                    icon = Icons.Rounded.Public,
                    accent = RoyalBlue,
                    onClick = onOnlineClick,
                    modifier = Modifier.weight(1f),
                    testTag = "mode_online_button"
                )
            }
        }

        // Sleek Rewards / Missions / Collection Quick Actions
        item {
            Text(
                text = "Daily Hub",
                style = MaterialTheme.typography.labelLarge,
                color = ParchmentMuted,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickHubTile(
                    title = "Free Gift",
                    icon = Icons.Rounded.CardGiftcard,
                    accent = ChessGreenBright,
                    showBadge = state.canClaimDailyReward,
                    onClick = onFreeReward,
                    modifier = Modifier.weight(1f),
                    testTag = "free_reward_button"
                )
                QuickHubTile(
                    title = "Missions",
                    icon = Icons.Rounded.TaskAlt,
                    accent = RoyalBlue,
                    showBadge = state.hasClaimableMission,
                    onClick = onMissions,
                    modifier = Modifier.weight(1f),
                    testTag = "missions_button"
                )
                QuickHubTile(
                    title = "Collection",
                    icon = Icons.Rounded.Inventory2,
                    accent = RoyalGoldBright,
                    showBadge = false,
                    onClick = onInventory,
                    modifier = Modifier.weight(1f),
                    testTag = "inventory_button"
                )
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun CompactModeTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f))
        ) {
            Icon(icon, title, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = IvoryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 11.sp,
            color = ParchmentMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun QuickHubTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    showBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Box(modifier = modifier.testTag(testTag)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            Icon(icon, title, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = IvoryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (showBadge) {
            RedNotificationDot(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-3).dp, y = 3.dp)
            )
        }
    }
}

@Composable
private fun LobbyBottomBar(
    activeTab: LobbyTab,
    onSelectTab: (LobbyTab) -> Unit
) {
    NavigationBar(
        containerColor = ObsidianBg,
        contentColor = IvoryText,
        windowInsets = WindowInsets.navigationBars,
        tonalElevation = 0.dp,
        modifier = Modifier.border(width = 0.5.dp, color = ObsidianBorder, shape = RoundedCornerShape(0.dp))
    ) {
        val navColors = NavigationBarItemDefaults.colors(
            selectedIconColor = GoldInk,
            selectedTextColor = ChessGreenBright,
            indicatorColor = ChessGreen,
            unselectedIconColor = ParchmentMuted,
            unselectedTextColor = ParchmentMuted
        )

        NavigationBarItem(
            selected = activeTab == LobbyTab.HOME,
            onClick = { onSelectTab(LobbyTab.HOME) },
            icon = {
                Icon(
                    imageVector = if (activeTab == LobbyTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                    contentDescription = "Home"
                )
            },
            label = { Text("Home", style = MaterialTheme.typography.labelMedium) },
            colors = navColors,
            modifier = Modifier.testTag("nav_home")
        )

        NavigationBarItem(
            selected = activeTab == LobbyTab.SHOP,
            onClick = { onSelectTab(LobbyTab.SHOP) },
            icon = {
                Icon(
                    imageVector = if (activeTab == LobbyTab.SHOP) Icons.Rounded.Storefront else Icons.Outlined.Storefront,
                    contentDescription = "Shop"
                )
            },
            label = { Text("Shop", style = MaterialTheme.typography.labelMedium) },
            colors = navColors,
            modifier = Modifier.testTag("nav_shop")
        )

        NavigationBarItem(
            selected = activeTab == LobbyTab.FRIENDS,
            onClick = { onSelectTab(LobbyTab.FRIENDS) },
            icon = {
                Icon(
                    imageVector = if (activeTab == LobbyTab.FRIENDS) Icons.Rounded.People else Icons.Outlined.PeopleOutline,
                    contentDescription = "Friends"
                )
            },
            label = { Text("Friends", style = MaterialTheme.typography.labelMedium) },
            colors = navColors,
            modifier = Modifier.testTag("nav_friends")
        )
    }
}
