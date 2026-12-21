package com.example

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
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AppLaunchLoadingScreen
import com.example.ui.screens.InGameScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MatchLoadingScreen
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianSurfaceElevated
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
    }
}
