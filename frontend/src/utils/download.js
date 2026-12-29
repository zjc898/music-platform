import { notify } from './notify'

function guessExtension(url) {
  if (!url) return 'mp3'
  const clean = String(url).split('?')[0]
  const dot = clean.lastIndexOf('.')
  const slash = clean.lastIndexOf('/')
  if (dot > slash && dot < clean.length - 1) {
    const ext = clean.slice(dot + 1).toLowerCase()
    if (ext.length <= 5) return ext
  }
  return 'mp3'
}

function saveBlob(blob, filename) {
  const objectUrl = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = objectUrl
  link.download = filename
  document.body.appendChild(link)
  link.click()
  link.remove()
  window.setTimeout(() => URL.revokeObjectURL(objectUrl), 1000)
}

/**
 * 下载歌曲：优先走后端授权下载接口（携带 Token）拿到文件流；
 * 后端返回的是远程示例音频地址（302 重定向）时，fetch 跟随重定向后跨域可能失败，
 * 此时回退为直接在新窗口打开原始音频地址。
 */
export async function downloadSong(song) {
  if (!song?.id) return false
  const token = localStorage.getItem('mp_token')
  const filename = `${song.title || 'song'}.${guessExtension(song.fileUrl)}`
  try {
    const response = await fetch(`/api/user/songs/${song.id}/download`, {
      headers: token ? { Authorization: `Bearer ${token}` } : {}
    })
    if (!response.ok) {
      const data = await response.json().catch(() => null)
      throw new Error(data?.message || '下载失败，请稍后重试')
    }
    const blob = await response.blob()
    saveBlob(blob, filename)
    return true
  } catch (error) {
    if (song.fileUrl && /^https?:\/\//i.test(song.fileUrl)) {
      window.open(song.fileUrl, '_blank')
      return true
    }
    notify.error(error?.message || '下载失败，请稍后重试')
    return false
  }
}
