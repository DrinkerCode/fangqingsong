/**
 * 统一日志工具
 * 支持多平台：微信小程序、H5、App
 */

// 日志级别
const LOG_LEVEL = {
  DEBUG: 0,
  INFO: 1,
  WARN: 2,
  ERROR: 3
};

// 当前日志级别（可根据环境调整）
let currentLevel = LOG_LEVEL.DEBUG;

/**
 * 格式化日志参数
 */
const formatArgs = (args) => {
  return Array.from(args).map(arg => {
    if (typeof arg === 'object' && arg !== null) {
      try {
        return JSON.stringify(arg, null, 2);
      } catch (e) {
        return arg;
      }
    }
    return arg;
  });
};

/**
 * 调试日志
 */
export const log = (...args) => {
  if (currentLevel <= LOG_LEVEL.DEBUG) {
    // #ifdef MP-WEIXIN
    console.log('[MAP LOG]', ...formatArgs(args));
    // #endif
    
    // #ifdef H5
    console.log('[MAP LOG]', ...formatArgs(args));
    // #endif
    
    // #ifdef APP-PLUS
    console.log('[MAP LOG]', ...formatArgs(args));
    // #endif
  }
};

/**
 * 信息日志
 */
export const info = (...args) => {
  if (currentLevel <= LOG_LEVEL.INFO) {
    // #ifdef MP-WEIXIN
    console.log('[MAP INFO]', ...formatArgs(args));
    // #endif
    
    // #ifdef H5
    console.info('[MAP INFO]', ...formatArgs(args));
    // #endif
    
    // #ifdef APP-PLUS
    console.log('[MAP INFO]', ...formatArgs(args));
    // #endif
  }
};

/**
 * 警告日志
 */
export const warn = (...args) => {
  if (currentLevel <= LOG_LEVEL.WARN) {
    // #ifdef MP-WEIXIN
    console.warn('[MAP WARN]', ...formatArgs(args));
    // #endif
    
    // #ifdef H5
    console.warn('[MAP WARN]', ...formatArgs(args));
    // #endif
    
    // #ifdef APP-PLUS
    console.warn('[MAP WARN]', ...formatArgs(args));
    // #endif
  }
};

/**
 * 错误日志
 */
export const error = (...args) => {
  if (currentLevel <= LOG_LEVEL.ERROR) {
    // #ifdef MP-WEIXIN
    console.error('[MAP ERROR]', ...formatArgs(args));
    // #endif
    
    // #ifdef H5
    console.error('[MAP ERROR]', ...formatArgs(args));
    // #endif
    
    // #ifdef APP-PLUS
    console.error('[MAP ERROR]', ...formatArgs(args));
    // #endif
  }
};

/**
 * 设置日志级别
 */
export const setLogLevel = (level) => {
  currentLevel = level;
};

export default {
  log,
  info,
  warn,
  error,
  setLogLevel
};
