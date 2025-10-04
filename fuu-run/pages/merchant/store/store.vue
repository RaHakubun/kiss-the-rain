<template>
	<scroll-view scroll-y class="page">
		<view class="container">
			<view class="section">
				<view class="section-title">基础信息</view>
				<view class="form-item">
					<text class="label">店铺名称</text>
					<input class="input" v-model="form.name" placeholder="请输入店铺名称" />
				</view>
				<view class="form-item">
					<text class="label">店铺 Logo 链接</text>
					<input class="input" v-model="form.logo" placeholder="建议填写已上传的图片地址" />
				</view>
				<view class="form-item">
					<text class="label">校区地址</text>
					<textarea class="textarea" v-model="form.addressDetail" placeholder="请输入详细门店地址" />
				</view>
			</view>

			<view class="section">
				<view class="section-title">地理位置</view>
				<view class="hint">经纬度将用于距离排序，可使用地图坐标拾取工具获取。</view>
				<view class="form-row">
					<view class="form-item" style="flex:1">
						<text class="label">经度</text>
						<input class="input" v-model="form.lon" placeholder="示例：113.94312" />
					</view>
					<view class="gap"></view>
					<view class="form-item" style="flex:1">
						<text class="label">纬度</text>
						<input class="input" v-model="form.lat" placeholder="示例：22.53845" />
					</view>
				</view>
			</view>

			<view class="section">
				<view class="section-title">联系人信息</view>
				<view class="form-item">
					<text class="label">联系人</text>
					<input class="input" v-model="form.contactName" placeholder="请输入联系人姓名" />
				</view>
				<view class="form-item">
					<text class="label">联系电话</text>
					<input class="input" v-model="form.contactPhone" placeholder="请输入联系电话" />
				</view>
			</view>

			<view class="section">
				<view class="section-title">资质证明</view>
				<view class="hint">可填写上传到对象存储的图片地址，便于平台审核。</view>
				<view class="form-item">
					<text class="label">营业执照 URL</text>
					<input class="input" v-model="form.businessLicenseUrl" placeholder="请输入图片链接" />
				</view>
				<view class="form-item">
					<text class="label">食品许可证 URL</text>
					<input class="input" v-model="form.foodLicenseUrl" placeholder="请输入图片链接" />
				</view>
			</view>

			<view class="submit-area">
				<button class="submit-btn" type="primary" :loading="submitting" @click="handleSubmit">保存信息</button>
			</view>
		</view>
	</scroll-view>
</template>

<script>
import { getOwnStoreInfo, updateStoreInfo } from '@/request/apis/merchant.js'

export default {
	data() {
		return {
			form: {
				name: '',
				logo: '',
				addressDetail: '',
				lon: '',
				lat: '',
				contactName: '',
				contactPhone: '',
				businessLicenseUrl: '',
				foodLicenseUrl: ''
			},
			submitting: false
		}
	},
	onLoad() {
		this.init()
	},
	methods: {
		async init() {
			try {
				const res = await getOwnStoreInfo()
				if (res.data) {
					this.form = { ...this.form, ...res.data }
				}
			} catch (error) {
				console.warn('读取店铺信息失败', error)
			}
		},
		async handleSubmit() {
			if (!this.form.name) {
				return uni.showToast({ title: '请填写店铺名称', icon: 'none' })
			}
			if (!this.form.contactPhone) {
				return uni.showToast({ title: '请填写联系电话', icon: 'none' })
			}
			this.submitting = true
			try {
				await updateStoreInfo({ ...this.form })
				uni.showToast({ title: '保存成功', icon: 'success' })
				setTimeout(() => {
					uni.navigateBack({ delta: 1 })
				}, 600)
			} catch (error) {
				console.error(error)
				const msg = typeof error === 'string' ? error : '保存失败'
				uni.showToast({ title: msg, icon: 'none' })
			} finally {
				this.submitting = false
			}
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	width: 100%;
	height: 100vh;
	background: #f5f6f9;
}

.container {
	padding: 30rpx;
}

.section {
	background: #fff;
	border-radius: 20rpx;
	padding: 28rpx;
	margin-bottom: 28rpx;
	box-shadow: 0 12rpx 28rpx rgba(15, 39, 86, 0.05);
}

.section-title {
	font-size: 30rpx;
	font-weight: 600;
	margin-bottom: 18rpx;
	color: #1d1d1f;
}

.hint {
	font-size: 24rpx;
	color: #8c8c8c;
	margin-bottom: 22rpx;
}

.form-item {
	display: flex;
	flex-direction: column;
	margin-bottom: 24rpx;
}

.form-row {
	display: flex;
	align-items: flex-start;
}

.gap {
	width: 24rpx;
}

.label {
	font-size: 26rpx;
	color: #666;
	margin-bottom: 12rpx;
}

.input {
	background: #f7f8fa;
	border-radius: 12rpx;
	padding: 20rpx;
	font-size: 26rpx;
	color: #1d1d1f;
}

.textarea {
	background: #f7f8fa;
	border-radius: 12rpx;
	padding: 20rpx;
	font-size: 26rpx;
	color: #1d1d1f;
	min-height: 140rpx;
}

.submit-area {
	margin-top: 40rpx;
}

.submit-btn {
	width: 100%;
	border-radius: 50rpx;
	background: linear-gradient(135deg, #3965ff 0%, #6236ff 100%);
	color: #fff;
	font-size: 30rpx;
	height: 88rpx;
	line-height: 88rpx;
	border: none;
}

.submit-btn:active {
	opacity: 0.9;
}

</style>
