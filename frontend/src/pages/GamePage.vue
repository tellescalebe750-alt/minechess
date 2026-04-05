<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { TheChessboard } from 'vue3-chessboard'
import 'vue3-chessboard/style.css'
import { useGameStore } from '../stores/game'
import { useAuthStore } from '../stores/auth'
import {
  connectWebSocket,
  subscribeToGame,
  sendMove,
  sendResign,
  disconnectWebSocket,
} from '../services/websocket'

const route = useRoute()
const router = useRouter()
const gameStore = useGameStore()
const authStore = useAuthStore()

const shareCode = route.params.shareCode
const boardApi = ref(null)
const gameOver = ref(false)
const gameResult = ref(null)
const connected = ref(false)
const waiting = ref(false)

const playerColor = computed(() => gameStore.playerColor || 'white')

function onBoardCreated(api) {
  boardApi.value = api
}

function onLocalMove(move) {
  sendMove(shareCode, {
    from: move.from,
    to: move.to,
    promotion: move.promotion || null,
  })
}

function handleGameEvent(event) {
  switch (event.type) {
    case 'MOVE':
      if (event.playerId !== authStore.user?.id && boardApi.value) {
        boardApi.value.move({ from: event.from, to: event.to, promotion: event.promotion })
      }
      break
    case 'GAME_OVER':
      gameOver.value = true
      gameResult.value = formatResult(event.result)
      break
    case 'PLAYER_JOINED':
      waiting.value = false
      break
    case 'RESIGN':
      gameOver.value = true
      gameResult.value = formatResult(event.result)
      break
    case 'ERROR':
      if (boardApi.value) {
        boardApi.value.undoLastMove()
      }
      break
  }
}

function formatResult(result) {
  if (!result) return ''
  if (result === 'DRAW') return 'Draw!'
  const isWhite = gameStore.playerColor === 'white'
  const whiteWon = result === 'WHITE_WIN'
  if ((isWhite && whiteWon) || (!isWhite && !whiteWon)) {
    return 'You win!'
  }
  return 'You lose!'
}

function handleResign() {
  if (confirm('Are you sure you want to resign?')) {
    sendResign(shareCode)
  }
}

function backToLobby() {
  gameStore.reset()
  router.push('/')
}

onMounted(async () => {
  // Load game details if not already loaded
  if (!gameStore.currentMatch) {
    try {
      const data = await gameStore.loadGame(shareCode)
      // Determine player color from game data
      if (data.whitePlayer?.id === authStore.user?.id) {
        gameStore.playerColor = 'white'
      } else {
        gameStore.playerColor = 'black'
      }
    } catch {
      router.push('/')
      return
    }
  }

  const match = gameStore.currentMatch
  waiting.value = match.status === 'WAITING'

  try {
    await connectWebSocket(authStore.token)
    subscribeToGame(shareCode, handleGameEvent)
    connected.value = true
  } catch (err) {
    console.error('WebSocket connection failed:', err)
  }
})

onUnmounted(() => {
  disconnectWebSocket()
})
</script>

<template>
  <div class="game-page">
    <!-- Waiting overlay -->
    <div v-if="waiting" class="overlay">
      <div class="overlay-card">
        <h2>Waiting for opponent...</h2>
        <p>Share code: <strong class="code">{{ shareCode }}</strong></p>
      </div>
    </div>

    <!-- Game over overlay -->
    <div v-if="gameOver" class="overlay">
      <div class="overlay-card">
        <h2>{{ gameResult }}</h2>
        <button @click="backToLobby" class="btn btn-primary">Back to Lobby</button>
      </div>
    </div>

    <div class="board-container">
      <TheChessboard
        :player-color="playerColor"
        @board-created="onBoardCreated"
        @move="onLocalMove"
      />
    </div>

    <div class="game-controls" v-if="!gameOver && !waiting">
      <button @click="handleResign" class="btn btn-danger">Resign</button>
    </div>
  </div>
</template>

<style scoped>
.game-page {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  min-height: calc(100vh - 60px);
  position: relative;
}

.board-container {
  width: 560px;
  height: 560px;
}

.game-controls {
  margin-top: 16px;
}

.btn {
  padding: 10px 24px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: bold;
}

.btn-primary {
  background: #5d8c3e;
  color: #fff;
}

.btn-danger {
  background: #c0392b;
  color: #fff;
}

.btn-danger:hover {
  background: #a93226;
}

.overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 100;
}

.overlay-card {
  background: #2d2d2d;
  border: 3px solid #5d8c3e;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
}

.overlay-card h2 {
  color: #fff;
  margin: 0 0 16px 0;
}

.overlay-card p {
  color: #999;
}

.code {
  color: #fff;
  font-size: 1.5rem;
  letter-spacing: 3px;
}
</style>
