import { ref } from 'vue'

// 教师认证状态
const teacherInfo = ref(null)
const isAuthenticated = ref(false)

// 登录
export function login(info) {
  teacherInfo.value = info
  isAuthenticated.value = true
  // 保存到 localStorage
  localStorage.setItem('teacherInfo', JSON.stringify(info))
}

// 登出
export function logout() {
  teacherInfo.value = null
  isAuthenticated.value = false
  localStorage.removeItem('teacherInfo')
}

// 从 localStorage 恢复登录状态
export function restoreAuth() {
  const stored = localStorage.getItem('teacherInfo')
  if (stored) {
    try {
      teacherInfo.value = JSON.parse(stored)
      isAuthenticated.value = true
    } catch (e) {
      console.error('恢复登录状态失败:', e)
    }
  }
}

// 获取教师信息
export function getTeacherInfo() {
  return teacherInfo.value
}

// 检查是否已登录
export function checkAuth() {
  return isAuthenticated.value
}
