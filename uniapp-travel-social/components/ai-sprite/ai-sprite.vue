<template>
  <view
    class="sprite-wrap"
    :style="{ left: posLeft + 'px', top: posTop + 'px' }"
  >
    <!-- 说话气泡 -->
    <view class="sprite-bubble" :class="{ 'sprite-bubble--show': bubbleVisible && !chatOpen }">
      <text class="sprite-bubble__text">{{ bubbleText }}</text>
      <view class="sprite-bubble__arrow"></view>
    </view>

    <!-- AI 小精灵按钮（触摸事件全在此元素，不干扰弹窗） -->
    <view
      class="sprite-bot"
      :class="{ 'sprite-bot--open': chatOpen }"
      @touchstart="onDragStart"
      @touchmove.prevent="onDragMove"
      @touchend="onDragEnd"
    >
      <view class="sprite-bot__orbit">
        <view class="sprite-bot__orbit-dot"></view>
      </view>
      <view class="sprite-bot__pulse"></view>
      <view class="sprite-bot__pulse sprite-bot__pulse--delay"></view>
      <view class="sprite-bot__body">
        <view class="sprite-bot__shine"></view>
        <text class="sprite-bot__face">{{ chatOpen ? '✕' : '🧚' }}</text>
      </view>
      <view v-if="!chatOpen" class="sprite-bot__label">AI</view>
    </view>

    <!-- 聊天小弹窗 -->
    <view class="sprite-chat" :class="{ 'sprite-chat--show': chatOpen }" @click.stop>
      <!-- 头部 -->
      <view class="sprite-chat__header">
        <view class="sprite-chat__header-left">
          <view class="sprite-chat__avatar">
            <text class="sprite-chat__avatar-icon">🧚</text>
          </view>
          <view class="sprite-chat__header-info">
            <text class="sprite-chat__header-title">AI 旅行小精灵</text>
            <text class="sprite-chat__header-status">{{ isLoading ? '思考中...' : '随时为你服务 ✨' }}</text>
          </view>
        </view>
        <view class="sprite-chat__header-actions">
          <view class="sprite-chat__header-btn" @click="toggleHistory">
            <uni-icons type="clock" size="16" color="rgba(255,255,255,.8)"></uni-icons>
          </view>
          <view class="sprite-chat__header-btn" @click="closeChat">
            <uni-icons type="closeempty" size="16" color="rgba(255,255,255,.8)"></uni-icons>
          </view>
        </view>
      </view>

      <!-- 历史记录抽屉 -->
      <view class="sprite-history" :class="{ 'sprite-history--show': showHistory }">
        <view class="sprite-history__head">
          <text class="sprite-history__title">历史会话</text>
          <view class="sprite-history__new" @click="createNewSession">
            <uni-icons type="plusempty" size="14" color="#0ABAB5"></uni-icons>
            <text class="sprite-history__new-text">新对话</text>
          </view>
        </view>
        <scroll-view class="sprite-history__list" scroll-y>
          <view v-if="!sessions.length" class="sprite-history__empty">
            <text class="sprite-history__empty-text">暂无历史记录</text>
          </view>
          <view
            v-for="s in sessions"
            :key="s.sessionId || s.id"
            class="sprite-history__item"
            :class="{ 'sprite-history__item--active': sessionId === (s.sessionId || s.id) }"
            @click="loadSession(s)"
          >
            <view class="sprite-history__item-icon">💬</view>
            <view class="sprite-history__item-info">
              <text class="sprite-history__item-title">{{ s.title || '未命名对话' }}</text>
              <text class="sprite-history__item-time">{{ _formatTime(s.createdAt || s.createTime) }}</text>
            </view>
            <view class="sprite-history__item-del" @click.stop="deleteSession(s)">
              <uni-icons type="trash" size="14" color="#ef4444"></uni-icons>
            </view>
          </view>
        </scroll-view>
      </view>

      <!-- 分析当前页面按钮 -->
      <view class="sprite-analyze" @click="analyzeCurrentPage">
        <text class="sprite-analyze__icon">📄</text>
        <text class="sprite-analyze__text">分析当前页面</text>
      </view>

      <!-- 消息区（可上下滑动） -->
      <scroll-view
        class="sprite-chat__messages"
        scroll-y
        :scroll-into-view="scrollAnchor"
        scroll-with-animation
      >
        <!-- 欢迎提示 -->
        <view v-if="!messages.length" class="sprite-welcome">
          <view class="sprite-welcome__card">
            <text class="sprite-welcome__emoji">🌊</text>
            <text class="sprite-welcome__text">我在呢，有什么可以帮你的～</text>
          </view>
          <view class="sprite-welcome__hints">
            <view class="sprite-welcome__hint" v-for="(h, i) in quickHints" :key="i" @click="sendMsg(h.q)">
              <text class="sprite-welcome__hint-icon">{{ h.icon }}</text>
              <text class="sprite-welcome__hint-text">{{ h.label }}</text>
            </view>
          </view>
        </view>

        <!-- 消息列表 -->
        <view
          v-for="msg in messages"
          :key="msg.id"
          class="sprite-msg"
          :class="'sprite-msg--' + msg.role"
        >
          <!-- 加载动画 -->
          <view v-if="msg.loading" class="sprite-typing">
            <view class="sprite-typing__dot"></view>
            <view class="sprite-typing__dot"></view>
            <view class="sprite-typing__dot"></view>
          </view>
          <!-- 文本消息 -->
          <view v-else class="sprite-bubble-msg" :class="'sprite-bubble-msg--' + msg.role">
            <rich-text :nodes="renderText(msg.content)" class="sprite-bubble-msg__text"></rich-text>
            <text v-if="msg.typing" class="sprite-cursor">|</text>
          </view>
        </view>

        <view id="sprite-bottom-anchor" style="height:1rpx;"></view>
      </scroll-view>

      <!-- 输入区（始终存在） -->
      <view class="sprite-chat__input-area">
        <view class="sprite-input-box" :class="{ 'sprite-input-box--focus': inputFocused }">
          <textarea
            v-model="inputText"
            :disabled="isLoading"
            placeholder="问我旅行问题..."
            placeholder-class="sprite-input-ph"
            maxlength="2000"
            :cursor-spacing="16"
            :show-confirm-bar="false"
            :adjust-position="true"
            :auto-blur="true"
            @focus="inputFocused = true"
            @blur="inputFocused = false"
            @confirm="onSend"
            class="sprite-textarea"
            auto-height
          ></textarea>
        </view>
        <view
          class="sprite-send-btn"
          :class="{ 'sprite-send-btn--active': inputText.trim().length > 0, 'sprite-send-btn--stop': isLoading }"
          @click="isLoading ? onStop() : onSend()"
        >
          <view v-if="isLoading" class="sprite-stop-icon"></view>
          <uni-icons v-else type="paperplane" size="16" color="#fff"></uni-icons>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { aiService } from '@/homePages/services/aiService.js';

export default {
  name: 'AiSprite',
  data() {
    return {
      chatOpen: false,
      bubbleVisible: false,
      bubbleText: '你好呀～',
      bubbleTimer: null,
      // 拖拽
      posLeft: 0,
      posTop: 0,
      dragStartX: 0,
      dragStartY: 0,
      dragStartLeft: 0,
      dragStartTop: 0,
      isDragging: false,
      hasMoved: false,
      // 历史
      showHistory: false,
      sessions: [],
      // 聊天
      userId: '',
      sessionId: null,
      messages: [],
      inputText: '',
      inputFocused: false,
      isLoading: false,
      stopFlag: false,
      scrollAnchor: '',
      typingTimer: null,
      typingSpeed: 30,
      chatContext: {},
      currentCity: '',
      currentLocation: null,
      locating: false,
      // 问候语
      greetTexts: ['你好呀～', '我能帮你分析页面', '随时可以问我问题', '很高兴为你服务 🌴'],
      greetIndex: 0,
      // 快捷提示
      quickHints: [
        { icon: '🏖️', label: '三亚怎么玩', q: '三亚有什么好玩的？推荐3天行程' },
        { icon: '🍜', label: '美食推荐', q: '推荐当地必吃美食' },
        { icon: '🏨', label: '住宿建议', q: '性价比高的酒店推荐' },
      ],
    };
  },
  mounted() {
    // 初始位置：画布右下角
    const bounds = this._canvasBounds();
    const sysInfo = uni.getSystemInfoSync();
    this.posLeft = bounds.maxX - 70;
    this.posTop = sysInfo.windowHeight - 200;
  },
  created() {
    this.getUserId();
    this._loadCurrentLocation();
    uni.$on('openAiSprite', (data) => {
      this.openChat();
      if (data && data.q) {
        this.$nextTick(() => this.sendMsg(data.q));
      }
    });
    this.startBubbleCycle();
  },
  beforeDestroy() {
    if (this.typingTimer) clearInterval(this.typingTimer);
    if (this.bubbleTimer) clearInterval(this.bubbleTimer);
    uni.$off('openAiSprite');
  },
  methods: {
    /**
     * 计算悬浮球可活动的水平区间。
     * H5 端在桌面浏览器上，页面被收进居中的 750px 画布（见 App.vue 的 #app 样式），
     * #app 上的 transform 使 fixed 元素以画布为包含块，因此这里的坐标原点就是画布左边缘，
     * 最大宽度取画布宽度而非整个视口宽度，否则悬浮球会被拖到画布之外。
     * 手机端与小程序窗口宽度小于 750，取到的就是窗口宽度，行为与改造前一致。
     */
    _canvasBounds() {
      const w = uni.getSystemInfoSync().windowWidth;
      // #ifdef H5
      const canvasW = Math.min(w, 750);
      return { minX: 0, maxX: canvasW, width: canvasW };
      // #endif
      // #ifndef H5
      return { minX: 0, maxX: w, width: w };
      // #endif
    },
    // ===== 拖拽 + 点击（纯触摸事件） =====
    onDragStart(e) {
      const touch = e.touches[0];
      this.dragStartX = touch.clientX;
      this.dragStartY = touch.clientY;
      this.dragStartLeft = this.posLeft;
      this.dragStartTop = this.posTop;
      this.isDragging = true;
      this.hasMoved = false;
    },
    onDragMove(e) {
      if (!this.isDragging) return;
      const touch = e.touches[0];
      const dx = touch.clientX - this.dragStartX;
      const dy = touch.clientY - this.dragStartY;
      // 阈值 6px，防微影触发
      if (!this.hasMoved && (Math.abs(dx) > 6 || Math.abs(dy) > 6)) {
        this.hasMoved = true;
      }
      if (!this.hasMoved) return;
      // 1:1 跟随手指，实时更新位置（限制在画布范围内，避免拖出 H5 画布）
      const sysInfo = uni.getSystemInfoSync();
      const bounds = this._canvasBounds();
      const btnSize = 54;
      let newLeft = this.dragStartLeft + dx;
      let newTop = this.dragStartTop + dy;
      newLeft = Math.max(bounds.minX, Math.min(newLeft, bounds.maxX - btnSize));
      newTop = Math.max(0, Math.min(newTop, sysInfo.windowHeight - btnSize));
      this.posLeft = newLeft;
      this.posTop = newTop;
    },
    onDragEnd() {
      this.isDragging = false;
      // 没有移动 → 视为点击
      if (!this.hasMoved) {
        this.toggleChat();
      }
      this.hasMoved = false;
    },

    // ===== 面板控制 =====
    toggleChat() {
      if (this.chatOpen) {
        this.closeChat();
      } else {
        this.openChat();
      }
    },
    openChat() {
      this.chatOpen = true;
      this.bubbleVisible = false;
      this.showHistory = false;
      this.loadSessions();
    },
    closeChat() {
      this.chatOpen = false;
      this.showHistory = false;
    },

    // ===== 气泡问候 =====
    startBubbleCycle() {
      setTimeout(() => {
        if (!this.chatOpen) {
          this.bubbleText = this.greetTexts[0];
          this.bubbleVisible = true;
          this.greetIndex = 1;
          setTimeout(() => { this.bubbleVisible = false; }, 3000);
        }
      }, 5000);
      this.bubbleTimer = setInterval(() => {
        if (!this.chatOpen) {
          this.bubbleText = this.greetTexts[this.greetIndex % this.greetTexts.length];
          this.greetIndex++;
          this.bubbleVisible = true;
          setTimeout(() => { this.bubbleVisible = false; }, 3000);
        }
      }, 30000);
    },

    // ===== 历史记录 =====
    toggleHistory() {
      this.showHistory = !this.showHistory;
      if (this.showHistory) this.loadSessions();
    },
    async loadSessions() {
      if (!this.userId) return;
      try {
        const res = await aiService.getSessions(this.userId);
        if (res && (res.data || res.sessions)) {
          this.sessions = res.data || res.sessions || [];
        }
      } catch (e) {
        console.warn('加载会话列表失败', e);
      }
    },
    async loadSession(s) {
      const sid = s.sessionId || s.id;
      if (!sid) return;
      try {
        this.sessionId = sid;
        this.messages = [];
        this.showHistory = false;
        const res = await aiService.getRecords(sid);
        if (res && (res.data || res.records)) {
          const records = res.data || res.records || [];
          records.forEach(r => {
            this.addMsg({
              role: r.role || (r.type === 'user' ? 'user' : 'ai'),
              content: r.content || r.message || '',
              loading: false,
              typing: false,
            });
          });
        }
      } catch (e) {
        console.warn('加载会话记录失败', e);
      }
    },
    async createNewSession() {
      try {
        const res = await aiService.createSession({ userId: this.userId, title: '新对话' });
        if (res && (res.sessionId || res.data)) {
          this.sessionId = res.sessionId || (res.data && res.data.sessionId);
          this.messages = [];
          this.showHistory = false;
          uni.showToast({ title: '已创建新对话', icon: 'none' });
        }
      } catch (e) {
        console.warn('创建会话失败', e);
      }
    },
    async deleteSession(s) {
      const sid = s.sessionId || s.id;
      if (!sid) return;
      try {
        await aiService.deleteSession({ sessionId: sid, userId: this.userId });
        if (this.sessionId === sid) {
          this.sessionId = null;
          this.messages = [];
        }
        this.loadSessions();
        uni.showToast({ title: '已删除', icon: 'none' });
      } catch (e) {
        console.warn('删除会话失败', e);
      }
    },
    _formatTime(ts) {
      if (!ts) return '';
      const d = new Date(ts);
      const now = new Date();
      if (d.toDateString() === now.toDateString()) {
        return d.getHours().toString().padStart(2, '0') + ':' + d.getMinutes().toString().padStart(2, '0');
      }
      return (d.getMonth() + 1) + '/' + d.getDate();
    },

    // ===== 分析当前页面 =====
    analyzeCurrentPage() {
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      const route = currentPage ? currentPage.route : '';
      const opts = currentPage ? currentPage.options : {};

      let pageDesc = '';
      const routeMap = {
        'tabbarPages/index-shell': '首页（含景点推荐、AI助手入口、出行服务）',
        'homePages/aiChat/aiChat': 'AI旅行助手对话页',
        'homePages/search': '搜索页',
        'homePages/itinerary/itinerary': '行程规划页',
        'hotelPages/hotel-list': '酒店列表页',
        'hotelPages/hotel-detail': '酒店详情页',
        'foodPages/food-list': '美食列表页',
        'foodPages/food-detail': '美食详情页',
        'circlePages/blogger': '博主/游记详情页',
        'activityPages/activity': '结伴活动页',
        'scenicPages/scenic-list': '景点列表页',
        'routePages/route-list': '旅游路线页',
        'ticketPages/ticket-list': '门票页',
      };

      if (routeMap[route]) {
        pageDesc = routeMap[route];
      } else {
        pageDesc = route ? `当前页面(${route})` : '当前页面';
      }

      if (opts.id) pageDesc += `，内容ID: ${opts.id}`;
      if (opts.keyword) pageDesc += `，关键词: ${decodeURIComponent(opts.keyword)}`;
      if (opts.q) pageDesc += `，问题: ${decodeURIComponent(opts.q)}`;

      const question = `请分析一下这个页面：我正在浏览「${pageDesc}」，请告诉我这个页面上有哪些主要功能和信息，以及你可以帮我做什么？`;
      this.sendMsg(question);
    },

    // ===== 用户信息 =====
    getUserId() {
      try {
        const id = uni.getStorageSync('userId');
        this.userId = id ? String(id).trim() : '';
      } catch (e) { this.userId = ''; }
    },

    // ===== 位置 =====
    _loadCurrentLocation() {
      if (this.locating) return;
      this.locating = true;
      // #ifdef H5
      // H5环境用浏览器定位API，uni.authorize/uni.getLocation不可用
      if (navigator && navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          (pos) => {
            this.currentLocation = { lat: pos.coords.latitude, lng: pos.coords.longitude };
            this._reverseGeocode(pos.coords.latitude, pos.coords.longitude);
          },
          () => { this.locating = false; },
          { timeout: 5000 }
        );
      } else {
        this.locating = false;
      }
      // #endif
      // #ifndef H5
      uni.authorize({
        scope: 'scope.userLocation',
        success: () => {
          uni.getLocation({
            type: 'gcj02',
            success: (res) => {
              this.currentLocation = { lat: res.latitude, lng: res.longitude };
              this._reverseGeocode(res.latitude, res.longitude);
            },
            fail: () => { this.locating = false; }
          });
        },
        fail: () => { this.locating = false; }
      });
      // #endif
    },
    _reverseGeocode(lat, lng) {
      uni.request({
        url: 'https://apis.map.qq.com/ws/geocoder/v1/',
        data: { location: lat + ',' + lng, key: 'Y4UBZ-LCECM-2PK6P-6ECDH-QMWUH-JCFAK', output: 'json' },
        success: (res) => {
          try {
            const result = res.data && res.data.result;
            if (result && result.address_component) {
              this.currentCity = (result.address_component.city || result.address_component.province || '').replace(/市$/, '');
            }
          } catch (e) {}
          this.locating = false;
        },
        fail: () => { this.locating = false; }
      });
    },

    // ===== 消息渲染 =====
    renderText(text) {
      if (!text) return '';
      return text
        .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/`([^`]+)`/g, '<code style="background:#f0f0f0;padding:2px 5px;border-radius:4px;font-size:.88em">$1</code>')
        .replace(/^#{1,2} (.*$)/gm, '<strong style="display:block;font-size:1.05em;margin:6px 0 3px">$1</strong>')
        .replace(/^[-*] (.*)/gm, '<span style="display:block;padding-left:14px">• $1</span>')
        .replace(/\n/g, '<br>');
    },

    // ===== 消息管理 =====
    addMsg(data) {
      const id = Date.now().toString(36) + Math.random().toString(36).slice(2);
      const msg = { id, role: 'user', type: 'text', content: '', loading: false, typing: false, ...data };
      this.messages.push(msg);
      this.$nextTick(() => this.scrollToBottom());
      return id;
    },
    updateMsg(id, patch) {
      const m = this.messages.find(m => m.id === id);
      if (m) Object.assign(m, patch);
    },

    // ===== 打字效果 =====
    typeWriter(text, msgId, callback) {
      if (this.typingTimer) clearInterval(this.typingTimer);
      let index = 0;
      const msg = this.messages.find(m => m.id === msgId);
      if (!msg) return;
      msg.typing = true;
      msg.content = '';
      this.typingTimer = setInterval(() => {
        if (this.stopFlag || index >= text.length) {
          clearInterval(this.typingTimer);
          this.typingTimer = null;
          msg.typing = false;
          if (callback) callback();
          return;
        }
        msg.content += text.charAt(index);
        index++;
        this.$nextTick(() => this.scrollToBottom());
      }, this.typingSpeed);
    },

    // ===== 发送消息 =====
    onSend() { this.sendMsg(); },
    onStop() {
      this.stopFlag = true;
      this.isLoading = false;
      uni.showToast({ title: '已停止', icon: 'none' });
    },
    async sendMsg(text) {
      const content = (text || this.inputText).trim();
      if (!content || this.isLoading) return;
      if (!this.userId) return uni.showToast({ title: '请先登录', icon: 'none' });

      this.inputText = '';
      this.showHistory = false;
      this.addMsg({ role: 'user', type: 'text', content });
      const aiId = this.addMsg({ role: 'ai', type: 'text', content: '', loading: true });
      this.isLoading = true;
      this.stopFlag = false;

      try {
        let systemPrompt = '你是一位很懂旅行、也很会沟通的中文旅行助手。回答时请像真人正常说话，不要模板腔，内容要准确，建议要具体。优先自然分段，让人读起来像一个靠谱的人在认真聊天。';
        if (this.currentCity) {
          systemPrompt += '\n\n【用户实时位置】' + this.currentCity + '。涉及地点推荐时，优先围绕用户所在城市展开。';
        }

        let res;
        if (this._shouldUseRag(content)) {
          const keyword = this._extractKeyword(content);
          res = await aiService.ragChat({
            userId: this.userId,
            sessionId: this.sessionId,
            message: content,
            keyword,
            systemPrompt
          });
        } else {
          res = await aiService.chat({
            userId: this.userId,
            sessionId: this.sessionId,
            message: content,
            systemPrompt
          });
        }

        if (this.stopFlag) {
          this.updateMsg(aiId, { content: '已中止', loading: false, typing: false });
          return;
        }
        if (res.success) {
          if (res.sessionId) this.sessionId = res.sessionId;
          const aiText = res.response || '';
          this.updateMsg(aiId, { loading: false });
          this.typeWriter(aiText, aiId);
          this._updateChatContext(content, aiText);
        } else {
          // 后端返回 success:false，展示更友好的错误提示
          let errMsg = res.error || '请稍后重试';
          if (res.errorCode === 'DEEPSEEK_401') {
            errMsg = 'AI 服务 Key 已失效，请联系管理员更新 DeepSeek API 配置';
          }
          this.updateMsg(aiId, { content: errMsg, loading: false });
        }
      } catch (e) {
        this.updateMsg(aiId, { content: '请求失败：' + (e.message || '请稍后重试'), loading: false });
      } finally {
        this.isLoading = false;
        this.stopFlag = false;
        this.scrollToBottom();
      }
    },

    // ===== RAG =====
    _shouldUseRag(text) {
      if (!text) return false;
      const kw = ['攻略', '注意事项', '推荐', '怎么玩', '好玩', '避坑', '经验', '游记', '心得', '当地人', '吃什么', '玩什么', '去过'];
      return kw.some(k => text.includes(k));
    },
    _extractKeyword(text) {
      if (!text) return '';
      const stopWords = new Set(['我','你','想','去','的','了','在','有','是','不','什么','哪些','怎么','如何','推荐','攻略','游记']);
      const words = text.replace(/[，。？！,?!\s]/g, ' ').split(' ').map(w => w.trim()).filter(w => w.length >= 2 && !stopWords.has(w));
      return [...new Set(words)].slice(0, 4).join(',');
    },
    _updateChatContext(userMsg, aiReply) {
      const ctx = this.chatContext || {};
      const daysMatch = userMsg.match(/(\d+|[三四五六七八九])\s*[天夜]/);
      if (daysMatch) ctx.days = parseInt(daysMatch[1]) || 3;
      const CITIES = ['北京','上海','广州','深圳','成都','杭州','西安','武汉','南京','重庆','厦门','三亚','丽江','大理','桂林','青岛','苏州','长沙','天津','哈尔滨','昆明','贵阳'];
      for (const c of CITIES) { if (userMsg.includes(c)) { ctx.destination = c; break; } }
      ctx.lastMsg = aiReply.slice(0, 200);
      this.chatContext = ctx;
    },

    // ===== 滚动 =====
    scrollToBottom() {
      this.$nextTick(() => {
        this.scrollAnchor = '';
        this.$nextTick(() => { this.scrollAnchor = 'sprite-bottom-anchor'; });
      });
    },
  }
};
</script>

<style lang="scss" scoped>
// 旅游社交主题色
$ocean: #0ABAB5;        // 主色调：海洋青
$ocean-dark: #089E99;   // 深色变体
$ocean-light: #E0F7F6;  // 浅色背景
$ocean-glow: rgba(10, 186, 181, .2);
$sunset: #FF6B35;       // 强调色：日落橙
$sunset-light: #FFF0E8;
$sky: #118AB2;          // 天空蓝
$forest: #06D6A0;       // 森林绿
$night: #073B4C;        // 夜色深蓝
$cream: #FFF9F2;        // 暖白

// ===== 悬浮容器（可拖拽） =====
.sprite-wrap {
  position: fixed;
  z-index: 9999;
  // 尺寸仅包围按钮，弹窗用absolute溢出
  width: 108rpx;
  height: 108rpx;
  overflow: visible;
}

// ===== 说话气泡 =====
.sprite-bubble {
  position: absolute;
  bottom: 120rpx;
  right: 0;
  background: #fff;
  padding: 12rpx 22rpx;
  border-radius: 20rpx;
  box-shadow: 0 6rpx 24rpx rgba(0, 0, 0, .1);
  opacity: 0;
  pointer-events: none;
  transition: opacity .35s ease, transform .35s ease;
  transform: translateY(8rpx);
  white-space: nowrap;

  &--show {
    opacity: 1;
    transform: translateY(0);
  }

  &__text {
    font-size: 22rpx;
    color: $night;
    font-weight: 500;
  }

  &__arrow {
    position: absolute;
    bottom: -6rpx;
    right: 36rpx;
    width: 14rpx;
    height: 14rpx;
    background: #fff;
    border-radius: 2rpx;
    transform: rotate(45deg);
  }
}

// ===== 小精灵按钮 =====
.sprite-bot {
  position: relative;
  width: 108rpx;
  height: 108rpx;

  &__pulse {
    position: absolute;
    width: 108rpx;
    height: 108rpx;
    border-radius: 50%;
    background: $ocean-glow;
    animation: pulse 2.6s ease-out infinite;

    &--delay {
      animation-delay: 1.3s;
    }
  }

  // 环绕轨道
  &__orbit {
    position: absolute;
    width: 108rpx;
    height: 108rpx;
    animation: orbitSpin 8s linear infinite;

    &-dot {
      position: absolute;
      top: 0;
      left: 50%;
      width: 10rpx;
      height: 10rpx;
      margin-left: -5rpx;
      border-radius: 50%;
      background: $sunset;
      box-shadow: 0 0 8rpx rgba(255, 107, 53, .5);
    }
  }

  &__body {
    position: relative;
    width: 96rpx;
    height: 96rpx;
    margin: 6rpx;
    border-radius: 50%;
    background: linear-gradient(135deg, #fff 0%, $ocean-light 100%);
    border: 3rpx solid $ocean;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 8rpx 28rpx rgba(10, 186, 181, .3);
    overflow: hidden;
    animation: botFloat 3s infinite ease-in-out;
    transition: transform .2s, box-shadow .2s;

    &:active {
      transform: scale(1.1);
      box-shadow: 0 12rpx 36rpx rgba(10, 186, 181, .4);
    }
  }

  // 闪光
  &__shine {
    position: absolute;
    top: -50%;
    left: -50%;
    width: 200%;
    height: 200%;
    background: conic-gradient(from 0deg, transparent, rgba(10, 186, 181, .08), transparent, rgba(255, 107, 53, .06), transparent);
    animation: shineSpin 6s linear infinite;
  }

  &__face {
    position: relative;
    z-index: 1;
    font-size: 44rpx;
    line-height: 1;
  }

  // 标签
  &__label {
    position: absolute;
    bottom: -8rpx;
    left: 50%;
    transform: translateX(-50%);
    padding: 2rpx 12rpx;
    border-radius: 10rpx;
    background: linear-gradient(90deg, $ocean, $sky);
    font-size: 18rpx;
    color: #fff;
    font-weight: 700;
    letter-spacing: 1rpx;
    box-shadow: 0 4rpx 10rpx rgba(10, 186, 181, .3);
  }

  // 打开状态
  &--open &__body {
    background: linear-gradient(135deg, $ocean, $sky);
    border-color: $ocean-dark;
  }
  &--open &__face {
    font-size: 28rpx;
    color: #fff;
  }
  &--open &__label {
    display: none;
  }
  &--open &__orbit {
    display: none;
  }
}

@keyframes pulse {
  0% { transform: scale(1); opacity: .5; }
  100% { transform: scale(1.9); opacity: 0; }
}
@keyframes botFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-4rpx); }
}
@keyframes orbitSpin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
@keyframes shineSpin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

// ===== 聊天弹窗 =====
.sprite-chat {
  position: absolute;
  bottom: 130rpx;
  right: -10rpx;
  width: 500rpx;
  height: 560rpx;
  background: #ffffff;
  border-radius: 28rpx;
  box-shadow: 0 20rpx 60rpx rgba(7, 59, 76, .15), 0 0 0 1rpx rgba(10, 186, 181, .08);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  opacity: 0;
  visibility: hidden;
  transform: translateY(20rpx) scale(.96);
  transition: all .35s cubic-bezier(.25, 1, .5, 1);

  &--show {
    opacity: 1;
    visibility: visible;
    transform: translateY(0) scale(1);
  }
}

// ===== 头部 =====
.sprite-chat__header {
  padding: 16rpx 18rpx 12rpx;
  background: linear-gradient(135deg, $ocean 0%, $sky 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
  position: relative;

  // 底部波浪装饰
  &::after {
    content: '';
    position: absolute;
    bottom: -4rpx;
    left: 0;
    right: 0;
    height: 8rpx;
    background: #fff;
    border-radius: 8rpx 8rpx 0 0;
  }
}
.sprite-chat__header-left {
  display: flex;
  align-items: center;
  gap: 10rpx;
}
.sprite-chat__avatar {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, .2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
}
.sprite-chat__avatar-icon {
  font-size: 24rpx;
}
.sprite-chat__header-info {
  display: flex;
  flex-direction: column;
}
.sprite-chat__header-title {
  font-size: 24rpx;
  font-weight: 700;
  color: #fff;
}
.sprite-chat__header-status {
  font-size: 18rpx;
  color: rgba(255, 255, 255, .75);
  margin-top: 2rpx;
}
.sprite-chat__header-actions {
  display: flex;
  gap: 8rpx;
}
.sprite-chat__header-btn {
  width: 40rpx;
  height: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255, 255, 255, .15);
  transition: background .2s;

  &:active {
    background: rgba(255, 255, 255, .25);
  }
}

// ===== 历史记录抽屉 =====
.sprite-history {
  max-height: 0;
  overflow: hidden;
  transition: max-height .35s cubic-bezier(.25, 1, .5, 1);
  background: $cream;
  flex-shrink: 0;

  &--show {
    max-height: 240rpx;
  }

  &__head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12rpx 18rpx 8rpx;
    border-bottom: 1rpx solid #f0ebe4;
  }

  &__title {
    font-size: 22rpx;
    font-weight: 600;
    color: $night;
  }

  &__new {
    display: flex;
    align-items: center;
    gap: 4rpx;
    padding: 4rpx 14rpx;
    border-radius: 18rpx;
    background: $ocean-light;

    &-text {
      font-size: 20rpx;
      color: $ocean;
      font-weight: 600;
    }
  }

  &__list {
    max-height: 180rpx;
  }

  &__empty {
    padding: 24rpx 0;
    text-align: center;

    &-text {
      font-size: 22rpx;
      color: #b0a898;
    }
  }

  &__item {
    display: flex;
    align-items: center;
    gap: 10rpx;
    padding: 12rpx 18rpx;
    transition: background .2s;

    &--active {
      background: $ocean-light;
    }

    &:active {
      background: #f0ebe4;
    }

    &-icon {
      font-size: 24rpx;
      flex-shrink: 0;
    }

    &-info {
      flex: 1;
      min-width: 0;
      display: flex;
      flex-direction: column;
      gap: 2rpx;
    }

    &-title {
      font-size: 22rpx;
      color: $night;
      font-weight: 500;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    &-time {
      font-size: 18rpx;
      color: #b0a898;
    }

    &-del {
      width: 36rpx;
      height: 36rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 50%;
      flex-shrink: 0;

      &:active {
        background: #fee2e2;
      }
    }
  }
}

// ===== 分析按钮 =====
.sprite-analyze {
  margin: 10rpx 16rpx 0;
  padding: 10rpx 14rpx;
  background: linear-gradient(135deg, $ocean-light, #f0fafa);
  border-radius: 14rpx;
  display: flex;
  align-items: center;
  gap: 8rpx;
  flex-shrink: 0;
  transition: all .2s;
  border: 1rpx solid rgba(10, 186, 181, .1);

  &:active {
    background: $ocean-light;
    transform: scale(.97);
  }

  &__icon {
    font-size: 22rpx;
  }

  &__text {
    font-size: 22rpx;
    color: $ocean-dark;
    font-weight: 600;
  }
}

// ===== 消息区 =====
.sprite-chat__messages {
  flex: 1;
  height: 0;
  padding: 14rpx 16rpx 8rpx;
  background: #fafbfc;
}

// ===== 欢迎 =====
.sprite-welcome {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16rpx 0;

  &__card {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 6rpx;
    padding: 18rpx 28rpx;
    background: linear-gradient(135deg, $ocean-light, #f0fafa);
    border-radius: 20rpx;
  }

  &__emoji {
    font-size: 36rpx;
  }

  &__text {
    font-size: 22rpx;
    color: $ocean-dark;
    font-weight: 500;
  }

  &__hints {
    display: flex;
    gap: 8rpx;
    margin-top: 12rpx;
    flex-wrap: wrap;
    justify-content: center;
  }

  &__hint {
    display: flex;
    align-items: center;
    gap: 4rpx;
    padding: 6rpx 14rpx;
    border-radius: 22rpx;
    background: #fff;
    border: 1rpx solid #e5e7eb;
    box-shadow: 0 2rpx 8rpx rgba(0,0,0,.04);
    transition: all .2s;

    &:active {
      background: $ocean-light;
      border-color: $ocean;
    }

    &-icon {
      font-size: 20rpx;
    }

    &-text {
      font-size: 20rpx;
      color: #374151;
      font-weight: 500;
    }
  }
}

// ===== 消息 =====
.sprite-msg {
  max-width: 85%;
  margin-bottom: 10rpx;

  &--ai {
    align-self: flex-start;
  }

  &--user {
    align-self: flex-end;
    margin-left: auto;
  }
}

// ===== 气泡消息 =====
.sprite-bubble-msg {
  padding: 12rpx 16rpx;
  border-radius: 16rpx;
  font-size: 22rpx;
  line-height: 1.5;
  word-break: break-word;

  &--ai {
    background: $ocean-light;
    color: $night;
    border-bottom-left-radius: 4rpx;
  }

  &--user {
    background: linear-gradient(135deg, $ocean, $sky);
    color: #fff;
    border-bottom-right-radius: 4rpx;
  }

  &__text {
    font-size: 22rpx;
    line-height: 1.5;
  }
}

// ===== 打字动画 =====
.sprite-typing {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 16rpx 0;

  &__dot {
    width: 12rpx;
    height: 12rpx;
    border-radius: 50%;
    background: $ocean;
    animation: typingBounce 1.2s infinite;

    &:nth-child(2) { animation-delay: .2s; }
    &:nth-child(3) { animation-delay: .4s; }
  }
}
@keyframes typingBounce {
  0%, 80%, 100% { transform: translateY(0); }
  40% { transform: translateY(-10rpx); }
}

// ===== 光标 =====
.sprite-cursor {
  animation: cursorBlink 1s infinite;
  color: $ocean;
  font-weight: 300;
}
@keyframes cursorBlink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

// ===== 输入区 =====
.sprite-chat__input-area {
  display: flex;
  padding: 10rpx 14rpx;
  gap: 10rpx;
  border-top: 1rpx solid #f0f0f0;
  background: #fff;
  flex-shrink: 0;
}
.sprite-input-box {
  flex: 1;
  border: 2rpx solid #e5e7eb;
  border-radius: 30rpx;
  padding: 8rpx 18rpx;
  transition: border-color .2s, box-shadow .2s;
  background: #fafbfc;

  &--focus {
    border-color: $ocean;
    box-shadow: 0 0 0 3rpx $ocean-glow;
    background: #fff;
  }
}
.sprite-textarea {
  width: 100%;
  min-height: 32rpx;
  max-height: 80rpx;
  font-size: 22rpx;
  line-height: 1.4;
  color: $night;
}
.sprite-input-ph {
  color: #c0c8d0;
  font-size: 22rpx;
}
.sprite-send-btn {
  width: 54rpx;
  height: 54rpx;
  border-radius: 50%;
  background: #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all .2s;

  &--active {
    background: linear-gradient(135deg, $ocean, $sky);
    box-shadow: 0 4rpx 12rpx rgba(10, 186, 181, .3);
  }

  &--stop {
    background: #ef4444;
  }
}
.sprite-stop-icon {
  width: 14rpx;
  height: 14rpx;
  border-radius: 2rpx;
  background: #fff;
}
</style>
