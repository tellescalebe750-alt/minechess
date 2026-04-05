<script setup>
import { useAuthStore } from './stores/auth'
import AppHeader from './components/AppHeader.vue'

const authStore = useAuthStore()
</script>

<template>
  <div id="minechess-app">
    <AppHeader v-if="authStore.isAuthenticated" />
    <router-view />
  </div>
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  background-color: #1a1a1a;
  color: #fff;
  font-family: system-ui, -apple-system, sans-serif;
  min-height: 100vh;
}

#minechess-app {
  min-height: 100vh;
}
</style>
