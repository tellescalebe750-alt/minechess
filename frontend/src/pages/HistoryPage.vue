<script setup>
import { ref, onMounted } from 'vue'
import api from '../services/api'

const matches = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const response = await api.get('/api/matches/history')
    matches.value = response.data
  } catch (err) {
    console.error('Failed to load history:', err)
  } finally {
    loading.value = false
  }
})

function resultClass(result) {
  if (result === 'WIN') return 'result-win'
  if (result === 'LOSS') return 'result-loss'
  return 'result-draw'
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}
</script>

<template>
  <div class="history-page">
    <h1>Match History</h1>

    <div v-if="loading" class="loading">Loading...</div>

    <div v-else-if="matches.length === 0" class="empty">
      <p>No matches yet. Go play!</p>
    </div>

    <div v-else class="match-list">
      <div v-for="match in matches" :key="match.matchId" class="match-card">
        <div class="match-info">
          <div class="opponent">
            <img
              v-if="match.opponentAvatarUrl"
              :src="match.opponentAvatarUrl"
              class="opponent-avatar"
            />
            <span>{{ match.opponentName }}</span>
          </div>
          <div class="details">
            <span class="played-as">{{ match.playedAs }}</span>
            <span class="date">{{ formatDate(match.playedAt) }}</span>
          </div>
        </div>
        <div :class="['result', resultClass(match.result)]">
          {{ match.result }}
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.history-page {
  max-width: 600px;
  margin: 0 auto;
  padding: 24px;
}

h1 {
  color: #5d8c3e;
  margin-bottom: 24px;
}

.loading, .empty {
  color: #999;
  text-align: center;
  padding: 40px;
}

.match-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.match-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #2d2d2d;
  border: 1px solid #444;
  border-radius: 6px;
  padding: 16px 20px;
}

.match-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.opponent {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  font-weight: bold;
}

.opponent-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
}

.details {
  display: flex;
  gap: 12px;
  font-size: 0.85rem;
  color: #999;
}

.result {
  font-weight: bold;
  font-size: 1.1rem;
  padding: 4px 12px;
  border-radius: 4px;
}

.result-win {
  color: #5d8c3e;
  background: rgba(93, 140, 62, 0.15);
}

.result-loss {
  color: #e74c3c;
  background: rgba(231, 76, 60, 0.15);
}

.result-draw {
  color: #8b6914;
  background: rgba(139, 105, 20, 0.15);
}
</style>
