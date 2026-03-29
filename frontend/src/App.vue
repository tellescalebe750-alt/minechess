<script setup>
import { TheChessboard } from 'vue3-chessboard'
import 'vue3-chessboard/style.css'
</script>

<template>
  <div class="board-wrapper">
    <TheChessboard />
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
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
}

.board-wrapper {
  width: 560px;
  height: 560px;
}
</style>
