package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.ChantEditorScreen
import com.example.ui.ChantListScreen
import com.example.ui.ChantViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: ChantViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                // Background wrapper surface to ensure vellum parchment colors are drawn full bleed
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val currentScreen by viewModel.currentScreen.collectAsState()
                    val chants by viewModel.chants.collectAsState()
                    val activeChant by viewModel.activeChant.collectAsState()
                    val neumesList by viewModel.neumesList.collectAsState()
                    val selectedNeumeId by viewModel.selectedNeumeId.collectAsState()
                    val playingNeumeId by viewModel.playingNeumeId.collectAsState()
                    val isPlaying by viewModel.isPlaying.collectAsState()

                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            "LIST" -> {
                                ChantListScreen(
                                    viewModel = viewModel,
                                    chants = chants
                                )
                            }
                            "EDITOR" -> {
                                activeChant?.let { chant ->
                                    ChantEditorScreen(
                                        viewModel = viewModel,
                                        chant = chant,
                                        neumesList = neumesList,
                                        selectedNeumeId = selectedNeumeId,
                                        playingNeumeId = playingNeumeId,
                                        isPlaying = isPlaying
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
