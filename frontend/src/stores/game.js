import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '../services/api'

export const useGameStore = defineStore('game', () => {
  const currentMatch = ref(null)
  const shareCode = ref(null)
  const playerColor = ref(null)

  async function createGame() {
    const response = await api.post('/api/games')
    shareCode.value = response.data.shareCode
    currentMatch.value = response.data
    playerColor.value = 'white'
    return response.data
  }

  async function joinGame(code) {
    const response = await api.post('/api/games/join', { shareCode: code })
    shareCode.value = response.data.shareCode
    currentMatch.value = response.data
    playerColor.value = 'black'
    return response.data
  }

  async function loadGame(code) {
    const response = await api.get(`/api/games/${code}`)
    currentMatch.value = response.data
    shareCode.value = response.data.shareCode
    return response.data
  }

  function reset() {
    currentMatch.value = null
    shareCode.value = null
    playerColor.value = null
  }

  return { currentMatch, shareCode, playerColor, createGame, joinGame, loadGame, reset }
})
