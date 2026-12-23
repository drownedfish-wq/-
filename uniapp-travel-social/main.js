import App from './App'
import store from './store'
import {
	$http
} from '@escook/request-miniprogram'
import Vue from 'vue'
import GoEasy from '@/uni_modules/GOEASY-IM/js_sdk/goeasy-2.12.4.esm.min.js'
Vue.config.productionTip = false
App.mpType = 'app'
import uView from "uview-ui";
Vue.use(uView);
// 引入全局TuniaoUI
import TuniaoUI from './tuniao-ui'
Vue.use(TuniaoUI)
uni.$http = $http
Vue.prototype.$http = $http
$http.baseUrl = 'http://127.0.0.1:8082'
const AUTH_STORAGE_KEYS = ['token', 'userId']
const NOTIFICATION_ROUTE_BUILDERS = {
	[GoEasy.IM_SCENE.PRIVATE]: (message) => '/messagePages/privateChat?to=' + message.senderId,
	[GoEasy.IM_SCENE.GROUP]: (message) => '/messagePages/groupChat?to=' + message.groupId
}
// 引入TuniaoUI提供的vuex简写方法
let vuexStore = require('@/store/$t.mixin.js')
Vue.mixin(vuexStore)

// 引入TuniaoUI对小程序分享的mixin封装
let mpShare = require('tuniao-ui/libs/mixin/mpShare.js')
Vue.mixin(mpShare)
$http.beforeRequest = function(options) {
	uni.showLoading({
		title: "加载中..."
	})
	options.header = {
		'token': uni.getStorageSync('token'),
	}
}

Vue.prototype.ScanAudio = function(path) {
	var music = null;
	music = uni.createInnerAudioContext(); //创建播放器对象 
	music.src = path;  
	music.play();
	music.onEnded(() => {
		music = null;	
	});
}
$http.afterRequest = function(options) {
	if (options.statusCode === 401) {
		AUTH_STORAGE_KEYS.forEach((key) => {
			uni.removeStorageSync(key)
		})
		uni.redirectTo({
			url: '/homePages/login/login'
		})
		uni.showToast({
			title: '登录失效~',
			icon: 'error'
		})
	}
	uni.hideLoading()
}
uni.$showMsg = function(title = '数据加载失败', duration = 1500) {
	uni.showToast({
		title,
		duration,
		icon: 'none'
	})
}
// 检查当前环境是否支持通知
let allowNotification = false;
try {
    if (typeof uni !== 'undefined' && uni.getSystemInfoSync) {
        uni.getSystemInfoSync();
        // 只在支持通知的环境下启用通知
        allowNotification = true;
    }
} catch (e) {
    console.log('当前环境不支持系统信息获取:', e);
}

GoEasy.init({
    host:"hangzhou.goeasy.io",
    appkey:"BC-8da4348c79f04d33bad09f8c1be2f051",
    modules: ['im'],
    allowNotification: allowNotification
});

uni.$GoEasy = GoEasy;

GoEasy.onClickNotification((message) => {
    let currentUrl;
    const routes = getCurrentPages();

    if (routes && routes.length) {
        const curRoute = routes[routes.length - 1].route;
        const curParam = routes[routes.length - 1].options;
        currentUrl = '/' + curRoute + `?to=${curParam.to}`;
    }

    const buildRoute = NOTIFICATION_ROUTE_BUILDERS[message.toType];
    const newUrl = buildRoute ? buildRoute(message) : '';

    if (newUrl && currentUrl !== newUrl) {
        uni.navigateTo({
            url: newUrl,
        });
    }

});
const app = new Vue({
	store,
	...App
})

app.$mount()	
