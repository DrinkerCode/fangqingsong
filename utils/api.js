// 后端 API 基础地址
// 微信小程序环境不能使用 localhost，需要使用 127.0.0.1 或真实 IP
let baseUrl;


baseUrl = 'http://47.103.223.3:8585';  // 微信小程序使用 127.0.0.1


export { baseUrl };

// 原有 request 封装（增加详细错误日志）
const request = (url, method = 'GET', data = {}) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token');
    const fullUrl = baseUrl + url;
    
    console.log('========== API 请求 ==========');
    console.log('请求 URL:', fullUrl);
    console.log('请求方法:', method);
    console.log('请求数据:', data);
    console.log('Token:', token ? '有' : '无');
    
    uni.request({
      url: fullUrl,
      method,
      data,
      header: {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {})
      },
      success: (res) => {
        console.log('========== 响应结果 ==========');
        console.log('状态码:', res.statusCode);
        console.log('响应数据:', res.data);
        
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          console.log('✓ 请求成功');
          resolve(res.data.data);
        } else {
          console.error('✗ 请求失败');
          console.error('错误信息:', res.data?.message || '未知错误');
          uni.showToast({
            title: res.data?.message || '请求失败',
            icon: 'none',
            duration: 2000
          });
          reject(res.data);
        }
      },
      fail: (err) => {
        console.error('========== 请求错误 ==========');
        console.error('错误类型:', err);
        console.error('错误信息:', err.errMsg || err.message);
        
        // 判断是否为网络错误
        if (err.errMsg && err.errMsg.includes('fail')) {
          console.error('⚠️ 检测到网络连接问题：');
          console.error('1. 请检查微信开发者工具的代理设置（建议设置为“不使用任何代理”）');
          console.error('2. 请检查后端服务是否正常运行在 http://localhost:8585');
          console.error('3. 请检查网络连接是否正常');
          console.error('4. 如仍无法解决，请尝试使用真机调试');
          
          uni.showToast({
            title: '网络连接失败，请检查代理设置或后端服务',
            icon: 'none',
            duration: 3000
          });
        } else {
          uni.showToast({
            title: '网络错误，请稍后重试',
            icon: 'none',
            duration: 2000
          });
        }
        
        reject(err);
      }
    });
  });
};

// ========== 新增：文件上传API（单独封装，因为用uni.uploadFile） ==========
export const fileApi = {
  // 上传头像
  uploadAvatar: (filePath) => {
    return new Promise((resolve, reject) => {
      const token = uni.getStorageSync('token');
      uni.uploadFile({
        url: baseUrl + '/api/file/upload-avatar',
        filePath: filePath,
        name: 'avatar', // 必须和后端upload.single('avatar')一致
        header: {
          'Authorization': token ? `Bearer ${token}` : ''
        },
        success: (res) => {
          const result = JSON.parse(res.data);
          if (result.code === 200) {
            resolve(result.data);
          } else {
            uni.showToast({
              title: result.message || '头像上传失败',
              icon: 'none',
              duration: 2000
            });
            reject(result);
          }
        },
        fail: (err) => {
          uni.showToast({
            title: '网络错误，头像上传失败',
            icon: 'none',
            duration: 2000
          });
          reject(err);
        }
      });
    });
  }
};

// 原有API（保持不变）
export const loginApi = {
  wechatLogin: (data) => request('/api/wechat-login', 'POST', data),
  getUserInfo: () => request('/api/user/info')
};

export const signInApi = {
  submitSignIn: (data) => request('/api/sign-in', 'POST', data),
  getSignInRecords: () => request('/api/sign-in/records'),
  getTodayStatus: () => request('/api/sign-in/today')
};

export const userApi = {
  getUserInfo: () => request('/api/user/info', 'GET'),
  updateUserInfo: (data) => request('/api/user/update', 'POST', data),
  // 上传头像 Base64
  uploadAvatarBase64: (imageBase64) => request('/api/file/upload-avatar-base64', 'POST', { imageBase64 }),
  // 更新昵称
  updateNickname: (nickName) => request('/api/user/update-nickname', 'POST', { nickName })
};

export const healthApi = {
  uploadHealthData: (data) => request('/api/health/upload', 'POST', data),
  getHealthRecords: () => request('/api/health/records'),
  decodeWeRunData: (data) => request('/api/health/decode', 'POST', data)
};

export const blessingApi = {
  getTodayStatus: () => request('/api/blessing/today'),
  submitBlessing: (data) => request('/api/blessing/submit', 'POST', data),
  getHistory: () => request('/api/blessing/history')
};

export const prayApi = {
  createPrayRecord: (data) => request('/api/pray/create', 'POST', data),
  getPrayRecords: () => request('/api/pray/records'),
  drawFortune: (data) => request('/api/pray/draw-fortune', 'POST', data)
};

export const treeholeApi = {
  saveRecord: (data) => {
    console.log('===== treeholeApi.saveRecord 接收到的数据 =====');
    console.log('data:', data);
    console.log('content:', data?.content);
    console.log('emotionType:', data?.emotionType);
    console.log('imageBase64:', data?.imageBase64 ? `有值，长度 ${data.imageBase64.length}` : '无值');
    console.log('isNegative:', data?.isNegative);
    return request('/api/treehole/record', 'POST', data);
  },
  getHistoryRecords: () => request('/api/treehole/records'),
  deleteRecord: (id) => request(`/api/treehole/record/${id}`, 'DELETE'),
  updateRecord: (id, data) => {
    console.log('===== treeholeApi.updateRecord 接收到的数据 =====');
    console.log('id:', id);
    console.log('data:', data);
    return request(`/api/treehole/record/${id}`, 'PUT', data);
  }
};

export const chatApi = {
  getChatHistory: (params = {}) => request('/api/chat/history', 'GET', params),
  sendMessage: (data) => request('/api/chat/message', 'POST', data)
};

export const privateChatApi = {
  createApply: (data) => request('/api/private-chat/apply', 'POST', data),
  handleApply: (data) => request('/api/private-chat/handle-apply', 'POST', data),
  checkStatus: (params) => request('/api/private-chat/status', 'GET', params),
  getMessages: (params) => request('/api/private-chat/messages', 'GET', params),
  sendMessage: (data) => request('/api/private-chat/message', 'POST', data),
  getMyUnHandledApply: () => request('/api/private-chat/my-unhandled-apply', 'GET'),
  checkApplyStatus: (params) => request('/api/private-chat/apply-status', 'GET', params),
  invalidatePrivateChat: (data) => request('/api/private-chat/invalidate', 'POST', data)
};

export const starApi = {
  getStarCounts: () => request('/api/star/counts'),
  getStarRecords: () => request('/api/star/records')
};

export const stepApi = {
  // 获取步数记录列表
  getStepRecords: (params) => request('/api/step-records', 'GET', params),
  // 获取指定日期范围的步数记录
  getStepRecordsByDateRange: (startDate, endDate) => request('/api/step-records/range', 'GET', { startDate, endDate }),
  // 上传步数记录
  uploadStepRecord: (data) => request('/api/step-records', 'POST', data)
};

// ========== 新增：优惠券 API ==========
export const couponApi = {
  // 获取我的优惠券列表
  getCoupons: () => request('/api/coupons', 'GET'),
  // 领取优惠券
  collectCoupon: (data) => request('/api/coupons/collect', 'POST', data),
  // 使用优惠券
  useCoupon: (id) => request(`/api/coupons/${id}/use`, 'POST')
};

// ========== 新增：公告 API ==========
export const announcementApi = {
  // 获取公告列表
  getAnnouncements: (params) => request('/api/announcements', 'GET', params),
  // 获取公告详情
  getAnnouncement: (id) => request(`/api/announcements/${id}`, 'GET'),
  // 发布公告（管理员）
  createAnnouncement: (data) => request('/api/announcements', 'POST', data),
  // 删除公告（管理员）
  deleteAnnouncement: (id) => request(`/api/announcements/${id}`, 'DELETE')
};

// ========== 新增：班车时刻 API ==========
export const busApi = {
  // 获取班车时刻表
  getBusSchedules: () => request('/api/bus-schedules', 'GET'),
  // 创建班车时刻（管理员）
  createBusSchedule: (data) => request('/api/bus-schedules', 'POST', data),
  // 更新班车时刻（管理员）
  updateBusSchedule: (id, data) => request(`/api/bus-schedules/${id}`, 'PUT', data)
};

// ========== 新增：地图记忆 API ==========
export const mapMemoryApi = {
  // 获取地图记忆列表
  getMemories: () => request('/api/map-memory', 'GET'),
  // 发布地图记忆
  createMemory: (data) => request('/api/map-memory', 'POST', data)
};

// ========== 新增：认证 API ==========
export const authApi = {
  // 登录
  login: (data) => request('/api/auth/login', 'POST', data),
  // 注册
  register: (data) => request('/api/auth/register', 'POST', data)
};

// ========== 新增：签到记录 API ==========
export const signInRecordsApi = {
  // 获取签到记录列表
  getRecords: () => request('/api/sign-in/records', 'GET')
};