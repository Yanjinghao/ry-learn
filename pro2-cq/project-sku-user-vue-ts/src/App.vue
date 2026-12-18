<script setup lang="ts">
import { useToast } from '@/composables/useToast'

const { message } = useToast()
</script>

<template>
  <div class="phone-shell">
    <router-view />
    <div v-if="message" class="toast">{{ message }}</div>
  </div>
</template>
