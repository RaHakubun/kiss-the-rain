<template>
  <view class="merchant-dashboard">
    <view v-if="loading" class="loading">
      <view class="loading-line" v-for="n in 4" :key="n"></view>
    </view>
    <view v-else>
      <view v-if="!hasMerchant" class="empty-card">
        <image class="empty-logo" src="/static/logo.png" mode="aspectFill" />
        <text class="empty-title">尚未提交商家入驻信息</text>
        <text class="empty-desc">请在“我的-校区入驻”联系平台完成入驻申请。</text>
      </view>
      <view v-else>
        <view class="status-card" :class="statusClass">
          <text class="status-title">{{ statusConfig.title }}</text>
          <text class="status-desc">{{ statusConfig.desc }}</text>
          <text v-if="statusConfig.tip" class="status-tip">{{ statusConfig.tip }}</text>
        </view>
        <view class="store-card">
          <view class="store-header">
            <image class="store-logo" :src="merchant.logo || '/static/logo.png'" mode="aspectFill" />
            <view class="store-info">
              <text class="store-name">{{ merchant.name || '未填写店铺名称' }}</text>
              <text class="store-address">{{ merchant.addressDetail || '暂未填写详细地址' }}</text>
            </view>
          </view>
          <view class="store-detail">
            <view class="detail-row">
              <text class="detail-label">联系人</text>
              <text class="detail-value">{{ merchant.contactName || '-' }}</text>
            </view>
            <view class="detail-row">
              <text class="detail-label">联系电话</text>
              <text class="detail-value">{{ merchant.contactPhone || '-' }}</text>
            </view>
            <view class="detail-row">
              <text class="detail-label">所属校区</text>
              <text class="detail-value">{{ schoolName }}</text>
            </view>
          </view>
        </view>
        <view class="nav-card">
          <view class="nav-item" @click="goTo('store')">
            <image class="nav-icon" src="/static/profile/name-card.png" mode="aspectFit" />
            <text class="nav-title">店铺资料</text>
            <text class="nav-desc">维护店铺基础信息</text>
          </view>
          <view class="nav-item" :class="{ disabled: !canOperate }" @click="goTo('menu')">
            <image class="nav-icon" src="/static/icons/订单申诉.png" mode="aspectFit" />
            <text class="nav-title">商品菜单</text>
            <text class="nav-desc">管理分类与商品</text>
          </view>
          <view class="nav-item" :class="{ disabled: !canOperate }" @click="goTo('orders')">
            <image class="nav-icon" src="/static/icons/查看订单.png" mode="aspectFit" />
            <text class="nav-title">订单处理</text>
            <text class="nav-desc">接单与备货状态</text>
          </view>
        </view>
        <view class="helper-card">
          <text class="helper-title">操作小贴士</text>
          <text class="helper-line">· 审核通过后才可进行菜单与订单操作；</text>
          <text class="helper-line">· 及时更新商品信息，保持库存准确；</text>
          <text class="helper-line">· 有疑问可联系平台客服处理。</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getOwnStoreInfo } from '@/request/apis/merchant.js'

export default {
  data() {
    return {
      loading: false,
      localMerchant: null,
      statusMap: {
        '-1': { title: '尚未入驻', desc: '当前账号未绑定商家，请先提交入驻申请。', tip: '' },
        0: { title: '待审核', desc: '审核处理中，请耐心等待平台处理。', tip: '审核通常在 1-2 个工作日内完成。' },
        1: { title: '营业中', desc: '店铺已通过审核，可正常接单。', tip: '' },
        2: { title: '审核未通过', desc: '审核未通过，请检查资料后重新提交。', tip: '可前往店铺资料页调整后再次提交。' },
        3: { title: '已禁用', desc: '店铺已被禁用，请联系平台客服。', tip: '' },
        default: { title: '状态未知', desc: '未获取到店铺状态，请刷新重试。', tip: '' }
      }
    }
  },
  computed: {
    storeMerchant() {
      return this.$store.state.merchantInfo
    },
    merchant() {
      return this.localMerchant || this.storeMerchant || {}
    },
    hasMerchant() {
      return !!(this.merchant && Object.keys(this.merchant).length)
    },
    statusConfig() {
      if (!this.hasMerchant) {
        return this.statusMap['-1']
      }
      const target = this.statusMap[this.merchant.status] || this.statusMap.default
      return {
        ...target,
        desc: this.merchant.statusDesc || target.desc
      }
    },
    statusClass() {
      if (!this.hasMerchant) return ''
      const status = this.merchant.status
      if (status === 1) return 'status-approved'
      if (status === 0) return 'status-pending'
      if (status === 2) return 'status-rejected'
      if (status === 3) return 'status-disabled'
      return ''
    },
    schoolName() {
      if (!this.merchant || !this.$store.state.currSchool) return '未同步'
      return this.$store.state.currSchool.name || '未同步'
    },
    canOperate() {
      return this.hasMerchant && this.merchant.status === 1
    }
  },
  watch: {
    storeMerchant: {
      deep: true,
      handler(val) {
        if (!this.localMerchant && val) {
          this.localMerchant = { ...val }
        }
      }
    }
  },
  onShow() {
    this.refreshMerchant()
  },
  onPullDownRefresh() {
    this.refreshMerchant(true)
  },
  methods: {
    async refreshMerchant(isPullDown = false) {
      this.loading = !isPullDown
      try {
        const res = await getOwnStoreInfo()
        if (res && res.data) {
          this.localMerchant = res.data
          this.$store.commit('setMerchant', res.data)
        } else {
          this.localMerchant = null
          this.$store.commit('setMerchant', null)
        }
      } catch (error) {
        console.warn('加载商家信息失败', error)
        uni.showToast({
          title: '加载失败，请稍后重试',
          icon: 'none'
        })
      } finally {
        this.loading = false
        if (isPullDown) {
          uni.stopPullDownRefresh()
        }
      }
    },
    goTo(page) {
      const routeMap = {
        store: '/pages/merchant/store/store',
        menu: '/pages/merchant/menu/menu',
        orders: '/pages/merchant/orders/orders'
      }
      if (!this.hasMerchant) {
        uni.showToast({
          title: '请先完成商家入驻',
          icon: 'none'
        })
        return
      }
      if ((page === 'menu' || page === 'orders') && !this.canOperate) {
        uni.showToast({
          title: '审核通过后才能操作',
          icon: 'none'
        })
        return
      }
      const url = routeMap[page]
      if (url) {
        uni.navigateTo({ url })
      }
    }
  }
}
</script>

<style scoped lang="scss">
.merchant-dashboard {
  min-height: 100vh;
  padding: 24rpx 24rpx 48rpx;
  box-sizing: border-box;
  background: #f7f8fa;
}

.loading {
  padding: 32rpx;
  border-radius: 20rpx;
  background: #fff;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.05);
}

.loading-line {
  height: 28rpx;
  margin-bottom: 18rpx;
  border-radius: 14rpx;
  background: linear-gradient(90deg, #f2f3f5 0%, #eceff4 50%, #f2f3f5 100%);
  animation: skeleton 1.2s infinite;
}

@keyframes skeleton {
  0% {
    background-position: -200rpx 0;
  }
  100% {
    background-position: 200rpx 0;
  }
}

.status-card {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  padding: 32rpx;
  border-radius: 24rpx;
  background: #fffaf0;
  box-shadow: 0 12rpx 32rpx rgba(255, 174, 0, 0.12);
  margin-bottom: 24rpx;
}

.status-approved {
  background: #f0fff4;
  box-shadow: 0 12rpx 32rpx rgba(66, 194, 122, 0.12);
}

.status-pending {
  background: #fffaf0;
  box-shadow: 0 12rpx 32rpx rgba(255, 174, 0, 0.12);
}

.status-rejected,
.status-disabled {
  background: #fff5f5;
  box-shadow: 0 12rpx 32rpx rgba(245, 108, 108, 0.12);
}

.status-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #303133;
}

.status-desc {
  font-size: 28rpx;
  color: #606266;
  line-height: 1.4;
}

.status-tip {
  font-size: 24rpx;
  color: #909399;
}

.store-card {
  margin-bottom: 24rpx;
  padding: 32rpx;
  background: #fff;
  border-radius: 24rpx;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.05);
}

.store-header {
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-bottom: 24rpx;
}

.store-logo {
  width: 120rpx;
  height: 120rpx;
  border-radius: 24rpx;
  background: #f5f7fa;
}

.store-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.store-name {
  font-size: 34rpx;
  font-weight: 600;
  color: #303133;
}

.store-address {
  font-size: 26rpx;
  color: #909399;
}

.store-detail {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  font-size: 26rpx;
  color: #606266;
}

.detail-label {
  color: #909399;
}

.nav-card {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 28rpx 32rpx;
  border-radius: 24rpx;
  background: #fff;
  box-shadow: 0 10rpx 24rpx rgba(0, 0, 0, 0.04);
}

.nav-item:active {
  opacity: 0.95;
}

.nav-item.disabled {
  opacity: 0.5;
}

.nav-icon {
  width: 64rpx;
  height: 64rpx;
}

.nav-title {
  font-size: 30rpx;
  font-weight: 500;
  color: #303133;
}

.nav-desc {
  flex: 1;
  text-align: right;
  font-size: 24rpx;
  color: #909399;
}

.helper-card {
  padding: 28rpx;
  border-radius: 24rpx;
  background: #fff;
  box-shadow: 0 10rpx 24rpx rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  color: #606266;
  font-size: 26rpx;
}

.helper-title {
  font-weight: 600;
  color: #303133;
}

.helper-line {
  line-height: 1.5;
}

.empty-card {
  padding: 64rpx 32rpx;
  border-radius: 28rpx;
  background: #fff;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 18rpx;
  text-align: center;
}

.empty-logo {
  width: 160rpx;
  height: 160rpx;
  border-radius: 24rpx;
  background: #f5f7fa;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #303133;
}

.empty-desc {
  font-size: 26rpx;
  color: #909399;
  line-height: 1.4;
}
</style>
