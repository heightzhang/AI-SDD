<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { getGreeting } from './api/greeting'

const loading = ref(false)
const message = ref('')
const error = ref('')
let controller: AbortController | undefined
let timer: ReturnType<typeof setTimeout> | undefined
let disposed = false

async function loadGreeting() {
  if (loading.value) return
  loading.value = true
  message.value = ''
  error.value = ''
  const request = new AbortController()
  controller = request
  timer = setTimeout(() => {
    request.abort(new Error('Request timed out. Please retry.'))
  }, 5000)
  try {
    const result = await getGreeting(request.signal)
    if (!disposed) message.value = result
  } catch (cause) {
    if (!disposed) {
      const failure: unknown = request.signal.aborted ? request.signal.reason : cause
      error.value = failure instanceof Error ? failure.message : 'Greeting request failed. Please retry.'
    }
  } finally {
    clearTimeout(timer)
    if (!disposed) loading.value = false
  }
}

onMounted(loadGreeting)
onUnmounted(() => {
  disposed = true
  clearTimeout(timer)
  controller?.abort()
})
</script>

<template>
  <main>
    <p class="eyebrow">
      Vue + Spring Boot
    </p>
    <h1>Full-stack starter</h1>
    <p class="description">
      A minimal, independently built frontend and API.
    </p>
    <section aria-label="Backend greeting">
      <p
        v-if="loading"
        role="status"
      >
        Loading greeting...
      </p>
      <p
        v-else-if="error"
        role="alert"
      >
        {{ error }}
      </p>
      <p
        v-else
        role="status"
      >
        {{ message }}
      </p>
      <button
        type="button"
        :disabled="loading"
        @click="loadGreeting"
      >
        Retry
      </button>
    </section>
  </main>
</template>

<style>
:root {
  font-family: system-ui, sans-serif;
  color: #172635;
  background: #f3f6fa;
  line-height: 1.6;
}
body { margin: 0; }
main { max-width: 46rem; margin: 12vh auto; padding: 2rem; }
h1 { font-size: clamp(2rem, 6vw, 3.5rem); line-height: 1.15; }
.eyebrow { color: #245c53; font-weight: 700; }
.description { color: #495c70; }
section { margin-top: 2rem; padding: 1.5rem; border: 1px solid #ccd7e2; border-radius: 0.75rem; background: white; }
[role="alert"] { color: #a12020; }
button { padding: 0.6rem 1.2rem; background: #195c50; color: white; border: none; border-radius: 0.35rem; font: inherit; cursor: pointer; }
button:disabled { opacity: 0.6; cursor: wait; }
button:focus-visible { outline: 3px solid #487aba; outline-offset: 3px; }
</style>
