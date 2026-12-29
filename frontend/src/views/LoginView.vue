<template>
  <div class="auth-page">
    <router-link to="/" class="auth-back">
      <Icon name="chevron-left" :size="15" />
      返回首页
    </router-link>
    <ModeToggle class="auth-mode" />

    <div class="auth-shell">
      <!-- 左侧品牌视觉 -->
      <section class="auth-visual">
        <div class="visual-top">
          <BrandMark />
          <span class="visual-edition">MEMBER EDITION · 2026</span>
        </div>

        <div class="visual-copy">
          <span class="eyebrow light"><i></i> WELCOME TO LUMEN</span>
          <h1>把夜晚，<br />调成<span class="serif">你的频率。</span></h1>
          <p>收藏心动的旋律，创建只属于你的歌单，为每一首歌评分、写下感受，让每一次聆听都留下痕迹。</p>
        </div>

        <div class="visual-deck">
          <div class="deck-vinyl" aria-hidden="true"></div>
          <div class="deck-art">
            <CoverArt title="Lumen After Dark" seed="lumen-auth-deck" kind="album" :radius="16" />
          </div>
          <div class="deck-info">
            <small>NOW PLAYING · LUMEN RADIO</small>
            <strong>Lumen After Dark</strong>
            <span>Night Session · 24 Tracks</span>
            <div class="deck-wave" aria-hidden="true">
              <i v-for="n in 28" :key="n" :style="{ animationDelay: `${(n % 7) * 0.12}s`, height: `${18 + ((n * 13) % 26)}px` }"></i>
            </div>
          </div>
        </div>

        <span class="visual-number serif" aria-hidden="true">02 <i>/ 04</i></span>
        <span class="visual-glow" aria-hidden="true"></span>
      </section>

      <!-- 右侧表单 -->
      <section class="auth-panel">
        <div class="auth-card">
          <button v-if="activeTab === 'reset'" type="button" class="reset-back" @click="backToLogin">
            <Icon name="arrow-left" :size="15" />
            返回登录
          </button>
          <div v-else class="auth-tabs" role="tablist">
            <button
              type="button"
              role="tab"
              :aria-selected="activeTab === 'login'"
              :class="{ 'is-active': activeTab === 'login' }"
              @click="switchTab('login')"
            >
              登录
              <small>SIGN IN</small>
            </button>
            <button
              type="button"
              role="tab"
              :aria-selected="activeTab === 'register'"
              :class="{ 'is-active': activeTab === 'register' }"
              @click="switchTab('register')"
            >
              注册
              <small>JOIN US</small>
            </button>
          </div>

          <Transition name="fade" mode="out-in">
            <!-- 登录 -->
            <form v-if="activeTab === 'login'" key="login" class="auth-form" novalidate @submit.prevent="submitLogin">
              <div class="form-heading">
                <h2>欢迎回来</h2>
                <p>登录后继续你的聆听旅程。</p>
              </div>

              <label class="form-field">
                <span>用户名</span>
                <div class="input-wrap" :class="{ 'has-error': errors.loginUsername }">
                  <Icon name="user" :size="18" />
                  <input
                    v-model="loginForm.username"
                    class="form-control"
                    type="text"
                    placeholder="请输入用户名"
                    autocomplete="username"
                    @input="errors.loginUsername = ''"
                  />
                </div>
                <em v-if="errors.loginUsername" class="form-error">{{ errors.loginUsername }}</em>
              </label>

              <label class="form-field">
                <div class="field-label-row">
                  <span>密码</span>
                  <button type="button" class="text-link forgot-link" @click="enterReset">忘记密码？</button>
                </div>
                <div class="input-wrap" :class="{ 'has-error': errors.loginPassword }">
                  <Icon name="lock" :size="18" />
                  <input
                    v-model="loginForm.password"
                    class="form-control"
                    :type="showLoginPassword ? 'text' : 'password'"
                    placeholder="请输入密码"
                    autocomplete="current-password"
                    @input="errors.loginPassword = ''"
                  />
                  <button
                    type="button"
                    class="input-eye"
                    :aria-label="showLoginPassword ? '隐藏密码' : '显示密码'"
                    @click="showLoginPassword = !showLoginPassword"
                  >
                    <Icon :name="showLoginPassword ? 'eye-off' : 'eye'" :size="17" />
                  </button>
                </div>
                <em v-if="errors.loginPassword" class="form-error">{{ errors.loginPassword }}</em>
              </label>

              <div class="form-field">
                <span>验证码</span>
                <div class="captcha-row">
                  <div class="input-wrap" :class="{ 'has-error': errors.loginCaptcha }">
                    <Icon name="lock" :size="18" />
                    <input
                      v-model="loginForm.captchaCode"
                      class="form-control"
                      type="text"
                      maxlength="8"
                      placeholder="请输入右侧验证码"
                      autocomplete="off"
                      @input="errors.loginCaptcha = ''"
                    />
                  </div>
                  <button
                    type="button"
                    class="captcha-box"
                    :disabled="captchaLoading"
                    aria-label="点击刷新验证码"
                    title="看不清？点击换一张"
                    @click="fetchCaptcha"
                  >
                    <img v-if="captchaImage" :src="captchaImage" alt="图形验证码" />
                    <span v-else>{{ captchaLoading ? '加载中…' : '点击获取' }}</span>
                  </button>
                </div>
                <em v-if="errors.loginCaptcha" class="form-error">{{ errors.loginCaptcha }}</em>
              </div>

              <button type="submit" class="btn btn-primary btn-block auth-submit" :disabled="loginLoading">
                <span v-if="loginLoading" class="spinner"></span>
                {{ loginLoading ? '正在登录…' : '进入 LUMEN' }}
                <Icon v-if="!loginLoading" name="arrow-right" :size="17" />
              </button>

              <div class="guest-divider"><span>或</span></div>

              <button
                type="button"
                class="btn btn-ghost btn-block guest-btn"
                :disabled="guestLoading"
                @click="submitGuest"
              >
                <span v-if="guestLoading" class="spinner"></span>
                <Icon v-else name="headphones" :size="17" />
                {{ guestLoading ? '正在进入游客模式…' : '游客登录 · 先逛逛' }}
              </button>
              <p class="guest-note">游客仅可浏览歌曲、查看歌词与评论并试听；收藏、歌单、评分、评论、下载等功能需登录正式账号。</p>

              <p class="switch-tip">
                还没有账号？
                <button type="button" class="text-link" @click="switchTab('register')">立即注册</button>
              </p>
            </form>

            <!-- 忘记密码 -->
            <form v-else-if="activeTab === 'reset'" key="reset" class="auth-form" novalidate @submit.prevent="submitReset">
              <div class="form-heading">
                <h2>找回密码</h2>
                <p v-if="resetStep === 1">输入用户名与图形验证码，获取 6 位数字重置码。</p>
                <p v-else>输入重置码并设置新密码，完成后即可重新登录。</p>
              </div>

              <template v-if="resetStep === 1">
                <label class="form-field">
                  <span>用户名</span>
                  <div class="input-wrap" :class="{ 'has-error': errors.resetUsername }">
                    <Icon name="user" :size="18" />
                    <input
                      v-model="resetForm.username"
                      class="form-control"
                      type="text"
                      placeholder="请输入要找回的账号用户名"
                      autocomplete="username"
                      @input="errors.resetUsername = ''"
                    />
                  </div>
                  <em v-if="errors.resetUsername" class="form-error">{{ errors.resetUsername }}</em>
                </label>

                <div class="form-field">
                  <span>验证码</span>
                  <div class="captcha-row">
                    <div class="input-wrap" :class="{ 'has-error': errors.resetCaptcha }">
                      <Icon name="lock" :size="18" />
                      <input
                        v-model="resetForm.captchaCode"
                        class="form-control"
                        type="text"
                        maxlength="8"
                        placeholder="请输入右侧验证码"
                        autocomplete="off"
                        @input="errors.resetCaptcha = ''"
                      />
                    </div>
                    <button
                      type="button"
                      class="captcha-box"
                      :disabled="captchaLoading"
                      aria-label="点击刷新验证码"
                      title="看不清？点击换一张"
                      @click="fetchCaptcha"
                    >
                      <img v-if="captchaImage" :src="captchaImage" alt="图形验证码" />
                      <span v-else>{{ captchaLoading ? '加载中…' : '点击获取' }}</span>
                    </button>
                  </div>
                  <em v-if="errors.resetCaptcha" class="form-error">{{ errors.resetCaptcha }}</em>
                </div>

                <button type="submit" class="btn btn-primary btn-block auth-submit" :disabled="resetCodeLoading">
                  <span v-if="resetCodeLoading" class="spinner"></span>
                  {{ resetCodeLoading ? '正在获取重置码…' : '获取重置码' }}
                  <Icon v-if="!resetCodeLoading" name="arrow-right" :size="17" />
                </button>
              </template>

              <template v-else>
                <div v-if="resetResult" class="reset-code-card">
                  <div class="reset-code-copy">
                    <small>DEMO MODE · 演示模式</small>
                    <strong class="reset-code-value">{{ resetResult.demoCode }}</strong>
                    <span>演示项目未接入邮件服务，重置码直接显示{{ resetResult.maskedEmail ? `（已“发送”至 ${resetResult.maskedEmail}）` : '' }}，{{ Math.floor(resetResult.expireSeconds / 60) }} 分钟内有效</span>
                  </div>
                  <button type="button" class="btn btn-ghost btn-sm" @click="fillResetCode">
                    一键填入
                    <Icon name="arrow-right" :size="14" />
                  </button>
                </div>

                <label class="form-field">
                  <span>重置码</span>
                  <div class="input-wrap" :class="{ 'has-error': errors.resetCode }">
                    <Icon name="lock" :size="18" />
                    <input
                      v-model="resetForm.code"
                      class="form-control"
                      type="text"
                      maxlength="6"
                      placeholder="6 位数字重置码"
                      autocomplete="one-time-code"
                      inputmode="numeric"
                      @input="errors.resetCode = ''"
                    />
                  </div>
                  <em v-if="errors.resetCode" class="form-error">{{ errors.resetCode }}</em>
                </label>

                <label class="form-field">
                  <span>新密码</span>
                  <div class="input-wrap" :class="{ 'has-error': errors.resetPassword }">
                    <Icon name="lock" :size="18" />
                    <input
                      v-model="resetForm.newPassword"
                      class="form-control"
                      :type="showResetPassword ? 'text' : 'password'"
                      placeholder="6-50 个字符"
                      autocomplete="new-password"
                      @input="errors.resetPassword = ''"
                    />
                    <button
                      type="button"
                      class="input-eye"
                      :aria-label="showResetPassword ? '隐藏密码' : '显示密码'"
                      @click="showResetPassword = !showResetPassword"
                    >
                      <Icon :name="showResetPassword ? 'eye-off' : 'eye'" :size="17" />
                    </button>
                  </div>
                  <em v-if="errors.resetPassword" class="form-error">{{ errors.resetPassword }}</em>
                </label>

                <label class="form-field">
                  <span>确认新密码</span>
                  <div class="input-wrap" :class="{ 'has-error': errors.resetConfirm }">
                    <Icon name="lock" :size="18" />
                    <input
                      v-model="resetForm.confirmPassword"
                      class="form-control"
                      :type="showResetPassword ? 'text' : 'password'"
                      placeholder="请再次输入新密码"
                      autocomplete="new-password"
                      @input="errors.resetConfirm = ''"
                    />
                  </div>
                  <em v-if="errors.resetConfirm" class="form-error">{{ errors.resetConfirm }}</em>
                </label>

                <button type="submit" class="btn btn-primary btn-block auth-submit" :disabled="resetLoading">
                  <span v-if="resetLoading" class="spinner"></span>
                  {{ resetLoading ? '正在重置密码…' : '重置密码' }}
                  <Icon v-if="!resetLoading" name="arrow-right" :size="17" />
                </button>

                <p class="switch-tip">
                  重置码失效了？
                  <button type="button" class="text-link" @click="restartReset">重新获取</button>
                </p>
              </template>
            </form>

            <!-- 注册 -->
            <form v-else key="register" class="auth-form" novalidate @submit.prevent="submitRegister">
              <div class="form-heading">
                <h2>创建你的频率</h2>
                <p>注册完成后填写验证码登录，立即开启私人音乐档案。</p>
              </div>

              <div class="register-row">
                <label class="form-field">
                  <span>用户名<em>*</em></span>
                  <div class="input-wrap" :class="{ 'has-error': errors.regUsername }">
                    <Icon name="user" :size="18" />
                    <input
                      v-model="registerForm.username"
                      class="form-control"
                      type="text"
                      placeholder="3-50 个字符"
                      autocomplete="username"
                      @input="errors.regUsername = ''"
                    />
                  </div>
                  <em v-if="errors.regUsername" class="form-error">{{ errors.regUsername }}</em>
                </label>

                <label class="form-field">
                  <span>昵称</span>
                  <div class="input-wrap">
                    <Icon name="edit" :size="17" />
                    <input
                      v-model="registerForm.nickname"
                      class="form-control"
                      type="text"
                      maxlength="50"
                      placeholder="选填，默认使用用户名"
                      autocomplete="nickname"
                    />
                  </div>
                </label>
              </div>

              <div class="register-row">
                <label class="form-field">
                  <span>密码<em>*</em></span>
                  <div class="input-wrap" :class="{ 'has-error': errors.regPassword }">
                    <Icon name="lock" :size="18" />
                    <input
                      v-model="registerForm.password"
                      class="form-control"
                      :type="showRegPassword ? 'text' : 'password'"
                      placeholder="6-50 个字符"
                      autocomplete="new-password"
                      @input="errors.regPassword = ''"
                    />
                    <button
                      type="button"
                      class="input-eye"
                      :aria-label="showRegPassword ? '隐藏密码' : '显示密码'"
                      @click="showRegPassword = !showRegPassword"
                    >
                      <Icon :name="showRegPassword ? 'eye-off' : 'eye'" :size="17" />
                    </button>
                  </div>
                  <em v-if="errors.regPassword" class="form-error">{{ errors.regPassword }}</em>
                </label>

                <label class="form-field">
                  <span>确认密码<em>*</em></span>
                  <div class="input-wrap" :class="{ 'has-error': errors.regConfirm }">
                    <Icon name="lock" :size="18" />
                    <input
                      v-model="registerForm.confirmPassword"
                      class="form-control"
                      :type="showRegPassword ? 'text' : 'password'"
                      placeholder="请再次输入密码"
                      autocomplete="new-password"
                      @input="errors.regConfirm = ''"
                    />
                  </div>
                  <em v-if="errors.regConfirm" class="form-error">{{ errors.regConfirm }}</em>
                </label>
              </div>

              <button type="submit" class="btn btn-primary btn-block auth-submit" :disabled="registerLoading">
                <span v-if="registerLoading" class="spinner"></span>
                {{ registerLoading ? '正在创建账号…' : '创建账号' }}
                <Icon v-if="!registerLoading" name="arrow-right" :size="17" />
              </button>

              <p class="switch-tip">
                已有账号？
                <button type="button" class="text-link" @click="switchTab('login')">直接登录</button>
              </p>
            </form>
          </Transition>

          <!-- 演示账号 -->
          <div class="demo-card">
            <div class="demo-copy">
              <small>DEMO ACCESS · 管理员演示</small>
              <strong>admin <i>/</i> admin123</strong>
            </div>
            <button type="button" class="btn btn-ghost btn-sm" @click="fillAdmin">
              一键填入
              <Icon name="arrow-right" :size="14" />
            </button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { authApi } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'
import { useFavoriteStore } from '@/stores/favorite'
import { useUiStore } from '@/stores/ui'
import BrandMark from '../components/BrandMark.vue'
import CoverArt from '../components/CoverArt.vue'
import Icon from '../components/Icon.vue'
import ModeToggle from '../components/ModeToggle.vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const favoriteStore = useFavoriteStore()
const ui = useUiStore()

const activeTab = ref(route.query.tab === 'register' ? 'register' : 'login')
const loginLoading = ref(false)
const guestLoading = ref(false)
const registerLoading = ref(false)
const showLoginPassword = ref(false)
const showRegPassword = ref(false)

const loginForm = reactive({ username: '', password: '', captchaCode: '' })
const registerForm = reactive({ username: '', nickname: '', password: '', confirmPassword: '' })
const resetForm = reactive({ username: '', captchaCode: '', code: '', newPassword: '', confirmPassword: '' })
const errors = reactive({
  loginUsername: '',
  loginPassword: '',
  loginCaptcha: '',
  regUsername: '',
  regPassword: '',
  regConfirm: '',
  resetUsername: '',
  resetCaptcha: '',
  resetCode: '',
  resetPassword: '',
  resetConfirm: ''
})
const captchaId = ref('')
const captchaLoading = ref(false)
const captchaImage = ref('')

const resetStep = ref(1)
const resetCodeLoading = ref(false)
const resetLoading = ref(false)
const resetResult = ref(null)
const showResetPassword = ref(false)

async function fetchCaptcha() {
  captchaLoading.value = true
  try {
    const data = await authApi.captcha()
    captchaId.value = data?.captchaId || ''
    loginForm.captchaCode = ''
    resetForm.captchaCode = ''
    captchaImage.value = data?.image || ''
    errors.loginCaptcha = ''
    errors.resetCaptcha = ''
  } catch (e) {
    captchaId.value = ''
    captchaImage.value = ''
  } finally {
    captchaLoading.value = false
  }
}

onMounted(() => {
  fetchCaptcha()
})

watch(
  () => route.query.tab,
  (tab) => {
    activeTab.value = tab === 'register' ? 'register' : 'login'
  }
)

function switchTab(tab) {
  activeTab.value = tab
  router.replace({ path: '/login', query: { ...route.query, tab: tab === 'register' ? 'register' : undefined } })
}

function safeRedirect() {
  const raw = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
  if (!raw.startsWith('/') || raw.startsWith('//')) return '/'
  return raw
}

function fillAdmin() {
  activeTab.value = 'login'
  errors.loginUsername = ''
  errors.loginPassword = ''
  loginForm.username = 'admin'
  loginForm.password = 'admin123'
  ui.info('已填入演示管理员账号，点击「进入 LUMEN」即可登录')
}

function validateLogin() {
  errors.loginUsername = loginForm.username.trim() ? '' : '请输入用户名'
  errors.loginPassword = loginForm.password ? '' : '请输入密码'
  errors.loginCaptcha = loginForm.captchaCode.trim() ? '' : '请输入验证码'
  return !errors.loginUsername && !errors.loginPassword && !errors.loginCaptcha
}

async function submitLogin() {
  if (!validateLogin() || loginLoading.value) return
  loginLoading.value = true
  try {
    await auth.login({
      username: loginForm.username.trim(),
      password: loginForm.password,
      captchaId: captchaId.value,
      captchaCode: loginForm.captchaCode.trim()
    })
    await favoriteStore.load().catch(() => {})
    ui.success(`欢迎回来，${auth.displayName}`)
    router.replace(safeRedirect())
  } catch (e) {
    // 拦截器已提示；验证码一次性使用，失败后刷新
    fetchCaptcha()
  } finally {
    loginLoading.value = false
  }
}

async function submitGuest() {
  if (guestLoading.value) return
  guestLoading.value = true
  try {
    // 一键游客登录：无需账号密码与验证码，后端返回内置游客账号（GUEST）的令牌
    await auth.guestLogin()
    favoriteStore.reset()
    ui.success('已进入游客模式，可浏览与试听')
    router.replace(safeRedirect())
  } catch (e) {
    // 拦截器已提示
  } finally {
    guestLoading.value = false
  }
}

function validateRegister() {
  const username = registerForm.username.trim()
  errors.regUsername = ''
  errors.regPassword = ''
  errors.regConfirm = ''
  if (!username) {
    errors.regUsername = '请输入用户名'
  } else if (username.length < 3 || username.length > 50) {
    errors.regUsername = '用户名长度需要在 3 到 50 个字符之间'
  }
  if (!registerForm.password) {
    errors.regPassword = '请输入密码'
  } else if (registerForm.password.length < 6 || registerForm.password.length > 50) {
    errors.regPassword = '密码长度需要在 6 到 50 个字符之间'
  }
  if (!registerForm.confirmPassword) {
    errors.regConfirm = '请再次输入密码'
  } else if (registerForm.confirmPassword !== registerForm.password) {
    errors.regConfirm = '两次输入的密码不一致'
  }
  return !errors.regUsername && !errors.regPassword && !errors.regConfirm
}

async function submitRegister() {
  if (!validateRegister() || registerLoading.value) return
  registerLoading.value = true
  const username = registerForm.username.trim()
  const password = registerForm.password
  try {
    await auth.register({
      username,
      nickname: registerForm.nickname.trim(),
      password
    })
    // 登录接口要求图形验证码：注册成功后切回登录页，带入账号密码并刷新验证码
    loginForm.username = username
    loginForm.password = password
    registerForm.username = ''
    registerForm.nickname = ''
    registerForm.password = ''
    registerForm.confirmPassword = ''
    switchTab('login')
    await fetchCaptcha()
    ui.info('注册成功，请填写验证码后登录')
  } catch (e) {
    // 拦截器已提示
  } finally {
    registerLoading.value = false
  }
}

// ===== 忘记密码 =====
function enterReset() {
  activeTab.value = 'reset'
  resetStep.value = 1
  resetResult.value = null
  resetForm.captchaCode = ''
  resetForm.code = ''
  resetForm.newPassword = ''
  resetForm.confirmPassword = ''
  errors.resetUsername = ''
  errors.resetCaptcha = ''
  errors.resetCode = ''
  errors.resetPassword = ''
  errors.resetConfirm = ''
  fetchCaptcha()
}

function backToLogin() {
  switchTab('login')
}

function restartReset() {
  resetStep.value = 1
  resetResult.value = null
  resetForm.code = ''
  resetForm.newPassword = ''
  resetForm.confirmPassword = ''
  fetchCaptcha()
}

function fillResetCode() {
  if (resetResult.value?.demoCode) {
    resetForm.code = resetResult.value.demoCode
  }
}

function validateResetStep1() {
  errors.resetUsername = resetForm.username.trim() ? '' : '请输入用户名'
  errors.resetCaptcha = resetForm.captchaCode.trim() ? '' : '请输入验证码'
  return !errors.resetUsername && !errors.resetCaptcha
}

function validateResetStep2() {
  errors.resetCode = /^\d{6}$/.test(resetForm.code.trim()) ? '' : '请输入 6 位数字重置码'
  if (!resetForm.newPassword) {
    errors.resetPassword = '请输入新密码'
  } else if (resetForm.newPassword.length < 6 || resetForm.newPassword.length > 50) {
    errors.resetPassword = '密码长度需要在 6 到 50 个字符之间'
  } else {
    errors.resetPassword = ''
  }
  if (!resetForm.confirmPassword) {
    errors.resetConfirm = '请再次输入新密码'
  } else if (resetForm.confirmPassword !== resetForm.newPassword) {
    errors.resetConfirm = '两次输入的密码不一致'
  } else {
    errors.resetConfirm = ''
  }
  return !errors.resetCode && !errors.resetPassword && !errors.resetConfirm
}

async function submitReset() {
  if (resetStep.value === 1) {
    if (!validateResetStep1() || resetCodeLoading.value) return
    resetCodeLoading.value = true
    try {
      const data = await authApi.sendResetCode({
        username: resetForm.username.trim(),
        captchaId: captchaId.value,
        captchaCode: resetForm.captchaCode.trim()
      })
      resetResult.value = data
      resetStep.value = 2
      ui.info('重置码已生成，请查收')
    } catch (e) {
      // 图形验证码一次性使用，失败后刷新
      fetchCaptcha()
    } finally {
      resetCodeLoading.value = false
    }
    return
  }

  if (!validateResetStep2() || resetLoading.value) return
  resetLoading.value = true
  try {
    const username = resetForm.username.trim()
    await authApi.resetPassword({
      username,
      code: resetForm.code.trim(),
      newPassword: resetForm.newPassword
    })
    // 重置成功：切回登录页，带入用户名，清空重置表单
    loginForm.username = username
    loginForm.password = ''
    resetForm.username = ''
    resetForm.code = ''
    resetForm.newPassword = ''
    resetForm.confirmPassword = ''
    resetStep.value = 1
    resetResult.value = null
    switchTab('login')
    await fetchCaptcha()
    ui.success('密码重置成功，请使用新密码登录')
  } catch (e) {
    // 拦截器已提示；重置码错误可留在当前页继续尝试
  } finally {
    resetLoading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 64px 24px 36px;
  background:
    radial-gradient(700px 500px at 10% 8%, rgba(217, 255, 95, 0.08), transparent 64%),
    radial-gradient(720px 520px at 92% 92%, rgba(255, 112, 67, 0.09), transparent 64%),
    var(--bg);
  overflow: hidden;
}

.auth-back {
  position: absolute;
  top: 26px;
  left: 32px;
  z-index: 5;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--muted);
  font-size: 12.5px;
  font-weight: 600;
  text-decoration: none;
  transition: color 0.2s ease;
}

.auth-back:hover {
  color: var(--accent);
}

.auth-mode {
  position: absolute;
  top: 20px;
  right: 32px;
  z-index: 5;
}

@media (max-width: 980px) {
  .auth-mode {
    top: 16px;
    right: 18px;
  }
}

.auth-shell {
  width: min(1180px, 100%);
  min-height: 720px;
  display: grid;
  grid-template-columns: 1.04fr 0.96fr;
  border-radius: 32px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: var(--surface);
  box-shadow: 0 50px 120px rgba(0, 0, 0, 0.55);
}

/* ---------- 左侧视觉 ---------- */
.auth-visual {
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  padding: 38px 42px 34px;
  background:
    radial-gradient(circle at 82% 12%, rgba(217, 255, 95, 0.2), transparent 38%),
    radial-gradient(circle at 0% 86%, rgba(255, 112, 67, 0.17), transparent 40%),
    linear-gradient(155deg, #171b24 0%, #0d0f14 56%, #141b12 100%);
}

.visual-glow {
  position: absolute;
  right: -110px;
  top: 130px;
  width: 420px;
  height: 420px;
  border-radius: 50%;
  border: 58px solid rgba(255, 255, 255, 0.032);
  box-shadow: 0 0 0 46px rgba(255, 255, 255, 0.02), 0 0 0 96px rgba(255, 255, 255, 0.014);
  pointer-events: none;
}

.visual-top {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.visual-edition {
  font-size: 8.5px;
  font-weight: 750;
  letter-spacing: 0.17em;
  color: rgba(243, 240, 232, 0.36);
  white-space: nowrap;
}

.visual-copy {
  position: relative;
  z-index: 2;
  margin-top: clamp(42px, 6vh, 66px);
}

.visual-copy h1 {
  margin-top: 20px;
  font-size: clamp(42px, 4.5vw, 62px);
  line-height: 1.08;
  letter-spacing: -0.045em;
  font-weight: 800;
}

.visual-copy h1 .serif {
  color: var(--lime);
  font-weight: 500;
  font-size: 1.04em;
}

.visual-copy p {
  margin-top: 20px;
  max-width: 400px;
  font-size: 13.5px;
  line-height: 1.85;
  color: var(--muted);
}

.visual-deck {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  gap: 18px;
  margin-top: auto;
  padding: 15px 18px 15px 15px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.055);
  border: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(18px);
}

.deck-vinyl {
  position: absolute;
  left: 104px;
  top: 50%;
  width: 78px;
  height: 78px;
  margin-top: -39px;
  border-radius: 50%;
  background: repeating-radial-gradient(circle at 50% 50%, #0c0e12 0 1.5px, #1a1d24 1.5px 3px);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.4);
  z-index: 0;
}

.deck-art {
  position: relative;
  z-index: 1;
  width: 88px;
  height: 88px;
  flex-shrink: 0;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 14px 28px rgba(0, 0, 0, 0.42);
}

.deck-info {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
  flex: 1;
}

.deck-info small {
  font-size: 8px;
  font-weight: 750;
  letter-spacing: 0.16em;
  color: var(--lime);
}

.deck-info strong {
  margin-top: 2px;
  font-size: 15px;
  font-weight: 650;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.deck-info span {
  font-size: 11.5px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.deck-wave {
  display: flex;
  align-items: flex-end;
  gap: 3px;
  height: 42px;
  margin-top: 6px;
  overflow: hidden;
}

.deck-wave i {
  display: block;
  width: 2.5px;
  border-radius: 999px;
  background: linear-gradient(180deg, var(--lime), rgba(217, 255, 95, 0.25));
  transform-origin: bottom;
  animation: wave-dance 1.1s ease-in-out infinite alternate;
}

@keyframes wave-dance {
  0% {
    transform: scaleY(0.35);
    opacity: 0.5;
  }
  100% {
    transform: scaleY(1);
    opacity: 1;
  }
}

.visual-number {
  position: absolute;
  right: 40px;
  bottom: 32px;
  z-index: 2;
  font-size: 30px;
  color: rgba(243, 240, 232, 0.32);
}

.visual-number i {
  font-style: normal;
  font-size: 14px;
  color: rgba(243, 240, 232, 0.2);
}

/* ---------- 右侧表单 ---------- */
.auth-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 36px 44px;
  background: #14161d;
}

.auth-card {
  width: 100%;
  max-width: 390px;
}

.auth-tabs {
  display: flex;
  gap: 28px;
  border-bottom: 1px solid var(--line);
}

.auth-tabs button {
  position: relative;
  display: flex;
  align-items: baseline;
  gap: 7px;
  padding: 0 0 14px;
  border: 0;
  background: transparent;
  color: var(--muted);
  font-family: inherit;
  font-size: 16px;
  font-weight: 650;
  cursor: pointer;
  transition: color 0.2s ease;
}

.auth-tabs button small {
  font-size: 8px;
  font-weight: 750;
  letter-spacing: 0.13em;
  opacity: 0.55;
}

.auth-tabs button::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  border-radius: 2px;
  background: var(--lime);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.3s var(--ease);
}

.auth-tabs button.is-active {
  color: var(--text);
}

.auth-tabs button.is-active::after {
  transform: scaleX(1);
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-top: 26px;
}

.form-heading h2 {
  font-size: 27px;
  font-weight: 780;
  letter-spacing: -0.03em;
}

.form-heading p {
  margin-top: 6px;
  font-size: 12.5px;
  color: var(--muted);
}

.form-field > span {
  display: inline-flex;
  align-items: center;
}

.form-field > .form-error {
  font-style: normal;
}

.input-wrap {
  position: relative;
  display: flex;
  align-items: center;
}

.input-wrap > .ui-icon {
  position: absolute;
  left: 15px;
  color: var(--dim);
  pointer-events: none;
  transition: color 0.2s ease;
}

.input-wrap:focus-within > .ui-icon {
  color: var(--lime);
}

.input-wrap .form-control {
  height: 50px;
  padding-left: 43px;
  padding-right: 43px;
  border-radius: 14px;
  font-size: 13.5px;
}

.input-wrap.has-error .form-control {
  border-color: rgba(255, 112, 67, 0.62);
}

.input-eye {
  position: absolute;
  right: 8px;
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: transparent;
  color: var(--muted);
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease;
}

.input-eye:hover {
  color: var(--text);
  background: rgba(255, 255, 255, 0.07);
}

.captcha-row {
  display: flex;
  align-items: stretch;
  gap: 10px;
}

.captcha-row .input-wrap {
  flex: 1;
  min-width: 0;
}

.captcha-box {
  width: 132px;
  height: 50px;
  flex-shrink: 0;
  display: grid;
  place-items: center;
  overflow: hidden;
  padding: 0;
  border: 1px solid var(--line-strong);
  border-radius: 14px;
  background: var(--surface-2);
  color: var(--muted);
  font-family: inherit;
  font-size: 12px;
  cursor: pointer;
  transition: border-color 0.2s ease, color 0.2s ease;
}

.captcha-box:hover:not(:disabled) {
  border-color: var(--lime);
  color: var(--text);
}

.captcha-box:disabled {
  cursor: wait;
  opacity: 0.7;
}

.captcha-box img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.register-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.register-row .input-wrap > .ui-icon {
  left: 12px;
}

.register-row .input-wrap .form-control {
  padding-left: 36px;
  padding-right: 12px;
  font-size: 12.5px;
}

.register-row .input-wrap .form-control:has(+ .input-eye) {
  padding-right: 38px;
}

.register-row .input-eye {
  right: 4px;
  width: 30px;
  height: 30px;
}

.auth-submit {
  height: 52px;
  margin-top: 6px;
  font-size: 14.5px;
}

.guest-divider {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--dim);
  font-size: 11px;
  letter-spacing: 0.08em;
}

.guest-divider::before,
.guest-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--line);
}

.guest-btn {
  height: 46px;
  font-size: 13.5px;
}

.guest-note {
  margin-top: -4px;
  text-align: center;
  font-size: 11.5px;
  line-height: 1.65;
  color: var(--dim);
}

.switch-tip {
  text-align: center;
  font-size: 12.5px;
  color: var(--muted);
}

.text-link {
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--lime);
  font-family: inherit;
  font-size: inherit;
  font-weight: 650;
  cursor: pointer;
}

.text-link:hover {
  text-decoration: underline;
  text-underline-offset: 3px;
}

.field-label-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  width: 100%;
}

.forgot-link {
  font-size: 11.5px;
  font-weight: 600;
}

.reset-back {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--muted);
  font-family: inherit;
  font-size: 13px;
  font-weight: 650;
  cursor: pointer;
  transition: color 0.2s ease;
}

.reset-back:hover {
  color: var(--accent);
}

.reset-code-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 13px 14px 13px 16px;
  border-radius: 16px;
  border: 1px dashed rgba(217, 255, 95, 0.32);
  background: rgba(217, 255, 95, 0.06);
}

.reset-code-copy {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.reset-code-copy small {
  font-size: 8.5px;
  font-weight: 750;
  letter-spacing: 0.13em;
  color: var(--dim);
}

.reset-code-value {
  font-size: 21px;
  font-weight: 800;
  letter-spacing: 0.3em;
  color: var(--lime);
}

.reset-code-copy span {
  font-size: 10.5px;
  line-height: 1.6;
  color: var(--muted);
}

.reset-code-card .btn {
  flex-shrink: 0;
  height: 34px;
  padding: 0 13px;
}

@media (max-width: 560px) {
  .reset-code-card {
    flex-direction: column;
    align-items: stretch;
  }
}

.demo-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 24px;
  padding: 13px 14px 13px 16px;
  border-radius: 16px;
  border: 1px dashed rgba(244, 241, 232, 0.18);
  background: rgba(255, 255, 255, 0.025);
}

.demo-copy {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.demo-copy small {
  font-size: 8.5px;
  font-weight: 750;
  letter-spacing: 0.13em;
  color: var(--dim);
}

.demo-copy strong {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-soft);
  letter-spacing: 0.02em;
  white-space: nowrap;
}

.demo-copy strong i {
  font-style: normal;
  margin: 0 3px;
  color: var(--lime);
}

.demo-card .btn {
  flex-shrink: 0;
  height: 34px;
  padding: 0 13px;
}

@media (max-width: 980px) {
  .auth-page {
    padding: 64px 18px 32px;
  }

  .auth-shell {
    grid-template-columns: 1fr;
    max-width: 560px;
    min-height: 0;
  }

  .auth-visual {
    padding: 26px 28px 28px;
  }

  .visual-edition,
  .visual-number,
  .visual-glow,
  .visual-deck {
    display: none;
  }

  .visual-copy {
    margin-top: 26px;
  }

  .visual-copy h1 {
    margin-top: 14px;
    font-size: clamp(32px, 6vw, 42px);
  }

  .visual-copy p {
    display: none;
  }

  .auth-panel {
    padding: 28px;
  }

  .auth-card {
    max-width: 100%;
  }
}

@media (max-width: 560px) {
  .auth-page {
    align-items: flex-start;
    padding: 58px 12px 24px;
  }

  .auth-back {
    top: 20px;
    left: 20px;
  }

  .auth-shell {
    border-radius: 26px;
  }

  .auth-visual {
    padding: 22px 20px 22px;
  }

  .visual-copy h1 {
    font-size: 30px;
  }

  .auth-panel {
    padding: 24px 20px 26px;
  }

  .auth-tabs {
    gap: 22px;
  }

  .register-row {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .register-row .input-wrap .form-control {
    font-size: 13px;
    padding-left: 40px;
  }

  .register-row .input-wrap > .ui-icon {
    left: 14px;
  }

  .demo-card {
    flex-direction: column;
    align-items: stretch;
  }

  .demo-card .btn {
    width: 100%;
  }
}
</style>
