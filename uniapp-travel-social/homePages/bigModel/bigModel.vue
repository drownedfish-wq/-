<template>
  <view class="ds-root">

    <!-- ========== 左侧对话记录抽屉 ========== -->
    <view class="ds-drawer" :class="{ 'ds-drawer--open': drawerOpen }">
      <!-- 抽屉過渡蒙层 -->
      <view class="ds-drawer__mask" @click="closeDrawer"></view>

      <!-- 抽屉主体 -->
      <view class="ds-drawer__body">
        <!-- 标题行 -->
        <view class="ds-drawer__head">
          <text class="ds-drawer__brand">AI 旅行助手</text>
          <view class="ds-drawer__new-btn" @click="createNewSession">
            <uni-icons type="compose" size="20" color="#fff"></uni-icons>
          </view>
        </view>

        <!-- 搜索框 -->
        <view class="ds-drawer__search">
          <uni-icons type="search" size="16" color="#8a8fa8"></uni-icons>
          <input
            class="ds-drawer__search-input"
            v-model="sessionSearch"
            placeholder="搜索对话..."
            placeholder-style="color:#8a8fa8"
            @input="onSearchInput"
          />
          <view v-if="sessionSearch" class="ds-drawer__search-clear" @click="sessionSearch = ''">
            <uni-icons type="closeempty" size="14" color="#8a8fa8"></uni-icons>
          </view>
        </view>

        <!-- 对话列表 -->
        <scroll-view scroll-y class="ds-drawer__list">
          <view class="ds-drawer__group-label">历史对话</view>
          <view
            v-for="(s, i) in filteredSessions"
            :key="i"
            class="ds-session"
            :class="{ 'ds-session--active': currentSessionId === s.id }"
            @click="loadSession(s.id)"
            @longpress="onSessionLongPress(s)"
          >
            <uni-icons type="chat" size="16" :color="currentSessionId === s.id ? '#4e84ff' : '#8a8fa8'"></uni-icons>
            <view class="ds-session__info">
              <rich-text :nodes="highlightTitle(s.title || '新对话')" class="ds-session__title-wrap"></rich-text>
              <text class="ds-session__time">{{ formatDate(s.lastTime) }}</text>
            </view>
            <view class="ds-session__del" @click.stop="deleteSession(s.id)">
              <uni-icons type="trash" size="14" color="#555"></uni-icons>
            </view>
          </view>
          <view v-if="!filteredSessions.length" class="ds-drawer__empty">
            <text>{{ sessionSearch ? '未找到匹配对话' : '暂无对话记录' }}</text>
          </view>
        </scroll-view>

        <!-- 底部操作 -->
        <view class="ds-drawer__footer">
          <view class="ds-drawer__foot-btn" @click="backToIndex">
            <uni-icons type="home" size="18" color="#8a8fa8"></uni-icons>
            <text>返回首页</text>
          </view>
          <view class="ds-drawer__foot-btn" @click="refreshCurrentPage">
            <uni-icons type="refreshempty" size="18" :color="checkingStatus ? '#4e84ff' : '#8a8fa8'"></uni-icons>
            <text>刷新</text>
          </view>
        </view>

        <!-- 重命名弹窗 -->
        <view v-if="renameDialog.show" class="ds-rename-mask" @click.self="renameDialog.show = false">
          <view class="ds-rename-dialog">
            <text class="ds-rename-dialog__title">重命名对话</text>
            <input
              class="ds-rename-dialog__input"
              v-model="renameDialog.value"
              placeholder="请输入新名称"
              maxlength="30"
              focus
            />
            <view class="ds-rename-dialog__btns">
              <view class="ds-rename-dialog__btn ds-rename-dialog__btn--cancel" @click="renameDialog.show = false">
                <text>取消</text>
              </view>
              <view class="ds-rename-dialog__btn ds-rename-dialog__btn--ok" @click="confirmRename">
                <text>确定</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- ========== 右侧主区 ========== -->
    <view class="ds-main">

      <!-- Prompt 模式选择栏（欢迎屏时显示） -->
      <view v-if="!messages.length" class="ds-mode-bar">
        <view
          v-for="(m, mi) in promptModes"
          :key="mi"
          class="ds-mode-chip"
          :class="{ 'ds-mode-chip--active': activeMode === mi }"
          @click="selectMode(mi)"
        >
          <text class="ds-mode-chip__icon">{{ m.emoji }}</text>
          <text class="ds-mode-chip__label">{{ m.label }}</text>
        </view>
      </view>

      <!-- 顶部导航 -->
      <view class="ds-nav">
        <view class="ds-nav__left">
          <!-- 抽屉开关按钮 -->
          <view class="ds-nav__menu-btn" @click="openDrawer">
            <view class="ds-hamburger">
              <view class="ds-hamburger__line"></view>
              <view class="ds-hamburger__line"></view>
              <view class="ds-hamburger__line"></view>
            </view>
          </view>
          <!-- 返回 -->
          <view class="ds-nav__back-btn" @click="goBack">
            <uni-icons type="arrowleft" size="20" color="#333"></uni-icons>
          </view>
        </view>

        <view class="ds-nav__center">
          <text class="ds-nav__title">{{ currentSessionTitle }}</text>
          <view class="ds-nav__status" :class="'s-' + apiStatus">
            <view class="ds-nav__dot"></view>
            <text class="ds-nav__status-text">{{ statusText }}</text>
          </view>
        </view>

        <view class="ds-nav__right">
          <view class="ds-nav__icon-btn" @click="onClearHistory">
            <uni-icons type="trash" size="20" color="#555"></uni-icons>
          </view>
          <view class="ds-nav__icon-btn" @click="openMoreMenu">
            <uni-icons type="more-filled" size="20" color="#555"></uni-icons>
          </view>
        </view>
      </view>

      <!-- 聊天区 -->
      <scroll-view
        class="ds-chat"
        scroll-y
        :scroll-top="scrollTop"
        scroll-with-animation
        :lower-threshold="60"
        @scrolltolower="onScrollToLower"
      >
        <!-- 欢迎屏 -->
        <view v-if="!messages.length" class="ds-welcome">
          <view class="ds-welcome__logo">
            <text class="ds-welcome__logo-text">DS</text>
          </view>
          <text class="ds-welcome__title">我能帮您做什么？</text>
          <text class="ds-welcome__sub">旅行规划 · 景点攻略 · 美食推荐 · 行程建议</text>
          <view class="ds-suggest">
            <view
              v-for="(q, i) in quickQuestions"
              :key="i"
              class="ds-suggest__card"
              @click="sendQuickQuestion(q)"
            >
              <text class="ds-suggest__icon">{{ q.emoji }}</text>
              <text class="ds-suggest__text">{{ q.text }}</text>
              <uni-icons type="arrowright" size="14" color="#bbb"></uni-icons>
            </view>
          </view>
        </view>

        <!-- 消息列表 -->
        <view
          v-for="(msg, idx) in messages"
          :key="msg.id"
          class="ds-msg"
          :class="'ds-msg--' + msg.type"
          @longpress="onMsgLongPress(msg)"
        >
          <!-- AI 头像 -->
          <view v-if="msg.type === 'ai'" class="ds-avatar ds-avatar--ai">
            <text class="ds-avatar__text">AI</text>
          </view>

          <view class="ds-msg__body">
            <!-- 图片预览气泡 -->
            <view v-if="msg.images && msg.images.length" class="ds-img-bubble">
              <image
                v-for="(img, ii) in msg.images"
                :key="ii"
                :src="img"
                mode="aspectFill"
                class="ds-img-bubble__thumb"
                @click="previewImage(img, msg.images)"
              ></image>
            </view>
            <!-- 内容区 -->
            <view v-if="msg.content || msg.loading" class="ds-bubble" :class="'ds-bubble--' + msg.type">
              <view v-if="msg.loading" class="ds-typing">
                <view class="ds-typing__dot"></view>
                <view class="ds-typing__dot"></view>
                <view class="ds-typing__dot"></view>
              </view>
              <rich-text v-else :nodes="formatMessage(msg.content)" class="ds-bubble__text"></rich-text>
            </view>

            <!-- 操作行 -->
            <view v-if="!msg.loading" class="ds-msg__actions" :class="'ds-msg__actions--' + msg.type">
              <text class="ds-msg__time">{{ formatTime(msg.timestamp) }}</text>
              <view class="ds-act-group">
                <view class="ds-act" @click="copyMessage(msg.content)">
                  <uni-icons type="paperclip" size="14" color="#999"></uni-icons>
                  <text>复制</text>
                </view>
                <view v-if="msg.type === 'ai'" class="ds-act" @click="likeMessage(idx, 1)" :class="{on: msg.like===1}">
                  <uni-icons type="hand-up" size="14" :color="msg.like===1 ? '#4e84ff' : '#999'"></uni-icons>
                </view>
                <view v-if="msg.type === 'ai'" class="ds-act" @click="likeMessage(idx, -1)" :class="{on: msg.like===-1}">
                  <uni-icons type="hand-down" size="14" :color="msg.like===-1 ? '#f87171' : '#999'"></uni-icons>
                </view>
                <view v-if="msg.type === 'ai'" class="ds-act" @click="regenerateMessage(idx)">
                  <uni-icons type="refreshempty" size="14" color="#999"></uni-icons>
                  <text>重试</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 用户头像 -->
          <view v-if="msg.type === 'user'" class="ds-avatar ds-avatar--user">
            <image :src="userAvatar" mode="aspectFill" class="ds-avatar__img"></image>
          </view>
        </view>

        <view class="ds-chat__pad"></view>
      </scroll-view>

      <!-- 回到底部 -->
      <view v-if="showScrollBtn" class="ds-to-bottom" @click="scrollToBottom">
        <uni-icons type="arrowdown" size="16" color="#fff"></uni-icons>
      </view>

      <!-- 语音录制浮层 -->
      <view v-if="voiceRecording" class="ds-voice-overlay">
        <view class="ds-voice-panel">
          <view class="ds-voice-anim">
            <view v-for="n in 5" :key="n" class="ds-voice-bar" :style="{ animationDelay: (n * 0.1) + 's' }"></view>
          </view>
          <text class="ds-voice-tip">{{ voiceCountdown > 0 ? '松开结束录音（' + voiceCountdown + 's）' : '正在录音...' }}</text>
          <text class="ds-voice-hint">最长60秒</text>
          <view class="ds-voice-cancel" @click="cancelVoice">取消</view>
        </view>
      </view>

      <!-- 图片预览条（选图后等待发送） -->
      <view v-if="pendingImages.length" class="ds-img-preview-bar">
        <view v-for="(img, pi) in pendingImages" :key="pi" class="ds-img-preview-item">
          <image :src="img" mode="aspectFill" class="ds-img-preview-thumb"></image>
          <view class="ds-img-preview-del" @click="removePendingImage(pi)">
            <uni-icons type="closeempty" size="12" color="#fff"></uni-icons>
          </view>
        </view>
      </view>

      <!-- 输入区 -->
      <view class="ds-input-area" :style="{ paddingBottom: safeBottom + 'px' }">
        <!-- 功能键 -->
        <view class="ds-toolbar">
          <view class="ds-tb-btn" @click="onUploadImage">
            <uni-icons type="image" size="20" :color="pendingImages.length ? '#4e84ff' : '#666'"></uni-icons>
          </view>
          <view class="ds-tb-btn ds-tb-btn--voice" :class="{ 'ds-tb-btn--recording': voiceRecording }" @touchstart.prevent="startVoice" @touchend.prevent="stopVoice" @touchcancel.prevent="cancelVoice">
            <uni-icons type="mic" size="20" :color="voiceRecording ? '#fff' : '#666'"></uni-icons>
          </view>
          <view class="ds-input-box" :class="{ focused: inputFocused }">
            <textarea
              v-model="userInput"
              :disabled="isLoading"
              placeholder="输入您的问题，Shift+Enter换行"
              maxlength="4000"
              :cursor-spacing="20"
              :show-confirm-bar="false"
              :adjust-position="true"
              @focus="onInputFocus"
              @blur="onInputBlur"
              class="ds-textarea"
              auto-height
              :style="{ minHeight: '40rpx', maxHeight: '200rpx' }"
            ></textarea>
          </view>
          <!-- 停止 / 发送 -->
          <view v-if="isLoading" class="ds-send-btn ds-send-btn--stop" @click="onStopGenerate">
            <view class="ds-stop-icon"></view>
          </view>
          <view v-else class="ds-send-btn" :class="{ 'ds-send-btn--on': canSend }" @click="onSendMessage">
            <uni-icons type="paperplane" size="18" color="#fff"></uni-icons>
          </view>
        </view>
        <!-- 当前模式提示 -->
        <view v-if="activeMode > 0" class="ds-mode-hint">
          <text class="ds-mode-hint__icon">{{ promptModes[activeMode].emoji }}</text>
          <text class="ds-mode-hint__label">{{ promptModes[activeMode].label }}模式</text>
          <view class="ds-mode-hint__close" @click="activeMode = 0">
            <uni-icons type="closeempty" size="12" color="#999"></uni-icons>
          </view>
        </view>
        <text class="ds-input-hint">内容仅供参考，重要决策请谨慎评估</text>
      </view>
    </view>

  </view>
</template>

<script>
import { aiService } from '../services/aiService.js';
import RecorderManager from '../lib/RecorderManager.js';

export default {
  data() {
    return {
      // 用户
      userId: '',
      userAvatar: '/static/images/avatar-user.png',
      // 抽屉
      drawerOpen: false,
      // 搜索
      sessionSearch: '',
      // 重命名弹窗
      renameDialog: { show: false, sessionId: null, value: '' },
      // 输入
      userInput: '',
      inputFocused: false,
      keyboardHeight: 0,
      safeBottom: 20,
      // 消息
      messages: [],
      isLoading: false,
      stopFlag: false,
      // 滚动
      scrollTop: 0,
      showScrollBtn: false,
      // 状态
      checkingStatus: false,
      apiStatus: 'unknown',
      // 会话
      currentSessionId: null,
      chatSessions: [],
      // 语音
      voiceRecording: false,
      voiceCountdown: 0,
      _voiceTimer: null,
      _recorder: null,
      // 图片预选
      pendingImages: [],
      // Prompt 模式
      activeMode: 0,
      promptModes: [
        { label: '通用', emoji: '🤖', systemPrompt: '你是一位懂旅行、也很会聊天的中文助手。回答别太像模板，尽量自然一点，像真人在正常交流。内容要准确，语气松弛，建议具体。' },
        { label: '攻略顾问', emoji: '🗺️', systemPrompt: '你是一位很有经验的旅行攻略顾问。请用自然中文回答，像熟悉当地的人在认真给建议，不要太像标准答案。景点、路线、时间安排尽量具体，也顺手提醒避坑点。' },
        { label: '预算管家', emoji: '💰', systemPrompt: '你是旅行预算规划专家。请用自然、不生硬的中文回答，把预算讲清楚，价格区间尽量具体，同时说人话一点，别像报表。' },
        { label: '拍摄助手', emoji: '📷', systemPrompt: '你是旅行拍摄助手，懂构图、机位、光线和出片思路。回答时像真人交流，轻松一点，但建议要准，地点和拍法尽量说具体。' },
        { label: '美食向导', emoji: '🍼', systemPrompt: '你是本地美食向导。请用自然中文推荐吃什么、去哪吃、什么时段更合适，表达像真人聊天，不要模板腔，也别只会堆店名。' }
      ],
      // 快捷问题
      quickQuestions: [
        { emoji: '\ud83d\uddfa\ufe0f', text: '\u63a8\u8350\u4e09\u65e5\u6e38\u884c\u7a0b' },
        { emoji: '\ud83c\udfd9\ufe0f', text: '\u70ed\u95e8\u666f\u70b9\u653b\u7565' },
        { emoji: '\u2708\ufe0f',       text: '\u673a\u7968\u9884\u8ba2\u6280\u5de7' },
        { emoji: '\ud83c\udfe8',       text: '\u4f4f\u5bbf\u9009\u62e9\u5efa\u8bae' },
        { emoji: '\ud83c\udf7c',       text: '\u5f53\u5730\u7f8e\u98df\u63a8\u8350' },
        { emoji: '\ud83d\udcb0',       text: '\u65c5\u884c\u9884\u7b97\u89c4\u5212' }
      ]
    };
  },

  computed: {
    canSend() {
      return this.userInput.trim().length > 0 && this.userInput.length <= 4000 && !this.isLoading;
    },
    statusText() {
      const m = { available: '\u6b63\u5e38', unavailable: '\u5f02\u5e38', error: '\u65ad\u5f00', unknown: '\u68c0\u6d4b\u4e2d' };
      return m[this.apiStatus] || '\u672a\u77e5';
    },
    currentSessionTitle() {
      const s = this.chatSessions.find(s => s.id === this.currentSessionId);
      return (s && s.title) ? s.title : 'AI \u65c5\u884c\u52a9\u624b';
    },
    filteredSessions() {
      if (!this.sessionSearch.trim()) return this.chatSessions;
      const kw = this.sessionSearch.trim().toLowerCase();
      return this.chatSessions.filter(s => (s.title || '\u65b0\u5bf9\u8bdd').toLowerCase().includes(kw));
    }
  },

  onLoad() {
    this.getUserId();
    this.initChat();
    this.getSafeBottom();
  },
  onShow() {
    this.getUserId();
    this.checkApiStatus();
    if (this.currentSessionId) this.loadSession(this.currentSessionId);
  },

  methods: {
    // ---------- \u7cfb\u7edf ----------
    getSafeBottom() {
      try {
        const info = uni.getSystemInfoSync();
        this.safeBottom = info.safeAreaInsets ? info.safeAreaInsets.bottom : 0;
      } catch (e) { this.safeBottom = 0; }
    },
    getUserId() {
      try {
        const id = uni.getStorageSync('userId');
        this.userId = (id == null) ? '' : String(id).trim();
        if (!this.userId) uni.showToast({ title: '\u8bf7\u5148\u767b\u5f55', icon: 'none' });
        const av = uni.getStorageSync('userAvatar');
        if (av) this.userAvatar = av;
      } catch (e) { this.userId = ''; }
    },

    // ---------- \u62bd\u5c49 ----------
    openDrawer() { this.drawerOpen = true; this.loadSessions(); },
    closeDrawer() { this.drawerOpen = false; },

    // ---------- \u521d\u59cb\u5316 ----------
    async initChat() {
      if (!this.userId) return;
      try {
        await this.loadSessions();
        if (!this.chatSessions.length) await this.createNewSession();
        else {
          this.currentSessionId = this.chatSessions[0].id;
          await this.loadSession(this.currentSessionId);
        }
      } catch (e) { console.error('initChat:', e); }
    },

    // ---------- \u6d88\u606f\u683c\u5f0f\u5316 ----------
    formatMessage(text) {
      if (!text) return '';
      return text
        .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/`([^`]+)`/g, '<code style="background:#f0f0f0;padding:2px 6px;border-radius:4px;font-size:.9em">$1</code>')
        .replace(/^#{1} (.*$)/gm, '<h3 style="font-size:1.1em;font-weight:700;margin:14px 0 6px">$1</h3>')
        .replace(/^#{2} (.*$)/gm, '<h4 style="font-size:1em;font-weight:600;margin:10px 0 4px">$1</h4>')
        .replace(/^[-*] (.*)/gm, '<span style="display:block;padding-left:14px">\u2022 $1</span>')
        .replace(/\n/g, '<br>');
    },
    formatTime(ts) {
      if (!ts) return '';
      const d = new Date(typeof ts === 'string' ? ts.replace('T', ' ') : ts);
      if (isNaN(d)) return '';
      const diff = Date.now() - d;
      if (diff < 60000) return '\u521a\u521a';
      if (diff < 3600000) return Math.floor(diff / 60000) + '\u5206\u949f\u524d';
      if (diff < 86400000) return d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
      return d.toLocaleDateString();
    },
    formatDate(ts) {
      if (!ts) return '';
      const d = new Date(typeof ts === 'string' ? ts.replace('T', ' ') : ts);
      return isNaN(d) ? '' : d.toLocaleDateString();
    },

    // ---------- 发送 ----------
    async onSendMessage() {
      if (!this.userId) return uni.showToast({ title: '\u8bf7\u5148\u767b\u5f55', icon: 'none' });
      if (!this.canSend && !this.pendingImages.length) return;
      const msg = this.userInput.trim();
      const images = [...this.pendingImages];
      this.userInput = '';
      this.pendingImages = [];
    
      // 构建用户消息（含图片预览）
      const aiId = this.addMessage('', 'ai', true);
      if (images.length) {
        const imgId = this.addImageMessage(images, msg);
        void imgId; // used for display
      } else {
        this.addMessage(msg, 'user');
      }
    
      this.isLoading = true;
      this.stopFlag = false;
    
      try {
        let res;
        if (images.length) {
          // 图片识别问答
          res = await aiService.multimodalChat({
            userId: this.userId,
            sessionId: this.currentSessionId,
            message: msg || '\u8fd9\u5f20\u56fe\u7247\u662f\u4ec0\u4e48？',
            images
          });
        } else if (this.activeMode > 0) {
          // 使用特定 Prompt 模式
          res = await aiService.chat({
            userId: this.userId,
            sessionId: this.currentSessionId,
            message: msg,
            systemPrompt: this.promptModes[this.activeMode].systemPrompt
          });
        } else {
          res = await aiService.simpleChat({ userId: this.userId, sessionId: this.currentSessionId, message: msg });
        }
        if (this.stopFlag) { this.updateMessage(aiId, '\u5df2\u505c\u6b62\u751f\u6210', false); return; }
        if (res.success) {
          if (res.sessionId) this.currentSessionId = res.sessionId;
          this.updateMessage(aiId, res.response, false);
        } else {
          this.updateMessage(aiId, '\u62b1\u6b49\uff0c\u51fa\u9519\u4e86\uff1a' + (res.error || '\u672a\u77e5\u9519\u8bef'), false);
        }
      } catch (e) {
        this.updateMessage(aiId, '\u8bf7\u6c42\u5931\u8d25\uff1a' + (e.message || '\u7f51\u7edc\u9519\u8bef'), false);
      } finally {
        this.isLoading = false;
        this.stopFlag = false;
        this.scrollToBottom();
        this.loadSessions();
      }
    },
    onStopGenerate() {
      this.stopFlag = true;
      this.isLoading = false;
      uni.showToast({ title: '\u5df2\u505c\u6b62', icon: 'none' });
    },
    sendQuickQuestion(q) {
      this.userInput = q.text;
      this.$nextTick(() => this.onSendMessage());
    },

    // ---------- \u6d88\u606f\u64cd\u4f5c ----------
    addMessage(content, type = 'user', loading = false) {
      const id = Date.now().toString(36) + Math.random().toString(36).slice(2);
      this.messages.push({ id, content, type, timestamp: Date.now(), loading, like: 0, likes: 0 });
      this.$nextTick(() => this.scrollToBottom());
      return id;
    },
    addImageMessage(images, caption) {
      const id = Date.now().toString(36) + Math.random().toString(36).slice(2);
      this.messages.push({ id, content: caption, type: 'user', timestamp: Date.now(), loading: false, like: 0, likes: 0, images });
      this.$nextTick(() => this.scrollToBottom());
      return id;
    },
    updateMessage(id, content, loading = false) {
      const m = this.messages.find(m => m.id === id);
      if (m) { m.content = content; m.loading = loading; m.timestamp = Date.now(); }
    },
    likeMessage(idx, val) {
      const m = this.messages[idx]; if (!m) return;
      if (m.like === val) { m.like = 0; if (val === 1) m.likes = Math.max(0, m.likes - 1); }
      else { if (m.like === 1 && val === -1) m.likes = Math.max(0, m.likes - 1); m.like = val; if (val === 1) m.likes++; }
    },
    copyMessage(content) {
      uni.setClipboardData({
        data: content,
        success: () => uni.showToast({ title: '\u590d\u5236\u6210\u529f', icon: 'success' }),
        fail:    () => uni.showToast({ title: '\u590d\u5236\u5931\u8d25', icon: 'none' })
      });
    },
    previewImage(current, urls) {
      uni.previewImage({ current, urls: urls || [current] });
    },
    onMsgLongPress(msg) {
      const items = ['\u590d\u5236\u6587\u5b57'];
      if (msg.type === 'ai') items.push('\u5206\u4eab\u5230\u5708\u5b50');
      uni.showActionSheet({
        itemList: items,
        success: ({ tapIndex }) => {
          if (tapIndex === 0) this.copyMessage(msg.content || '');
          if (tapIndex === 1 && msg.type === 'ai') {
            uni.navigateTo({ url: '/circlePages/create?summary=' + encodeURIComponent(msg.content || '') });
          }
        }
      });
    },
    regenerateMessage(idx) {
      for (let i = idx - 1; i >= 0; i--) {
        if (this.messages[i].type === 'user') {
          this.userInput = this.messages[i].content;
          this.messages.splice(idx, 1);
          this.$nextTick(() => this.onSendMessage());
          return;
        }
      }
    },

    // ---------- \u6eda\u52a8 ----------
    scrollToBottom() {
      setTimeout(() => { this.scrollTop = 0; this.$nextTick(() => { this.scrollTop = 999999; }); }, 80);
      this.showScrollBtn = false;
    },
    onScrollToLower() { this.showScrollBtn = false; },

    // ---------- \u8f93\u5165\u6846 ----------
    onInputFocus(e) {
      this.inputFocused = true;
      this.keyboardHeight = e.detail.height || 0;
      setTimeout(() => this.scrollToBottom(), 300);
    },
    onInputBlur() { this.inputFocused = false; this.keyboardHeight = 0; },

    // ---------- API ----------
    async checkApiStatus() {
      if (this.checkingStatus) return;
      this.checkingStatus = true;
      try {
        const res = await aiService.checkStatus();
        this.apiStatus = res.status || 'unknown';
      } catch (e) { this.apiStatus = 'error'; }
      finally { this.checkingStatus = false; }
    },

    // ---------- \u6e05\u7a7a ----------
    async onClearHistory() {
      if (!this.userId || !this.currentSessionId)
        return uni.showToast({ title: '\u65e0\u6cd5\u6e05\u7a7a', icon: 'none' });
      uni.showModal({
        title: '\u6e05\u7a7a\u5bf9\u8bdd', content: '\u786e\u5b9a\u8981\u6e05\u7a7a\u5f53\u524d\u804a\u5929\u5185\u5bb9\u5417\uff1f',
        success: async ({ confirm }) => {
          if (!confirm) return;
          try {
            const res = await aiService.clearRecords({ sessionId: this.currentSessionId, userId: this.userId });
            if (res.success) { this.messages = []; uni.showToast({ title: '\u5df2\u6e05\u7a7a', icon: 'success' }); }
          } catch (e) { uni.showToast({ title: '\u6e05\u7a7a\u5931\u8d25', icon: 'none' }); }
        }
      });
    },

    // ---------- 语音/图片 ----------
    async startVoice() {
      if (this.voiceRecording || this.isLoading) return;
      try {
        if (!this._recorder) {
          this._recorder = new RecorderManager();
          this._recorder.onRecordComplete((res) => {
            this.voiceRecording = false;
            clearInterval(this._voiceTimer);
            this.voiceCountdown = 0;
            if (res && res.tempFilePath) {
              // 将音频文件转为文字（这里直接提示用户输入内容）
              uni.showToast({ title: '录音完成，将语音转换为文字...', icon: 'none', duration: 1500 });
              this._convertVoiceToText(res.tempFilePath);
            }
          });
        }
        await this._recorder.authorize();
        this._recorder.start();
        this.voiceRecording = true;
        this.voiceCountdown = 0;
        let elapsed = 0;
        this._voiceTimer = setInterval(() => {
          elapsed++;
          if (elapsed >= 60) {
            this.stopVoice();
          } else if (elapsed > 50) {
            this.voiceCountdown = 60 - elapsed;
          }
        }, 1000);
      } catch (e) {
        uni.showModal({
          title: '需要麦克风权限',
          content: '请在设置中开启麦克风权限以使用语音输入',
          showCancel: false
        });
      }
    },
    stopVoice() {
      if (!this.voiceRecording) return;
      this._recorder && this._recorder.stop();
      clearInterval(this._voiceTimer);
      this.voiceCountdown = 0;
    },
    cancelVoice() {
      if (!this.voiceRecording) return;
      this._recorder && this._recorder.stop();
      this.voiceRecording = false;
      clearInterval(this._voiceTimer);
      this.voiceCountdown = 0;
      uni.showToast({ title: '已取消录音', icon: 'none' });
    },
    _convertVoiceToText(filePath) {
      // 调用微信识别接口（小程序环境）
      // #ifdef MP-WEIXIN
      wx.pluginReady && console.log('wx plugin ready');
      // 使用 uni.uploadFile 将语音上传到后端进行识别（需后端支持）
      uni.uploadFile({
        url: 'http://127.0.0.1:8082/api/ai/voice2text',
        filePath,
        name: 'audio',
        success: (res) => {
          try {
            const data = JSON.parse(res.data);
            if (data.text) {
              this.userInput = data.text;
              uni.showToast({ title: '已转换为文字', icon: 'success' });
            } else {
              uni.showToast({ title: '未识别到内容，请重试', icon: 'none' });
            }
          } catch (e) {
            uni.showToast({ title: '识别失败，请手动输入', icon: 'none' });
          }
        },
        fail: () => {
          uni.showToast({ title: '语音识别服务不可用，请手动输入', icon: 'none' });
        }
      });
      // #endif
      // #ifndef MP-WEIXIN
      uni.showToast({ title: '当前环境暂不支持语音识别', icon: 'none' });
      // #endif
    },
    onUploadImage() {
      uni.chooseImage({
        count: 3 - this.pendingImages.length,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.pendingImages = [...this.pendingImages, ...res.tempFilePaths].slice(0, 3);
          uni.showToast({ title: '图片已添加，输入问题后发送', icon: 'none' });
        },
        fail: () => {}
      });
    },
    removePendingImage(idx) {
      this.pendingImages.splice(idx, 1);
    },

    // ---------- \u4f1a\u8bdd ----------
    async createNewSession() {
      if (!this.userId) return uni.showToast({ title: '\u8bf7\u5148\u767b\u5f55', icon: 'none' });
      try {
        const res = await aiService.createSession({ userId: this.userId, title: '\u65b0\u5bf9\u8bdd' });
        if (res.success) {
          this.currentSessionId = res.sessionId;
          this.messages = [];
          await this.loadSessions();
          this.closeDrawer();
          uni.showToast({ title: '\u5df2\u65b0\u5efa\u5bf9\u8bdd', icon: 'success' });
        }
      } catch (e) { console.error(e); }
    },
    async loadSession(sessionId) {
      if (!sessionId) return;
      try {
        const res = await aiService.getRecords(sessionId);
        if (res.success) {
          this.currentSessionId = sessionId;
          this.messages = (res.data || []).map(r => ({
            id: r.id || Date.now().toString(),
            content: r.messageContent,
            type: r.role === 'user' ? 'user' : 'ai',
            timestamp: r.createTime ? new Date(r.createTime.replace('T', ' ')).getTime() : Date.now(),
            loading: false, like: 0, likes: 0
          }));
          this.closeDrawer();
          this.$nextTick(() => this.scrollToBottom());
        }
      } catch (e) { console.error(e); }
    },
    async deleteSession(sessionId) {
      uni.showModal({
        title: '\u5220\u9664\u5bf9\u8bdd', content: '\u786e\u5b9a\u8981\u5220\u9664\u8fd9\u4e2a\u5bf9\u8bdd\u5417\uff1f',
        success: async ({ confirm }) => {
          if (!confirm) return;
          try {
            const res = await aiService.deleteSession({ sessionId, userId: this.userId });
            if (res.success) {
              await this.loadSessions();
              if (this.currentSessionId === sessionId) {
                if (this.chatSessions.length) await this.loadSession(this.chatSessions[0].id);
                else await this.createNewSession();
              }
              uni.showToast({ title: '\u5df2\u5220\u9664', icon: 'success' });
            }
          } catch (e) { console.error(e); }
        }
      });
    },
    async loadSessions() {
      if (!this.userId) return;
      try {
        const res = await aiService.getSessions(this.userId);
        if (res.success) {
          this.chatSessions = (res.data || []).map(s => ({
            ...s,
            lastTime: s.lastTime ? new Date(s.lastTime.replace('T', ' ')).getTime() : Date.now()
          }));
        }
      } catch (e) { console.error(e); }
    },

    // ---------- \u5bfc\u822a ----------
    goBack() { uni.navigateBack(); },
    openMoreMenu() {
      uni.showActionSheet({
        itemList: ['\u8fd4\u56de\u9996\u9875', '\u5237\u65b0\u9875\u9762', '\u6a21\u578b\u72b6\u6001\u68c0\u6d4b', '\u751f\u6210\u65c5\u884c\u603b\u7ed3'],
        success: ({ tapIndex }) => {
          if (tapIndex === 0) this.backToIndex();
          if (tapIndex === 1) this.refreshCurrentPage();
          if (tapIndex === 2) this.checkApiStatus();
          if (tapIndex === 3) this.generateTravelSummary();
        }
      });
    },

    // ---------- 旅行总结 ----------
    async generateTravelSummary() {
      if (!this.messages.length) {
        return uni.showToast({ title: '\u6682无对话内容', icon: 'none' });
      }
      uni.showLoading({ title: 'AI 生成总结中...' });
      try {
        const history = this.messages
          .filter(m => !m.loading)
          .map(m => (m.type === 'user' ? '\u7528\u6237\uff1a' : 'AI\uff1a') + (m.content || '').slice(0, 200))
          .join('\n');
        const summary = '\u8bf7\u5bf9\u4ee5\u4e0b\u65c5\u884c\u5bf9\u8bdd\u5185\u5bb9\u751f\u6210\u4e00\u6bb5\u7b80\u6d01\u7684\u65c5\u884c\u603b\u7ed3\uff0c\u5305\u62ec\u76ee\u7684\u5730\u3001\u4eae\u70b9\u548c\u5efa\u8bae\uff1a\n' + history;
        const res = await aiService.simpleChat({
          userId: this.userId,
          message: summary
        });
        uni.hideLoading();
        if (res.success) {
          // 显示总\u7ed3\u5e76提\u4f9b\u5206\u4eab
          uni.showModal({
            title: '\u65c5\u884c\u603b\u7ed3',
            content: (res.response || '').slice(0, 400),
            confirmText: '\u5206\u4eab\u5230\u5708\u5b50',
            cancelText: '\u5173\u95ed',
            success: ({ confirm }) => {
              if (confirm) {
                uni.navigateTo({ url: '/circlePages/create?summary=' + encodeURIComponent(res.response || '') });
              }
            }
          });
        } else {
          uni.showToast({ title: '\u751f\u6210\u5931\u8d25', icon: 'none' });
        }
      } catch (e) {
        uni.hideLoading();
        uni.showToast({ title: '\u751f\u6210\u5931\u8d25', icon: 'none' });
      }
    },

    // ---------- 搜索/重命名 ----------
    onSearchInput() {},
    onSessionLongPress(s) {
      this.renameDialog = { show: true, sessionId: s.id, value: s.title || '\u65b0\u5bf9\u8bdd' };
    },
    async confirmRename() {
      const { sessionId, value } = this.renameDialog;
      if (!value.trim()) return uni.showToast({ title: '\u540d\u79f0\u4e0d\u80fd\u4e3a\u7a7a', icon: 'none' });
      this.renameDialog.show = false;
      try {
        const res = await aiService.renameSession({ sessionId, title: value.trim(), userId: this.userId });
        if (res && res.success) {
          const s = this.chatSessions.find(s => s.id === sessionId);
          if (s) s.title = value.trim();
          uni.showToast({ title: '\u5df2\u91cd\u547d\u540d', icon: 'success' });
        } else {
          // 如后\u7aef\u6682\u672a\u652f\u6301\u91cd\u547d\u540d\u63a5\u53e3\uff0c\u5c31\u5c31\u5730\u66f4\u65b0
          const s = this.chatSessions.find(s => s.id === sessionId);
          if (s) s.title = value.trim();
          uni.showToast({ title: '\u5df2\u91cd\u547d\u540d', icon: 'success' });
        }
      } catch (e) {
        const s = this.chatSessions.find(s => s.id === sessionId);
        if (s) s.title = value.trim();
        uni.showToast({ title: '\u5df2\u91cd\u547d\u540d', icon: 'success' });
      }
    },
    highlightTitle(title) {
      if (!this.sessionSearch.trim()) {
        return `<span style="font-size:26rpx;color:#c5c8d6;font-weight:500">${title}</span>`;
      }
      const kw = this.sessionSearch.trim();
      const escaped = kw.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
      const highlighted = title.replace(new RegExp(escaped, 'gi'), m => `<span style="color:#4e84ff;font-weight:700">${m}</span>`);
      return `<span style="font-size:26rpx;color:#c5c8d6">${highlighted}</span>`;
    },

    // ---------- Prompt \u6a21\u5f0f ----------
    selectMode(mi) {
      this.activeMode = mi;
      if (mi > 0) {
        uni.showToast({ title: `\u5df2\u5207\u6362\u5230${this.promptModes[mi].label}\u6a21\u5f0f`, icon: 'none' });
      }
    },
    backToIndex() {
      const pages = getCurrentPages();
      const idx = pages.findIndex(p => p.route === 'pages/index');
      if (idx !== -1 && idx < pages.length - 1) return uni.navigateBack({ delta: pages.length - 1 - idx });
      uni.switchTab({ url: '/pages/index', fail: () => uni.reLaunch({ url: '/pages/index' }) });
    },
    refreshCurrentPage() {
      const pages = getCurrentPages();
      const curr = pages[pages.length - 1];
      const url = '/' + (curr ? curr.route : 'homePages/bigModel/bigModel');
      uni.redirectTo({ url, fail: () => uni.reLaunch({ url }) });
    }
  }
};
</script>

<style lang="scss" scoped>
// =====================
// 设计 Token
// =====================
$ds-bg:       #f7f7f8;
$ds-white:    #ffffff;
$ds-sidebar:  #1c1c28;
$ds-blue:     #4e84ff;
$ds-blue-d:   #2563eb;
$ds-text:     #111827;
$ds-text-s:   #6b7280;
$ds-border:   #e5e7eb;
$ds-radius:   16rpx;

// =====================
// 根容器
// =====================
.ds-root {
  width: 100vw;
  height: 100vh;
  display: flex;
  overflow: hidden;
  background: $ds-bg;
  position: relative;
}

// =====================
// 左侧抽屉
// =====================
.ds-drawer {
  position: fixed;
  inset: 0;
  z-index: 100;
  pointer-events: none;
  visibility: hidden;
  transition: visibility 0s linear .3s;

  &--open {
    pointer-events: auto;
    visibility: visible;
    transition: visibility 0s;
    .ds-drawer__mask  { opacity: 1; }
    .ds-drawer__body  { transform: translateX(0); }
  }

  &__mask {
    position: absolute;
    inset: 0;
    background: rgba(0,0,0,.45);
    opacity: 0;
    transition: opacity .3s;
  }

  &__body {
    position: absolute;
    left: 0; top: 0; bottom: 0;
    width: 580rpx;
    background: $ds-sidebar;
    display: flex;
    flex-direction: column;
    transform: translateX(-100%);
    transition: transform .3s cubic-bezier(.4,0,.2,1);
  }

  &__head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 48rpx 28rpx 24rpx;
  }

  &__brand {
    font-size: 34rpx;
    font-weight: 700;
    color: #fff;
  }

  &__new-btn {
    width: 60rpx; height: 60rpx;
    border-radius: 12rpx;
    background: rgba(255,255,255,.1);
    display: flex; align-items: center; justify-content: center;
    &:active { background: rgba(255,255,255,.2); }
  }

  &__search {
    margin: 0 20rpx 16rpx;
    background: rgba(255,255,255,.08);
    border-radius: 12rpx;
    padding: 16rpx 20rpx;
    display: flex; align-items: center; gap: 12rpx;
  }

  &__search-ph { font-size: 26rpx; color: #8a8fa8; }

  &__group-label {
    font-size: 22rpx; color: #8a8fa8;
    padding: 12rpx 24rpx 8rpx;
    letter-spacing: 1rpx;
  }

  &__list {
    flex: 1;
    height: 0; // 小程序关键：滚动必须有确定高度
  }

  &__empty {
    text-align: center;
    padding: 60rpx 0;
    font-size: 26rpx; color: #8a8fa8;
  }

  &__footer {
    border-top: 1rpx solid rgba(255,255,255,.08);
    padding: 16rpx 20rpx;
    display: flex; gap: 8rpx;
  }

  &__foot-btn {
    flex: 1;
    display: flex; align-items: center; justify-content: center; gap: 10rpx;
    padding: 20rpx;
    border-radius: 12rpx;
    &:active { background: rgba(255,255,255,.08); }
    text { font-size: 24rpx; color: #8a8fa8; }
  }
}

.ds-session {
  display: flex; align-items: center; gap: 16rpx;
  padding: 20rpx 20rpx 20rpx 24rpx;
  border-radius: $ds-radius;
  margin: 0 12rpx 4rpx;
  &:active { background: rgba(255,255,255,.08); }

  &--active {
    background: rgba(78,132,255,.18);
    .ds-session__title { color: #fff; }
  }

  &__info { flex: 1; min-width: 0; }

  &__title {
    display: block;
    font-size: 26rpx; color: #c5c8d6; font-weight: 500;
    overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
    margin-bottom: 4rpx;
  }

  &__time { font-size: 20rpx; color: #8a8fa8; }

  &__del { padding: 8rpx; &:active { opacity: .6; } }
}

// =====================
// 主区
// =====================
.ds-main {
  flex: 1;
  display: flex; flex-direction: column;
  overflow: hidden; min-width: 0;
}

// =====================
// 顶导航
// =====================
.ds-nav {
  height: 96rpx;
  background: $ds-white;
  border-bottom: 1rpx solid $ds-border;
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 20rpx;
  flex-shrink: 0;
  z-index: 10;

  &__left, &__right { display: flex; align-items: center; gap: 4rpx; }

  &__menu-btn, &__back-btn, &__icon-btn {
    width: 68rpx; height: 68rpx;
    display: flex; align-items: center; justify-content: center;
    border-radius: 12rpx;
    &:active { background: #f3f4f6; }
  }

  &__center {
    flex: 1;
    display: flex; flex-direction: column; align-items: center;
  }

  &__title {
    font-size: 30rpx; font-weight: 600; color: $ds-text;
    max-width: 340rpx;
    overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  }

  &__status {
    display: flex; align-items: center; gap: 6rpx; margin-top: 2rpx;
    &.s-available .ds-nav__dot  { background: #22c55e; box-shadow: 0 0 6rpx #22c55e; }
    &.s-unavailable .ds-nav__dot{ background: #ef4444; }
    &.s-error .ds-nav__dot      { background: #f97316; }
    &.s-unknown .ds-nav__dot    { background: #9ca3af; animation: blink 1.5s infinite; }
  }

  &__dot { width: 12rpx; height: 12rpx; border-radius: 50%; background: #9ca3af; }
  &__status-text { font-size: 20rpx; color: $ds-text-s; }
}

.ds-hamburger {
  display: flex; flex-direction: column; gap: 6rpx;
  &__line { width: 36rpx; height: 4rpx; background: #555; border-radius: 4rpx; }
}

@keyframes blink { 0%,100%{opacity:1} 50%{opacity:.3} }

// =====================
// 聊天区
// =====================
.ds-chat {
  flex: 1;
  height: 0; // 小程序局关键：启动 scroll-view 滚动
  background: $ds-bg;
}

// 欢迎屏
.ds-welcome {
  padding: 80rpx 40rpx 40rpx;
  display: flex; flex-direction: column; align-items: center;

  &__logo {
    width: 120rpx; height: 120rpx;
    border-radius: 30rpx;
    background: linear-gradient(135deg, $ds-blue, $ds-blue-d);
    display: flex; align-items: center; justify-content: center;
    margin-bottom: 32rpx;
    box-shadow: 0 12rpx 32rpx rgba(78,132,255,.3);
  }

  &__logo-text { font-size: 40rpx; font-weight: 800; color: #fff; letter-spacing: 2rpx; }
  &__title     { font-size: 42rpx; font-weight: 700; color: $ds-text; margin-bottom: 16rpx; }
  &__sub       { font-size: 26rpx; color: $ds-text-s; margin-bottom: 56rpx; text-align: center; line-height: 1.6; }
}

.ds-suggest {
  width: 100%;
  display: flex; flex-direction: column; gap: 16rpx;

  &__card {
    background: $ds-white;
    border: 1rpx solid $ds-border;
    border-radius: $ds-radius;
    padding: 28rpx;
    display: flex; align-items: center; gap: 20rpx;
    &:active { box-shadow: 0 4rpx 20rpx rgba(78,132,255,.15); border-color: rgba(78,132,255,.4); }
  }

  &__icon { font-size: 36rpx; flex-shrink: 0; }
  &__text { flex: 1; font-size: 28rpx; color: $ds-text; line-height: 1.4; }
}

// =====================
// 消息
// =====================
.ds-msg {
  display: flex; align-items: flex-start;
  padding: 20rpx 28rpx; gap: 20rpx;
  animation: msgIn .2s ease;

  &--ai   { flex-direction: row; }
  &--user { flex-direction: row-reverse; }

  &__body { max-width: 75%; display: flex; flex-direction: column; }
  &--ai   &__body { align-items: flex-start; }
  &--user &__body { align-items: flex-end;   }

  &__actions {
    display: flex; align-items: center; gap: 8rpx;
    margin-top: 10rpx; flex-wrap: wrap;
  }
  &__actions--user { flex-direction: row-reverse; }
  &__time { font-size: 20rpx; color: $ds-text-s; }
}

@keyframes msgIn { from{opacity:0;transform:translateY(8rpx)} to{opacity:1;transform:none} }

.ds-avatar {
  width: 64rpx; height: 64rpx;
  border-radius: 16rpx; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  overflow: hidden;

  &--ai   { background: linear-gradient(135deg,$ds-blue,$ds-blue-d); box-shadow:0 4rpx 12rpx rgba(78,132,255,.3); }
  &--user { background: #e0e7ff; }

  &__text { font-size: 22rpx; font-weight: 700; color: #fff; }
  &__img  { width: 100%; height: 100%; }
}

.ds-bubble {
  padding: 24rpx 28rpx;
  word-break: break-word;

  &--ai {
    background: $ds-white;
    border-radius: 6rpx 20rpx 20rpx 20rpx;
    box-shadow: 0 2rpx 12rpx rgba(0,0,0,.07);
    border: 1rpx solid $ds-border;
  }
  &--user {
    background: $ds-blue;
    border-radius: 20rpx 6rpx 20rpx 20rpx;
    box-shadow: 0 4rpx 16rpx rgba(78,132,255,.3);
  }

  &__text { font-size: 28rpx; line-height: 1.7; color: $ds-text; }
  .ds-bubble--user &__text { color: #fff; }
}

.ds-act-group { display: flex; gap: 4rpx; }
.ds-act {
  display: flex; align-items: center; gap: 4rpx;
  padding: 6rpx 14rpx;
  border-radius: 20rpx;
  border: 1rpx solid $ds-border;
  background: $ds-white;
  &:active { background: #f3f4f6; }
  &.on { border-color: $ds-blue; background: rgba(78,132,255,.07); }
  text { font-size: 20rpx; color: $ds-text-s; }
}

.ds-typing {
  display: flex; align-items: center; gap: 8rpx; padding: 6rpx 0;
  &__dot {
    width: 12rpx; height: 12rpx;
    border-radius: 50%; background: $ds-text-s;
    animation: tbounce 1.2s infinite;
    &:nth-child(2) { animation-delay: .2s; }
    &:nth-child(3) { animation-delay: .4s; }
  }
}
@keyframes tbounce { 0%,80%,100%{transform:translateY(0)} 40%{transform:translateY(-8rpx)} }

.ds-chat__pad { height: 24rpx; }

.ds-to-bottom {
  position: fixed; right: 36rpx; bottom: 260rpx;
  width: 64rpx; height: 64rpx;
  border-radius: 50%;
  background: $ds-blue;
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 6rpx 20rpx rgba(78,132,255,.4);
  z-index: 20;
  animation: fadeIn .2s;
}
@keyframes fadeIn { from{opacity:0;transform:scale(.8)} to{opacity:1;transform:scale(1)} }

// =====================
// 输入区
// =====================
.ds-input-area {
  background: $ds-white;
  border-top: 1rpx solid $ds-border;
  padding: 16rpx 20rpx 0;
  flex-shrink: 0;
}

.ds-toolbar {
  display: flex; align-items: flex-end; gap: 12rpx;
}

.ds-tb-btn {
  width: 64rpx; height: 64rpx;
  display: flex; align-items: center; justify-content: center;
  border-radius: 16rpx; flex-shrink: 0;
  &:active { background: #f3f4f6; }
}

.ds-input-box {
  flex: 1;
  background: $ds-bg;
  border: 1.5rpx solid $ds-border;
  border-radius: 20rpx;
  padding: 16rpx 20rpx;
  transition: border-color .2s, box-shadow .2s;

  &.focused {
    border-color: rgba(78,132,255,.5);
    box-shadow: 0 0 0 6rpx rgba(78,132,255,.08);
    background: $ds-white;
  }
}

.ds-textarea {
  width: 100%;
  font-size: 28rpx; line-height: 1.6;
  background: transparent; color: $ds-text;
  min-height: 44rpx;
}

.ds-send-btn {
  width: 64rpx; height: 64rpx;
  border-radius: 50%; background: #d1d5db;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
  transition: background .2s, transform .1s;
  &:active { transform: scale(.9); }

  &--on   { background: $ds-blue; box-shadow: 0 4rpx 14rpx rgba(78,132,255,.4); }
  &--stop { background: #ef4444; box-shadow: 0 4rpx 14rpx rgba(239,68,68,.35); }
}

.ds-stop-icon { width: 22rpx; height: 22rpx; background: #fff; border-radius: 4rpx; }

.ds-input-hint {
  display: block; text-align: center;
  font-size: 20rpx; color: #c0c4cc;
  padding: 12rpx 0 16rpx;
}

// =====================
// 搜索框
// =====================
.ds-drawer__search-input {
  flex: 1;
  font-size: 26rpx;
  color: #fff;
  background: transparent;
  min-height: 36rpx;
}
.ds-drawer__search-clear {
  padding: 4rpx;
  display: flex; align-items: center;
  &:active { opacity: .6; }
}
.ds-session__title-wrap {
  display: block;
  font-size: 26rpx;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  margin-bottom: 4rpx;
}

// =====================
// 重命名弹窗
// =====================
.ds-rename-mask {
  position: fixed; inset: 0; z-index: 200;
  background: rgba(0,0,0,.5);
  display: flex; align-items: center; justify-content: center;
}
.ds-rename-dialog {
  width: 580rpx;
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx 32rpx 28rpx;
  &__title { display: block; font-size: 32rpx; font-weight: 700; color: $ds-text; margin-bottom: 24rpx; text-align: center; }
  &__input {
    width: 100%;
    height: 80rpx;
    background: $ds-bg;
    border: 1.5rpx solid $ds-border;
    border-radius: 12rpx;
    padding: 0 20rpx;
    font-size: 28rpx;
    color: $ds-text;
    margin-bottom: 28rpx;
  }
  &__btns { display: flex; gap: 16rpx; }
  &__btn {
    flex: 1; height: 76rpx;
    border-radius: 40rpx;
    display: flex; align-items: center; justify-content: center;
    &--cancel { background: $ds-bg; border: 1rpx solid $ds-border; text { font-size: 28rpx; color: $ds-text-s; } }
    &--ok { background: $ds-blue; text { font-size: 28rpx; color: #fff; font-weight: 600; } }
    &:active { opacity: .8; }
  }
}

// =====================
// Prompt 模式栏
// =====================
.ds-mode-bar {
  display: flex; flex-wrap: nowrap; gap: 12rpx;
  padding: 16rpx 20rpx 0;
  overflow-x: auto;
  flex-shrink: 0;
  &::-webkit-scrollbar { display: none; }
}
.ds-mode-chip {
  display: flex; align-items: center; gap: 8rpx;
  padding: 10rpx 20rpx;
  border-radius: 40rpx;
  border: 1.5rpx solid $ds-border;
  background: $ds-white;
  white-space: nowrap;
  flex-shrink: 0;
  &:active { opacity: .7; }
  &--active { background: $ds-blue; border-color: $ds-blue; .ds-mode-chip__label { color: #fff; } }
  &__icon { font-size: 28rpx; }
  &__label { font-size: 24rpx; color: $ds-text-s; }
}
.ds-mode-hint {
  display: flex; align-items: center; gap: 8rpx;
  padding: 8rpx 16rpx;
  background: rgba(78,132,255,.07);
  border-radius: 20rpx;
  margin: 10rpx 0 4rpx;
  &__icon { font-size: 24rpx; }
  &__label { font-size: 22rpx; color: $ds-blue; flex: 1; }
  &__close { padding: 4rpx; }
}

// =====================
// 语音录制浮层
// =====================
.ds-voice-overlay {
  position: fixed; inset: 0; z-index: 50;
  background: rgba(0,0,0,.55);
  display: flex; align-items: flex-end; justify-content: center;
  padding-bottom: 200rpx;
}
.ds-voice-panel {
  background: $ds-white;
  border-radius: 32rpx;
  padding: 48rpx 60rpx 40rpx;
  display: flex; flex-direction: column; align-items: center;
  min-width: 480rpx;
  box-shadow: 0 20rpx 60rpx rgba(0,0,0,.2);
}
.ds-voice-anim {
  display: flex; align-items: flex-end; gap: 8rpx; height: 60rpx; margin-bottom: 28rpx;
}
.ds-voice-bar {
  width: 10rpx; border-radius: 10rpx;
  background: $ds-blue;
  animation: voiceBar 0.8s infinite alternate ease-in-out;
  min-height: 10rpx;
}
@keyframes voiceBar {
  from { height: 14rpx; }
  to   { height: 56rpx; }
}
.ds-voice-tip { font-size: 30rpx; color: $ds-text; font-weight: 500; margin-bottom: 10rpx; }
.ds-voice-hint { font-size: 22rpx; color: $ds-text-s; margin-bottom: 24rpx; }
.ds-voice-cancel {
  font-size: 26rpx; color: #ef4444;
  padding: 8rpx 32rpx;
  border: 1rpx solid #ef4444;
  border-radius: 40rpx;
  &:active { opacity: .7; }
}
.ds-tb-btn--voice.ds-tb-btn--recording {
  background: $ds-blue;
  border-radius: 16rpx;
  animation: recordPulse 1s infinite;
}
@keyframes recordPulse {
  0%,100% { box-shadow: 0 0 0 0 rgba(78,132,255,.4); }
  50%      { box-shadow: 0 0 0 8rpx rgba(78,132,255,0); }
}

// =====================
// 图片预览条
// =====================
.ds-img-preview-bar {
  display: flex; gap: 12rpx;
  padding: 12rpx 20rpx;
  background: $ds-white;
  border-top: 1rpx solid $ds-border;
  flex-shrink: 0;
}
.ds-img-preview-item {
  position: relative; width: 100rpx; height: 100rpx;
  border-radius: 12rpx; overflow: hidden;
  flex-shrink: 0;
}
.ds-img-preview-thumb { width: 100%; height: 100%; }
.ds-img-preview-del {
  position: absolute; top: 4rpx; right: 4rpx;
  width: 32rpx; height: 32rpx;
  background: rgba(0,0,0,.5);
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
}

// =====================
// 图片气泡
// =====================
.ds-img-bubble {
  display: flex; flex-wrap: wrap; gap: 8rpx;
  margin-bottom: 8rpx;
  max-width: 420rpx;
  &__thumb {
    width: 180rpx; height: 180rpx;
    border-radius: 12rpx;
    object-fit: cover;
    &:active { opacity: .8; }
  }
}
</style>

<!-- 全局覆盖：防止 rtcCallStyle.css 全局 .nav-bar 污染本页导航 -->
<style>
.ds-nav {
  position: relative !important;
  top: auto !important;
  left: auto !important;
  width: auto !important;
  height: auto !important;
  justify-content: space-between !important;
}
</style>
