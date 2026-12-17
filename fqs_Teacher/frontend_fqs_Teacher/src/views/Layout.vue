<template>
  <div class="layout">
    <el-container>
      <el-aside width="200px" class="sidebar">
        <div class="logo">
          <h2>放轻松</h2>
          <p>学生管理系统</p>
        </div>
        <el-menu
          :default-active="$route.path"
          router
          background-color="#E6C45E"
          text-color="#fff"
          active-text-color="#FFFDF5"
        >
          <el-menu-item index="/students">
            <el-icon><User /></el-icon>
            <span>学生列表</span>
          </el-menu-item>
          <el-menu-item index="/students/warnings">
            <el-icon><Warning /></el-icon>
            <span>情绪预警</span>
          </el-menu-item>
          <el-menu-item index="/students/blessings">
            <el-icon><Star /></el-icon>
            <span>心愿记录</span>
          </el-menu-item>
          <el-menu-item index="/students/signins">
            <el-icon><Calendar /></el-icon>
            <span>考勤记录</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <el-container>
        <el-header class="header">
          <h3>学生心理健康信息管理平台</h3>
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" :src="teacherInfo?.avatar || ''" />
                <span class="username">{{ teacherInfo?.realName || '教师' }}</span>
                <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { getTeacherInfo, logout } from '@/stores/auth'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const teacherInfo = computed(() => getTeacherInfo())

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      logout()
      router.push('/login')
    }).catch(() => {
      // 取消退出
    })
  }
}
</script>

<style scoped>
.layout {
  width: 100%;
  height: 100vh;
}

.el-container {
  height: 100%;
}

.sidebar {
  background-color: #E6C45E; /* 柠檬黄 */
  color: white;
}

.logo {
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

.logo h2 {
  margin: 0;
  font-size: 24px;
  color: white;
}

.logo p {
  margin: 5px 0 0;
  font-size: 12px;
  opacity: 0.8;
  color: white;
}

.el-menu {
  border-right: none;
}

.header {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header h3 {
  margin: 0;
  color: #E6C45E; /* 柠檬黄 */
  font-size: 18px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f5f5;
}

.username {
  color: #333;
  font-size: 14px;
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
