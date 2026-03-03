<template>
  <router-view />
</template>

<script setup lang="ts">
import { onMounted } from 'vue'

onMounted(() => {
  console.log('Health Management System - Admin Web')
})
</script>

<style lang="scss">
#app {
  height: 100vh;
  width: 100vw;
}
</style>
