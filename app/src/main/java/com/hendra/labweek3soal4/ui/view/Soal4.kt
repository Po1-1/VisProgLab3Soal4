package com.hendra.labweek3soal4.ui.view

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlin.math.ceil
import kotlin.random.Random


// Enum for the game choices
enum class Rps(val emoji: String) {
    Rock("✊"),
    Paper("✋"),
    Scissors("✌️")
}
enum class GameState {
    INITIAL,
    PICK,
    REVEAL,
    FINISHED
}
enum class RoundResult {
    WIN,
    LOSE,
    DRAW
}
class GameViewModel : ViewModel() {
    private val bestOfN = 5
    private val winThreshold = ceil(bestOfN / 2.0).toInt()

    var gameState by mutableStateOf(GameState.INITIAL)
        private set
    var userScore by mutableStateOf(0)
        private set
    var cpuScore by mutableStateOf(0)
        private set
    var bestScore by mutableStateOf(0)
        private set
    var userChoice by mutableStateOf<Rps?>(null)
        private set
    var cpuChoice by mutableStateOf<Rps?>(null)
        private set
    var roundResult by mutableStateOf<RoundResult?>(null)
        private set
    var buttonOrder by mutableStateOf(Rps.values().toList().shuffled())
        private set

    fun startGame() {
        gameState = GameState.PICK
        resetScores()
    }
    fun exitGame() {
        gameState = GameState.INITIAL
    }
    fun restartGame() {
        resetScores()
        gameState = GameState.PICK
    }
    suspend fun onUserPick(choice: Rps) {
        userChoice = choice
        cpuChoice = Rps.values()[Random.nextInt(Rps.values().size)]
        determineWinner()
        gameState = GameState.REVEAL
        delay(700)
        checkGameFinished()
    }
    private fun determineWinner() {
        if (userChoice == cpuChoice) {
            roundResult = RoundResult.DRAW
        } else if (
            (userChoice == Rps.Rock && cpuChoice == Rps.Scissors) ||
            (userChoice == Rps.Paper && cpuChoice == Rps.Rock) ||
            (userChoice == Rps.Scissors && cpuChoice == Rps.Paper)
        ) {
            userScore++
            roundResult = RoundResult.WIN
        } else {
            cpuScore++
            roundResult = RoundResult.LOSE
        }
    }
    private fun checkGameFinished() {
        if (userScore >= winThreshold || cpuScore >= winThreshold) {
            val scoreDifference = userScore - cpuScore
            if (scoreDifference > bestScore) {
                bestScore = scoreDifference
            }
            gameState = GameState.FINISHED
        } else {
            resetRound()
            gameState = GameState.PICK
        }
    }
    private fun resetRound() {
        userChoice = null
        cpuChoice = null
        roundResult = null
        buttonOrder = Rps.values().toList().shuffled()
    }
    private fun resetScores() {
        userScore = 0
        cpuScore = 0
        resetRound()
    }
}


@Composable
fun Soal4View(gameViewModel: GameViewModel = viewModel(),modifier: Modifier = Modifier) {
    val gameState by remember { derivedStateOf { gameViewModel.gameState } }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        when (gameState) {
            GameState.INITIAL -> InitialScreen(
                onStartClick = { gameViewModel.startGame() }
            )

            GameState.PICK -> PickScreen(
                userScore = gameViewModel.userScore,
                cpuScore = gameViewModel.cpuScore,
                buttonOrder = gameViewModel.buttonOrder,
                onPick = { choice ->
                    scope.launch {
                        gameViewModel.onUserPick(choice)
                    }
                }
            )

            GameState.REVEAL -> RevealScreen(
                userScore = gameViewModel.userScore,
                cpuScore = gameViewModel.cpuScore,
                userChoice = gameViewModel.userChoice,
                cpuChoice = gameViewModel.cpuChoice,
                result = gameViewModel.roundResult
            )

            GameState.FINISHED -> FinishedScreen(
                userScore = gameViewModel.userScore,
                cpuScore = gameViewModel.cpuScore,
                bestScore = gameViewModel.bestScore,
                onRestart = { gameViewModel.restartGame() },
                onExit = { gameViewModel.exitGame() }
            )
        }
    }
}


@Composable
fun InitialScreen(onStartClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(150.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "😀 0 - 0 🤖",
                modifier = Modifier.align(Alignment.CenterStart),
                fontSize = 24.sp
            )
            Text(
                text = "Best of 5",
                modifier = Modifier.align(Alignment.CenterEnd),
                fontSize = 16.sp
            )
        }
        Spacer(modifier = Modifier.height(250.dp))
        Text("Rock • Paper • Scissors", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onStartClick) {
            Text("Start")
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text("Best of 5", fontSize = 18.sp)
    }
}

@Composable
fun PickScreen(
    userScore: Int,
    cpuScore: Int,
    buttonOrder: List<Rps>,
    onPick: (Rps) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceAround
    ) {
        ScoreHeader(userScore, cpuScore)
        Text("Pick your move!", fontSize = 22.sp)
        Text("? VS ?", fontSize = 48.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            buttonOrder.forEach { choice ->
                Button(onClick = { onPick(choice) }) {
                    Text(choice.name)
                }
            }
        }
    }
}

@Composable
fun RevealScreen(
    userScore: Int,
    cpuScore: Int,
    userChoice: Rps?,
    cpuChoice: Rps?,
    result: RoundResult?
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceAround
    ) {
        ScoreHeader(userScore, cpuScore)
        if (userChoice != null && cpuChoice != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(userChoice.emoji, fontSize = 64.sp)
                Text("VS", fontSize = 24.sp)
                Text(cpuChoice.emoji, fontSize = 64.sp)
            }
        }
        Text(
            text = when (result) {
                RoundResult.WIN -> "You Win!"
                RoundResult.LOSE -> "You Lose"
                RoundResult.DRAW -> "Draw"
                else -> ""
            },
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


@Composable
fun FinishedScreen(
    userScore: Int,
    cpuScore: Int,
    bestScore: Int,
    onRestart: () -> Unit,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (userScore > cpuScore) "You Win the Match!" else "You Lose the Match",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Final Score: $userScore - $cpuScore", fontSize = 22.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Best Score: $bestScore", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(24.dp))
        Row {
            Button(onClick = onRestart) {
                Text("Restart")
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(onClick = onExit) {
                Text("Exit")
            }
        }
    }
}


@Composable
fun ScoreHeader(userScore: Int, cpuScore: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "😀 $userScore - $cpuScore 🤖",
            // PERBAIKAN: Menggunakan Alignment.CenterStart agar sesuai untuk Box.
            modifier = Modifier.align(Alignment.CenterStart),
            fontSize = 24.sp
        )
        Text(
            text = "Best of 5",
            modifier = Modifier.align(Alignment.CenterEnd),
            fontSize = 16.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun Soal4Preview() {
    Soal4View()
}