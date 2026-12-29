// 程序化唱片封面：同一 seed 始终生成同一张封面。
// 不依赖任何外部图片，后端 coverUrl 为空时也能得到有辨识度的视觉。

export const ART_PALETTES = [
  { bg: '#ff6b3d', bg2: '#f7b733', accent: '#ffcf5c', ink: '#1c0f09', light: '#fff3dc' },
  { bg: '#b8ef5f', bg2: '#1f8a5b', accent: '#ff6b3d', ink: '#0d1710', light: '#f8ffe8' },
  { bg: '#6c63ff', bg2: '#ff6b9a', accent: '#ffe66d', ink: '#0c0a24', light: '#f7f0ff' },
  { bg: '#ff8fa3', bg2: '#ffd166', accent: '#2b2d6e', ink: '#2a0d17', light: '#fff7ef' },
  { bg: '#3a86ff', bg2: '#7cf5d5', accent: '#ffd166', ink: '#07152b', light: '#f1f8ff' },
  { bg: '#e8d5ff', bg2: '#7c5cff', accent: '#d9ff5f', ink: '#1a0e2e', light: '#fbf8ff' },
  { bg: '#153b2d', bg2: '#2f9b73', accent: '#ffb86b', ink: '#050f0b', light: '#f3ecd9' },
  { bg: '#f2e8d5', bg2: '#d94f3d', accent: '#1f4b99', ink: '#1c1510', light: '#fffaf0' },
  { bg: '#b8a1ff', bg2: '#ff7a59', accent: '#ffe66d', ink: '#160d2c', light: '#fff9ec' },
  { bg: '#e63946', bg2: '#f4a261', accent: '#f1faee', ink: '#240607', light: '#fff5ea' }
]

export function hashString(input = '') {
  const text = String(input || 'lumen')
  let hash = 2166136261
  for (let i = 0; i < text.length; i += 1) {
    hash ^= text.charCodeAt(i)
    hash = Math.imul(hash, 16777619)
  }
  return hash >>> 0
}

export function monogram(title = '') {
  const text = String(title || 'Lumen').trim()
  if (!text) return 'LM'
  const ascii = /^[\x00-\x7F]+$/.test(text)
  if (ascii) {
    const words = text.split(/\s+/).filter(Boolean)
    if (words.length > 1) {
      return `${words[0][0]}${words[1][0]}`.toUpperCase()
    }
    return text.replace(/[^a-zA-Z0-9]/g, '').slice(0, 2).toUpperCase() || 'LM'
  }
  return Array.from(text).slice(0, 2).join('')
}

function escapeXml(value = '') {
  return String(value)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&apos;')
}

let uidCounter = 0

function truncate(text, max = 18) {
  const arr = Array.from(String(text || ''))
  return arr.length > max ? `${arr.slice(0, max).join('')}…` : arr.join('')
}

export function buildCoverSvg(title = '', seed = '', kind = 'song') {
  const key = String(seed || title || 'lumen')
  const hash = hashString(key)
  let paletteIndex = hash % ART_PALETTES.length
  let style =
    kind === 'artist'
      ? [0, 2, 6, 3][Math.floor(hash / 11) % 4]
      : (Math.floor(hash / 13) + (kind === 'album' ? 2 : 0)) % 7

  // 歌曲封面按 id 做稳定编排：保证相邻歌曲 / 热榜前几名构图与配色不重复。
  // 同一首歌在首页、曲库、播放器、后台（seed 均为 song-{id}）保持完全一致。
  const songSeed = /^song-(\d+)$/.exec(key)
  if (songSeed) {
    const id = Math.max(1, Number(songSeed[1]))
    const styleMap = [1, 3, 4, 5, 0, 2, 6, 3] // type / waves / dots / split / sun / orbit / bloom / waves
    style = styleMap[(id - 1) % styleMap.length]
    paletteIndex = (id * 3 + 1) % ART_PALETTES.length
  }
  const p = ART_PALETTES[paletteIndex]

  const uid = `art${(uidCounter += 1)}`
  const rawMono = monogram(title)
  const isAsciiTitle = /^[\x00-\x7F]+$/.test(String(title || 'Lumen'))
  const mono = escapeXml(rawMono)
  let monoSize = 138
  if (rawMono.length > 2) monoSize = 96
  else if (!isAsciiTitle && rawMono.length >= 2) monoSize = 108
  else if (rawMono.length === 1) monoSize = 144
  const cap = escapeXml(kind === 'artist' ? 'ARTIST' : kind === 'album' ? 'ALBUM' : 'TRACK')
  const sub = escapeXml(truncate(String(title || 'Untitled').toUpperCase(), 20))
  const label = escapeXml(truncate(title || 'Lumen', 24))

  let inner = ''

  if (style === 0) {
    // 落日：明亮大圆 + 底部暗色信息带
    inner = `
      <rect width="300" height="300" fill="url(#${uid}-bg)"/>
      <circle cx="196" cy="108" r="104" fill="none" stroke="${p.ink}" stroke-opacity=".16" stroke-width="1"/>
      <circle cx="196" cy="108" r="86" fill="${p.light}" opacity=".95"/>
      <circle cx="196" cy="108" r="86" fill="url(#${uid}-sun)" opacity=".5"/>
      <g stroke="${p.ink}" stroke-opacity=".35" stroke-width="1.2">
        <line x1="0" y1="206" x2="300" y2="206"/>
        <line x1="0" y1="219" x2="300" y2="219"/>
        <line x1="0" y1="230" x2="300" y2="230"/>
      </g>
      <rect x="0" y="232" width="300" height="68" fill="${p.ink}"/>
      <text x="22" y="40" font-family="'Segoe UI', Arial, sans-serif" font-size="8.5" font-weight="700" letter-spacing="2.4" fill="${p.ink}" opacity=".7">LUMEN / ${cap} / 001</text>
      <text x="20" y="274" font-family="Georgia, 'Times New Roman', serif" font-style="italic" font-weight="700" font-size="60" fill="${p.light}">${mono}</text>
      <text x="278" y="270" text-anchor="end" font-family="'Segoe UI', Arial, sans-serif" font-size="7.5" font-weight="700" letter-spacing="1.8" fill="${p.light}" opacity=".65">33 RPM</text>
    `
  } else if (style === 1) {
    // 字体海报：奶油底 + 超大衬线字母
    const safeMono = escapeXml(monogram(title))
    inner = `
      <rect width="300" height="300" fill="${p.light}"/>
      <rect x="16" y="16" width="268" height="268" fill="none" stroke="${p.ink}" stroke-opacity=".2" stroke-width="1"/>
      <circle cx="236" cy="78" r="54" fill="${p.bg}"/>
      <circle cx="236" cy="78" r="30" fill="${p.accent}" opacity=".85"/>
      <line x1="16" y1="242" x2="284" y2="242" stroke="${p.ink}" stroke-width="1"/>
      <line x1="16" y1="16" x2="90" y2="90" stroke="${p.ink}" stroke-opacity=".22" stroke-width="1"/>
      <text x="150" y="212" text-anchor="middle" font-family="Georgia, 'Times New Roman', serif" font-style="italic" font-weight="700" font-size="${monoSize}" fill="${p.ink}">${safeMono}</text>
      <text x="22" y="42" font-family="'Segoe UI', Arial, sans-serif" font-size="8.5" font-weight="700" letter-spacing="2.2" fill="${p.ink}" opacity=".72">${sub}</text>
      <text x="22" y="262" font-family="'Segoe UI', Arial, sans-serif" font-size="8.5" font-weight="700" letter-spacing="2" fill="${p.ink}" opacity=".7">LUMEN RECORDS · ${cap} 002</text>
    `
  } else if (style === 2) {
    // 轨道：深色底 + 同心圆与卫星
    inner = `
      <rect width="300" height="300" fill="${p.ink}"/>
      <g fill="none" stroke-width="1.4">
        <circle cx="150" cy="136" r="108" stroke="${p.bg}" opacity=".55"/>
        <circle cx="150" cy="136" r="84" stroke="${p.bg}" opacity=".8"/>
        <circle cx="150" cy="136" r="58" stroke="${p.accent}" opacity=".9"/>
      </g>
      <circle cx="150" cy="136" r="34" fill="url(#${uid}-orb)"/>
      <circle cx="242" cy="86" r="10" fill="${p.accent}"/>
      <circle cx="64" cy="192" r="5" fill="${p.light}" opacity=".75"/>
      <circle cx="114" cy="36" r="3" fill="${p.light}" opacity=".5"/>
      <g stroke="${p.light}" stroke-opacity=".22" stroke-width="1">
        <line x1="0" y1="236" x2="300" y2="236"/>
        <line x1="240" y1="20" x2="256" y2="4"/>
        <line x1="256" y1="20" x2="240" y2="4"/>
      </g>
      <text x="22" y="271" font-family="Georgia, 'Times New Roman', serif" font-style="italic" font-weight="700" font-size="58" fill="${p.light}">${mono}</text>
      <text x="278" y="42" text-anchor="end" font-family="'Segoe UI', Arial, sans-serif" font-size="8.5" font-weight="700" letter-spacing="2.2" fill="${p.bg}">LUMEN / ${cap}</text>
      <text x="278" y="272" text-anchor="end" font-family="'Segoe UI', Arial, sans-serif" font-size="8" font-weight="600" letter-spacing="1.6" fill="${p.light}" opacity=".55">IN ORBIT</text>
    `
  } else if (style === 3) {
    // 波浪：流动的色带与圆日
    inner = `
      <rect width="300" height="300" fill="url(#${uid}-bg)"/>
      <circle cx="226" cy="82" r="48" fill="${p.light}" opacity=".92"/>
      <circle cx="226" cy="82" r="68" fill="none" stroke="${p.light}" stroke-opacity=".3" stroke-width="1"/>
      <path d="M0 176 C 52 138 92 214 150 176 S 244 138 300 176 V300 H0 Z" fill="${p.bg2}" opacity=".9"/>
      <path d="M0 208 C 58 174 102 244 164 208 S 250 178 300 208 V300 H0 Z" fill="${p.ink}" opacity=".88"/>
      <path d="M0 246 C 70 218 110 268 180 242 S 260 222 300 242 V300 H0 Z" fill="${p.accent}" opacity=".95"/>
      <path d="M0 176 C 52 138 92 214 150 176 S 244 138 300 176" fill="none" stroke="${p.light}" stroke-opacity=".55" stroke-width="1.4"/>
      <text x="20" y="46" font-family="'Segoe UI', Arial, sans-serif" font-size="8.5" font-weight="700" letter-spacing="2.2" fill="${p.light}" opacity=".85">${cap} · LUMEN SOUND</text>
      <text x="20" y="280" font-family="Georgia, 'Times New Roman', serif" font-style="italic" font-weight="700" font-size="54" fill="${p.light}">${mono}</text>
    `
  } else if (style === 4) {
    // 半调波点：明亮底 + 波点阵列 + 信息胶囊
    let dots = ''
    for (let row = 0; row < 8; row += 1) {
      for (let col = 0; col < 8; col += 1) {
        const cx = 24 + col * 36
        const cy = 24 + row * 36
        const r = 1.6 + ((row + col + (hash % 5)) % 5) * 1.1
        dots += `<circle cx="${cx}" cy="${cy}" r="${r.toFixed(1)}"/>`
      }
    }
    inner = `
      <rect width="300" height="300" fill="${p.light}"/>
      <g fill="${p.ink}" opacity=".62">${dots}</g>
      <circle cx="214" cy="108" r="62" fill="${p.bg}"/>
      <circle cx="214" cy="108" r="62" fill="none" stroke="${p.ink}" stroke-width="1.2"/>
      <circle cx="214" cy="108" r="22" fill="${p.accent}"/>
      <rect x="18" y="216" width="264" height="66" rx="33" fill="${p.ink}"/>
      <text x="150" y="259" text-anchor="middle" font-family="Georgia, 'Times New Roman', serif" font-style="italic" font-weight="700" font-size="42" fill="${p.light}">${mono}</text>
      <text x="22" y="204" font-family="'Segoe UI', Arial, sans-serif" font-size="8.5" font-weight="700" letter-spacing="2.2" fill="${p.ink}" opacity=".7">${sub}</text>
    `
  } else if (style === 5) {
    // 几何切分：对角线 + 旋转方块
    inner = `
      <rect width="300" height="300" fill="${p.light}"/>
      <polygon points="0,300 300,0 300,300" fill="${p.bg2}"/>
      <polygon points="0,0 142,0 0,142" fill="${p.bg}"/>
      <g transform="rotate(11 150 150)">
        <rect x="78" y="78" width="144" height="144" rx="8" fill="${p.ink}"/>
        <rect x="64" y="64" width="144" height="144" rx="8" fill="${p.light}" stroke="${p.ink}" stroke-width="1.2"/>
      </g>
      <text x="136" y="174" text-anchor="middle" font-family="Georgia, 'Times New Roman', serif" font-style="italic" font-weight="700" font-size="${Math.min(monoSize, 86)}" fill="${p.ink}">${mono}</text>
      <text x="20" y="36" font-family="'Segoe UI', Arial, sans-serif" font-size="8.5" font-weight="700" letter-spacing="2.2" fill="${p.light}">LUMEN</text>
      <text x="280" y="278" text-anchor="end" font-family="'Segoe UI', Arial, sans-serif" font-size="8.5" font-weight="700" letter-spacing="2" fill="${p.light}">${cap} / 005</text>
    `
  } else {
    // 绽放：旋转花瓣
    let petals = ''
    const colors = [p.bg, p.bg2, p.accent, p.bg]
    for (let i = 0; i < 8; i += 1) {
      petals += `<ellipse cx="150" cy="150" rx="34" ry="96" fill="${colors[i % colors.length]}" opacity=".88" transform="rotate(${i * 22.5} 150 150)"/>`
    }
    inner = `
      <rect width="300" height="300" fill="${p.ink}"/>
      <g opacity=".95">${petals}</g>
      <circle cx="150" cy="150" r="42" fill="${p.ink}" stroke="${p.light}" stroke-opacity=".25"/>
      <text x="150" y="162" text-anchor="middle" font-family="Georgia, 'Times New Roman', serif" font-style="italic" font-weight="700" font-size="34" fill="${p.light}">${mono}</text>
      <text x="20" y="34" font-family="'Segoe UI', Arial, sans-serif" font-size="8.5" font-weight="700" letter-spacing="2.2" fill="${p.light}" opacity=".8">LUMEN · ${cap}</text>
      <text x="280" y="278" text-anchor="end" font-family="'Segoe UI', Arial, sans-serif" font-size="8" font-weight="700" letter-spacing="1.8" fill="${p.light}" opacity=".7">BLOOM / 006</text>
    `
  }

  return `
    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 300 300" preserveAspectRatio="xMidYMid slice" role="img" aria-label="${label}">
      <defs>
        <linearGradient id="${uid}-bg" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stop-color="${p.bg}"/>
          <stop offset="1" stop-color="${p.bg2}"/>
        </linearGradient>
        <radialGradient id="${uid}-sun" cx=".35" cy=".3" r=".8">
          <stop offset="0" stop-color="#ffffff" stop-opacity=".65"/>
          <stop offset="1" stop-color="${p.accent}" stop-opacity=".15"/>
        </radialGradient>
        <radialGradient id="${uid}-orb" cx=".35" cy=".3" r=".8">
          <stop offset="0" stop-color="${p.light}"/>
          <stop offset=".55" stop-color="${p.accent}"/>
          <stop offset="1" stop-color="${p.bg}"/>
        </radialGradient>
      </defs>
      ${inner}
    </svg>
  `.trim()
}
