<!-- 注意这里的 lang="scss"，并且没有 scoped -->
<style lang="scss">
	@import "nutui-uniapp/styles/index.scss"; 
	
</style>
<script>
	import {checkLogin,xcxLogin,getInfo,login} from "@/request/apis/login.js";
	import {getSchool} from "@/request/apis/school.js";
	import { getOwnStoreInfo } from "@/request/apis/merchant.js";
	
	export default {
	
		onLaunch: function() {
			console.log('App Launch')
			login.call(this)
			
		},
		onShow: function() {
			console.log('App Show')
		},
		onHide: function() {
			console.log('App Hide')
		},
		methods: {
			checkSchool() {
				let school = uni.getStorageSync("currentSchool")
				if(school == null || school == undefined || school == '') {
					uni.navigateTo({
						url:"/pages/API/school/select/select"
					})
				}
				else {
					getSchool(school.id).then(res => {
						console.log(res);
						this.$store.commit('setSchool', res.data);
						
						uni.setStorageSync("currentSchool",res.data)
					})
				}
				this.$store.commit('setAppLaunch', true);
				
			},
			async login(){
				let isLogined = await checkLogin();
				console.log(isLogined);
				if(!isLogined.data) {
					uni.showLoading({
						title:"登陆中...",
						duration:2000
					});
					let code = await this.getCode();
					let loginRes = await xcxLogin({"xcxCode":code});
					let token = loginRes.data.token
					uni.setStorageSync("token",token)
				}
			let info = await getInfo();
			console.log(info);
			this.$store.commit('login', info.data.user);
			this.$store.commit('setConfig', info.data.config);
			const merchantInfo = await this.syncMerchantInfo();
			if (merchantInfo && merchantInfo.status === 1) {
				await this.ensureMerchantSchool(merchantInfo.schoolId);
				this.$store.commit('setAppLaunch', true);
				uni.reLaunch({
					url: '/pages/merchant/dashboard/dashboard'
				});
				return;
			}
			this.checkSchool()
			},
			async getCode() {
				const code = await getLoginCode();
				return code;
			}
			,
			async syncMerchantInfo() {
				try {
					const res = await getOwnStoreInfo();
					if (res && res.data) {
						this.$store.commit('setMerchant', res.data);
						return res.data;
					}
				} catch (error) {
					console.warn('获取商家信息失败', error);
				}
				this.$store.commit('setMerchant', null);
				return null;
			},
			async ensureMerchantSchool(schoolId) {
				if (!schoolId) {
					return;
				}
				try {
					const res = await getSchool(schoolId);
					this.$store.commit('setSchool', res.data);
					uni.setStorageSync("currentSchool", res.data);
				} catch (error) {
					console.warn('加载商家校园信息失败', error);
				}
			}

			
		},
		
	}
	const getLoginCode = () => {
	  return new Promise((resolve, reject) => {
	    uni.login({
	      success: (res) => {
	        if (res.code) {
	          resolve(res.code);  // 返回 code
	        } else {
	          reject('获取 code 失败');
	        }
	      },
	      fail: (err) => {
	        reject('登录失败: ' + err.errMsg);  // 错误处理
	      },
	    });
	  });
	};
</script>

