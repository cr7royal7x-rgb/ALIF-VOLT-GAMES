package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.RoyalCrestLogo
import com.example.ui.screens.AppLaunchLoadingScreen
import com.example.ui.screens.InGameScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MatchLoadingScreen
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
import com.example.viewmodel.AppScreen
import com.example.viewmodel.RoyalChessViewModel
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoyalChessTheme {
                RoyalChessApp()
            }
        }
    }
}

@Composable
private fun RoyalChessApp(
    viewModel: RoyalChessViewModel = viewModel()
) {
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val lobbyTab by viewModel.lobbyTab.collectAsStateWithLifecycle()
    val lobbyDialog by viewModel.lobbyDialog.collectAsStateWithLifecycle()
    val loadingPercent by viewModel.loadingPercent.collectAsStateWithLifecycle()
    val loadingSubtitle by viewModel.loadingSubtitle.collectAsStateWithLifecycle()
    val inGameState by viewModel.inGameState.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.toast.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun openExternalUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Safe fallback if no handler available
        }
    }

    val appLifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(appLifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkForUpdate()
            }
        }
        appLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { appLifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = screen,
            animationSpec = tween(durationMillis = 280),
            label = "screen_transition"
        ) { currentScreen ->
            when (currentScreen) {
                is AppScreen.AppLaunchLoading -> {
                    AppLaunchLoadingScreen(
                        percent = loadingPercent,
                        subtitle = loadingSubtitle
                    )
                }

                is AppScreen.Lobby -> {
                    LobbyScreen(
                        state = playerState,
                        activeTab = lobbyTab,
                        activeDialog = lobbyDialog,
                        viewModel = viewModel
                    )
                }

                is AppScreen.MatchLoading -> {
                    MatchLoadingScreen(
                        config = currentScreen.config,
                        playerState = playerState,
                        percent = loadingPercent,
                        subtitle = loadingSubtitle
                    )
                }

                is AppScreen.InGame -> {
                    val game = inGameState
                    if (game != null) {
                        InGameScreen(
                            playerState = playerState,
                            game = game,
                            viewModel = viewModel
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
                .padding(bottom = 72.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = ObsidianSurfaceElevated,
                contentColor = IvoryText,
                actionColor = RoyalGoldBright
            )
        }

        val update = availableUpdate
        if (update != null && update.isForced) {
            // Non-dismissible Update popup: downloads & installs APK directly inside the app!
            ForceUpdateBlockingDialog(
                update = update,
                onFallbackBrowserClick = { openExternalUrl(update.androidSlotUrl) }
            )
        } else if (screen is AppScreen.Lobby && update != null) {
            AlertDialog(
                onDismissRequest = viewModel::dismissUpdateDialog,
                containerColor = ObsidianDeep,
                shape = RoundedCornerShape(18.dp),
                title = {
                    Text(
                        text = "নতুন আপডেট এসেছে! (v${update.versionName})",
                        color = IvoryText,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Royal Chess-এর নতুন ভার্সন রেডি। নিচের Update বাটনে চাপ দিলে সরাসরি Android ডাউনলোড পেজে চলে যাবেন।",
                        color = ParchmentMuted
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            openExternalUrl(update.androidSlotUrl)
                            viewModel.dismissUpdateDialog()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGold,
                            contentColor = GoldInk
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("update_now_button")
                    ) {
                        Text("Update", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = viewModel::dismissUpdateDialog,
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
private fun ForceUpdateBlockingDialog(
    update: AppUpdateInfo,
    onFallbackBrowserClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    var downloadState by remember { mutableStateOf<ApkDownloadState>(ApkDownloadState.Idle) }

    // Auto-resume installation as soon as the user enables "Install unknown apps" and returns
    DisposableEffect(lifecycleOwner, downloadState) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val pending = downloadState as? ApkDownloadState.NeedsInstallPermission
                if (pending != null && InAppApkUpdater.canInstallUnknownApps(context)) {
                    InAppApkUpdater.launchApkInstaller(context, pending.file)
                    downloadState = ApkDownloadState.ReadyToInstall(pending.file)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun startDirectUpdate() {
        if (downloadState is ApkDownloadState.Downloading) return
        val existing = when (val s = downloadState) {
            is ApkDownloadState.ReadyToInstall -> s.file
            is ApkDownloadState.NeedsInstallPermission -> s.file
            else -> null
        }
        if (existing != null && existing.exists()) {
            if (!InAppApkUpdater.canInstallUnknownApps(context)) {
                downloadState = ApkDownloadState.NeedsInstallPermission(existing)
                InAppApkUpdater.openInstallPermissionSettings(context)
            } else {
                InAppApkUpdater.launchApkInstaller(context, existing)
            }
            return
        }

        val apkLink = update.apkUrl.ifBlank { InAppApkUpdater.DEFAULT_APK_URL }
        downloadState = ApkDownloadState.Downloading(percent = 0, downloadedMb = 0f, totalMb = 0f)
        scope.launch {
            val result = InAppApkUpdater.downloadApk(context, apkLink) { pct, dlMb, totalMb ->
                downloadState = ApkDownloadState.Downloading(pct, dlMb, totalMb)
            }
            result.onSuccess { apkFile ->
                if (!InAppApkUpdater.canInstallUnknownApps(context)) {
                    downloadState = ApkDownloadState.NeedsInstallPermission(apkFile)
                    InAppApkUpdater.openInstallPermissionSettings(context)
                } else {
                    downloadState = ApkDownloadState.ReadyToInstall(apkFile)
                    InAppApkUpdater.launchApkInstaller(context, apkFile)
                }
            }.onFailure { err ->
                downloadState = ApkDownloadState.Error(err.message ?: "ডাউনলোড হয়নি")
            }
        }
    }

    Dialog(
        onDismissRequest = { /* Mandatory update cannot be dismissed */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE808090C)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF181B24), ObsidianDeep, ObsidianBg)
                        )
                    )
                    .border(
                        width = 1.25.dp,
                        brush = Brush.linearGradient(listOf(RoyalGoldBright.copy(alpha = 0.7f), RoyalGoldDark.copy(alpha = 0.35f))),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 28.dp)
                    .testTag("force_update_dialog"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoyalCrestLogo(size = 80.dp)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "নতুন আপডেট এসেছে!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = IvoryText,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x26D4AF37))
                        .border(1.dp, RoyalGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "NEW UPDATE · VERSION ${update.versionName}",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = RoyalGoldBright
                    )
                }

                when (val s = downloadState) {
                    is ApkDownloadState.Idle -> {
                        Text(
                            text = "নিচের Update বাটনে চাপলেই গেমের ভেতর থেকেই সরাসরি নতুন ভার্সন ডাউনলোড ও ইনস্টল হবে।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        GoldPrimaryButton(
                            text = "Update",
                            onClick = ::startDirectUpdate,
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
                            text = "আপডেট ডাউনলোড হচ্ছে, একটু অপেক্ষা করুন...",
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
                    is ApkDownloadState.NeedsInstallPermission -> {
                        Text(
                            text = "ডাউনলোড শেষ! ইনস্টল করতে সেটিংস থেকে \"Allow from this source\" অন করে ফিরে আসুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalGoldBright,
                            textAlign = TextAlign.Center
                        )
                        GoldPrimaryButton(
                            text = "Allow & Install",
                            onClick = ::startDirectUpdate,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "force_update_allow_button"
                        )
                    }
                    is ApkDownloadState.ReadyToInstall -> {
                        Text(
                            text = "ডাউনলোড সম্পূর্ণ! ইনস্টল স্ক্রিন না এলে নিচের বাটনে চাপুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentMuted,
                            textAlign = TextAlign.Center
                        )
                        GoldPrimaryButton(
                            text = "Install Now",
                            onClick = ::startDirectUpdate,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "force_update_install_button"
                        )
                    }
                    is ApkDownloadState.Error -> {
                        Text(
                            text = "সরাসরি ডাউনলোডে সমস্যা হয়েছে। আবার চেষ্টা করুন অথবা ব্রাউজার দিয়ে নামান।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFFF8E99),
                            textAlign = TextAlign.Center
                        )
                        GoldPrimaryButton(
                            text = "Retry Update",
                            onClick = {
                                downloadState = ApkDownloadState.Idle
                                startDirectUpdate()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "force_update_retry_button"
                        )
                    }
                }

                TextButton(
                    onClick = onFallbackBrowserClick,
                    modifier = Modifier.testTag("force_update_browser_fallback")
                ) {
                    Text(
                        text = "Browser দিয়ে ডাউনলোড",
                        color = ParchmentMuted.copy(alpha = 0.78f),
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = "আপডেট করলেও আপনার কয়েন, নাম ও সব সেভ করা প্রোগ্রেস নিরাপদ থাকবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = ParchmentMuted.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
