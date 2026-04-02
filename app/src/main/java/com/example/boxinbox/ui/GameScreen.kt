package com.example.boxinbox.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boxinbox.*
import com.example.boxinbox.ui.them.*

@Composable
fun GameScreen(
    state: GameState,
    onMove: (Int, Int) -> Unit,
    onSelectBoard: (Int) -> Unit,
    onRestart: () -> Unit,
    onMenu: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))

        StatusBar(state)

        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(Color(0xFFE8E6E0), RoundedCornerShape(16.dp))
                .padding(8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in 0..2) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (col in 0..2) {
                            val boardIdx = row * 3 + col
                            val isActive = state.activeBoardIndex == boardIdx
                            val canSelect = state.activeBoardIndex == null && 
                                            state.boardStatus[boardIdx] == BoardStatus.ONGOING &&
                                            state.globalStatus == BoardStatus.ONGOING &&
                                            (!state.isVsAI || state.currentPlayer == Player.X)

                            LocalBoard(
                                boardIndex = boardIdx,
                                cells = state.boards[boardIdx],
                                status = state.boardStatus[boardIdx],
                                isActive = isActive,
                                onCellClick = { cellIdx -> onMove(boardIdx, cellIdx) },
                                modifier = Modifier
                                    .weight(1f)
                                    .then(if (canSelect) Modifier.clickable { onSelectBoard(boardIdx) } else Modifier)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        AnimatedVisibility(
            visible = state.globalStatus != BoardStatus.ONGOING,
            enter = fadeIn() + scaleIn(spring(Spring.DampingRatioMediumBouncy))
        ) {
            GameOverCard(state, onRestart, onMenu)
        }

        if (state.globalStatus == BoardStatus.ONGOING) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onRestart) { Text("Restart") }
                OutlinedButton(onClick = onMenu) { Text("Menu") }
            }
        }
    }
}

@Composable
fun StatusBar(state: GameState) {
    val color = if (state.currentPlayer == Player.X) PlayerXColor else PlayerOColor
    val label = when {
        state.isAIThinking -> "AI is thinking..."
        state.currentPlayer == Player.X -> "X's turn"
        state.isVsAI -> "O's turn (AI)"
        else -> "O's turn"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(color, RoundedCornerShape(50))
        )
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun GameOverCard(state: GameState, onRestart: () -> Unit, onMenu: () -> Unit) {
    val (title, color) = when (state.globalStatus) {
        BoardStatus.WON_X -> Pair("X Wins!", PlayerXColor)
        BoardStatus.WON_O -> Pair(if (state.isVsAI) "AI Wins!" else "O Wins!", PlayerOColor)
        BoardStatus.DRAW -> Pair("It's a Draw!", Color(0xFF888780))
        else -> Pair("", Color.Transparent)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onRestart,
                    colors = ButtonDefaults.buttonColors(containerColor = color)
                ) { Text("Play Again") }
                OutlinedButton(onClick = onMenu) { Text("Menu") }
            }
        }
    }
}
