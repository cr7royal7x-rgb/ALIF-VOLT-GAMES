package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ludo.LudoGameScreen
import com.example.ludo.LudoHubScreen
import com.example.ludo.LudoLoadingScreen
import com.example.ludo.LudoViewModel
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.screens.AppLaunchLoadingScreen
import com.example.ui.screens.InGameScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MatchLoadingScreen
import com.example.ui.screens.RoyalArenaHomeScreen
import com.example.ui.theme.ChessGreenBright
import com.example.ui.theme.CinzelDisplay
import com.example.ui.theme.GoldInk
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalChessTheme
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldDark
import com.example.update.ApkDownloadState
import com.example.update.AppUpdateInfo
import com.example.update.InAppApkUpdater
import com.example.update.SecurityShield
import com.example.viewmodel.AppScreen
import com.example.viewmodel.RoyalChessViewModel
import kotlinx.coroutines.launch
import java.util.Locale

private const val ACTION_OPEN_LUDO = "com.aistudio.royalchess.kvrxqm.ACTION_OPEN_LUDO"
private const val ACTION_OPEN_CHESS = "com.aistudio.royalchess.kvrxqm.ACTION_OPEN_CHESS"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialShortcut = intent?.action
        setContent {
            RoyalChessTheme {
                RoyalArenaApp(initialShortcutAction = initialShortcut)
            }
        }
    }
}

@Composable
private fun RoyalArenaApp(
    initialShortcutAction: String?,
    chessViewModel: RoyalChessViewModel = viewModel(),
    ludoViewModel: LudoViewModel = viewModel()
) {
    val screen by chessViewModel.screen.collectAsStateWithLifecycle()
    val playerState by chessViewModel.playerState.collectAsStateWithLifecycle()
    val lobbyTab by chessViewModel.lobbyTab.collectAsStateWithLifecycle()
    val lobbyDialog by chessViewModel.lobbyDialog.collectAsStateWithLifecycle()
    val chessLoadPercent by chessViewModel.loadingPercent.collectAsStateWithLifecycle()
    val chessLoadSubtitle by chessViewModel.loadingSubtitle.collectAsStateWithLifecycle()
    val chessInGame by chessViewModel.inGameState.collectAsStateWithLifecycle()
    val chessUpdate by chessViewModel.availableUpdate.collectAsStateWithLifecycle()

    val ludoLoadPercent by ludoViewModel.loadingPercent.collectAsStateWithLifecycle()
    val ludoLoadSubtitle by ludoViewModel.loadingSubtitle.collectAsStateWithLifecycle()
    val ludoUpdate by ludoViewModel.availableUpdate.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var shortcutHandled by remember { mutableStateOf(false) }
    var showOptionalInAppUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }

    // Apply launcher quick shortcut right after initial load completes
    LaunchedEffect(screen, initialShortcutAction) {
        if (!shortcutHandled && screen == AppScreen.ArenaHome) {
            shortcutHandled = true
            when (initialShortcutAction) {
                ACTION_OPEN_LUDO -> chessViewModel.openLudoHub()
                ACTION_OPEN_CHESS -> chessViewModel.openChessLobby()
            }
        }
    }

    LaunchedEffect(chessViewModel) {
        chessViewModel.toast.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(ludoViewModel) {
        ludoViewModel.toast.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(ludoViewModel) {
        ludoViewModel.launchMatchEvent.collect {
            chessViewModel.openLudoLoading()
            ludoViewModel.runLoadingSequence {
                chessViewModel.openLudoGame()
            }
        }
    }

    fun openSafeExternalUrl(url: String) {
        if (!SecurityShield.isTrustedHttpsUrl(url)) return
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Safe fallback
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                chessViewModel.checkForUpdate()
                ludoViewModel.checkForUpdate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val activeUpdate = remember(chessUpdate, ludoUpdate) {
        listOfNotNull(chessUpdate, ludoUpdate).maxByOrNull {
            if (it.isForced) 10_000 + it.versionCode else it.versionCode
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = screen,
            animationSpec = tween(durationMillis = 250),
            label = "royal_arena_route"
        ) { current ->
            when (current) {
                is AppScreen.AppLaunchLoading -> {
                    AppLaunchLoadingScreen(
                        percent = chessLoadPercent,
                        subtitle = chessLoadSubtitle
                    )
                }

                is AppScreen.ArenaHome -> {
                    RoyalArenaHomeScreen(
                        playerState = playerState,
                        onOpenLudo = { chessViewModel.openLudoHub() },
                        onOpenChess = { chessViewModel.openChessLobby() },
                        onClaimDailyGift = { ludoViewModel.claimDailyGift() },
                        onToggleSound = { ludoViewModel.toggleSound() },
                        onCheckUpdateNow = {
                            chessViewModel.checkForUpdate()
                            ludoViewModel.checkForUpdate()
                            if (activeUpdate == null) {
                                showOptionalInAppUpdate = null
                                chessViewModel.showMessage("আপনার অ্যাপ সম্পূর্ণ আপ-টু-ডেট ও সুরক্ষিত! (v${BuildConfig.VERSION_NAME})")
                            }
                        }
                    )
                }

                is AppScreen.LudoHub -> {
                    LudoHubScreen(
                        playerState = playerState,
                        ludoViewModel = ludoViewModel,
                        onStartGame = {
                            chessViewModel.openLudoLoading()
                            ludoViewModel.runLoadingSequence {
                                chessViewModel.openLudoGame()
                            }
                        },
                        onBack = { chessViewModel.openArenaHome() }
                    )
                }

                is AppScreen.LudoLoading -> {
                    LudoLoadingScreen(
                        percent = ludoLoadPercent,
                        subtitle = ludoLoadSubtitle
                    )
                }

                is AppScreen.LudoGame -> {
                    LudoGameScreen(
                        ludoViewModel = ludoViewModel,
                        onExitToHub = { chessViewModel.openLudoHub() }
                    )
                }

                is AppScreen.Lobby -> {
                    LobbyScreen(
                        state = playerState,
                        activeTab = lobbyTab,
                        activeDialog = lobbyDialog,
                        viewModel = chessViewModel,
                        onBackToArena = { chessViewModel.openArenaHome() }
                    )
                }

                is AppScreen.MatchLoading -> {
                    MatchLoadingScreen(
                        config = current.config,
                        playerState = playerState,
                        percent = chessLoadPercent,
                        subtitle = chessLoadSubtitle
                    )
                }

                is AppScreen.InGame -> {
                    val game = chessInGame
                    if (game != null) {
                        InGameScreen(
                            playerState = playerState,
                            game = game,
                            viewModel = chessViewModel
                        )
                    } else {
                        LobbyScreen(
                            state = playerState,
                            activeTab = lobbyTab,
                            activeDialog = lobbyDialog,
                            viewModel = chessViewModel,
                            onBackToArena = { chessViewModel.openArenaHome() }
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = ObsidianSurfaceElevated,
                contentColor = IvoryText,
                actionColor = RoyalGoldBright
            )
        }

        // Global Hardened Force Update (Applies to BOTH Royal Ludo & Royal Chess)
        if (activeUpdate != null && activeUpdate.isForced) {
            VerifiedUpdateBlockingDialog(
                update = activeUpdate,
                isForced = true,
                onDismiss = {},
                onFallbackBrowserClick = { openSafeExternalUrl(activeUpdate.androidSlotUrl) }
            )
        } else if (showOptionalInAppUpdate != null) {
            val pending = showOptionalInAppUpdate!!
            VerifiedUpdateBlockingDialog(
                update = pending,
                isForced = false,
                onDismiss = { showOptionalInAppUpdate = null },
                onFallbackBrowserClick = { openSafeExternalUrl(pending.androidSlotUrl) }
            )
        } else if (activeUpdate != null && (screen == AppScreen.ArenaHome || screen == AppScreen.LudoHub || screen == AppScreen.Lobby)) {
            AlertDialog(
                onDismissRequest = {
                    chessViewModel.dismissUpdateDialog()
                    ludoViewModel.dismissUpdateDialog()
                },
                containerColor = ObsidianDeep,
                shape = RoundedCornerShape(18.dp),
                title = {
                    Text(
                        text = "নতুন আপডেট এসেছে! (v${activeUpdate.versionName})",
                        color = IvoryText,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Royal Ludo ও Royal Chess-এর নতুন ভেরিফায়েড আপডেট রেডি। Update চাপলে সিগনেচার চেক করে নিরাপদভাবে ইনস্টল হবে।",
                        color = ParchmentMuted
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showOptionalInAppUpdate = activeUpdate
                            chessViewModel.dismissUpdateDialog()
                            ludoViewModel.dismissUpdateDialog()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGold,
                            contentColor = GoldInk
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("update_now_button")
                    ) {
                        Text("Update Safely", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            chessViewModel.dismissUpdateDialog()
                            ludoViewModel.dismissUpdateDialog()
                        },
                        modifier = Modifier.testTag("update_later_button")
                    ) {
                        Text("Later", color = ParchmentMuted)
                    }
                }
            )
        }
    }
}

@Composable
private fun VerifiedUpdateBlockingDialog(
    update: AppUpdateInfo,
    isForced: Boolean,
    onDismiss: () -> Unit,
    onFallbackBrowserClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    var downloadState by remember { mutableStateOf<ApkDownloadState>(ApkDownloadState.Idle) }

    DisposableEffect(lifecycleOwner, downloadState) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val pending = downloadState as? ApkDownloadState.NeedsInstallPermission
                if (pending != null && InAppApkUpdater.canInstallUnknownApps(context)) {
                    InAppApkUpdater.launchApkInstaller(context, pending.file)
                    downloadState = ApkDownloadState.ReadyToInstall(pending.file, pending.shaShort)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun startVerifiedUpdate() {
        if (downloadState is ApkDownloadState.Downloading || downloadState is ApkDownloadState.Verifying) return
        val existing = when (val s = downloadState) {
            is ApkDownloadState.ReadyToInstall -> s.file to s.shaShort
            is ApkDownloadState.NeedsInstallPermission -> s.file to s.shaShort
            else -> null
        }
        if (existing != null && existing.first.exists() && SecurityShield.hasValidApkZipHeader(existing.first)) {
            if (!InAppApkUpdater.canInstallUnknownApps(context)) {
                downloadState = ApkDownloadState.NeedsInstallPermission(existing.first, existing.second)
                InAppApkUpdater.openInstallPermissionSettings(context)
            } else {
                val launched = InAppApkUpdater.launchApkInstaller(context, existing.first)
                if (!launched) {
                    downloadState = ApkDownloadState.Error("ইনস্টলার চালু হয়নি। ব্রাউজার দিয়ে চেষ্টা করুন।")
                }
            }
            return
        }

        val apkLink = update.apkUrl.ifBlank { InAppApkUpdater.DEFAULT_APK_URL }
        downloadState = ApkDownloadState.Downloading(percent = 0, downloadedMb = 0f, totalMb = 0f)
        scope.launch {
            val result = InAppApkUpdater.downloadAndVerifyApk(
                context = context,
                apkUrl = apkLink,
                expectedSha256 = update.apkSha256,
                onProgress = { pct, dlMb, totalMb ->
                    downloadState = ApkDownloadState.Downloading(pct, dlMb, totalMb)
                },
                onVerifying = {
                    downloadState = ApkDownloadState.Verifying
                }
            )
            result.onSuccess { (apkFile, shaShort) ->
                if (!InAppApkUpdater.canInstallUnknownApps(context)) {
                    downloadState = ApkDownloadState.NeedsInstallPermission(apkFile, shaShort)
                    InAppApkUpdater.openInstallPermissionSettings(context)
                } else {
                    downloadState = ApkDownloadState.ReadyToInstall(apkFile, shaShort)
                    val launched = InAppApkUpdater.launchApkInstaller(context, apkFile)
                    if (!launched) {
                        downloadState = ApkDownloadState.Error("ইনস্টলার চালু করা যায়নি। নিচে Install Now অথবা Browser বাটনে চাপুন।")
                    }
                }
            }.onFailure { err ->
                downloadState = ApkDownloadState.Error(
                    message = err.message ?: "ডাউনলোড বা সিকিউরিটি যাচাই ব্যর্থ হয়েছে।",
                    isSecurityBlock = err is com.example.update.ApkSecurityException
                )
            }
        }
    }

    Dialog(
        onDismissRequest = { if (!isForced) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isForced,
            dismissOnClickOutside = !isForced,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xEB08090C)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 410.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF1A1E29), ObsidianDeep, ObsidianBg))
                    )
                    .border(
                        width = 1.35.dp,
                        brush = Brush.linearGradient(listOf(RoyalGoldBright.copy(alpha = 0.78f), RoyalGoldDark.copy(alpha = 0.35f))),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 26.dp)
                    .testTag("force_update_dialog"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Separate Ludo + Chess emblems side-by-side in the update header
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_royal_ludo_icon_1798133168508),
                        contentDescription = "Royal Ludo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .border(1.2.dp, RoyalGoldBright.copy(alpha = 0.7f), RoundedCornerShape(15.dp))
                    )
                    Image(
                        painter = painterResource(R.drawable.img_royal_chess_emblem_1798135269224),
                        contentDescription = "Royal Chess",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .border(1.2.dp, Color(0xFF60A5FA).copy(alpha = 0.7f), RoundedCornerShape(15.dp))
                    )
                }

                Text(
                    text = if (isForced) "নতুন বাধ্যতামূলক আপডেট!" else "নতুন আপডেট এসেছে!",
                    fontFamily = CinzelDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = IvoryText,
                    textAlign = TextAlign.Center
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x26D4AF37))
                            .border(1.dp, RoyalGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} → v${update.versionName}",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = RoyalGoldBright
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ChessGreenBright.copy(alpha = 0.14f))
                            .border(1.dp, ChessGreenBright.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "Verified",
                            tint = ChessGreenBright,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "SIGNED SAFE",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = ChessGreenBright
                        )
                    }
                }

                when (val s = downloadState) {
                    is ApkDownloadState.Idle -> {
                        Text(
                            text = "অফিসিয়াল HTTPS সোর্স থেকে ডাউনলোড হয়ে সিগনেচার ও ভাইরাস সুরক্ষা চেক শেষে সরাসরি ইনস্টল হবে — যাতে App not installed না দেখায়।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(2.dp))
                        GoldPrimaryButton(
                            text = "Verify & Update Now",
                            onClick = ::startVerifiedUpdate,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "force_update_website_button"
                        )
                    }
                    is ApkDownloadState.Downloading -> {
                        val sizeText = if (s.totalMb > 0f) {
                            String.format(Locale.US, "%d%% · %.1f / %.1f MB", s.percent, s.downloadedMb, s.totalMb)
                        } else {
                            String.format(Locale.US, "ডাউনলোড হচ্ছে... %.1f MB", s.downloadedMb)
                        }
                        Text(
                            text = "সিকিউর চ্যানেলে আপডেট ডাউনলোড হচ্ছে...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalGoldBright,
                            textAlign = TextAlign.Center
                        )
                        LinearProgressIndicator(
                            progress = { if (s.totalMb > 0f) s.percent / 100f else 0f },
                            color = RoyalGoldBright,
                            trackColor = Color(0xFF2B2F3A),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Text(
                            text = sizeText,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = IvoryText
                        )
                    }
                    is ApkDownloadState.Verifying -> {
                        CircularProgressIndicator(
                            color = ChessGreenBright,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "APK সিগনেচার, প্যাকেজ ID ও SHA-256 সুরক্ষা যাচাই হচ্ছে...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChessGreenBright,
                            textAlign = TextAlign.Center
                        )
                    }
                    is ApkDownloadState.NeedsInstallPermission -> {
                        Text(
                            text = "ফাইলটি ১০০% ভেরিফায়েড! ইনস্টল করতে সেটিংস থেকে \"Allow from this source\" অন করে ফিরে আসুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChessGreenBright,
                            textAlign = TextAlign.Center
                        )
                        GoldPrimaryButton(
                            text = "Allow & Install",
                            onClick = ::startVerifiedUpdate,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "force_update_allow_button"
                        )
                    }
                    is ApkDownloadState.ReadyToInstall -> {
                        Text(
                            text = "ভেরিফায়েড ও নিরাপদ! ইনস্টল স্ক্রিন না এলে নিচের বাটনে চাপুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChessGreenBright,
                            textAlign = TextAlign.Center
                        )
                        if (s.shaShort.isNotEmpty()) {
                            Text(
                                text = "SHA-256: ${s.shaShort}...",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                color = ParchmentMuted
                            )
                        }
                        GoldPrimaryButton(
                            text = "Install Now",
                            onClick = ::startVerifiedUpdate,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "force_update_install_button"
                        )
                    }
                    is ApkDownloadState.Error -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shield, null, tint = Color(0xFFFF8E99), modifier = Modifier.size(18.dp))
                            Text(
                                text = if (s.isSecurityBlock) "সিকিউরিটি চেক ব্লক" else "আপডেট সমস্যা",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFFFF8E99)
                            )
                        }
                        Text(
                            text = s.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFB2BA),
                            textAlign = TextAlign.Center
                        )
                        GoldPrimaryButton(
                            text = "Retry Safe Update",
                            onClick = {
                                InAppApkUpdater.clearCachedUpdates(context)
                                downloadState = ApkDownloadState.Idle
                                startVerifiedUpdate()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "force_update_retry_button"
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(
                        onClick = onFallbackBrowserClick,
                        modifier = Modifier.testTag("force_update_browser_fallback")
                    ) {
                        Text(
                            text = "Browser দিয়ে ডাউনলোড",
                            color = ParchmentMuted.copy(alpha = 0.82f),
                            fontSize = 12.sp
                        )
                    }
                    if (!isForced) {
                        TextButton(onClick = onDismiss) {
                            Text("Close", color = ParchmentMuted, fontSize = 12.sp)
                        }
                    }
                }

                Text(
                    text = "আপডেট করলেও আপনার কয়েন, নাম ও Ludo/Chess সব প্রোগ্রেস নিরাপদ থাকবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = ParchmentMuted.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
