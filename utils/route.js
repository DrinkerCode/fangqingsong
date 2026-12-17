/**
 * 统一路由跳转工具，处理跳转异常
 */
export const navigate = {
  // 直接跳转，不需要登录验证
  to: async (url) => {
    // 正常跳转
    return new Promise((resolve, reject) => {
      const pages = getCurrentPages();
      // 页面栈过深时使用reLaunch
      if (pages.length >= 10) {
        uni.reLaunch({ url, success: resolve, fail: reject });
      } else {
        uni.navigateTo({ url, success: resolve, fail: reject });
      }
    });
  }
};