<script setup>
import { onMounted } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const auth = useAuthStore()
const router = useRouter()

onMounted(() => {
  /* global google */
  if (window.google) {
    initGoogleSignIn()
  } else {
    // Wait for Google script to load
    window.addEventListener('load', initGoogleSignIn)
  }
})

function initGoogleSignIn() {
  google.accounts.id.initialize({
    client_id: import.meta.env.VITE_GOOGLE_CLIENT_ID,
    callback: handleCredentialResponse,
  })
  google.accounts.id.renderButton(
    document.getElementById('google-signin-btn'),
    { theme: 'filled_black', size: 'large', shape: 'rectangular', text: 'signin_with' }
  )
}

async function handleCredentialResponse(response) {
  try {
    await auth.loginWithGoogle(response.credential)
    router.push('/')
  } catch (err) {
    console.error('Login failed:', err)
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <h1 class="title">MineChess</h1>
      <p class="subtitle">Online chess inspired by Minecraft</p>
      <div id="google-signin-btn"></div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #1a1a1a;
}

.login-card {
  background: #2d2d2d;
  border: 3px solid #5d8c3e;
  border-radius: 8px;
  padding: 48px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.title {
  color: #5d8c3e;
  font-size: 2.5rem;
  margin: 0;
}

.subtitle {
  color: #999;
  margin: 0 0 16px 0;
}
</style>
