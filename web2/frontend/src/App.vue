<template>
  <Navbar v-if="showNavbar" />
  <div :class="{ 'page-content': showNavbar }">
    <router-view />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Navbar from '@/components/common/Navbar.vue'

const route = useRoute()
const showNavbar = computed(() => {
  return !route.path.startsWith('/login') && !route.path.startsWith('/admin')
})
</script>

<style>
#app {
  min-height: 100vh;
}
</style>
