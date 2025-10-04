<template>
  <view class="orders-page">
    <view class="header">
      <text class="title">订单处理</text>
      <text class="subtitle">查看并管理外卖订单，及时接单与备货</text>
    </view>

    <scroll-view class="status-tabs" scroll-x enable-flex>
      <view
        v-for="filter in statusFilters"
        :key="String(filter.value)"
        class="tab-item"
        :class="{ active: activeStatus === filter.value }"
        @click="changeStatus(filter.value)"
      >
        {{ filter.label }}
      </view>
    </scroll-view>

    <view v-if="initialLoading" class="loading">
      <view class="loading-line" v-for="n in 5" :key="n"></view>
    </view>

    <view v-else>
      <view v-if="!orders.length" class="empty">
        <image class="empty-icon" src="/static/icons/查看订单.png" mode="aspectFit" />
        <text class="empty-title">暂无相关订单</text>
        <text class="empty-desc">当前筛选条件下没有订单记录。</text>
      </view>
      <view v-else class="order-list">
        <view v-for="order in orders" :key="order.id" class="order-card">
          <view class="card-top">
            <view>
              <text class="order-id">#{{ order.id }}</text>
              <text class="order-time">{{ formatTime(order.createTime) }}</text>
            </view>
            <text class="status" :class="'status-' + getStatusMeta(order.status).type">
              {{ getStatusMeta(order.status).label }}
            </text>
          </view>

          <view class="items">
            <view v-for="item in order.orderContent || []" :key="item.productId" class="item-row">
              <text class="item-name">{{ item.name }}</text>
              <text class="item-qty">×{{ item.quantity }}</text>
              <text class="item-price">￥{{ formatPrice(item.price) }}</text>
            </view>
          </view>

          <view class="money-row">
            <text>合计</text>
            <text class="money">￥{{ formatPrice(order.totalAmount) }}</text>
          </view>

          <view v-if="order.detail" class="remark">
            <text class="remark-label">备注</text>
            <text class="remark-content">{{ order.detail }}</text>
          </view>

          <view class="address-block">
            <text class="address-label">送达信息</text>
            <view class="address-content">
              <text class="address-line">
                {{ order.endAddress && order.endAddress.name ? order.endAddress.name : '' }} {{ order.endAddress && order.endAddress.phone ? order.endAddress.phone : '' }}
              </text>
              <text class="address-line">{{ order.endAddress && order.endAddress.title ? order.endAddress.title : '未填写地点' }}</text>
              <text v-if="order.endAddress && order.endAddress.detail" class="address-line">{{ order.endAddress.detail }}</text>
            </view>
          </view>

          <view class="card-actions">
            <view
              v-if="order.status === 1"
              class="action primary"
              :class="{ loading: isActionLoading(order.id) }"
              @click="acceptOrder(order)"
            >
              {{ isActionLoading(order.id) ? '处理中...' : '立即接单' }}
            </view>
            <view
              v-if="order.status === 6"
              class="action primary"
              :class="{ loading: isActionLoading(order.id) }"
              @click="markPrepared(order)"
            >
              {{ isActionLoading(order.id) ? '处理中...' : '备货完成' }}
            </view>
            <view class="action ghost" @click="viewOrderDetail(order)">查看详情</view>
          </view>
        </view>

        <view class="list-footer">
          <text v-if="listLoading">加载中...</text>
          <text v-else-if="noMore">没有更多了</text>
          <text v-else>上拉加载更多</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import dayjs from 'dayjs'
import {
  listMerchantOrders,
  merchantAcceptOrder,
  merchantPreparedOrder
} from '@/request/apis/merchant.js'

export default {
  data() {
    return {
      statusFilters: [
        { label: '全部', value: null },
        { label: '待支付', value: 0 },
        { label: '待接单', value: 1 },
        { label: '备货中', value: 6 },
        { label: '待配送', value: 2 },
        { label: '配送中', value: 3 },
        { label: '已送达', value: 4 },
        { label: '已完成', value: 10 },
        { label: '已取消', value: 5 }
      ],
      statusMetaMap: {
        0: { label: '待支付', type: 'warning' },
        1: { label: '待接单', type: 'primary' },
        6: { label: '备货中', type: 'primary' },
        2: { label: '待配送', type: 'info' },
        3: { label: '配送中', type: 'info' },
        4: { label: '已送达', type: 'success' },
        5: { label: '已取消', type: 'danger' },
        10: { label: '已完成', type: 'success' },
        11: { label: '已申诉', type: 'danger' }
      },
      activeStatus: null,
      orders: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      listLoading: false,
      initialLoading: true,
      actionLoading: {}
    }
  },
  computed: {
    noMore() {
      return this.orders.length >= this.total && this.total !== 0
    }
  },
  onShow() {
    this.fetchOrders(true)
  },
  onPullDownRefresh() {
    this.fetchOrders(true)
  },
  onReachBottom() {
    if (!this.noMore) {
      this.fetchOrders(false)
    }
  },
  methods: {
    async fetchOrders(reset) {
      if (this.listLoading) return
      if (reset) {
        this.pageNum = 1
        this.orders = []
        this.total = 0
        this.initialLoading = true
      }
      this.listLoading = true
      try {
        const params = {
          pageNum: this.pageNum,
          pageSize: this.pageSize
        }
        if (this.activeStatus !== null) {
          params.status = this.activeStatus
        }
        const res = await listMerchantOrders(params)
        const rows = res && res.rows ? res.rows : []
        this.total = res && typeof res.total === 'number' ? res.total : 0
        if (this.pageNum === 1) {
          this.orders = rows
        } else {
          this.orders = this.orders.concat(rows)
        }
        if (this.orders.length < this.total) {
          this.pageNum += 1
        }
      } catch (error) {
        console.warn('加载订单失败', error)
        uni.showToast({ title: '加载订单失败', icon: 'none' })
      } finally {
        this.listLoading = false
        this.initialLoading = false
        uni.stopPullDownRefresh()
      }
    },
    changeStatus(value) {
      if (this.activeStatus === value) return
      this.activeStatus = value
      this.fetchOrders(true)
    },
    formatTime(value) {
      if (!value) return '--'
      return dayjs(value).format('MM-DD HH:mm')
    },
    formatPrice(value) {
      if (value === null || value === undefined) return '0.00'
      const num = Number(value)
      if (Number.isNaN(num)) return String(value)
      return num.toFixed(2)
    },
    getStatusMeta(status) {
      return this.statusMetaMap[status] || { label: '未知状态', type: 'info' }
    },
    isActionLoading(orderId) {
      return !!this.actionLoading[orderId]
    },
    setActionLoading(orderId, loading) {
      this.actionLoading = Object.assign({}, this.actionLoading, { [orderId]: loading })
    },
    async acceptOrder(order) {
      if (this.isActionLoading(order.id)) return
      this.setActionLoading(order.id, true)
      try {
        await merchantAcceptOrder(order.id)
        uni.showToast({ title: '接单成功', icon: 'success' })
        await this.fetchOrders(true)
      } catch (error) {
        console.warn('接单失败', error)
        const message =
          (error && error.data && error.data.msg) ||
          (error && error.msg) ||
          '接单失败，请稍后再试'
        uni.showToast({ title: message, icon: 'none' })
      } finally {
        this.setActionLoading(order.id, false)
      }
    },
    async markPrepared(order) {
      if (this.isActionLoading(order.id)) return
      this.setActionLoading(order.id, true)
      try {
        await merchantPreparedOrder(order.id)
        uni.showToast({ title: '已标记备货完成', icon: 'success' })
        await this.fetchOrders(true)
      } catch (error) {
        console.warn('备货完成操作失败', error)
        const message =
          (error && error.data && error.data.msg) ||
          (error && error.msg) ||
          '操作失败，请稍后再试'
        uni.showToast({ title: message, icon: 'none' })
      } finally {
        this.setActionLoading(order.id, false)
      }
    },
    viewOrderDetail(order) {
      uni.navigateTo({
        url: `/pages/API/order/detail/detail?id=${order.id}`
      })
    }
  }
}
</script>

<style scoped lang="scss">
.orders-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding: 24rpx 24rpx 48rpx;
  box-sizing: border-box;
}

.header {
  margin-bottom: 24rpx;
}

.title {
  font-size: 38rpx;
  font-weight: 600;
  color: #303133;
}

.subtitle {
  display: block;
  font-size: 26rpx;
  color: #909399;
  margin-top: 6rpx;
}

.status-tabs {
  white-space: nowrap;
  margin-bottom: 24rpx;
}

.tab-item {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 16rpx 30rpx;
  margin-right: 16rpx;
  border-radius: 999rpx;
  background: #fff;
  color: #606266;
  font-size: 26rpx;
  box-shadow: 0 8rpx 18rpx rgba(0, 0, 0, 0.05);
}

.tab-item.active {
  background: linear-gradient(135deg, #07c160, #05a050);
  color: #fff;
}

.loading {
  padding: 32rpx;
  border-radius: 24rpx;
  background: #fff;
  box-shadow: 0 10rpx 24rpx rgba(0, 0, 0, 0.05);
}

.loading-line {
  height: 28rpx;
  margin-bottom: 18rpx;
  border-radius: 14rpx;
  background: linear-gradient(90deg, #f2f3f5 0%, #eceff4 50%, #f2f3f5 100%);
  animation: skeleton 1.2s infinite;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.order-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 10rpx 24rpx rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-id {
  font-size: 30rpx;
  font-weight: 600;
  color: #303133;
}

.order-time {
  display: block;
  font-size: 24rpx;
  color: #909399;
  margin-top: 6rpx;
}

.status {
  font-size: 26rpx;
  padding: 8rpx 20rpx;
  border-radius: 999rpx;
}

.status-primary {
  background: rgba(5, 160, 80, 0.12);
  color: #05a050;
}

.status-info {
  background: rgba(64, 158, 255, 0.12);
  color: #409eff;
}

.status-success {
  background: rgba(7, 193, 96, 0.12);
  color: #07c160;
}

.status-warning {
  background: rgba(255, 158, 0, 0.12);
  color: #ff9e00;
}

.status-danger {
  background: rgba(245, 108, 108, 0.12);
  color: #f56c6c;
}

.items {
  background: #f7f8fa;
  border-radius: 20rpx;
  padding: 20rpx;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.item-row {
  display: flex;
  align-items: center;
  font-size: 26rpx;
  color: #303133;
}

.item-name {
  flex: 1;
}

.item-qty {
  width: 80rpx;
  text-align: right;
  color: #909399;
}

.item-price {
  width: 160rpx;
  text-align: right;
  color: #303133;
}

.money-row {
  display: flex;
  justify-content: space-between;
  font-size: 28rpx;
  color: #303133;
}

.money {
  font-weight: 600;
  color: #ff4d4f;
}

.remark {
  background: #f7f8fa;
  border-radius: 20rpx;
  padding: 20rpx;
  display: flex;
  gap: 12rpx;
  font-size: 26rpx;
  color: #606266;
}

.remark-label {
  font-weight: 600;
  color: #303133;
}

.address-block {
  background: #f7f8fa;
  border-radius: 20rpx;
  padding: 20rpx;
  display: flex;
  gap: 20rpx;
}

.address-label {
  font-size: 26rpx;
  font-weight: 600;
  color: #303133;
}

.address-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.address-line {
  font-size: 26rpx;
  color: #606266;
  word-break: break-all;
}

.card-actions {
  display: flex;
  gap: 18rpx;
  flex-wrap: wrap;
}

.action {
  flex: 1;
  min-width: 200rpx;
  text-align: center;
  padding: 16rpx 0;
  border-radius: 999rpx;
  font-size: 28rpx;
}

.action.primary {
  background: linear-gradient(135deg, #07c160, #05a050);
  color: #fff;
}

.action.primary.loading {
  opacity: 0.7;
}

.action.ghost {
  border: 2rpx solid #dcdfe6;
  color: #606266;
  background: #fff;
}

.list-footer {
  text-align: center;
  font-size: 26rpx;
  color: #909399;
  padding: 16rpx 0;
}

.empty {
  padding: 64rpx 32rpx;
  background: #fff;
  border-radius: 28rpx;
  box-shadow: 0 10rpx 24rpx rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  text-align: center;
}

.empty-icon {
  width: 140rpx;
  height: 140rpx;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #303133;
}

.empty-desc {
  font-size: 26rpx;
  color: #909399;
}
</style>
