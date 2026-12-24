package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.PlayerState
import com.example.ui.components.CoinPill
import com.example.ui.components.FramedAvatar
import com.example.ui.components.RoyalBackground
import com.example.ui.theme.ChessGreenBright
import com.example.ui.theme.CinzelDisplay
import com.example.ui.theme.GoldInk
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.update.SecurityShield

@Composable
fun RoyalArenaHomeScreen(
    playerState: PlayerState,
    onOpenLudo: () -> Unit,
    onOpenChess: () -> Unit,
    onClaimDailyGift: () -> Unit,
    onToggleSound: () -> Unit,
    onCheckUpdateNow: () -> Unit
) {
    val context = LocalContext.current
    val security = remember { SecurityShield.inspectDeviceSecurity(context) }
    val winRate = playerState.winRatePercent

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Arena Header Bar
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_royal_arena_launcher_1798135269789),
                        contentDescription = "Royal Arena Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, RoyalGoldBright.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ROYAL ARENA",
                            fontFamily = CinzelDisplay,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            letterSpacing = 1.6.sp,
                            color = RoyalGoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(ChessGreenBright)
                            )
                            Text(
                                text = "AlifVolt Games · v${BuildConfig.VERSION_NAME}",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                color = ParchmentMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CoinPill(coins = playerState.coins, onAddClick = onClaimDailyGift)
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("arena_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (playerState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = if (playerState.soundEnabled) "Mute sound" else "Enable sound",
                            tint = if (playerState.soundEnabled) RoyalGoldBright else ParchmentMuted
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
                // Player Welcome + Separate Security Badge Card
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF191D29), Color(0xFF121620))
                                )
                            )
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FramedAvatar(
                            avatarId = playerState.selectedAvatarId,
                            frameId = playerState.selectedFrameId,
                            size = 48.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = playerState.playerName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Shared coins & profile across Ludo & Chess",
                                style = MaterialTheme.typography.bodySmall,
                                color = ParchmentMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(ChessGreenBright.copy(alpha = 0.14f))
                                .border(1.dp, ChessGreenBright.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .clickable(onClick = onCheckUpdateNow)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("arena_verified_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = "Protected",
                                    tint = ChessGreenBright,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "SAFE",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = ChessGreenBright
                                )
                            }
                        }
                    }
                }

                // Shared 4-Stat Glass Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArenaStatCard("LEVEL", "${playerState.level}", RoyalGoldBright, Modifier.weight(1f))
                        ArenaStatCard("WINS", "${playerState.wins}", ChessGreenBright, Modifier.weight(1f))
                        ArenaStatCard("GAMES", "${playerState.totalGames}", IvoryText, Modifier.weight(1f))
                        ArenaStatCard("WIN %", "$winRate%", Color(0xFF60A5FA), Modifier.weight(1f))
                    }
                }

                // Section Title
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CHOOSE YOUR GAME",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.6.sp,
                            color = RoyalGoldBright
                        )
                        Text(
                            text = "2 OFFICIAL TITLES",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = ParchmentMuted
                        )
                    }
                }

                // ROYAL LUDO — Separate Custom 3D Logo Card
                item {
                    FeaturedGameLogoCard(
                        title = "Royal Ludo",
                        subtitle = "2–4P Live Online Server · Smart AI · 3D Dice · Pass & Play",
                        badgeText = "LIVE ONLINE",
                        badgeColor = ChessGreenBright,
                        accentGradient = listOf(Color(0xFF281D0D), Color(0xFF151924), Color(0xFF11221B)),
                        borderColors = listOf(RoyalGoldBright.copy(alpha = 0.78f), ChessGreenBright.copy(alpha = 0.50f)),
                        ctaLabel = "PLAY LUDO",
                        ctaBrush = Brush.horizontalGradient(listOf(RoyalGoldBright, Color(0xFFD99A1F))),
                        ctaInk = GoldInk,
                        logoRes = R.drawable.img_royal_ludo_icon_1798133168508,
                        logoContentDesc = "Royal Ludo Custom Logo",
                        tags = listOf("4-Corner Dice", "Google Sign-In", "Safe Stars"),
                        onClick = onOpenLudo,
                        testTag = "home_open_ludo_card"
                    )
                }

                // ROYAL CHESS — Separate Custom 3D Logo Card
                item {
                    FeaturedGameLogoCard(
                        title = "Royal Chess",
                        subtitle = "Online Arena · Grandmaster AI · 20 Daily Puzzles · Local 2P",
                        badgeText = "GRANDMASTER",
                        badgeColor = Color(0xFF60A5FA),
                        accentGradient = listOf(Color(0xFF171E2E), Color(0xFF151722), Color(0xFF241A10)),
                        borderColors = listOf(Color(0xFF60A5FA).copy(alpha = 0.65f), RoyalGoldBright.copy(alpha = 0.65f)),
                        ctaLabel = "PLAY CHESS",
                        ctaBrush = Brush.horizontalGradient(listOf(Color(0xFF4CA8FF), Color(0xFF2563EB))),
                        ctaInk = Color.White,
                        logoRes = R.drawable.img_royal_chess_emblem_1798135269224,
                        logoContentDesc = "Royal Chess Custom Logo",
                        tags = listOf("Room Codes", "Daily Puzzles", "Custom Boards"),
                        onClick = onOpenChess,
                        testTag = "home_open_chess_card"
                    )
                }

                // Daily Free Gift Banner
                if (playerState.canClaimDailyReward) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(Color(0xFF2E2208), Color(0xFF1D180E)))
                                )
                                .border(1.dp, RoyalGoldBright.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                .clickable(onClick = onClaimDailyGift)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("arena_daily_gift_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(RoyalGoldBright.copy(alpha = 0.22f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = "Daily Gift",
                                    tint = RoyalGoldBright,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Daily Free Gift Ready!",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = IvoryText,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Tap to claim coins for Royal Ludo & Royal Chess",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParchmentMuted
                                )
                            }
                            Icon(Icons.Rounded.ChevronRight, null, tint = RoyalGoldBright)
                        }
                    }
                }

                // Security & Integrity Shield Card
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ObsidianSurface.copy(alpha = 0.88f))
                            .border(1.dp, ChessGreenBright.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = "Security Shield",
                                tint = ChessGreenBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Security Shield Active",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = IvoryText
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "SIG #${security.signatureDigestShort}",
                                fontFamily = JetBrainsMono,
                                fontSize = 9.sp,
                                color = ChessGreenBright
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SecurityMiniPill(Icons.Rounded.Lock, "HTTPS Only", Modifier.weight(1f))
                            SecurityMiniPill(Icons.Rounded.VerifiedUser, "Signed APK", Modifier.weight(1f))
                            SecurityMiniPill(Icons.Rounded.Star, "SHA-256", Modifier.weight(1f))
                        }
                        Text(
                            text = "Every update verifies official signature, package ID & file integrity before installing to keep your device protected.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = ParchmentMuted
                        )
                    }
                }

                item {
                    Text(
                        text = "Official AlifVolt Games · Tap SAFE badge anytime to check updates",
                        fontSize = 11.sp,
                        color = ParchmentMuted.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedGameLogoCard(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color,
    accentGradient: List<Color>,
    borderColors: List<Color>,
    ctaLabel: String,
    ctaBrush: Brush,
    ctaInk: Color,
    logoRes: Int,
    logoContentDesc: String,
    tags: List<String>,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(accentGradient))
            .border(
                width = 1.35.dp,
                brush = Brush.linearGradient(borderColors),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(logoRes),
                contentDescription = logoContentDesc,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.5.dp, borderColors.first(), RoundedCornerShape(20.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(badgeColor.copy(alpha = 0.16f))
                        .border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 0.8.sp,
                        color = badgeColor
                    )
                }
                Text(
                    text = title,
                    fontFamily = CinzelDisplay,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ParchmentMuted,
                    lineHeight = 16.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tags.forEach { tag ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x550B0D14))
                        .border(0.8.dp, ObsidianBorder.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = tag,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = IvoryText.copy(alpha = 0.88f),
                        maxLines = 1
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ctaBrush)
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = ctaInk,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = ctaLabel,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                color = ctaInk
            )
        }
    }
}

@Composable
private fun ArenaStatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurfaceElevated.copy(alpha = 0.9f))
            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = color
        )
        Text(
            text = label,
            fontFamily = JetBrainsMono,
            fontSize = 9.sp,
            letterSpacing = 0.7.sp,
            color = ParchmentMuted
        )
    }
}

@Composable
private fun SecurityMiniPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianSurfaceElevated)
            .border(0.8.dp, ChessGreenBright.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = ChessGreenBright, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.sp,
            color = IvoryText,
            maxLines = 1
        )
    }
}
