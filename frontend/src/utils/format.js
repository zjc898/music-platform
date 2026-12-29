export function formatDuration(seconds) {
  const total = Math.max(0, Number(seconds) || 0)
  const minutes = Math.floor(total / 60)
  const secs = Math.floor(total % 60)
  return `${minutes}:${String(secs).padStart(2, '0')}`
}

export function formatDateTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 16)
}

export function formatDate(value) {
  if (!value) return '—'
  return String(value).slice(0, 10)
}

export function formatYear(value) {
  if (!value) return '—'
  return String(value).slice(0, 4)
}

export function resolveAssetUrl(url) {
  if (!url) return ''
  if (/^(https?:)?\/\//i.test(url) || url.startsWith('data:') || url.startsWith('blob:')) {
    return url
  }
  return url.startsWith('/') ? url : `/${url}`
}

export function formatCount(value) {
  const num = Number(value) || 0
  if (num >= 100000000) return `${(num / 100000000).toFixed(1).replace(/\.0$/, '')} 亿`
  if (num >= 10000) return `${(num / 10000).toFixed(1).replace(/\.0$/, '')} 万`
  return String(num)
}

export function pad2(value) {
  return String(Number(value) || 0).padStart(2, '0')
}

export function formatScore(value) {
  const num = Number(value)
  if (!Number.isFinite(num) || num <= 0) return '暂无'
  return num.toFixed(1)
}

export function formatRelativeTime(value) {
  if (!value) return ''
  const time = new Date(String(value).replace('T', ' ').replace(/-/g, '/'))
  const timestamp = time.getTime()
  if (!Number.isFinite(timestamp)) return formatDateTime(value)
  const diff = Date.now() - timestamp
  if (diff < 60 * 1000) return '刚刚'
  if (diff < 60 * 60 * 1000) return `${Math.floor(diff / (60 * 1000))} 分钟前`
  if (diff < 24 * 60 * 60 * 1000) return `${Math.floor(diff / (60 * 60 * 1000))} 小时前`
  if (diff < 7 * 24 * 60 * 60 * 1000) return `${Math.floor(diff / (24 * 60 * 60 * 1000))} 天前`
  return formatDateTime(value)
}
