import { ref } from 'vue'

const message = ref('')
let timer: number | undefined

export function useToast() {
  function show(msg: string, ms = 2200) {
    message.value = msg
    window.clearTimeout(timer)
    timer = window.setTimeout(() => {
      message.value = ''
    }, ms)
  }
  return { message, show }
}
