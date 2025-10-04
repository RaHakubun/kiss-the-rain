<template>
  <view class="merchant-detail-page">
    <view v-if="loading" class="loading">加载中...</view>
    <view v-else-if="!merchant" class="empty">未找到商家信息</view>
    <scroll-view v-else class="content" scroll-y>
      <view class="summary">
        <image v-if="merchant.logo" class="logo" :src="merchant.logo" mode="aspectFill" />
        <view v-else class="logo placeholder">店</view>
        <view class="info">
          <view class="name">{{ merchant.name }}</view>
          <view class="address">{{ merchant.addressDetail || '未填写地址' }}</view>
          <view v-if="merchant.distance" class="distance">约 {{ merchant.distance }} km</view>
          <view class="contact">联系人：{{ merchant.contactName || '-' }} {{ merchant.contactPhone || '' }}</view>
        </view>
      </view>

      <view v-if="categories.length" class="menu">
        <view
          v-for="category in categories"
          :key="category.id"
          class="category"
        >
          <view class="category-title">{{ category.name }}</view>
          <view
            v-for="product in category.products"
            :key="product.id"
            class="product"
          >
            <image v-if="product.imageUrl" class="product-image" :src="product.imageUrl" mode="aspectFill" />
            <view v-else class="product-image placeholder">图</view>
            <view class="product-info">
              <view class="product-name">{{ product.name }}</view>
              <view class="product-desc">{{ product.description || '暂无介绍' }}</view>
              <view class="product-footer">
                <text class="price">￥{{ formatPrice(product.price) }}</text>
                <button class="cart-btn" @click.stop="addToCart(product)">+ 加入</button>
              </view>
            </view>
          </view>
        </view>
      </view>
      <view v-else class="empty">该商家暂未上架商品</view>
    </scroll-view>
  </view>
</template>

<script>
import { getMerchantDetail } from '@/request/apis/merchant.js'

export default {
  data() {
    return {
      loading: false,
      merchantId: null,
      merchant: null,
      categories: [],
      lon: null,
      lat: null
    }
  },
  onLoad(options) {
    if (options && options.id) {
      this.merchantId = Number(options.id)
    }
  },
  onShow() {
    this.fetchDetail()
  },
  onPullDownRefresh() {
    this.fetchDetail(true)
  },
  methods: {
    async fetchDetail(isPullDown = false) {
      if (!this.merchantId) {
        this.loading = false
        uni.stopPullDownRefresh()
        return
      }
      if (!isPullDown) {
        this.loading = true
      }
      await this.ensureLocation()
      try {
        const params = {}
        if (this.lon != null && this.lat != null) {
          params.lon = this.lon
          params.lat = this.lat
        }
        const res = await getMerchantDetail(this.merchantId, params)
        this.merchant = res?.data || null
        this.categories = this.merchant?.categories || []
      } catch (error) {
        uni.showToast({ title: '加载失败', icon: 'none' })
        this.merchant = null
        this.categories = []
      } finally {
        this.loading = false
        uni.stopPullDownRefresh()
      }
    },
    async ensureLocation() {
      if (this.lon != null && this.lat != null) {
        return
      }
      return new Promise((resolve) => {
        uni.getLocation({
          type: 'wgs84',
          success: (res) => {
            this.lon = res.longitude
            this.lat = res.latitude
            resolve(true)
          },
          fail: () => {
            this.lon = null
            this.lat = null
            resolve(false)
          }
        })
      })
    },
    formatPrice(value) {
      if (value === null || value === undefined) {
        return '0.00'
      }
      const num = Number(value)
      if (Number.isNaN(num)) {
        return '0.00'
      }
      return num.toFixed(2)
    },
    addToCart(product) {
      uni.showToast({ title: `已选择 ${product.name}`, icon: 'none' })
    }
  }
}
</script>

<style scoped lang="scss">
.merchant-detail-page {
  min-height: 100vh;
  background: #f7f8fa;
}

.loading,
.empty {
  padding: 120rpx 32rpx;
  text-align: center;
  color: #909399;
}

.content {
  height: 100vh;
  box-sizing: border-box;
  padding: 24rpx;
}

.summary {
  display: flex;
  gap: 24rpx;
  background: #fff;
  border-radius: 24rpx;
  padding: 24rpx;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.05);
}

.logo {
  width: 140rpx;
  height: 140rpx;
  border-radius: 24rpx;
  background: #f2f3f5;
}

.logo.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 36rpx;
}

.info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.name {
  font-size: 34rpx;
  font-weight: 600;
  color: #303133;
}

.address {
  font-size: 26rpx;
  color: #606266;
}

.distance,
.contact {
  font-size: 24rpx;
  color: #909399;
}

.menu {
  margin-top: 24rpx;
}

.category {
  background: #fff;
  border-radius: 24rpx;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.05);
  margin-bottom: 24rpx;
}

.category-title {
  font-size: 30rpx;
  font-weight: 600;
  padding: 24rpx;
  border-bottom: 1px solid #f2f3f5;
}

.product {
  display: flex;
  gap: 24rpx;
  padding: 24rpx;
  border-top: 1px solid #f2f3f5;
}

.product:first-of-type {
  border-top: none;
}

.product-image {
  width: 140rpx;
  height: 140rpx;
  border-radius: 16rpx;
  background: #f2f3f5;
}

.product-image.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 32rpx;
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.product-name {
  font-size: 30rpx;
  color: #303133;
  font-weight: 600;
}

.product-desc {
  font-size: 26rpx;
  color: #606266;
  line-height: 1.4;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  font-size: 30rpx;
  color: #ff4d4f;
  font-weight: 600;
}

.cart-btn {
  padding: 8rpx 24rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #07c160, #05a050);
  color: #fff;
  border: none;
  font-size: 26rpx;
}
</style>
