package com.example.boxinbox

enum class Player { X, O }
enum class BoardStatus { ONGOING, WON_X, WON_O, DRAW }

data class GameState(
    val boards: List<List<Player?>> = List(9) { List(9) { null } },
    val boardStatus: List<BoardStatus> = List(9) { BoardStatus.ONGOING },
    val currentPlayer: Player = Player.X,
    val activeBoardIndex: Int? = null,
    val globalStatus: BoardStatus = BoardStatus.ONGOING,
    val isVsAI: Boolean = false,
    val isAIThinking: Boolean = false
)

fun checkWinner(cells: List<Player?>): Player? {
    val wins = listOf(
        listOf(0,1,2), listOf(3,4,5), listOf(6,7,8),
        listOf(0,3,6), listOf(1,4,7), listOf(2,5,8),
        listOf(0,4,8), listOf(2,4,6)
    )
    for (line in wins) {
        val (a, b, c) = line
        if (cells[a] != null && cells[a] == cells[b] && cells[b] == cells[c])
            return cells[a]
    }
    return null
}

fun boardStatusFrom(cells: List<Player?>): BoardStatus {
    val winner = checkWinner(cells)
    return when {
        winner == Player.X -> BoardStatus.WON_X
        winner == Player.O -> BoardStatus.WON_O
        cells.all { it != null } -> BoardStatus.DRAW
        else -> BoardStatus.ONGOING
    }
}
