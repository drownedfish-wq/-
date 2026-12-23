<template>
	<view class="index-proxy"></view>
</template>

<script>
	function buildQuery(options) {
		return Object.keys(options || {})
			.filter((key) => options[key] !== undefined && options[key] !== null && options[key] !== '')
			.map((key) => `${encodeURIComponent(key)}=${encodeURIComponent(options[key])}`)
			.join('&')
	}

	export default {
		data() {
			return {
				redirecting: false
			}
		},
		onLoad(options) {
			if (this.redirecting) {
				return
			}
			this.redirecting = true
			const query = buildQuery(options)
			const target = `/tabbarPages/index-shell${query ? `?${query}` : ''}`
			uni.redirectTo({
				url: target,
				fail: () => {
					uni.reLaunch({
						url: target
					})
				}
			})
		}
	}
</script>

<style scoped>
	.index-proxy {
		width: 100%;
		height: 100vh;
		background: #F8F8F8;
	}
</style>
