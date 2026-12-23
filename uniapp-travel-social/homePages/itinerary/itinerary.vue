<template>
  <view class="it-root">

    <!-- 顶部导航 -->
    <view class="it-nav">
      <view class="it-nav__back" @click="goBack">
        <uni-icons type="arrowleft" size="22" color="#fff"></uni-icons>
      </view>
      <text class="it-nav__title">AI 行程规划</text>
      <view class="it-nav__share" @click="onShare">
        <uni-icons type="redo" size="20" color="#fff"></uni-icons>
      </view>
    </view>

    <scroll-view class="it-scroll" scroll-y enable-back-to-top>

      <!-- 封面 Hero -->
      <view class="it-hero">
        <image class="it-hero__bg" :src="itinerary.coverImg" mode="aspectFill"></image>
        <view class="it-hero__overlay">
          <view class="it-hero__badges">
            <view class="it-hero__badge">{{ itinerary.days }}天{{ itinerary.nights }}夜</view>
            <view class="it-hero__badge it-hero__badge--blue">AI 生成</view>
          </view>
          <text class="it-hero__title">{{ itinerary.destination }}</text>
          <text class="it-hero__sub">{{ itinerary.theme }}</text>
          <view class="it-hero__meta">
            <view class="it-hero__meta-item">
              <uni-icons type="person" size="16" color="rgba(255,255,255,.7)"></uni-icons>
              <text>{{ itinerary.people }}人出行</text>
            </view>
            <view class="it-hero__meta-item">
              <uni-icons type="wallet" size="16" color="rgba(255,255,255,.7)"></uni-icons>
              <text>预算 {{ itinerary.budget }}</text>
            </view>
            <view class="it-hero__meta-item">
              <uni-icons type="calendar" size="16" color="rgba(255,255,255,.7)"></uni-icons>
              <text>{{ itinerary.date }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- Tab 切换 -->
      <view class="it-tabs">
        <view
          v-for="(tab, i) in tabs"
          :key="i"
          class="it-tab"
          :class="{ 'it-tab--active': activeTab === i }"
          @click="activeTab = i"
        >
          <text>{{ tab }}</text>
        </view>
      </view>

      <!-- ========== Tab 0：每日行程 ========== -->
      <view v-if="activeTab === 0">
        <view v-for="(day, di) in itinerary.days_list" :key="di" class="it-day">
          <!-- 天数标题 -->
          <view class="it-day__header">
            <view class="it-day__badge">
              <text class="it-day__badge-num">D{{ di + 1 }}</text>
            </view>
            <view class="it-day__header-info">
              <text class="it-day__title">{{ day.title }}</text>
              <text class="it-day__date">{{ day.date }}</text>
            </view>
            <text class="it-day__weather">{{ day.weather }}</text>
          </view>

          <!-- 时间轴 -->
          <view class="it-timeline">
            <view
              v-for="(item, ii) in day.items"
              :key="ii"
              class="it-tl-item"
            >
              <!-- 时间轴左侧 -->
              <view class="it-tl-left">
                <text class="it-tl-time">{{ item.time }}</text>
                <view class="it-tl-line" v-if="ii < day.items.length - 1"></view>
              </view>
              <!-- 内容卡片 -->
              <view
                class="it-tl-card"
                :class="'it-tl-card--' + item.type"
                @click="onItemTap(item)"
              >
                <view class="it-tl-card__head">
                  <view class="it-tl-card__icon-wrap" :class="'it-tl-card__icon-wrap--' + item.type">
                    <text class="it-tl-card__icon">{{ typeIcon(item.type) }}</text>
                  </view>
                  <view class="it-tl-card__info">
                    <text class="it-tl-card__name">{{ item.name }}</text>
                    <text class="it-tl-card__addr">{{ item.address }}</text>
                  </view>
                  <view class="it-tl-card__tag" :class="'it-tl-card__tag--' + item.type">
                    {{ typeLabel(item.type) }}
                  </view>
                </view>
                <text v-if="item.desc" class="it-tl-card__desc">{{ item.desc }}</text>
                <view class="it-tl-card__footer">
                  <view v-if="item.rating" class="it-tl-card__rating">
                    <text class="it-tl-card__star">★</text>
                    <text>{{ item.rating }}</text>
                  </view>
                  <text v-if="item.duration" class="it-tl-card__duration">⏱ {{ item.duration }}</text>
                  <text v-if="item.price" class="it-tl-card__price">{{ item.price }}</text>
                </view>
                <!-- 酒店额外信息 -->
                <view v-if="item.type === 'hotel'" class="it-hotel-row">
                  <image class="it-hotel-img" :src="item.image" mode="aspectFill"></image>
                  <view class="it-hotel-info">
                    <view class="it-hotel-tags">
                      <text v-for="(t,ti) in item.hotelTags" :key="ti" class="it-hotel-tag">{{ t }}</text>
                    </view>
                    <view class="it-hotel-btns">
                      <view class="it-btn it-btn--outline" @click.stop="callHotel(item)">预订</view>
                      <view class="it-btn it-btn--fill" @click.stop="navToHotel">查看详情</view>
                    </view>
                  </view>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- ========== Tab 1：景点列表 ========== -->
      <view v-if="activeTab === 1" class="it-spots">
        <view class="it-section-title">推荐景点 ({{ spots.length }})</view>
        <view
          v-for="(spot, si) in spots"
          :key="si"
          class="it-spot-card"
          @click="onSpotTap(spot)"
        >
          <image class="it-spot-card__img" :src="spot.image" mode="aspectFill"></image>
          <view class="it-spot-card__body">
            <view class="it-spot-card__row">
              <text class="it-spot-card__name">{{ spot.name }}</text>
              <view class="it-spot-card__rating">
                <text class="it-spot-card__star">★</text>
                <text>{{ spot.rating }}</text>
              </view>
            </view>
            <text class="it-spot-card__category">{{ spot.category }}</text>
            <text class="it-spot-card__desc">{{ spot.desc }}</text>
            <view class="it-spot-card__footer">
              <text class="it-spot-card__price">{{ spot.price }}</text>
              <text class="it-spot-card__duration">⏱ {{ spot.bestTime }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- ========== Tab 2：酒店推荐 ========== -->
      <view v-if="activeTab === 2" class="it-hotels">
        <view class="it-section-title">推荐住宿 ({{ hotels.length }})</view>
        <!-- 筛选 -->
        <scroll-view scroll-x class="it-filter-scroll">
          <view class="it-filters">
            <view
              v-for="(f, fi) in hotelFilters"
              :key="fi"
              class="it-filter"
              :class="{ 'it-filter--on': activeFilter === fi }"
              @click="activeFilter = fi"
            >{{ f }}</view>
          </view>
        </scroll-view>
        <!-- 酒店卡片 -->
        <view
          v-for="(hotel, hi) in filteredHotels"
          :key="hi"
          class="it-hotel-card"
          @click="navToHotel"
        >
          <image class="it-hotel-card__img" :src="hotel.image" mode="aspectFill"></image>
          <view class="it-hotel-card__body">
            <view class="it-hotel-card__row1">
              <text class="it-hotel-card__name">{{ hotel.name }}</text>
              <text class="it-hotel-card__price"><text class="it-hotel-card__price-num">{{ hotel.priceNum }}</text>元/晚</text>
            </view>
            <view class="it-hotel-card__stars">
              <text v-for="n in hotel.stars" :key="n" class="it-hotel-card__star">★</text>
            </view>
            <text class="it-hotel-card__addr">📍 {{ hotel.address }}</text>
            <view class="it-hotel-card__tags">
              <text v-for="(t, ti) in hotel.tags" :key="ti" class="it-hotel-card__tag">{{ t }}</text>
            </view>
            <view class="it-hotel-card__footer">
              <view class="it-hotel-card__score">
                <text class="it-hotel-card__score-num">{{ hotel.score }}</text>
                <text class="it-hotel-card__score-label">推荐</text>
              </view>
              <view class="it-btn it-btn--fill" @click.stop="navToHotel">立即预订</view>
            </view>
          </view>
        </view>
      </view>

      <!-- ========== Tab 3：费用预算 ========== -->
      <view v-if="activeTab === 3" class="it-budget">
        <view class="it-section-title">旅行费用预算</view>
        <!-- 总计卡片 -->
        <view class="it-budget-total">
          <text class="it-budget-total__label">人均预算</text>
          <text class="it-budget-total__num">{{ itinerary.budget }}</text>
          <text class="it-budget-total__sub">{{ itinerary.people }}人 · {{ itinerary.days }}天{{ itinerary.nights }}夜</text>
        </view>
        <!-- 分项 -->
        <view class="it-budget-items">
          <view v-for="(item, bi) in budgetItems" :key="bi" class="it-budget-item">
            <view class="it-budget-item__left">
              <text class="it-budget-item__icon">{{ item.icon }}</text>
              <view>
                <text class="it-budget-item__name">{{ item.name }}</text>
                <text class="it-budget-item__detail">{{ item.detail }}</text>
              </view>
            </view>
            <view class="it-budget-item__right">
              <text class="it-budget-item__amount">{{ item.amount }}</text>
              <view class="it-budget-item__bar-wrap">
                <view class="it-budget-item__bar" :style="{ width: item.percent + '%' }"></view>
              </view>
            </view>
          </view>
        </view>
        <!-- 小贴士 -->
        <view class="it-tips">
          <text class="it-tips__title">💡 省钱小贴士</text>
          <view v-for="(tip, ti) in tips" :key="ti" class="it-tip-item">
            <text class="it-tip-dot">·</text>
            <text class="it-tip-text">{{ tip }}</text>
          </view>
        </view>
      </view>

      <!-- 底部操作栏 -->
      <view class="it-actions">
        <view class="it-action-btn it-action-btn--outline" @click="openAiChat">
          <uni-icons type="chat" size="18" color="#4e84ff"></uni-icons>
          <text>修改行程</text>
        </view>
        <view class="it-action-btn it-action-btn--history" @click="goHistory">
          <uni-icons type="list" size="18" color="#666"></uni-icons>
          <text>历史行程</text>
        </view>
        <view class="it-action-btn it-action-btn--collab" @click="onInviteFriend">
          <uni-icons type="person" size="18" color="#7c3aed"></uni-icons>
          <text>邀请协作</text>
        </view>
        <view class="it-action-btn it-action-btn--fill" @click="onSave" :class="{ 'it-action-btn--saving': isSaving }">
          <uni-icons type="download" size="18" color="#fff"></uni-icons>
          <text>{{ isSaved ? '已保存' : '保存行程' }}</text>
        </view>
      </view>

      <view style="height: 40rpx;"></view>
    </scroll-view>

  </view>
</template>

<script>
export default {
  data() {
    return {
      // AI 传递的预填信息
      prefill: {},
      activeTab: 0,
      activeFilter: 0,
      isSaving: false,
      isSaved: false,
      collabRoomId: null,
      inviteCode: null,
      isCreatingCollab: false,
      tabs: ['每日行程', '景点', '酒店', '预算'],
      hotelFilters: ['全部', '五星酒店', '精品民宿', '连锁酒店', '亲子友好'],
      itinerary: {
        destination: '三亚 · 海南',
        theme: '阳光沙滩 · 热带风情度假之旅',
        days: 3, nights: 2,
        people: 2,
        budget: '¥3,500/人',
        date: '可随时出发',
        coverImg: 'https://pic4.zhimg.com/80/v2-d1c477cac4f61e373ea95593b45ef253_1440w.webp',
        days_list: [
          {
            title: '抵达三亚，感受热带风情',
            date: '第一天',
            weather: '☀️ 晴 28°C',
            items: [
              { time: '09:00', type: 'transport', name: '乘飞机抵达三亚凤凰国际机场', address: '三亚市天涯区', desc: '抵达后换乘机场快线或打车前往酒店', duration: '2小时', price: '机票另计' },
              { time: '12:00', type: 'food', name: '椰树村海鲜广场', address: '三亚市海棠区椰树村', desc: '品尝新鲜海鲜，本地特色椰子鸡、清蒸石斑鱼', rating: 4.6, duration: '1.5小时', price: '人均¥150' },
              { time: '14:00', type: 'hotel', name: '入住三亚亚龙湾国际玫瑰谷度假酒店', address: '三亚市亚龙湾', desc: '五星度假酒店，直面亚龙湾海滩', rating: 4.8, price: '¥1,280/晚', image: 'https://img2.baidu.com/it/u=1098898581,2945820820&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', hotelTags: ['含早', '海景房', '无边泳池', '儿童乐园'] },
              { time: '16:00', type: 'spot', name: '亚龙湾海滩', address: '三亚市亚龙湾国家旅游度假区', desc: '碧水白沙，享受阳光浴、游泳、浮潜', rating: 4.8, duration: '2小时', price: '免费' },
              { time: '19:30', type: 'food', name: '三亚湾路海鲜一条街', address: '三亚市天涯区三亚湾路', desc: '夜晚逛海鲜街，选购新鲜海鲜加工', rating: 4.5, duration: '2小时', price: '人均¥200' }
            ]
          },
          {
            title: '天涯海角 · 蜈支洲岛',
            date: '第二天',
            weather: '⛅ 多云 26°C',
            items: [
              { time: '08:00', type: 'food', name: '酒店自助早餐', address: '酒店内', desc: '丰盛的热带早餐', duration: '1小时', price: '含早' },
              { time: '09:30', type: 'spot', name: '蜈支洲岛', address: '三亚市海棠区', desc: '乘坐快艇上岛，体验浮潜、潜水、水上项目', rating: 4.9, duration: '5小时', price: '¥198/人含船票' },
              { time: '15:00', type: 'spot', name: '天涯海角风景区', address: '三亚市天涯区天涯路', desc: '观赏著名的天涯石、海角石，感受浪漫意境', rating: 4.5, duration: '2小时', price: '¥65/人' },
              { time: '19:00', type: 'food', name: '鹿回头广场附近餐厅', address: '三亚市河东区', desc: '品尝地道三亚小吃：抱罗粉、陵水酸粉', rating: 4.4, duration: '1.5小时', price: '人均¥80' }
            ]
          },
          {
            title: '南山文化 · 愉快归程',
            date: '第三天',
            weather: '☀️ 晴 29°C',
            items: [
              { time: '08:30', type: 'spot', name: '南山文化旅游区', address: '三亚市崖州区南山村', desc: '参观108米南海观音、寺院，感受佛教文化', rating: 4.7, duration: '3小时', price: '¥150/人' },
              { time: '12:00', type: 'food', name: '崖州古城美食街', address: '三亚市崖州区', desc: '品尝海南本地特色美食，带手信回家', rating: 4.3, duration: '1.5小时', price: '人均¥60' },
              { time: '14:00', type: 'transport', name: '前往三亚凤凰国际机场', address: '三亚市天涯区机场路', desc: '乘机返程，圆满结束度假旅途', duration: '1小时', price: '' }
            ]
          }
        ]
      },
      spots: [
        { name: '亚龙湾', category: '海滩', rating: 4.8, desc: '国家级旅游度假区，7.5公里长的弧形海湾，水清沙白', price: '免费', bestTime: '建议2-3小时', image: 'https://img1.baidu.com/it/u=2088174616,3635390284&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500' },
        { name: '蜈支洲岛', category: '海岛', rating: 4.9, desc: '浮潜圣地，可体验水下世界，岛上热带植物繁茂', price: '¥198/人', bestTime: '建议5-6小时', image: 'https://img0.baidu.com/it/u=2503607256,3726476996&fm=253&fmt=auto&app=138&f=JPEG?w=889&h=500' },
        { name: '天涯海角', category: '人文景区', rating: 4.5, desc: '中国最南端，以天涯石、海角石著称的浪漫海角', price: '¥65/人', bestTime: '建议1.5-2小时', image: 'https://img2.baidu.com/it/u=3337975473,3893768897&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500' },
        { name: '南山文化旅游区', category: '文化景区', rating: 4.7, desc: '108米南海观音铜像，佛教文化深厚，海天一色', price: '¥150/人', bestTime: '建议3小时', image: 'https://iknow-pic.cdn.bcebos.com/060828381f30e9244db7b1a542086e061d95f717' },
        { name: '三亚湾', category: '海滩', rating: 4.4, desc: '城区内免费海滩，适合散步、看日落', price: '免费', bestTime: '傍晚1小时', image: 'https://pic4.zhimg.com/80/v2-d1c477cac4f61e373ea95593b45ef253_1440w.webp' }
      ],
      hotels: [
        { name: '三亚亚龙湾国际玫瑰谷', stars: 5, address: '三亚市亚龙湾旅游度假区', tags: ['海景房', '无边泳池', '含早', '儿童乐园'], priceNum: '1280', score: 9.5, image: 'https://img2.baidu.com/it/u=1098898581,2945820820&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', level: '五星酒店' },
        { name: '三亚海棠湾英迪格酒店', stars: 5, address: '三亚市海棠区海棠湾', tags: ['设计酒店', '直达海滩', '精品餐厅'], priceNum: '1680', score: 9.6, image: 'https://img0.baidu.com/it/u=3695843776,1124543489&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', level: '五星酒店' },
        { name: '三亚山钦湾民宿', stars: 4, address: '三亚市亚龙湾附近', tags: ['精品民宿', '私人泳池', '情侣套房'], priceNum: '680', score: 9.2, image: 'https://img2.baidu.com/it/u=3337975473,3893768897&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', level: '精品民宿' },
        { name: '亚特兰蒂斯三亚度假酒店', stars: 5, address: '三亚市海棠区海棠路', tags: ['水上乐园', '亲子首选', '一价全包'], priceNum: '2280', score: 9.4, image: 'https://iknow-pic.cdn.bcebos.com/060828381f30e9244db7b1a542086e061d95f717', level: '亲子友好' }
      ],
      budgetItems: [
        { icon: '✈️', name: '交通费', detail: '往返机票+本地交通', amount: '¥1,200', percent: 34 },
        { icon: '🏨', name: '住宿费', detail: '2晚五星酒店', amount: '¥1,280', percent: 37 },
        { icon: '🎫', name: '景点门票', detail: '5个景点', amount: '¥473', percent: 14 },
        { icon: '🍜', name: '餐饮费', detail: '6餐', amount: '¥490', percent: 14 },
        { icon: '🛍️', name: '购物/其他', detail: '纪念品+保险', amount: '¥300', percent: 9 }
      ],
      tips: [
        '提前7-15天购机票可节省20%-40%费用',
        '景区门票可在小程序官方渠道提前购买享折扣',
        '海鲜直接在集市购买后委托加工，比餐厅便宜一半',
        '酒店选择含早产品，可省去早餐费用',
        '购买旅行保险约40-60元/人，性价比高'
      ]
    };
  },
  computed: {
    filteredHotels() {
      if (this.activeFilter === 0) return this.hotels;
      const f = this.hotelFilters[this.activeFilter];
      return this.hotels.filter(h => h.level === f || h.tags.some(t => t.includes(f.replace('酒店','').replace('民宿',''))));
    }
  },
  onLoad(opts) {
    if (opts && (opts.dest || opts.days || opts.theme || opts.summary)) {
      this.prefill = {
        destination: opts.dest ? decodeURIComponent(opts.dest) : '',
        days: parseInt(opts.days) || 0,
        theme: opts.theme ? decodeURIComponent(opts.theme) : '',
        hotelPref: opts.hotelPref || '',
        summary: opts.summary ? decodeURIComponent(opts.summary) : ''
      };
      if (this.prefill.destination) {
        this.itinerary.destination = this.prefill.destination + ' · 旅行';
        this.itinerary.theme = this.prefill.theme || 'AI 为您定制的旅行行程';
      }
      if (this.prefill.days > 0) {
        this.itinerary.days = this.prefill.days;
        this.itinerary.nights = this.prefill.days - 1;
      }
      if (this.prefill.summary) {
        uni.showToast({ title: '已加载对话中的旅行信息', icon: 'none', duration: 2000 });
      }
    }
  },
  methods: {
    goBack() { uni.navigateBack(); },
    onShare() { uni.showToast({ title: '分享行程', icon: 'none' }); },
    async onSave() {
      if (this.isSaving || this.isSaved) return;
      this.isSaving = true;
      try {
        const userId = uni.getStorageSync('userId');
        if (!userId) {
          uni.showToast({ title: '请先登录', icon: 'none' });
          this.isSaving = false;
          return;
        }
        const dest = this.itinerary.destination
          ? this.itinerary.destination.split('·')[0].trim()
          : (this.prefill.destination || '未知目的地');
        const payload = {
          userId: parseInt(userId),
          destination: dest,
          days: this.itinerary.days || 3,
          theme: this.itinerary.theme || '',
          budget: this.itinerary.budget || '',
          people: this.itinerary.people || 1,
          content: JSON.stringify({
            destination: this.itinerary.destination,
            theme: this.itinerary.theme,
            days: this.itinerary.days,
            days_list: this.itinerary.days_list
          }),
          coverImg: this.itinerary.coverImg || ''
        };
        const [err, res] = await uni.request({
          url: 'http://127.0.0.1:8082/itinerary/save',
          method: 'POST',
          data: payload,
          header: { 'Content-Type': 'application/json' }
        });
        if (!err && res.statusCode === 200 && res.data && res.data.code === 1) {
          this.isSaved = true;
          uni.showToast({ title: '行程已保存', icon: 'success' });
        } else {
          // 降级：本地存储
          const saved = uni.getStorageSync('savedItineraries') || [];
          saved.unshift({ ...payload, id: Date.now(), title: dest + ' ' + (this.itinerary.days || 3) + '天行程', createTime: new Date().toLocaleDateString() });
          uni.setStorageSync('savedItineraries', saved.slice(0, 20));
          this.isSaved = true;
          uni.showToast({ title: '行程已保存（本地）', icon: 'success' });
        }
      } catch (e) {
        uni.showToast({ title: '保存失败，请重试', icon: 'none' });
      } finally {
        this.isSaving = false;
      }
    },
    goHistory() {
      uni.navigateTo({ url: '/homePages/itinerary/itinerary-history' });
    },
    openAiChat() {
      const q = this.prefill && this.prefill.destination
        ? `帮我修改${this.prefill.destination}行程`
        : '帮我修改三亚行程';
      uni.navigateTo({ url: '/homePages/aiChat/aiChat?q=' + encodeURIComponent(q) });
    },
    navToHotel() { uni.navigateTo({ url: '/hotelPages/hotel-list' }); },
    callHotel(item) { uni.showToast({ title: '跳转预订：' + item.name, icon: 'none' }); },
    onItemTap(item) {
      if (item.type === 'spot') { uni.showToast({ title: item.name, icon: 'none' }); }
    },
    onSpotTap(spot) { uni.showToast({ title: spot.name, icon: 'none' }); },
    typeIcon(type) {
      const m = { spot: '🏛', hotel: '🏨', food: '🍜', transport: '🚌' };
      return m[type] || '📍';
    },
    typeLabel(type) {
      const m = { spot: '景点', hotel: '住宿', food: '美食', transport: '交通' };
      return m[type] || '其他';
    },
    async onInviteFriend() {
      const userId = uni.getStorageSync('userId');
      if (!userId) {
        uni.showToast({ title: '请先登录', icon: 'none' });
        return;
      }
      if (this.isCreatingCollab) return;
      this.isCreatingCollab = true;
      try {
        const dest = this.itinerary.destination
          ? this.itinerary.destination.split('·')[0].trim()
          : (this.prefill.destination || '未知目的地');
        const [err, res] = await uni.request({
          url: 'http://127.0.0.1:8082/itinerary/collab/create',
          method: 'POST',
          data: {
            creatorId: parseInt(userId),
            title: dest + '协作行程规划',
            destination: dest,
            days: this.itinerary.days || 3
          },
          header: { 'Content-Type': 'application/json' }
        });
        if (!err && res.data && res.data.code === 1) {
          const d = res.data.data;
          this.collabRoomId = d.roomId;
          this.inviteCode = d.inviteCode;
          uni.showModal({
            title: '请将邀请码分享给好友',
            content: `邀请码：${d.inviteCode}（24小时内有效）\n好友在『AI小助手』页面输入邀请码即可加入`,
            confirmText: '复制邀请码',
            cancelText: '进入协作室',
            success: (e) => {
              if (e.confirm) {
                uni.setClipboardData({
                  data: d.inviteCode,
                  success: () => uni.showToast({ title: '邀请码已复制', icon: 'success' })
                });
              } else {
                uni.navigateTo({
                  url: `/homePages/itinerary/itinerary-collab?roomId=${d.roomId}&inviteCode=${d.inviteCode}&title=${encodeURIComponent(d.title || '')}` 
                });
              }
            }
          });
        } else {
          uni.showToast({ title: '创建协作失败', icon: 'none' });
        }
      } catch (e) {
        uni.showToast({ title: '创建协作失败', icon: 'none' });
      } finally {
        this.isCreatingCollab = false;
      }
    }
  }
};
</script>

<style lang="scss" scoped>
$blue:   #4e84ff;
$blue-d: #2563eb;
$bg:     #f4f6fb;
$white:  #ffffff;
$text:   #111827;
$text-s: #6b7280;
$border: #e5e7eb;
$r:      16rpx;

.it-root {
  width: 100vw; height: 100vh;
  display: flex; flex-direction: column;
  background: $bg;
  overflow: hidden;
}

// ===== 导航 =====
.it-nav {
  height: 96rpx;
  background: linear-gradient(135deg, #0a2540, #1a3a6b);
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 20rpx; flex-shrink: 0;
  &__back, &__share {
    width: 72rpx; height: 72rpx;
    display: flex; align-items: center; justify-content: center;
    border-radius: 12rpx;
    &:active { background: rgba(255,255,255,.1); }
  }
  &__title { font-size: 32rpx; font-weight: 700; color: #fff; }
}

// ===== 滚动区 =====
.it-scroll { flex: 1; height: 0; }

// ===== Hero =====
.it-hero {
  height: 440rpx; position: relative; overflow: hidden;
  &__bg { width: 100%; height: 100%; }
  &__overlay {
    position: absolute; inset: 0;
    background: linear-gradient(to bottom, rgba(10,37,64,.2), rgba(10,37,64,.8));
    display: flex; flex-direction: column; justify-content: flex-end;
    padding: 32rpx;
  }
  &__badges { display: flex; gap: 12rpx; margin-bottom: 12rpx; }
  &__badge {
    padding: 6rpx 18rpx; border-radius: 20rpx;
    background: rgba(255,255,255,.2); border: 1rpx solid rgba(255,255,255,.3);
    font-size: 22rpx; color: #fff;
    &--blue { background: $blue; border-color: $blue; }
  }
  &__title { font-size: 48rpx; font-weight: 800; color: #fff; margin-bottom: 8rpx; text-shadow: 0 2rpx 12rpx rgba(0,0,0,.3); }
  &__sub { font-size: 26rpx; color: rgba(255,255,255,.85); margin-bottom: 20rpx; }
  &__meta { display: flex; gap: 20rpx; flex-wrap: wrap; }
  &__meta-item {
    display: flex; align-items: center; gap: 6rpx;
    font-size: 24rpx; color: rgba(255,255,255,.75);
  }
}

// ===== Tabs =====
.it-tabs {
  display: flex; background: $white;
  border-bottom: 1rpx solid $border; flex-shrink: 0;
}
.it-tab {
  flex: 1; height: 80rpx;
  display: flex; align-items: center; justify-content: center;
  font-size: 26rpx; color: $text-s;
  border-bottom: 4rpx solid transparent;
  &--active { color: $blue; border-bottom-color: $blue; font-weight: 600; }
}

// ===== 每日行程 =====
.it-day {
  margin: 20rpx 20rpx 0;
  background: $white; border-radius: $r;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,.05);
  &__header {
    display: flex; align-items: center; gap: 16rpx;
    padding: 24rpx 24rpx 16rpx;
    background: linear-gradient(135deg, rgba(78,132,255,.05), rgba(78,132,255,.02));
  }
  &__badge {
    width: 60rpx; height: 60rpx; border-radius: 14rpx;
    background: linear-gradient(135deg, $blue, $blue-d);
    display: flex; align-items: center; justify-content: center;
    flex-shrink: 0;
  }
  &__badge-num { font-size: 22rpx; font-weight: 800; color: #fff; }
  &__header-info { flex: 1; }
  &__title { display: block; font-size: 28rpx; font-weight: 700; color: $text; margin-bottom: 4rpx; }
  &__date { font-size: 22rpx; color: $text-s; }
  &__weather { font-size: 24rpx; color: $text-s; }
}

// 时间轴
.it-timeline { padding: 0 24rpx 20rpx; }
.it-tl-item { display: flex; gap: 0; min-height: 60rpx; }
.it-tl-left {
  width: 80rpx; display: flex; flex-direction: column; align-items: center; flex-shrink: 0;
  padding-top: 8rpx;
}
.it-tl-time { font-size: 20rpx; color: $text-s; margin-bottom: 8rpx; white-space: nowrap; }
.it-tl-line { flex: 1; width: 2rpx; background: $border; margin-bottom: 8rpx; min-height: 40rpx; }

.it-tl-card {
  flex: 1; min-width: 0;
  background: $bg; border-radius: $r; padding: 16rpx 16rpx 12rpx;
  margin-bottom: 12rpx; margin-left: 8rpx;
  border: 1rpx solid $border;
  &:active { border-color: rgba(78,132,255,.4); }
  &--spot  { border-left: 4rpx solid #22c55e; }
  &--hotel { border-left: 4rpx solid #f59e0b; }
  &--food  { border-left: 4rpx solid #ef4444; }
  &--transport { border-left: 4rpx solid #8b5cf6; }

  &__head { display: flex; align-items: flex-start; gap: 12rpx; margin-bottom: 8rpx; }
  &__icon-wrap {
    width: 48rpx; height: 48rpx; border-radius: 12rpx;
    display: flex; align-items: center; justify-content: center; flex-shrink: 0;
    &--spot      { background: #dcfce7; }
    &--hotel     { background: #fef9c3; }
    &--food      { background: #fee2e2; }
    &--transport { background: #ede9fe; }
  }
  &__icon { font-size: 28rpx; }
  &__info { flex: 1; min-width: 0; }
  &__name { display: block; font-size: 26rpx; font-weight: 600; color: $text; margin-bottom: 4rpx; }
  &__addr { font-size: 22rpx; color: $text-s; }
  &__tag {
    font-size: 20rpx; padding: 4rpx 12rpx; border-radius: 20rpx; flex-shrink: 0;
    &--spot      { background: #dcfce7; color: #16a34a; }
    &--hotel     { background: #fef9c3; color: #ca8a04; }
    &--food      { background: #fee2e2; color: #dc2626; }
    &--transport { background: #ede9fe; color: #7c3aed; }
  }
  &__desc { font-size: 24rpx; color: $text-s; line-height: 1.5; margin-bottom: 10rpx; }
  &__footer { display: flex; align-items: center; gap: 16rpx; flex-wrap: wrap; }
  &__rating { display: flex; align-items: center; gap: 4rpx; font-size: 22rpx; color: $text-s; }
  &__star { color: #f59e0b; }
  &__duration { font-size: 22rpx; color: $text-s; }
  &__price { font-size: 22rpx; color: #ef4444; font-weight: 600; }
}

// 酒店行
.it-hotel-row { display: flex; gap: 12rpx; margin-top: 12rpx; padding-top: 12rpx; border-top: 1rpx solid $border; }
.it-hotel-img { width: 140rpx; height: 100rpx; border-radius: 10rpx; flex-shrink: 0; }
.it-hotel-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.it-hotel-tags { display: flex; flex-wrap: wrap; gap: 8rpx; }
.it-hotel-tag { font-size: 20rpx; padding: 3rpx 10rpx; border-radius: 10rpx; background: #f0f9ff; color: #0284c7; }
.it-hotel-btns { display: flex; gap: 10rpx; }

// ===== 通用按钮 =====
.it-btn {
  padding: 12rpx 24rpx; border-radius: 40rpx; font-size: 24rpx;
  display: inline-flex; align-items: center; justify-content: center;
  &--outline { border: 1.5rpx solid $blue; color: $blue; background: rgba(78,132,255,.06); }
  &--fill    { background: linear-gradient(135deg, $blue, $blue-d); color: #fff; }
  &:active { opacity: .8; }
}

// ===== 景点 =====
.it-spots, .it-hotels { padding: 0 20rpx; }
.it-section-title { font-size: 30rpx; font-weight: 700; color: $text; padding: 24rpx 0 12rpx; }

.it-spot-card {
  background: $white; border-radius: $r; overflow: hidden;
  margin-bottom: 16rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,.06); border: 1rpx solid $border;
  &:active { transform: scale(.99); }
  &__img { width: 100%; height: 260rpx; }
  &__body { padding: 20rpx; }
  &__row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 6rpx; }
  &__name { font-size: 30rpx; font-weight: 700; color: $text; }
  &__rating { display: flex; align-items: center; gap: 4rpx; font-size: 24rpx; color: $text-s; font-weight: 600; }
  &__star { color: #f59e0b; }
  &__category { font-size: 22rpx; color: $blue; margin-bottom: 8rpx; display: block; }
  &__desc { font-size: 24rpx; color: $text-s; line-height: 1.5; margin-bottom: 14rpx; }
  &__footer { display: flex; align-items: center; justify-content: space-between; }
  &__price { font-size: 26rpx; font-weight: 700; color: #ef4444; }
  &__duration { font-size: 22rpx; color: $text-s; }
}

// ===== 酒店 =====
.it-filter-scroll { white-space: nowrap; margin-bottom: 16rpx; }
.it-filters { display: flex; gap: 12rpx; padding: 4rpx 0; }
.it-filter {
  display: inline-flex; align-items: center;
  padding: 10rpx 24rpx; border-radius: 40rpx;
  border: 1rpx solid $border; background: $white;
  font-size: 24rpx; color: $text-s; flex-shrink: 0;
  &--on { border-color: $blue; background: rgba(78,132,255,.08); color: $blue; }
}

.it-hotel-card {
  background: $white; border-radius: $r; overflow: hidden;
  margin-bottom: 16rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,.06); border: 1rpx solid $border;
  &:active { transform: scale(.99); }
  &__img { width: 100%; height: 240rpx; }
  &__body { padding: 20rpx; }
  &__row1 { display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 8rpx; }
  &__name { font-size: 30rpx; font-weight: 700; color: $text; flex: 1; margin-right: 12rpx; }
  &__price { font-size: 22rpx; color: $text-s; }
  &__price-num { font-size: 32rpx; font-weight: 800; color: #ef4444; }
  &__stars { margin-bottom: 8rpx; }
  &__star { color: #f59e0b; font-size: 24rpx; }
  &__addr { font-size: 24rpx; color: $text-s; margin-bottom: 12rpx; display: block; }
  &__tags { display: flex; flex-wrap: wrap; gap: 10rpx; margin-bottom: 16rpx; }
  &__tag { font-size: 20rpx; padding: 4rpx 14rpx; border-radius: 20rpx; background: #f0f9ff; color: #0284c7; }
  &__footer { display: flex; align-items: center; justify-content: space-between; }
  &__score { display: flex; align-items: baseline; gap: 4rpx; }
  &__score-num { font-size: 40rpx; font-weight: 800; color: $blue; }
  &__score-label { font-size: 22rpx; color: $text-s; }
}

// ===== 预算 =====
.it-budget { padding: 0 20rpx; }
.it-budget-total {
  background: linear-gradient(135deg, #0a2540, #1a3a6b);
  border-radius: $r; padding: 32rpx; text-align: center; margin-bottom: 20rpx;
  &__label { display: block; font-size: 26rpx; color: rgba(255,255,255,.7); margin-bottom: 8rpx; }
  &__num { display: block; font-size: 56rpx; font-weight: 800; color: #fff; margin-bottom: 8rpx; }
  &__sub { display: block; font-size: 24rpx; color: rgba(255,255,255,.6); }
}
.it-budget-items { background: $white; border-radius: $r; overflow: hidden; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,.05); }
.it-budget-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 24rpx 24rpx; border-bottom: 1rpx solid $border;
  &:last-child { border-bottom: none; }
  &__left { display: flex; align-items: center; gap: 16rpx; }
  &__icon { font-size: 36rpx; }
  &__name { display: block; font-size: 26rpx; font-weight: 600; color: $text; margin-bottom: 4rpx; }
  &__detail { font-size: 22rpx; color: $text-s; }
  &__right { display: flex; flex-direction: column; align-items: flex-end; gap: 8rpx; }
  &__amount { font-size: 28rpx; font-weight: 700; color: $text; }
  &__bar-wrap { width: 120rpx; height: 8rpx; background: $border; border-radius: 4rpx; }
  &__bar { height: 100%; background: linear-gradient(90deg, $blue, $blue-d); border-radius: 4rpx; }
}
.it-tips {
  background: #fffbeb; border-radius: $r; padding: 24rpx; border: 1rpx solid #fde68a; margin-bottom: 20rpx;
  &__title { display: block; font-size: 26rpx; font-weight: 700; color: #92400e; margin-bottom: 12rpx; }
}
.it-tip-item { display: flex; gap: 8rpx; margin-bottom: 8rpx; }
.it-tip-dot { font-size: 24rpx; color: #d97706; flex-shrink: 0; }
.it-tip-text { font-size: 24rpx; color: #78350f; line-height: 1.6; }

// ===== 底部操作 =====
.it-actions {
  display: flex; gap: 12rpx; padding: 20rpx;
  background: $white; border-top: 1rpx solid $border;
}
.it-action-btn {
  flex: 1; height: 88rpx; border-radius: 44rpx;
  display: flex; align-items: center; justify-content: center; gap: 10rpx;
  font-size: 26rpx; font-weight: 600;
  &--outline  { border: 2rpx solid $blue; color: $blue; background: rgba(78,132,255,.06); }
  &--history  { border: 2rpx solid #e5e7eb; color: #555; background: #f9fafb; }
  &--collab  { border: 2rpx solid #7c3aed; color: #7c3aed; background: rgba(124,58,237,.06); }
  &--fill     { background: linear-gradient(135deg, $blue, $blue-d); color: #fff; box-shadow: 0 6rpx 20rpx rgba(78,132,255,.35); }
  &--saving   { opacity: .7; }
  &:active { opacity: .85; transform: scale(.97); }
}
</style>
