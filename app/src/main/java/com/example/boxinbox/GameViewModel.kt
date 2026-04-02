package com.example.boxinbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel : ViewModel() {

    private val _state = MutableStateFlow(GameState())
    val state = _state.asStateFlow()
    private var aiJob: Job? = null

    fun startGame(vsAI: Boolean) {
        aiJob?.cancel()
        _state.value = GameState(isVsAI = vsAI)
    }

    fun selectBoard(index: Int) {
        _state.update { s ->
            if (s.globalStatus != BoardStatus.ONGOING) return@update s
            if (s.isAIThinking) return@update s
            if (s.activeBoardIndex != null) return@update s
            if (s.boardStatus[index] != BoardStatus.ONGOING) return@update s
            s.copy(activeBoardIndex = index)
        }
    }

    fun onUserMove(boardIndex: Int, cellIndex: Int) {
        val s = _state.value
        if (s.globalStatus != BoardStatus.ONGOING) return
        if (s.isAIThinking) return
        if (s.isVsAI && s.currentPlayer != Player.X) return
        if (s.activeBoardIndex != boardIndex) return
        
        performMove(boardIndex, cellIndex)
    }

    private fun performMove(boardIdx: Int, cellIdx: Int) {
        var triggerAI = false
        _state.update { s ->
            if (s.globalStatus != BoardStatus.ONGOING) return@update s
            if (s.boards[boardIdx][cellIdx] != null) return@update s

            val newBoards = s.boards.map { it.toList() }.toMutableList()
            val newCells = newBoards[boardIdx].toMutableList()
            newCells[cellIdx] = s.currentPlayer
            newBoards[boardIdx] = newCells.toList()

            val newBoardStatus = s.boardStatus.toMutableList()
            newBoardStatus[boardIdx] = boardStatusFrom(newCells)

            val globalCells = newBoardStatus.map { status ->
                when (status) {
                    BoardStatus.WON_X -> Player.X
                    BoardStatus.WON_O -> Player.O
                    else -> null
                }
            }
            
            val newGlobalStatus = boardStatusFrom(globalCells).let { status ->
                if (status == BoardStatus.ONGOING && newBoardStatus.none { it == BoardStatus.ONGOING })
                    BoardStatus.DRAW else status
            }

            val nextPlayer = if (s.currentPlayer == Player.X) Player.O else Player.X
            
            // Re-implementing the "next box" rule:
            // The cell index (0-8) determines which big box (0-8) the next player must move in.
            // If that big box is already finished (WON or DRAW), the next player gets a free choice (null).
            val nextActive = if (newBoardStatus[cellIdx] == BoardStatus.ONGOING) cellIdx else null

            val newState = s.copy(
                boards = newBoards,
                boardStatus = newBoardStatus,
                currentPlayer = nextPlayer,
                activeBoardIndex = nextActive,
                globalStatus = newGlobalStatus
            )

            if (newState.isVsAI && newState.currentPlayer == Player.O && newState.globalStatus == BoardStatus.ONGOING) {
                triggerAI = true
            }
            
            newState
        }

        if (triggerAI) {
            startAIThinking()
        }
    }

    private fun startAIThinking() {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            try {
                _state.update { it.copy(isAIThinking = true) }
                delay(1000)
                
                val snapshot = _state.value
                if (snapshot.globalStatus != BoardStatus.ONGOING || snapshot.currentPlayer != Player.O) return@launch

                val move = findBestAIMove(snapshot) ?: return@launch
                
                // If AI has a free choice (activeBoardIndex is null), it selects a board first visually.
                if (snapshot.activeBoardIndex == null) {
                    _state.update { it.copy(activeBoardIndex = move.first) }
                    delay(800)
                }
                
                performMove(move.first, move.second)
            } finally {
                _state.update { it.copy(isAIThinking = false) }
            }
        }
    }

    private fun findBestAIMove(s: GameState): Pair<Int, Int>? {
        // AI must respect the rule: play in activeBoardIndex if it's set.
        val playableBoards = if (s.activeBoardIndex != null) {
            listOf(s.activeBoardIndex!!)
        } else {
            s.boardStatus.indices.filter { s.boardStatus[it] == BoardStatus.ONGOING }
        }
        
        if (playableBoards.isEmpty()) return null

        for (bi in playableBoards) {
            val m = findWinningMove(s.boards[bi], Player.O)
            if (m != null) return Pair(bi, m)
        }

        for (bi in playableBoards) {
            val m = findWinningMove(s.boards[bi], Player.X)
            if (m != null) return Pair(bi, m)
        }

        for (bi in playableBoards) {
            if (s.boards[bi][4] == null) return Pair(bi, 4)
        }

        val bi = playableBoards.random()
        val available = s.boards[bi].indices.filter { s.boards[bi][it] == null }
        return if (available.isNotEmpty()) Pair(bi, available.random()) else null
    }

    private fun findWinningMove(cells: List<Player?>, player: Player): Int? {
        val wins = listOf(
            listOf(0,1,2), listOf(3,4,5), listOf(6,7,8),
            listOf(0,3,6), listOf(1,4,7), listOf(2,5,8),
            listOf(0,4,8), listOf(2,4,6)
        )
        for (line in wins) {
            val (a, b, c) = line
            val vals = listOf(cells[a], cells[b], cells[c])
            if (vals.count { it == player } == 2 && vals.contains(null)) {
                return line[vals.indexOf(null)]
            }
        }
        return null
    }

    fun reset() {
        aiJob?.cancel()
        val vsAI = _state.value.isVsAI
        _state.value = GameState(isVsAI = vsAI)
    }
}
