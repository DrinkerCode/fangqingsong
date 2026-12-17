import request from '@/utils/request'

// 获取学生列表(分页)
export function getStudents(params) {
  return request({
    url: '/admin/students',
    method: 'get',
    params
  })
}

// 获取学生详情
export function getStudentDetail(id) {
  return request({
    url: `/admin/students/${id}`,
    method: 'get'
  })
}

// 获取情绪趋势
export function getEmotionTrend(userId) {
  return request({
    url: `/admin/emotion/trend/${userId}`,
    method: 'get'
  })
}

// 获取情绪类型分布
export function getEmotionDistribution(userId) {
  return request({
    url: `/admin/emotion/distribution/${userId}`,
    method: 'get'
  })
}

// 获取用户情绪警告记录
export function getUserWarnings(userId) {
  return request({
    url: `/admin/emotion/warnings/${userId}`,
    method: 'get'
  })
}

// 获取未处理警告统计
export function getUnprocessedStats() {
  return request({
    url: '/admin/emotion/stats/unprocessed',
    method: 'get'
  })
}

// 获取考勤趋势
export function getAttendanceTrend(userId) {
  return request({
    url: `/admin/attendance/trend/${userId}`,
    method: 'get'
  })
}

// 获取总考勤天数
export function getTotalAttendanceDays(userId) {
  return request({
    url: `/admin/attendance/total-days/${userId}`,
    method: 'get'
  })
}

// 获取用户考勤记录
export function getUserAttendanceRecords(userId) {
  return request({
    url: `/admin/attendance/records/${userId}`,
    method: 'get'
  })
}

// 获取心愿趋势
export function getBlessingTrend(userId) {
  return request({
    url: `/admin/blessings/trend/${userId}`,
    method: 'get'
  })
}

// 获取用户心愿记录
export function getUserBlessings(userId) {
  return request({
    url: `/admin/blessings/records/${userId}`,
    method: 'get'
  })
}

// ========== 教师认证 API ==========

// 教师登录
export function teacherLogin(data) {
  return request({
    url: '/auth/teacher/login',
    method: 'post',
    data
  })
}

// 教师注册
export function teacherRegister(data) {
  return request({
    url: '/auth/teacher/register',
    method: 'post',
    data
  })
}

// 获取教师信息
export function getTeacherInfo(teacherId) {
  return request({
    url: '/auth/teacher/info',
    method: 'get',
    params: { teacherId }
  })
}
