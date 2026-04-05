<script setup>
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const auth = useAuthStore()
const router = useRouter()

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <header class="app-header">
    <router-link to="/" class="logo">MineChess</router-link>
    <nav>
      <router-link to="/">Lobby</router-link>
      <router-link to="/history">History</router-link>
    </nav>
    <div class="user-info" v-if="auth.user">
      <img
        v-if="auth.user.avatarUrl"
        :src="auth.user.avatarUrl"
        :alt="auth.user.name"
        class="avatar"
      />
      <span>{{ auth.user.name }}</span>
      <button @click="logout" class="btn-logout">Logout</button>
    </div>
  </header>
</template>

<style scoped>
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 24px;
  background: #2d2d2d;
  border-bottom: 3px solid #5d8c3e;
}

.logo {
  font-size: 1.4rem;
  font-weight: bold;
  color: #5d8c3e;
  text-decoration: none;
}

nav {
  display: flex;
  gap: 16px;
}

nav a {
  color: #ccc;
  text-decoration: none;
  padding: 4px 8px;
  border-radius: 4px;
}

nav a:hover,
nav a.router-link-active {
  color: #fff;
  background: #3d3d3d;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #ccc;
}

.avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
}

.btn-logout {
  background: none;
  border: 1px solid #666;
  color: #ccc;
  padding: 4px 10px;
  border-radius: 4px;
  cursor: pointer;
}

.btn-logout:hover {
  border-color: #e74c3c;
  color: #e74c3c;
}
</style>
