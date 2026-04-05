import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client/dist/sockjs'

let stompClient = null

export function connectWebSocket(token) {
  return new Promise((resolve, reject) => {
    stompClient = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      onConnect: () => resolve(stompClient),
      onStompError: (frame) => reject(frame),
      reconnectDelay: 5000,
    })
    stompClient.activate()
  })
}

export function subscribeToGame(shareCode, callback) {
  if (!stompClient || !stompClient.connected) {
    throw new Error('WebSocket not connected')
  }
  return stompClient.subscribe(`/topic/game/${shareCode}`, (message) => {
    callback(JSON.parse(message.body))
  })
}

export function sendMove(shareCode, move) {
  stompClient.publish({
    destination: `/app/game/${shareCode}/move`,
    body: JSON.stringify(move),
  })
}

export function sendResign(shareCode) {
  stompClient.publish({
    destination: `/app/game/${shareCode}/resign`,
    body: '{}',
  })
}

export function disconnectWebSocket() {
  if (stompClient) {
    stompClient.deactivate()
    stompClient = null
  }
}
