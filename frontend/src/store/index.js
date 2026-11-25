/**
 * Pinia全局状态管理
 */
import { defineStore } from 'pinia'
import request from '../utils/request'

// 用户状态管理
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}'),
    menus: JSON.parse(localStorage.getItem('menus') || '[]')
  }),
  getters: {
    /** 是否已登录 */
    isLoggedIn: (state) => !!state.token,
    /** 当前用户角色标识 */
    roleKey: (state) => state.userInfo.roleKey || '',
    /** 当前用户ID */
    userId: (state) => state.userInfo.id
  },
  actions: {
    /** 设置登录信息 */
    setLoginInfo(token, userInfo) {
      this.token = token
      this.userInfo = userInfo
      localStorage.setItem('token', token)
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    },
    /** 设置菜单 */
    setMenus(menus) {
      this.menus = menus
      localStorage.setItem('menus', JSON.stringify(menus))
    },
    /** 更新用户信息 */
    updateUserInfo(info) {
      this.userInfo = { ...this.userInfo, ...info }
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    },
    /** 退出登录 */
    logout() {
      this.token = ''
      this.userInfo = {}
      this.menus = []
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('menus')
    },
    /** 获取用户信息 */
    async fetchUserInfo() {
      const res = await request.get('/api/user/info')
      if (res.data) {
        this.updateUserInfo(res.data)
      }
      return res.data
    },
    /** 获取菜单列表 */
    async fetchMenus() {
      const roleId = this.userInfo.roleId
      if (!roleId) return []
      const res = await request.get(`/api/menu/tree/${roleId}`)
      if (res.data) {
        this.setMenus(res.data)
      }
      return res.data
    }
  }
})
