<template>
  <view class="menu-page">
    <view class="menu-header">
      <view>
        <text class="title">商品管理</text>
        <text class="subtitle">维护分类及商品，及时更新以确保点餐准确</text>
      </view>
      <view class="header-actions">
        <view class="btn" @click="openCategoryForm()">新增分类</view>
        <view class="btn primary" :class="{ disabled: !categories.length }" @click="openProductForm()">新增商品</view>
      </view>
    </view>

    <view v-if="loading" class="loading">
      <view class="loading-line" v-for="n in 5" :key="n"></view>
    </view>

    <view v-else>
      <view v-if="!categories.length" class="empty">
        <image class="empty-icon" src="/static/icons/添加图片.png" mode="aspectFit" />
        <text class="empty-title">还没有创建商品分类</text>
        <text class="empty-desc">请先新增一个分类，再创建商品。</text>
      </view>
      <view v-else class="content">
        <scroll-view class="category-list" scroll-x enable-flex>
          <view
            v-for="category in categories"
            :key="category.id"
            class="category-pill"
            :class="{ active: category.id === selectedCategoryId }"
            @click="selectCategory(category.id)"
          >
            <text class="category-name">{{ category.name }}</text>
            <view class="category-ops">
              <text class="op" @click.stop="openCategoryForm(category)">编辑</text>
              <text class="op danger" @click.stop="confirmDeleteCategory(category)">删除</text>
            </view>
          </view>
        </scroll-view>

        <view class="products">
          <view v-if="!products.length" class="empty-products">
            <image class="empty-icon" src="/static/icons/添加图片.png" mode="aspectFit" />
            <text class="empty-title">当前分类暂无商品</text>
            <text class="empty-desc">点击“新增商品”快速建立菜单。</text>
          </view>
          <view v-else>
            <view v-for="product in products" :key="product.id" class="product-card">
              <image v-if="product.imageUrl" class="product-image" :src="product.imageUrl" mode="aspectFill" />
              <view v-else class="product-image placeholder">无图</view>
              <view class="product-info">
                <view class="product-top">
                  <text class="product-name">{{ product.name }}</text>
                  <text class="product-price">￥{{ formatPrice(product.price) }}</text>
                </view>
                <text class="product-desc">{{ product.description || '暂无描述' }}</text>
                <view class="product-meta">
                  <text class="meta">排序：{{ product.sortOrder != null ? product.sortOrder : 0 }}</text>
                  <view class="status">
                    <text class="status-label">{{ product.status === 1 ? '上架' : '下架' }}</text>
                    <switch
                      :checked="product.status === 1"
                      @change="handleStatusChange(product, $event.detail.value)"
                    />
                  </view>
                </view>
              </view>
              <view class="product-actions">
                <text class="action" @click="openProductForm(product)">编辑</text>
                <text class="action danger" @click="confirmDeleteProduct(product)">删除</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <nut-popup v-model:visible="showCategoryForm" position="bottom" round :style="{ height: '520rpx' }">
      <view class="popup">
        <view class="popup-header">
          <text>{{ categoryForm.id ? '编辑分类' : '新增分类' }}</text>
          <text class="close" @click="closeCategoryForm">×</text>
        </view>
        <view class="popup-body">
          <view class="form-item">
            <text class="label">分类名称</text>
            <input v-model="categoryForm.name" class="input" placeholder="请输入分类名称" maxlength="10" />
          </view>
          <view class="form-item">
            <text class="label">排序值</text>
            <input
              v-model.number="categoryForm.sortOrder"
              class="input"
              type="number"
              placeholder="数值越小越靠前"
            />
          </view>
        </view>
        <view class="popup-actions">
          <view class="btn" @click="closeCategoryForm">取消</view>
          <view class="btn primary" :class="{ disabled: categorySaving }" @click="submitCategory">
            {{ categorySaving ? '保存中...' : '保存' }}
          </view>
        </view>
      </view>
    </nut-popup>

    <nut-popup v-model:visible="showProductForm" position="bottom" round :style="{ height: '820rpx' }">
      <view class="popup">
        <view class="popup-header">
          <text>{{ productForm.id ? '编辑商品' : '新增商品' }}</text>
          <text class="close" @click="closeProductForm">×</text>
        </view>
        <view class="popup-body">
          <view class="form-item">
            <text class="label">所属分类</text>
            <picker :value="categoryIndex" :range="categories" range-key="name" @change="handleCategoryPicker">
              <view class="picker-value">{{ currentCategoryName }}</view>
            </picker>
          </view>
          <view class="form-item">
            <text class="label">商品名称</text>
            <input v-model="productForm.name" class="input" placeholder="请输入商品名称" maxlength="20" />
          </view>
          <view class="form-item">
            <text class="label">价格</text>
            <input v-model="productForm.price" class="input" type="digit" placeholder="请输入售价，例如 12.5" />
          </view>
          <view class="form-item">
            <text class="label">排序值</text>
            <input v-model.number="productForm.sortOrder" class="input" type="number" placeholder="默认 0" />
          </view>
          <view class="form-item">
            <text class="label">商品描述</text>
            <textarea
              v-model="productForm.description"
              class="textarea"
              auto-height
              placeholder="简单介绍商品亮点或口味"
            />
          </view>
          <view class="form-item image-picker">
            <text class="label">商品图片</text>
            <view class="image-box" @click="chooseProductImage">
              <image v-if="productForm.imageUrl" :src="productForm.imageUrl" mode="aspectFill" />
              <view v-else class="placeholder">点击上传</view>
            </view>
          </view>
          <view class="form-item switch-item">
            <text class="label">立即上架</text>
            <switch :checked="productForm.status === 1" @change="handleProductFormStatusChange" />
          </view>
        </view>
        <view class="popup-actions">
          <view class="btn" @click="closeProductForm">取消</view>
          <view class="btn primary" :class="{ disabled: productSaving }" @click="submitProduct">
            {{ productSaving ? '保存中...' : '保存' }}
          </view>
        </view>
      </view>
    </nut-popup>
  </view>
</template>

<script>
import {
  listMerchantCategories,
  createCategory,
  updateCategory,
  deleteCategory,
  listProducts,
  createProduct,
  updateProduct,
  deleteProduct
} from '@/request/apis/merchant.js'
import { uploadFile } from '@/request/request.js'

export default {
  data() {
    return {
      loading: false,
      categories: [],
      selectedCategoryId: null,
      products: [],
      showCategoryForm: false,
      categorySaving: false,
      categoryForm: {
        id: null,
        name: '',
        sortOrder: 0
      },
      showProductForm: false,
      productSaving: false,
      productForm: {
        id: null,
        categoryId: null,
        name: '',
        description: '',
        imageUrl: '',
        price: '',
        sortOrder: 0,
        status: 1
      }
    }
  },
  computed: {
    categoryIndex() {
      if (!this.productForm.categoryId) return 0
      const index = this.categories.findIndex((item) => item.id === this.productForm.categoryId)
      return index >= 0 ? index : 0
    },
    currentCategoryName() {
      const found = this.categories.find((item) => item.id === this.productForm.categoryId)
      return found ? found.name : '请选择分类'
    }
  },
  onShow() {
    this.initPage()
  },
  onPullDownRefresh() {
    this.initPage(true)
  },
  methods: {
    async initPage(fromPullDown = false) {
      this.loading = !fromPullDown
      try {
        await this.loadCategories()
      } finally {
        this.loading = false
        if (fromPullDown) {
          uni.stopPullDownRefresh()
        }
      }
    },
    async loadCategories() {
      try {
        const res = await listMerchantCategories()
        this.categories = res.data || []
        if (!this.categories.length) {
          this.selectedCategoryId = null
          this.products = []
          return
        }
        const existing = this.categories.find((item) => item.id === this.selectedCategoryId)
        this.selectedCategoryId = existing ? existing.id : this.categories[0].id
        await this.loadProducts()
      } catch (error) {
        console.warn('加载分类失败', error)
        uni.showToast({
          title: '加载分类失败',
          icon: 'none'
        })
      }
    },
    async loadProducts() {
      if (!this.selectedCategoryId) {
        this.products = []
        return
      }
      try {
        const res = await listProducts(this.selectedCategoryId)
        this.products = res.data || []
      } catch (error) {
        console.warn('加载商品失败', error)
        uni.showToast({
          title: '加载商品失败',
          icon: 'none'
        })
      }
    },
    selectCategory(categoryId) {
      if (this.selectedCategoryId === categoryId) return
      this.selectedCategoryId = categoryId
      this.loadProducts()
    },
    openCategoryForm(category) {
      if (category) {
        this.categoryForm = {
          id: category.id,
          name: category.name,
          sortOrder: category.sortOrder != null ? category.sortOrder : 0
        }
      } else {
        this.categoryForm = {
          id: null,
          name: '',
          sortOrder: 0
        }
      }
      this.showCategoryForm = true
    },
    closeCategoryForm() {
      this.showCategoryForm = false
    },
    async submitCategory() {
      if (!this.categoryForm.name.trim()) {
        uni.showToast({
          title: '请填写分类名称',
          icon: 'none'
        })
        return
      }
      const payload = {
        name: this.categoryForm.name.trim(),
        sortOrder: Number(this.categoryForm.sortOrder || 0)
      }
      this.categorySaving = true
      try {
        if (this.categoryForm.id) {
          await updateCategory(this.categoryForm.id, payload)
          uni.showToast({ title: '分类已更新', icon: 'success' })
        } else {
          await createCategory(payload)
          uni.showToast({ title: '分类已创建', icon: 'success' })
        }
        this.closeCategoryForm()
        await this.loadCategories()
      } catch (error) {
        console.warn('保存分类失败', error)
        uni.showToast({
          title: '保存失败，请稍后重试',
          icon: 'none'
        })
      } finally {
        this.categorySaving = false
      }
    },
    confirmDeleteCategory(category) {
      uni.showModal({
        title: '删除分类',
        content: `确定删除“${category.name}”吗？分类下的商品也需重新归类。`,
        success: async (res) => {
          if (res.confirm) {
            await this.deleteCategory(category.id)
          }
        }
      })
    },
    async deleteCategory(categoryId) {
      try {
        await deleteCategory(categoryId)
        uni.showToast({ title: '分类已删除', icon: 'success' })
        await this.loadCategories()
      } catch (error) {
        console.warn('删除分类失败', error)
        const message =
          (error && error.data && error.data.msg) ||
          (error && error.msg) ||
          '删除失败，请检查是否仍有关联商品'
        uni.showToast({
          title: message,
          icon: 'none'
        })
      }
    },
    openProductForm(product) {
      if (!this.categories.length) {
        uni.showToast({ title: '请先创建分类', icon: 'none' })
        return
      }
      if (product) {
        this.productForm = {
          id: product.id,
          categoryId: product.categoryId,
          name: product.name,
          description: product.description || '',
          imageUrl: product.imageUrl || '',
          price: String(product.price != null ? product.price : ''),
          sortOrder: product.sortOrder != null ? product.sortOrder : 0,
          status: product.status != null ? product.status : 1
        }
      } else {
        const defaultCategory = this.categories.find((item) => item.id === this.selectedCategoryId) || this.categories[0]
        this.productForm = {
          id: null,
          categoryId: defaultCategory.id,
          name: '',
          description: '',
          imageUrl: '',
          price: '',
          sortOrder: 0,
          status: 1
        }
      }
      this.showProductForm = true
    },
    closeProductForm() {
      this.showProductForm = false
    },
    handleCategoryPicker(event) {
      const index = Number(event.detail.value)
      const category = this.categories[index]
      if (category) {
        this.productForm.categoryId = category.id
      }
    },
    handleProductFormStatusChange(event) {
      this.productForm.status = event.detail.value ? 1 : 0
    },
    async chooseProductImage() {
      try {
        const res = await new Promise((resolve, reject) => {
          uni.chooseImage({
            count: 1,
            sizeType: ['compressed'],
            sourceType: ['album', 'camera'],
            success: resolve,
            fail: reject
          })
        })
        const filePath = res && res.tempFilePaths ? res.tempFilePaths[0] : ''
        if (!filePath) return
        uni.showLoading({ title: '上传中...' })
        const uploadRes = await uploadFile(filePath, {})
        const url = uploadRes && uploadRes.data ? uploadRes.data.url : ''
        if (url) {
          this.productForm.imageUrl = url
        } else {
          uni.showToast({ title: '上传失败，请重试', icon: 'none' })
        }
      } catch (error) {
        console.warn('上传图片失败', error)
        uni.showToast({ title: '上传失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },
    async submitProduct() {
      if (!this.productForm.name.trim()) {
        uni.showToast({ title: '请填写商品名称', icon: 'none' })
        return
      }
      const priceNumber = Number(this.productForm.price)
      if (!priceNumber || priceNumber <= 0) {
        uni.showToast({ title: '请输入正确的价格', icon: 'none' })
        return
      }
      if (!this.productForm.categoryId) {
        uni.showToast({ title: '请选择分类', icon: 'none' })
        return
      }
      const description = this.productForm.description ? this.productForm.description.trim() : ''
      const payload = {
        categoryId: this.productForm.categoryId,
        name: this.productForm.name.trim(),
        description,
        imageUrl: this.productForm.imageUrl || '',
        price: Number(priceNumber.toFixed(2)),
        sortOrder: Number(this.productForm.sortOrder || 0),
        status: this.productForm.status === 0 || this.productForm.status === 1 ? this.productForm.status : 1
      }
      this.productSaving = true
      try {
        if (this.productForm.id) {
          await updateProduct(this.productForm.id, payload)
          uni.showToast({ title: '商品已更新', icon: 'success' })
        } else {
          await createProduct(payload)
          uni.showToast({ title: '商品已创建', icon: 'success' })
        }
        this.closeProductForm()
        await this.loadProducts()
      } catch (error) {
        console.warn('保存商品失败', error)
        const message =
          (error && error.data && error.data.msg) ||
          (error && error.msg) ||
          '保存失败，请稍后重试'
        uni.showToast({ title: message, icon: 'none' })
      } finally {
        this.productSaving = false
      }
    },
    confirmDeleteProduct(product) {
      uni.showModal({
        title: '删除商品',
        content: `确定删除“${product.name}”吗？`,
        success: async (res) => {
          if (res.confirm) {
            await this.deleteProduct(product.id)
          }
        }
      })
    },
    async deleteProduct(productId) {
      try {
        await deleteProduct(productId)
        uni.showToast({ title: '商品已删除', icon: 'success' })
        await this.loadProducts()
      } catch (error) {
        console.warn('删除商品失败', error)
        const message =
          (error && error.data && error.data.msg) ||
          (error && error.msg) ||
          '删除失败，请稍后再试'
        uni.showToast({ title: message, icon: 'none' })
      }
    },
    async handleStatusChange(product, checked) {
      const targetStatus = checked ? 1 : 0
      const previousStatus = product.status
      product.status = targetStatus
      const payload = {
        categoryId: product.categoryId,
        name: product.name,
        description: product.description || '',
        imageUrl: product.imageUrl || '',
        price: Number(product.price),
        sortOrder: Number(product.sortOrder != null ? product.sortOrder : 0),
        status: targetStatus
      }
      try {
        await updateProduct(product.id, payload)
        uni.showToast({
          title: targetStatus === 1 ? '已上架' : '已下架',
          icon: 'success'
        })
      } catch (error) {
        product.status = previousStatus
        console.warn('更新商品状态失败', error)
        uni.showToast({ title: '操作失败，请重试', icon: 'none' })
      }
    },
    formatPrice(price) {
      if (price === null || price === undefined) {
        return '0.00'
      }
      const num = Number(price)
      if (Number.isNaN(num)) {
        return String(price)
      }
      return num.toFixed(2)
    }
  }
}
</script>

<style scoped lang="scss">
.menu-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding: 24rpx 24rpx 48rpx;
  box-sizing: border-box;
}

.menu-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 24rpx;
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

.header-actions {
  display: flex;
  gap: 18rpx;
}

.btn {
  padding: 16rpx 28rpx;
  border-radius: 999rpx;
  background: #fff;
  font-size: 26rpx;
  color: #303133;
  box-shadow: 0 10rpx 24rpx rgba(0, 0, 0, 0.04);
}

.btn.primary {
  background: linear-gradient(135deg, #07c160, #05a050);
  color: #fff;
}

.btn.disabled {
  opacity: 0.6;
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

@keyframes skeleton {
  0% {
    background-position: -200rpx 0;
  }
  100% {
    background-position: 200rpx 0;
  }
}

.content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.category-list {
  white-space: nowrap;
  padding-bottom: 8rpx;
}

.category-pill {
  display: inline-flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: center;
  padding: 18rpx 28rpx;
  margin-right: 16rpx;
  background: #fff;
  border-radius: 24rpx;
  box-shadow: 0 10rpx 24rpx rgba(0, 0, 0, 0.05);
  min-width: 220rpx;
}

.category-pill.active {
  background: linear-gradient(135deg, #07c160, #05a050);
  color: #fff;
}

.category-pill.active .category-name,
.category-pill.active .op {
  color: #fff;
}

.category-name {
  font-size: 30rpx;
  font-weight: 500;
  margin-bottom: 12rpx;
  color: inherit;
}

.category-ops {
  display: flex;
  gap: 16rpx;
}

.op {
  font-size: 24rpx;
  color: #409eff;
}

.op.danger {
  color: #f56c6c;
}

.products {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.product-card {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 24rpx;
  box-shadow: 0 10rpx 24rpx rgba(0, 0, 0, 0.05);
}

.product-image {
  width: 160rpx;
  height: 160rpx;
  border-radius: 20rpx;
  background: #f2f3f5;
}

.product-image.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  color: #c0c4cc;
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.product-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-name {
  font-size: 32rpx;
  font-weight: 600;
  color: #303133;
}

.product-price {
  font-size: 32rpx;
  font-weight: 600;
  color: #ff4d4f;
}

.product-desc {
  font-size: 26rpx;
  color: #606266;
  line-height: 1.4;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 24rpx;
  color: #909399;
}

.status {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.product-actions {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.action {
  font-size: 26rpx;
  color: #409eff;
}

.action.danger {
  color: #f56c6c;
}

.empty,
.empty-products {
  padding: 64rpx 32rpx;
  border-radius: 28rpx;
  background: #fff;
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

.popup {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 32rpx;
  box-sizing: border-box;
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 34rpx;
  font-weight: 600;
  margin-bottom: 24rpx;
}

.close {
  font-size: 44rpx;
  color: #c0c4cc;
}

.popup-body {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.form-item {
  background: #f7f8fa;
  border-radius: 20rpx;
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.label {
  font-size: 26rpx;
  color: #606266;
}

.input {
  width: 100%;
  font-size: 30rpx;
  color: #303133;
}

.textarea {
  width: 100%;
  min-height: 120rpx;
  font-size: 28rpx;
  color: #303133;
}

.picker-value {
  font-size: 30rpx;
  color: #303133;
}

.image-picker .image-box {
  width: 100%;
  height: 200rpx;
  border-radius: 20rpx;
  background: #fff;
  border: 2rpx dashed #d9d9d9;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.image-picker image {
  width: 100%;
  height: 100%;
}

.image-picker .placeholder {
  font-size: 28rpx;
  color: #909399;
}

.switch-item {
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
}

.popup-actions {
  display: flex;
  gap: 24rpx;
  margin-top: 24rpx;
}

.popup-actions .btn {
  flex: 1;
  text-align: center;
}

.popup-actions .btn.primary {
  background: linear-gradient(135deg, #07c160, #05a050);
  color: #fff;
}
</style>
