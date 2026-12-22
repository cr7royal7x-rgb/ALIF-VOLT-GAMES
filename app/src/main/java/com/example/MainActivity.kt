package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AppLaunchLoadingScreen
import com.example.ui.screens.InGameScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MatchLoadingScreen
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalChessTheme
import com.example.ui.theme.RoyalGoldBright
import com.example.viewmodel.AppScreen
import com.example.viewmodel.RoyalChessViewModel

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
        if (screen is AppScreen.Lobby && update != null) {
            AlertDialog(
                onDismissRequest = viewModel::dismissUpdateDialog,
                containerColor = ObsidianDeep,
                shape = RoundedCornerShape(18.dp),
                title = {
                    Text(
                        text = "Update Available (v${update.versionName})",
                        color = IvoryText,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = update.notes,
                        color = ParchmentMuted
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(update.apkUrl)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                // Ignore if no browser/handler available
                            }
                            viewModel.dismissUpdateDialog()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChessGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("update_now_button")
                    ) {
                        Text("Update Now", fontWeight = FontWeight.Bold)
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
