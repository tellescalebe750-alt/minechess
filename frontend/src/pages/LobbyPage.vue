<script setup>
import { ref } from 'vue'
import { useGameStore } from '../stores/game'
import { useRouter } from 'vue-router'

const gameStore = useGameStore()
const router = useRouter()

const joinCode = ref('')
const createdCode = ref(null)
const loading = ref(false)
const error = ref(null)

async function handleCreate() {
  loading.value = true
  error.value = null
  try {
    const data = await gameStore.createGame()
    createdCode.value = data.shareCode
  } catch (err) {
    error.value = 'Failed to create game'
  } finally {
    loading.value = false
  }
}

async function handleJoin() {
  if (!joinCode.value.trim()) return
  loading.value = true
  error.value = null
  try {
    await gameStore.joinGame(joinCode.value.trim().toUpperCase())
    router.push(`/game/${gameStore.shareCode}`)
  } catch (err) {
    error.value = err.response?.data?.message || 'Game not found or already started'
  } finally {
    loading.value = false
  }
}

function goToGame() {
  router.push(`/game/${createdCode.value}`)
}

function copyCode() {
  navigator.clipboard.writeText(createdCode.value)
}
</script>

<template>
  <div class="lobby-page">
    <div class="lobby-card">
      <h1>Play Chess</h1>

      <p v-if="error" class="error">{{ error }}</p>

      <!-- Create game section -->
      <div v-if="!createdCode" class="section">
        <button @click="handleCreate" :disabled="loading" class="btn btn-primary">
          Create Game
        </button>
      </div>

      <!-- Share code display -->
      <div v-else class="section share-section">
        <p class="share-label">Share this code with your opponent:</p>
        <div class="share-code-box">
          <span class="share-code">{{ createdCode }}</span>
          <button @click="copyCode" class="btn btn-small">Copy</button>
        </div>
        <p class="waiting">Waiting for opponent...</p>
        <button @click="goToGame" class="btn btn-primary">Go to Game</button>
      </div>

      <div class="divider">OR</div>

      <!-- Join game section -->
      <div class="section">
        <div class="join-form">
          <input
            v-model="joinCode"
            placeholder="Enter game code"
            maxlength="6"
            class="input-code"
            @keyup.enter="handleJoin"
          />
          <button @click="handleJoin" :disabled="loading || !joinCode.trim()" class="btn btn-secondary">
            Join Game
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.lobby-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 60px);
}

.lobby-card {
  background: #2d2d2d;
  border: 3px solid #5d8c3e;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  min-width: 380px;
}

h1 {
  color: #5d8c3e;
  margin: 0 0 24px 0;
}

.section {
  margin: 16px 0;
}

.btn {
  padding: 10px 24px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: bold;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-primary {
  background: #5d8c3e;
  color: #fff;
}

.btn-primary:hover:not(:disabled) {
  background: #4a7030;
}

.btn-secondary {
  background: #8b6914;
  color: #fff;
}

.btn-secondary:hover:not(:disabled) {
  background: #6d5310;
}

.btn-small {
  padding: 4px 12px;
  font-size: 0.85rem;
  background: #555;
  color: #fff;
}

.share-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.share-label {
  color: #999;
  margin: 0;
}

.share-code-box {
  display: flex;
  align-items: center;
  gap: 8px;
}

.share-code {
  font-size: 2rem;
  font-weight: bold;
  color: #fff;
  background: #1a1a1a;
  padding: 8px 20px;
  border-radius: 4px;
  letter-spacing: 4px;
}

.waiting {
  color: #8b6914;
  font-style: italic;
}

.divider {
  color: #666;
  margin: 24px 0;
  position: relative;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 35%;
  height: 1px;
  background: #444;
}

.divider::before {
  left: 0;
}

.divider::after {
  right: 0;
}

.join-form {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.input-code {
  padding: 10px 16px;
  font-size: 1.1rem;
  text-align: center;
  text-transform: uppercase;
  letter-spacing: 3px;
  background: #1a1a1a;
  border: 2px solid #444;
  border-radius: 4px;
  color: #fff;
  width: 160px;
}

.input-code:focus {
  outline: none;
  border-color: #5d8c3e;
}

.error {
  color: #e74c3c;
  background: rgba(231, 76, 60, 0.1);
  padding: 8px 16px;
  border-radius: 4px;
}
</style>
