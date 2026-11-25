/**
 * 全局时间格式化工具函数
 * 统一处理系统中所有时间的格式化
 */

/**
 * 格式化完整时间（年月日时分秒）
 * @param {string|Date|number} time - 时间值
 * @returns {string} 如：2026年03月14日10时30分25秒
 */
export function formatTime(time) {
  if (!time) return ''
  const date = new Date(time)
  if (isNaN(date.getTime())) return ''

  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')

  return `${year}年${month}月${day}日${hours}时${minutes}分${seconds}秒`
}

/**
 * 格式化日期（仅年月日，用于列表/表格展示）
 * @param {string|Date|number} time - 时间值
 * @returns {string} 如：2026年03月14日
 */
export function formatDate(time) {
  if (!time) return ''
  const date = new Date(time)
  if (isNaN(date.getTime())) return ''

  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')

  return `${year}年${month}月${day}日`
}
