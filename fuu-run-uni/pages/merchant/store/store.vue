<template>
  <view class="store-page">
    <view v-if="loading" class="loading">加载中...</view>
    <view v-else>
      <view v-if="!storeInfo" class="empty">
        <image class="empty-icon" src="/static/icons/添加图片.png" mode="aspectFit" />
        <text class="empty-title">暂未提交入驻信息</text>
        <text class="empty-desc">请先在小程序端完成商家入驻申请。</text>
      </view>
      <view v-else class="card">
        <view class="row">
          <text class="label">店铺名称</text>
          <text class="value">{{ storeInfo.name || '-' }}</text>
        </view>
        <view class="row">
          <text class="label">联系人</text>
          <text class="value">{{ storeInfo.contactName || '-' }}</text>
        </view>
        <view class="row">
          <text class="label">联系电话</text>
          <text class="value">{{ storeInfo.contactPhone || '-' }}</text>
        </view>
        <view class="row">
          <text class="label">地址</text>
          <text class="value">{{ storeInfo.addressDetail || '-' }}</text>
        </view>
        <view class="row">
          <text class="label">营业执照</text>
          <text class="value link" @click="previewImage(storeInfo.businessLicenseUrl)">
            {{ storeInfo.businessLicenseUrl ? '查看图片' : '未上传' }}
          </text>
        </view>
        <view class="row">
          <text class="label">食品许可证</text>
          <text class="value link" @click="previewImage(storeInfo.foodLicenseUrl)">
            {{ storeInfo.foodLicenseUrl ? '查看图片' : '未上传' }}
          </text>
        </view>
        <view class="note">如需修改店铺资料，请联系平台或等待资料完善入口上线。</view>
      </view>
      <view class="actions">
        <button class="refresh" @click="loadStoreInfo">刷新</button>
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
      storeInfo: null
    }
  },
  onShow() {
    this.loadStoreInfo()
  },
  onPullDownRefresh() {
    this.loadStoreInfo(true)
  },
  methods: {
    async loadStoreInfo(isPullDown = false) {
      if (!isPullDown) {
        this.loading = true
      }
      try {
        const res = await getOwnStoreInfo()
        this.storeInfo = res?.data || null
      } catch (error) {
        uni.showToast({ title: '加载失败，请稍后重试', icon: 'none' })
      } finally {
        this.loading = false
        if (isPullDown) {
          uni.stopPullDownRefresh()
        }
      }
    },
    previewImage(url) {
      if (!url) {
        return
      }
      uni.previewImage({ urls: [url] })
    }
  }
}
</script>

<style scoped lang="scss">
.store-page {
  min-height: 100vh;
  padding: 32rpx;
  background: #f7f8fa;
  box-sizing: border-box;
}

.loading {
  text-align: center;
  color: #606266;
  margin-top: 160rpx;
}

.empty {
  margin-top: 160rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 18rpx;
  color: #909399;
}

.empty-icon {
  width: 160rpx;
  height: 160rpx;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #303133;
}

.empty-desc {
  font-size: 26rpx;
}

.card {
  background: #fff;
  border-radius: 24rpx;
  padding: 32rpx;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.row {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.label {
  font-size: 26rpx;
  color: #909399;
}

.value {
  font-size: 30rpx;
  color: #303133;
  word-break: break-all;
}

.value.link {
  color: #409eff;
}

.note {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #909399;
  line-height: 1.5;
}

.actions {
  margin-top: 32rpx;
}

.refresh {
  width: 100%;
  padding: 24rpx 0;
  background: linear-gradient(135deg, #07c160, #05a050);
  color: #fff;
  border-radius: 999rpx;
  border: none;
}
</style>
