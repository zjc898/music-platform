import { useUiStore } from '../stores/ui'

function emit(level, message) {
  if (!message) return
  try {
    useUiStore()[level](message)
  } catch (e) {
    // Pinia 尚未就绪时退回控制台
    console.warn(message)
  }
}

export const notify = {
  success: (message) => emit('success', message),
  error: (message) => emit('error', message),
  warning: (message) => emit('warning', message),
  info: (message) => emit('info', message)
}

export const notifySuccess = notify.success
export const notifyError = notify.error
export const notifyWarning = notify.warning
export const notifyInfo = notify.info
