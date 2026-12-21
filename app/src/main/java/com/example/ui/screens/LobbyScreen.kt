package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerState
import com.example.ui.components.CoinPill
import com.example.ui.components.FramedAvatar
import com.example.ui.components.RedNotificationDot
import com.example.ui.components.RoyalBackground
import com.example.ui.components.RoyalCrestLogo
import com.example.ui.theme.CinzelDisplay
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalGold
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
    viewModel: RoyalChessViewModel
) {
    if (activeTab != LobbyTab.HOME && activeDialog == LobbyDialog.None) {
        BackHandler { viewModel.selectLobbyTab(LobbyTab.HOME) }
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
                // Top Bar: Profile Card (left) | Coin Balance + '+' + Settings (right)
                LobbyTopBar(
                    state = state,
                    onProfileClick = { viewModel.openDialog(LobbyDialog.Profile) },
                    onShopClick = { viewModel.selectLobbyTab(LobbyTab.SHOP) },
                    onSettingsClick = { viewModel.openDialog(LobbyDialog.Settings) },
                    modifier = Modifier.widthIn(max = 600.dp)
                )

                // Body content switched by bottom navigation tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (activeTab) {
                        LobbyTab.HOME -> LobbyHomeContent(
                            state = state,
                            onFreeReward = { viewModel.openDialog(LobbyDialog.FreeReward) },
                            onMissions = { viewModel.openDialog(LobbyDialog.Missions) },
                            onInventory = { viewModel.openDialog(LobbyDialog.Inventory) },
                            onComputerClick = { viewModel.openDialog(LobbyDialog.ComputerSetup) },
                            onOnlineClick = { viewModel.openDialog(LobbyDialog.OnlineStatus) },
                            onFriendsClick = { viewModel.selectLobbyTab(LobbyTab.FRIENDS) },
                            onTwoPlayerClick = { viewModel.startTwoPlayerMatch() },
                            onPuzzlesClick = { viewModel.openDialog(LobbyDialog.PuzzlePicker) },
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

    // Active Lobby Dialogs
    LobbyDialogsHost(
        state = state,
        activeDialog = activeDialog,
        viewModel = viewModel
    )
}

@Composable
private fun LobbyTopBar(
    state: PlayerState,
    onProfileClick: () -> Unit,
    onShopClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Profile Card (Avatar + Frame + Name + Level + XP Bar)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xBB161C29))
                .border(1.dp, Color(0x55D9AE57), RoundedCornerShape(16.dp))
                .clickable(onClick = onProfileClick)
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag("profile_card_button")
        ) {
            FramedAvatar(
                avatarId = state.selectedAvatarId,
                frameId = state.selectedFrameId,
                size = 44.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.playerName,
                    style = MaterialTheme.typography.titleSmall,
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
                        color = RoyalGoldBright
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF0E131D))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(state.xpProgress.coerceAtLeast(0.06f))
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(listOf(RoyalEmerald, RoyalGoldBright))
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right: Coin Pill (+ opens Shop) & Settings Icon
        Row(verticalAlignment = Alignment.CenterVertically) {
            CoinPill(
                coins = state.coins,
                onAddClick = onShopClick
            )
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xBB161C29))
                    .border(1.dp, ObsidianBorder, CircleShape)
                    .testTag("lobby_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = RoyalGoldBright,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun LobbyHomeContent(
    state: PlayerState,
    onFreeReward: () -> Unit,
    onMissions: () -> Unit,
    onInventory: () -> Unit,
    onComputerClick: () -> Unit,
    onOnlineClick: () -> Unit,
    onFriendsClick: () -> Unit,
    onTwoPlayerClick: () -> Unit,
    onPuzzlesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Flanked Hero Crest + Side Quick Buttons (Free Reward, Missions, Inventory)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Side Buttons
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(86.dp)
                ) {
                    SideQuickButton(
                        title = "Free Reward",
                        icon = Icons.Rounded.CardGiftcard,
                        accent = RoyalEmerald,
                        showBadge = state.canClaimDailyReward,
                        onClick = onFreeReward,
                        testTag = "free_reward_button"
                    )
                    SideQuickButton(
                        title = "Missions",
                        icon = Icons.Rounded.TaskAlt,
                        accent = RoyalBlue,
                        showBadge = state.hasClaimableMission,
                        onClick = onMissions,
                        testTag = "missions_button"
                    )
                }

                // Center Royal Brand Emblem
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    RoyalCrestLogo(size = 94.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ROYAL CHESS",
                        fontFamily = CinzelDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp,
                        color = RoyalGoldBright
                    )
                    Text(
                        text = "Choose a game mode",
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentMuted
                    )
                }

                // Right Side Buttons
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(86.dp)
                ) {
                    SideQuickButton(
                        title = "Collection",
                        icon = Icons.Rounded.Inventory2,
                        accent = RoyalPurple,
                        showBadge = false,
                        onClick = onInventory,
                        testTag = "inventory_button"
                    )
                    SideQuickButton(
                        title = "Hints/Undo",
                        icon = Icons.Rounded.AutoAwesome,
                        accent = RoyalGold,
                        showBadge = false,
                        subText = "${state.hintsCount}/${state.undosCount}",
                        onClick = onInventory,
                        testTag = "powerups_status_button"
                    )
                }
            }
        }

        // Primary Mode Card: Computer
        item {
            ModeBannerCard(
                title = "Computer",
                subtitle = "Easy • Medium • Hard — Play vs AI Bot",
                badge = "Play",
                icon = Icons.Rounded.SmartToy,
                gradientStart = Color(0xFF2B2414),
                gradientEnd = Color(0xFF191F2E),
                accent = RoyalGoldBright,
                onClick = onComputerClick,
                testTag = "mode_computer_button"
            )
        }

        // Secondary 2x2 Mode Grid: Online, Friends, 2 Players, Puzzles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompactModeCard(
                    title = "Online",
                    subtitle = "Matchmaking Server",
                    icon = Icons.Rounded.Public,
                    accent = RoyalBlue,
                    onClick = onOnlineClick,
                    modifier = Modifier.weight(1f),
                    testTag = "mode_online_button"
                )
                CompactModeCard(
                    title = "Friends",
                    subtitle = "ID Search & Invite",
                    icon = Icons.Rounded.People,
                    accent = RoyalPurple,
                    onClick = onFriendsClick,
                    modifier = Modifier.weight(1f),
                    testTag = "mode_friends_button"
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompactModeCard(
                    title = "2 Players",
                    subtitle = "Pass & Play on One Phone",
                    icon = Icons.Rounded.Groups,
                    accent = RoyalEmerald,
                    onClick = onTwoPlayerClick,
                    modifier = Modifier.weight(1f),
                    testTag = "mode_two_player_button"
                )
                CompactModeCard(
                    title = "Puzzles",
                    subtitle = "${state.puzzlesSolvedCount}/8 Solved • Bonus Coins",
                    icon = Icons.Rounded.Extension,
                    accent = RoyalGold,
                    onClick = onPuzzlesClick,
                    modifier = Modifier.weight(1f),
                    testTag = "mode_puzzles_button"
                )
            }
        }

        // Subtle Coin Economy Info Note
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x66161C29))
                    .border(1.dp, Color(0x33333F57), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "All progress is auto-saved. Win matches and puzzles to earn Coins, then unlock Avatars, Frames, Boards & Piece Sets in the Shop.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ParchmentMuted
                )
            }
        }
    }
}

@Composable
private fun SideQuickButton(
    title: String,
    icon: ImageVector,
    accent: Color,
    showBadge: Boolean,
    subText: String? = null,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xCC161C29))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 6.dp, vertical = 9.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = IvoryText,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subText != null) {
                Text(
                    text = subText,
                    fontFamily = JetBrainsMono,
                    fontSize = 9.sp,
                    color = RoyalGoldBright
                )
            }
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
private fun ModeBannerCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    gradientStart: Color,
    gradientEnd: Color,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(gradientStart, gradientEnd)))
            .border(1.2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = IvoryText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ParchmentMuted
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(accent)
                .padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF1A1305)
            )
        }
    }
}

@Composable
private fun CompactModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Column(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xDD1A2233), ObsidianSurface)
                )
            )
            .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = IvoryText,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = ParchmentMuted,
            maxLines = 2
        )
    }
}

@Composable
private fun LobbyBottomBar(
    activeTab: LobbyTab,
    onSelectTab: (LobbyTab) -> Unit
) {
    NavigationBar(
        containerColor = ObsidianDeep,
        contentColor = IvoryText,
        windowInsets = WindowInsets.navigationBars,
        tonalElevation = 8.dp,
        modifier = Modifier.border(
            width = 0.5.dp,
            color = Color(0x33D9AE57),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        )
    ) {
        val navColors = NavigationBarItemDefaults.colors(
            selectedIconColor = Color(0xFF1D1506),
            selectedTextColor = RoyalGoldBright,
            indicatorColor = RoyalGold,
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
