package com.example.boxinbox.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boxinbox.*
import com.example.boxinbox.ui.them.*

@Composable
fun LocalBoard(
    boardIndex: Int,
    cells: List<Player?>,
    status: BoardStatus,
    isActive: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "boardScale"
    )

    val bgColor = when (status) {
        BoardStatus.WON_X -> WonXColor
        BoardStatus.WON_O -> WonOColor
        BoardStatus.DRAW -> DrawColor
        BoardStatus.ONGOING -> if (isActive) ActiveBoardColor.copy(alpha = 0.15f) else NeutralColor
    }

    val borderColor = if (isActive) ActiveBoardColor else Color.Transparent
    val borderWidth = if (isActive) 2.dp else 0.dp

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(borderWidth, borderColor, RoundedCornerShape(10.dp))
            .padding(4.dp)
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        when (status) {
            BoardStatus.WON_X -> BigSymbol("X", PlayerXColor)
            BoardStatus.WON_O -> BigSymbol("O", PlayerOColor)
            BoardStatus.DRAW -> BigSymbol("=", DrawColor)
            BoardStatus.ONGOING -> {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (row in 0..2) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            for (col in 0..2) {
                                val idx = row * 3 + col
                                CellButton(
                                    player = cells[idx],
                                    enabled = isActive && cells[idx] == null,
                                    onClick = { onCellClick(idx) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BigSymbol(symbol: String, color: Color) {
    Text(
        text = symbol,
        fontSize = 40.sp,
        fontWeight = FontWeight.ExtraBold,
        color = color
    )
}

@Composable
fun CellButton(
    player: Player?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when (player) {
        Player.X -> PlayerXColor.copy(alpha = 0.3f)
        Player.O -> PlayerOColor.copy(alpha = 0.3f)
        null -> Color.White.copy(alpha = 0.8f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (player != null) {
            Text(
                text = if (player == Player.X) "X" else "O",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (player == Player.X) PlayerXColor else PlayerOColor
            )
        }
    }
}
