/**
 * 日期格式化工具函数
 * 堤防工程文档管理系统 - 提供统一的日期时间格式化方法
 */

/**
 * 将各种类型的日期输入格式化为指定格式的字符串
 *
 * @param {Date|string|number} date - 需要格式化的日期，支持以下类型：
 *   - Date 对象
 *   - ISO 8601 格式的字符串（如 "2024-01-15T08:30:00"）
 *   - 时间戳（毫秒数）
 * @param {string} format - 输出格式模板，默认为 'YYYY-MM-DD HH:mm:ss'
 *   支持的占位符：
 *   - YYYY: 四位年份
 *   - MM:   两位月份（01-12）
 *   - DD:   两位日期（01-31）
 *   - HH:   两位小时（00-23，24小时制）
 *   - mm:   两位分钟（00-59）
 *   - ss:   两位秒数（00-59）
 * @returns {string} 格式化后的日期字符串，输入无效时返回空字符串
 *
 * @example
 * formatDate(new Date())                    // "2024-03-16 10:30:00"
 * formatDate('2024-01-15T08:30:00')         // "2024-01-15 08:30:00"
 * formatDate(1705286400000)                 // "2024-01-15 08:00:00"
 * formatDate(new Date(), 'YYYY-MM-DD')      // "2024-03-16"
 * formatDate(new Date(), 'YYYY年MM月DD日')   // "2024年03月16日"
 */
export function formatDate(date, format = 'YYYY-MM-DD HH:mm:ss') {
  /* 输入为空时返回空字符串 */
  if (!date) return ''

  /* 将各种输入类型统一转换为 Date 对象 */
  let d
  if (date instanceof Date) {
    d = date
  } else if (typeof date === 'string') {
    /* 字符串类型：尝试解析为 Date 对象 */
    d = new Date(date)
  } else if (typeof date === 'number') {
    /* 数字类型：视为毫秒级时间戳 */
    d = new Date(date)
  } else {
    return ''
  }

  /* 检查转换后的 Date 对象是否有效 */
  if (isNaN(d.getTime())) {
    return ''
  }

  /**
   * 补零函数：将数字填充为两位字符串
   * 例如：1 -> "01"，12 -> "12"
   */
  const padZero = (num) => String(num).padStart(2, '0')

  /* 提取日期各部分 */
  const year = d.getFullYear()               // 年份
  const month = padZero(d.getMonth() + 1)     // 月份（getMonth 从 0 开始，需加 1）
  const day = padZero(d.getDate())            // 日
  const hours = padZero(d.getHours())         // 时
  const minutes = padZero(d.getMinutes())     // 分
  const seconds = padZero(d.getSeconds())     // 秒

  /* 按照格式模板替换占位符 */
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/* 默认导出，方便直接引入使用 */
export default formatDate
