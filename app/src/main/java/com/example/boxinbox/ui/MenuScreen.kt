package com.example.boxinbox.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boxinbox.ui.them.*

@Composable
fun MenuScreen(onStartGame: (vsAI: Boolean) -> Unit) {
    val scale by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f, targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "scale"
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Ultimate", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium, letterSpacing = 4.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Tic-Tac-Toe",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.scale(scale)
        )
        Spacer(Modifier.height(48.dp))

        GameButton("Play vs Friend", PlayerXColor) { onStartGame(false) }
        Spacer(Modifier.height(16.dp))
        GameButton("Play vs AI", PlayerOColor) { onStartGame(true) }
    }
}

@Composable
fun GameButton(text: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}