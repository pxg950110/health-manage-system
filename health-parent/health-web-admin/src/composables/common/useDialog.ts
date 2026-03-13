import { ref } from 'vue'

export interface DialogOptions {
  title?: string
  message?: string
  confirmText?: string
  cancelText?: string
  type?: 'warning' | 'info' | 'success' | 'error'
}

export function useDialog() {
  const visible = ref(false)
  const loading = ref(false)
  const title = ref('')
  const message = ref('')
  const type = ref<'warning' | 'info' | 'success' | 'error'>('info')

  const open = (options: DialogOptions = {}) => {
    title.value = options.title || ''
    message.value = options.message || ''
    type.value = options.type || 'info'
    visible.value = true
  }

  const close = () => {
    visible.value = false
    loading.value = false
  }

  const withLoading = async (fn: () => Promise<void>) => {
    loading.value = true
    try {
      await fn()
    } finally {
      loading.value = false
    }
  }

  return {
    visible,
    loading,
    title,
    message,
    type,
    open,
    close,
    withLoading
  }
}
