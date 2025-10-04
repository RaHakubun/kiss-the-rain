<template>
  <view class="merchant-list-page">
    <view class="search-area">
      <input
        class="search-input"
        v-model="keyword"
        type="text"
        confirm-type="search"
        placeholder="搜索商家名称"
        @confirm="fetchMerchants"
      />
      <button class="search-btn" @click="fetchMerchants">搜索</button>
    </view>

    <view v-if="!appReady" class="hint">请先在首页选择校区后再查看商家列表。</view>

    <scroll-view
      v-else
      class="list-wrapper"
      scroll-y
      @scrolltolower="loadMore"
    >
      <view v-if="loading && merchants.length === 0" class="loading">加载中...</view>
      <view v-else-if="merchants.length === 0" class="empty">暂无商家信息</view>
      <view v-else>
        <view
          v-for="item in merchants"
          :key="item.id"
          class="card"
          @click="goDetail(item)"
        >
          <image v-if="item.logo" class="logo" :src="item.logo" mode="aspectFill" />
          <view v-else class="logo placeholder">店</view>
          <view class="info">
            <view class="name">{{ item.name }}</view>
            <view class="address">{{ item.addressDetail || '未填写地址' }}</view>
            <view v-if="item.distance" class="distance">约 {{ item.distance }} km</view>
          </view>
        </view>
        <view v-if="loading && merchants.length > 0" class="loading">加载更多...</view>
        <view v-else-if="noMore" class="no-more">没有更多了</view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { listPublicMerchants } from '@/request/apis/merchant.js'

export default {
  data() {
    return {
      keyword: '',
      merchants: [],
      loading: false,
      finished: false,
      pageNum: 1,
      pageSize: 20,
      lon: null,
      lat: null,
      appReady: false
    }
  },
  computed: {
    currSchool() {
      return this.$store.state.currSchool
    },
    noMore() {
      return this.finished && this.merchants.length > 0
    }
  },
  watch: {
    '$store.state.appLaunch'(val) {
      if (val) {
        this.appReady = true
        this.prepareAndFetch()
      }
    }
  },
  onShow() {
    if (this.$store.state.appLaunch) {
      this.appReady = true
      this.prepareAndFetch()
    }
  },
  onPullDownRefresh() {
    this.reload()
  },
  methods: {
    async prepareAndFetch() {
      this.pageNum = 1
      this.finished = false
      this.merchants = []
      await this.ensureLocation()
      this.fetchMerchants()
    },
    async ensureLocation() {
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
    async fetchMerchants() {
      if (!this.currSchool || !this.currSchool.id) {
        uni.showToast({ title: '请先选择校区', icon: 'none' })
        this.loading = false
        uni.stopPullDownRefresh()
        return
      }
      if (this.loading) {
        return
      }
      this.loading = true
      try {
        const params = {
          schoolId: this.currSchool.id,
          pageNum: this.pageNum,
          pageSize: this.pageSize
        }
        if (this.keyword.trim()) {
          params.keyword = this.keyword.trim()
        }
        if (this.lat != null && this.lon != null) {
          params.lat = this.lat
          params.lon = this.lon
        }
        const res = await listPublicMerchants(params)
        const list = res?.data || []
        if (this.pageNum === 1) {
          this.merchants = list
        } else {
          this.merchants = this.merchants.concat(list)
        }
        if (list.length < this.pageSize) {
          this.finished = true
        } else {
          this.pageNum += 1
        }
      } catch (error) {
        uni.showToast({ title: '加载失败，请稍后重试', icon: 'none' })
      } finally {
        this.loading = false
        uni.stopPullDownRefresh()
      }
    },
    reload() {
      this.pageNum = 1
      this.finished = false
      this.merchants = []
      this.fetchMerchants()
    },
    loadMore() {
      if (this.loading || this.finished) {
        return
      }
      this.fetchMerchants()
    },
    goDetail(item) {
      if (!item?.id) {
        return
      }
      uni.navigateTo({ url: `/pages/API/merchant/detail?id=${item.id}` })
    }
  }
}
</script>

<style scoped lang="scss">
.merchant-list-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f7f8fa;
}

.search-area {
  display: flex;
  padding: 24rpx;
  gap: 16rpx;
  background: #fff;
}

.search-input {
  flex: 1;
  height: 72rpx;
  background: #f2f3f5;
  border-radius: 999rpx;
  padding: 0 28rpx;
  font-size: 28rpx;
}

.search-btn {
  padding: 0 32rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #07c160, #05a050);
  color: #fff;
  border: none;
  height: 72rpx;
}

.hint {
  padding: 32rpx;
  color: #909399;
  font-size: 26rpx;
}

.list-wrapper {
  flex: 1;
  padding: 0 24rpx 24rpx;
}

.card {
  display: flex;
  gap: 24rpx;
  background: #fff;
  border-radius: 24rpx;
  padding: 24rpx;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.05);
  margin-top: 24rpx;
}

.logo {
  width: 120rpx;
  height: 120rpx;
  border-radius: 20rpx;
  background: #f2f3f5;
}

.logo.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 32rpx;
}

.info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.name {
  font-size: 32rpx;
  font-weight: 600;
  color: #303133;
}

.address {
  font-size: 26rpx;
  color: #606266;
  line-height: 1.4;
}

.distance {
  font-size: 24rpx;
  color: #909399;
}

.loading,
.empty,
.no-more {
  text-align: center;
  padding: 32rpx 0;
  color: #909399;
}
</style>
