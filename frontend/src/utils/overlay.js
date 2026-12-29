// 弹窗 / 确认框的全局层级栈：
// 1. 只有最上层弹窗响应 Escape；
// 2. 任意弹窗打开时锁定页面滚动，全部关闭后才恢复。
const stack = []
let seq = 0

export function pushOverlay() {
  const id = ++seq
  stack.push(id)
  document.body.style.overflow = 'hidden'
  return id
}

export function removeOverlay(id) {
  const index = stack.indexOf(id)
  if (index >= 0) stack.splice(index, 1)
  if (!stack.length) document.body.style.overflow = ''
}

export function isTopOverlay(id) {
  return !!id && stack[stack.length - 1] === id
}
