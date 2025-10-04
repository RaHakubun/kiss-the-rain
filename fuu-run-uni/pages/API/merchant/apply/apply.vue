<template>
  <view class="apply-page">
    <view class="status-card" v-if="merchantStatus !== null">
      <text class="status-title">当前状态：{{ statusText }}</text>
      <text class="status-desc">{{ statusDesc }}</text>
    </view>

    <view v-if="canApply" class="form-wrapper">
      <view class="form-group">
        <text class="label">店铺名称</text>
        <input class="input" v-model="form.name" placeholder="请输入店铺名称" />
      </view>

      <view class="form-group">
        <text class="label">商家Logo</text>
        <view class="image-picker" @click="chooseImage('logoUrl')">
          <image v-if="form.logoUrl" :src="form.logoUrl" mode="aspectFill" />
          <view v-else class="placeholder">点击上传</view>
        </view>
      </view>

      <view class="form-group">
        <text class="label">所属校区</text>
        <picker
          mode="selector"
          :range="schoolOptions"
          range-key="label"
          :value="schoolIndex"
          @change="handleSchoolChange"
        >
          <view class="picker-value">{{ currentSchoolName }}</view>
        </picker>
      </view>

      <view class="form-group">
        <text class="label">店铺定位</text>
        <view class="location-row">
          <view class="location-info">
            <text class="location-text">{{ locationText }}</text>
            <text class="location-desc">{{ form.addressDetail || '未选择地址' }}</text>
          </view>
          <button class="location-btn" @click="chooseLocation">选择</button>
        </view>
      </view>

      <view class="form-group">
        <text class="label">详细地址</text>
        <textarea
          class="textarea"
          v-model="form.addressDetail"
          placeholder="请输入详细地址"
          auto-height
        />
      </view>

      <view class="form-group">
        <text class="label">联系人姓名</text>
        <input class="input" v-model="form.contactName" placeholder="请输入联系人姓名" />
      </view>

      <view class="form-group">
        <text class="label">联系人电话</text>
        <input class="input" v-model="form.contactPhone" placeholder="请输入联系电话" type="number" />
      </view>

      <view class="form-group">
        <text class="label">营业执照</text>
        <view class="image-picker small" @click="chooseImage('businessLicenseUrl')">
          <image v-if="form.businessLicenseUrl" :src="form.businessLicenseUrl" mode="aspectFill" />
          <view v-else class="placeholder">上传营业执照</view>
        </view>
      </view>

      <view class="form-group">
        <text class="label">食品许可证</text>
        <view class="image-picker small" @click="chooseImage('foodLicenseUrl')">
          <image v-if="form.foodLicenseUrl" :src="form.foodLicenseUrl" mode="aspectFill" />
          <view v-else class="placeholder">上传食品许可证（可选）</view>
        </view>
      </view>

      <button class="submit" :disabled="submitting" @click="submitApply">{{ submitting ? "提交中..." : "提交申请" }}</button>
    </view>

    <view v-else class="block-tip">
      <text class="tip-line">当前状态不支持重新提交，如需调整请联系平台客服处理。</text>
    </view>
  </view>
</template>

<script>
import { listSchool } from '@/request/apis/school.js'
import { applyMerchant } from '@/request/apis/merchant.js'
import { uploadFile } from '@/request/request.js'

const STATUS_MAP = {
  0: { text: '待审核', desc: '资料已提交，平台审核中，请耐心等待。' },
  1: { text: '已通过', desc: '商家已审核通过，重新进入小程序即可使用商家控制台。' },
  2: { text: '已拒绝', desc: '审核未通过，请核对资料后重新提交。' },
  3: { text: '已禁用', desc: '商家已被禁用，请联系平台处理。' }
}

export default {
  data() {
    return {
      form: {
        name: '',
        logoUrl: '',
        schoolId: null,
        addressDetail: '',
        lon: '',
        lat: '',
        contactName: '',
        contactPhone: '',
        businessLicenseUrl: '',
        foodLicenseUrl: ''
      },
      initialised: false,
      submitting: false,
      schoolOptions: [],
      merchantSnapshot: null
    }
  },
  computed: {
    merchantInfo() {
      return this.$store.state.merchantInfo
    },
    merchantStatus() {
      if (!this.merchantSnapshot) return null
      return this.merchantSnapshot.status
    },
    statusText() {
      if (this.merchantStatus === null || this.merchantStatus === undefined) return '未提交'
      return STATUS_MAP[this.merchantStatus]?.text || '未知状态'
    },
    statusDesc() {
      if (this.merchantStatus === null || this.merchantStatus === undefined) return '请填写以下信息提交审核。'
      return STATUS_MAP[this.merchantStatus]?.desc || ''
    },
    canApply() {
      if (!this.merchantSnapshot) return true
      return this.merchantSnapshot.status === 2
    },
    schoolIndex() {
      if (!this.form.schoolId) return 0
      const index = this.schoolOptions.findIndex((item) => item.value === this.form.schoolId)
      return index >= 0 ? index : 0
    },
    currentSchoolName() {
      const option = this.schoolOptions.find((item) => item.value === this.form.schoolId)
      return option ? option.label : '请选择校区'
    },
    locationText() {
      if (this.form.lat && this.form.lon) {
        return `${this.form.lat}, ${this.form.lon}`
      }
      return '尚未选择地图位置'
    }
  },
  watch: {
    merchantInfo: {
      handler(val) {
        this.merchantSnapshot = val || null
        if (!this.initialised && val) {
          this.fillFormFromMerchant(val)
          this.initialised = true
        }
      },
      immediate: true
    }
  },
  onLoad() {
    this.fetchSchoolOptions()
  },
  methods: {
    async fetchSchoolOptions() {
      try {
        const res = await listSchool({ pageNum: 1, pageSize: 999 })
        const rows = res?.rows || []
        this.schoolOptions = rows.map((item) => ({ label: item.name, value: item.id }))
        if (!this.form.schoolId && this.schoolOptions.length) {
          this.form.schoolId = this.schoolOptions[0].value
        }
      } catch (error) {
        uni.showToast({ title: '获取校区失败', icon: 'none' })
      }
    },
    handleSchoolChange(event) {
      const index = Number(event.detail.value)
      const option = this.schoolOptions[index]
      if (option) {
        this.form.schoolId = option.value
      }
    },
    fillFormFromMerchant(merchant) {
      this.form.name = merchant.name || ''
      this.form.logoUrl = merchant.logo || ''
      this.form.schoolId = merchant.schoolId || this.form.schoolId
      this.form.addressDetail = merchant.addressDetail || ''
      this.form.lon = merchant.lon || ''
      this.form.lat = merchant.lat || ''
      this.form.contactName = merchant.contactName || ''
      this.form.contactPhone = merchant.contactPhone || ''
      this.form.businessLicenseUrl = merchant.businessLicenseUrl || ''
      this.form.foodLicenseUrl = merchant.foodLicenseUrl || ''
    },
    async chooseImage(field) {
      let loadingShown = false
      try {
        let imageRes
        try {
          imageRes = await new Promise((resolve, reject) => {
            uni.chooseImage({
              count: 1,
              sizeType: ['compressed'],
              sourceType: ['album', 'camera'],
              success: resolve,
              fail: reject
            })
          })
        } catch (chooseError) {
          return
        }
        const filePath = imageRes && imageRes.tempFilePaths ? imageRes.tempFilePaths[0] : ''
        if (!filePath) {
          uni.showToast({ title: '未选择图片', icon: 'none' })
          return
        }
        uni.showLoading({ title: '上传中...' })
        loadingShown = true
        const uploadRes = await uploadFile(filePath, {})
        const url = uploadRes && uploadRes.data ? uploadRes.data.url : ''
        if (url) {
          this.form[field] = url
          uni.showToast({ title: '上传成功', icon: 'none' })
        } else {
          uni.showToast({ title: '上传失败，请重试', icon: 'none' })
        }
      } catch (error) {
        const message = (error && error.errMsg) || ''
        if (message && message.indexOf('cancel') !== -1) {
          uni.showToast({ title: '已取消上传', icon: 'none' })
        } else {
          uni.showToast({ title: '上传失败，请重试', icon: 'none' })
        }
      } finally {
        if (loadingShown) {
          uni.hideLoading()
        }
      }
    },
    chooseLocation() {
      uni.chooseLocation({
        success: (res) => {
          this.form.addressDetail = res.address || res.name || this.form.addressDetail
          this.form.lat = String(res.latitude)
          this.form.lon = String(res.longitude)
        },
        fail: () => {
          uni.showToast({ title: '定位失败，请重试', icon: 'none' })
        }
      })
    },
    validateForm() {
      if (!this.form.name.trim()) {
        uni.showToast({ title: '请填写店铺名称', icon: 'none' })
        return false
      }
      if (!this.form.logoUrl) {
        uni.showToast({ title: '请上传商家Logo', icon: 'none' })
        return false
      }
      if (!this.form.schoolId) {
        uni.showToast({ title: '请选择所属校区', icon: 'none' })
        return false
      }
      if (!this.form.addressDetail.trim()) {
        uni.showToast({ title: '请填写详细地址', icon: 'none' })
        return false
      }
      if (!this.form.lon || !this.form.lat) {
        uni.showToast({ title: '请选择地图位置', icon: 'none' })
        return false
      }
      if (!this.form.contactName.trim()) {
        uni.showToast({ title: '请填写联系人姓名', icon: 'none' })
        return false
      }
      const phone = this.form.contactPhone.trim()
      if (!phone) {
        uni.showToast({ title: '请填写联系电话', icon: 'none' })
        return false
      }
      const phoneReg = /^1\d{10}$/
      if (!phoneReg.test(phone)) {
        uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
        return false
      }
      return true
    },
    async submitApply() {
      if (!this.canApply) {
        return
      }
      if (!this.validateForm()) {
        return
      }
      this.submitting = true
      try {
        const payload = {
          name: this.form.name.trim(),
          logo: this.form.logoUrl,
          schoolId: this.form.schoolId,
          addressDetail: this.form.addressDetail.trim(),
          lon: this.form.lon,
          lat: this.form.lat,
          contactName: this.form.contactName.trim(),
          contactPhone: this.form.contactPhone.trim(),
          businessLicenseUrl: this.form.businessLicenseUrl,
          foodLicenseUrl: this.form.foodLicenseUrl
        }
        const res = await applyMerchant(payload)
        if (res && res.data) {
          uni.showToast({ title: '提交成功，请等待审核', icon: 'none' })
          this.$store.commit('setMerchant', res.data)
          this.merchantSnapshot = res.data
          if (res.data.status !== 2) {
            this.initialised = false
          }
        }
      } catch (error) {
        const message = error?.data?.msg || error?.msg || '提交失败，请稍后重试'
        uni.showToast({ title: message, icon: 'none' })
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped lang="scss">
.apply-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding: 32rpx;
  box-sizing: border-box;
}

.status-card {
  margin-bottom: 24rpx;
  padding: 32rpx;
  border-radius: 24rpx;
  background: #fff7e6;
  color: #8c6d1f;
  box-shadow: 0 12rpx 32rpx rgba(255, 173, 51, 0.16);
}

.status-title {
  font-size: 32rpx;
  font-weight: 600;
}

.status-desc {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #b5892b;
  line-height: 1.5;
}

.form-wrapper {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.form-group {
  background: #fff;
  border-radius: 24rpx;
  padding: 28rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.05);
}

.label {
  font-size: 28rpx;
  color: #303133;
  font-weight: 600;
}

.input,
.textarea {
  width: 100%;
  background: #f7f8fa;
  border-radius: 16rpx;
  padding: 24rpx;
  font-size: 28rpx;
  color: #303133;
  box-sizing: border-box;
}

.textarea {
  min-height: 140rpx;
}

.image-picker {
  width: 100%;
  height: 220rpx;
  background: #f7f8fa;
  border-radius: 24rpx;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.image-picker.small {
  height: 180rpx;
}

.image-picker image {
  width: 100%;
  height: 100%;
}

.placeholder {
  font-size: 26rpx;
  color: #909399;
}

.picker-value {
  background: #f7f8fa;
  border-radius: 16rpx;
  padding: 24rpx;
  font-size: 28rpx;
  color: #303133;
}

.location-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24rpx;
}

.location-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.location-text {
  font-size: 26rpx;
  color: #606266;
}

.location-desc {
  font-size: 24rpx;
  color: #909399;
  line-height: 1.4;
}

.location-btn {
  padding: 12rpx 28rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #07c160, #05a050);
  color: #fff;
  border: none;
  font-size: 26rpx;
}

.submit {
  margin-top: 12rpx;
  width: 100%;
  padding: 28rpx 0;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #07c160, #05a050);
  color: #fff;
  border: none;
  font-size: 30rpx;
}

.block-tip {
  margin-top: 48rpx;
  background: #fff;
  padding: 32rpx;
  border-radius: 24rpx;
  color: #909399;
  font-size: 26rpx;
  line-height: 1.6;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.05);
}
</style>
