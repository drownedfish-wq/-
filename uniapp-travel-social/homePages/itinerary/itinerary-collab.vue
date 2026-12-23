<template>
  <view class="ic-root">

    <!-- 顶部自定义导航 -->
    <view class="ic-nav" :style="{ paddingTop: statusBarH + 'px' }">
      <view class="ic-nav__back" @click="goBack">
        <uni-icons type="arrowleft" size="22" color="#374151"></uni-icons>
      </view>
      <view class="ic-nav__center">
        <text class="ic-nav__title">{{ roomTitle }}</text>
        <view class="ic-nav__sub-row">
          <view class="ic-online-dot"></view>
          <text class="ic-nav__sub">{{ members.length }} 人协作中</text>
        </view>
      </view>
      <!-- 成员头像堆叠 -->
      <view class="ic-nav__avatars" @click="showMembers = !showMembers">
        <image
          v-for="(m, i) in members.slice(0, 3)"
          :key="i"
          class="ic-nav__avatar"
          :src="m.avatar || '/static/images/avatar.png'"
          mode="aspectFill"
        ></image>
        <text v-if="members.length > 3" class="ic-nav__more">+{{ members.length - 3 }}</text>
      </view>
    </view>

    <!-- 邀请码顶部条（固定，始终可见） -->
    <view class="ic-code-bar">
      <text class="ic-code-bar__label">邀请码</text>
      <text class="ic-code-bar__code">{{ inviteCode }}</text>
      <view class="ic-code-bar__copy" @click="copyCode">
        <uni-icons type="paperclip" size="14" color="#7c3aed"></uni-icons>
        <text>复制</text>
      </view>
    </view>

    <view v-if="entryNotice" class="ic-entry-notice">
      <text class="ic-entry-notice__text">{{ entryNotice }}</text>
    </view>

    <!-- 成员列表抽屉（折叠） -->
    <view v-if="showMembers" class="ic-members-drawer">
      <text class="ic-members-drawer__title">协作成员</text>
      <view v-for="(m, i) in members" :key="i" class="ic-member-row">
        <image class="ic-member-row__avatar" :src="m.avatar || '/static/images/avatar.png'" mode="aspectFill"></image>
        <text class="ic-member-row__name">{{ m.nickname || m.username || ('用户' + m.userId) }}</text>
        <view v-if="m.role === 'owner'" class="ic-member-row__badge">房主</view>
      </view>
      <view class="ic-members-drawer__close" @click="showMembers = false">收起 ∧</view>
    </view>

    <!-- 消息滚动区 -->
    <scroll-view
      class="ic-scroll"
      scroll-y
      :scroll-into-view="scrollTarget"
      scroll-with-animation
    >
      <view class="ic-msgs">

        <!-- 欢迎提示 -->
        <view class="ic-welcome-tip">
          <text class="ic-welcome-tip__text">现在这个房间就是你们的多人 AI 协作空间。谁有想法都可以直接发，AI 会在房间里一起接话。</text>
        </view>

        <view
          v-for="(msg, mi) in messages"
          :key="mi"
          :id="'icm-' + mi"
          class="ic-msg-group"
        >
          <!-- 系统消息 -->
          <view v-if="msg.role === 'system'" class="ic-sys-msg">
            <text class="ic-sys-msg__text">{{ msg.content }}</text>
          </view>

          <!-- AI 消息 -->
          <view v-else-if="msg.role === 'ai'" class="ic-ai-row">
            <view class="ic-ai-avatar">
              <text class="ic-ai-avatar__icon">🤖</text>
            </view>
            <view class="ic-ai-body">
              <text class="ic-ai-name">AI 助手</text>
              <view class="ic-ai-bubble" :class="{ 'ic-ai-bubble--loading': msg.loading }">
                <text class="ic-ai-content">{{ msg.content }}</text>
              </view>
              <view v-if="msg.msgType === 'ai-plan' && itineraryId" class="ic-ai-action">
                <view class="ic-ai-action-btn" @click="viewItinerary">
                  <text>查看完整行程 →</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 用户消息（他人 - 左侧） -->
          <view v-else-if="!isSelf(msg.userId)" class="ic-other-row">
            <image class="ic-other-avatar" :src="msg.avatar || '/static/images/avatar.png'" mode="aspectFill"></image>
            <view class="ic-other-body">
              <text class="ic-other-name">{{ msg.nickname || msg.username || ('用户' + msg.userId) }}</text>
              <view class="ic-other-bubble">
                <text class="ic-bubble-text">{{ msg.content }}</text>
              </view>
            </view>
          </view>

          <!-- 用户消息（自己 - 右侧） -->
          <view v-else class="ic-self-row">
            <view class="ic-self-bubble">
              <text class="ic-bubble-text ic-bubble-text--self">{{ msg.content }}</text>
            </view>
            <image class="ic-self-avatar" :src="myAvatar || '/static/images/avatar.png'" mode="aspectFill"></image>
          </view>

        </view>

        <!-- AI 回复中占位 -->
        <view v-if="isAiReplying" class="ic-ai-row">
          <view class="ic-ai-avatar"><text class="ic-ai-avatar__icon">🤖</text></view>
          <view class="ic-ai-body">
            <text class="ic-ai-name">AI 助手</text>
            <view class="ic-ai-bubble ic-ai-bubble--loading">
              <view class="ic-typing">
                <view class="ic-typing__dot"></view>
                <view class="ic-typing__dot"></view>
                <view class="ic-typing__dot"></view>
              </view>
            </view>
          </view>
        </view>

        <view id="ic-bottom"></view>
      </view>
    </scroll-view>

    <!-- 底部输入区 -->
    <view class="ic-footer" :style="{ paddingBottom: safeB + 'px' }">
      <!-- 房主生成按钮 -->
      <view v-if="isOwner" class="ic-gen-btn" @click="onGenerate" :class="{ 'ic-gen-btn--disabled': isGenerating }">
        <text class="ic-gen-btn__icon">✨</text>
        <text class="ic-gen-btn__text">{{ isGenerating ? '生成中...' : 'AI 综合生成行程' }}</text>
      </view>
      <!-- 输入框 -->
      <view class="ic-input-row">
        <input
          class="ic-input"
          v-model="inputText"
          placeholder="直接问 AI，或者说说你的偏好..."
          placeholder-class="ic-input-placeholder"
          :adjust-position="true"
          :cursor-spacing="20"
          confirm-type="send"
          @confirm="onSend"
        />
        <view class="ic-send-btn" @click="onSend" :class="{ 'ic-send-btn--on': inputText.trim() }">
          <uni-icons type="paperplane" size="18" color="#fff"></uni-icons>
        </view>
      </view>
    </view>

  </view>
</template>

<script>
import aiService from '../services/aiService.js';

export default {
  data() {
    return {
      roomId:      null,
      inviteCode:  '',
      roomTitle:   '协作行程规划',
      messages:    [],
      members:     [],
      inputText:   '',
      myUserId:    null,
      myNickname:  '',
      myAvatar:    null,
      isOwner:     false,
      isGenerating: false,
      isAiReplying: false,
      itineraryId: null,
      scrollTarget: '',
      showMembers: false,
      entryNotice: '',
      statusBarH:  44,
      safeB:       20,
      wsTimer:     null
    };
  },

  onLoad(opts) {
    // 获取状态栏高度
    try {
      const si = uni.getSystemInfoSync();
      this.statusBarH = si.statusBarHeight || 44;
      this.safeB = si.safeAreaInsets ? si.safeAreaInsets.bottom : 20;
    } catch (e) {}

    this.roomId     = opts.roomId     ? parseInt(opts.roomId)    : null;
    this.inviteCode = opts.inviteCode || '';
    this.roomTitle  = opts.title      ? decodeURIComponent(opts.title) : '协作行程规划';
    this.myUserId   = uni.getStorageSync('userId') ? parseInt(uni.getStorageSync('userId')) : null;
    this.myNickname = uni.getStorageSync('nickname') || '我';
    this.myAvatar   = uni.getStorageSync('avatar')   || null;
    if (opts.isOwner === '1') this.isOwner = true;
    if (opts.created === '1') {
      this.entryNotice = '房间已经创建好了，顶部就是邀请码，复制给朋友后就能一起进来问 AI。';
    }
    this.cacheCurrentRoom();

    if (this.roomId) {
      this.loadRoomDetail();
      this.loadMembers();
      this.loadMessages();
      this.startPolling();
    }

    if (opts.created === '1') {
      this.$nextTick(() => {
        uni.showToast({
          title: '房间创建成功，邀请码在顶部',
          icon: 'none',
          duration: 2400
        });
      });
    }
  },

  onUnload() {
    this.stopPolling();
  },

  methods: {
    getAuthHeaders(contentType = '') {
      const token = uni.getStorageSync('token') || '';
      const header = { token };
      if (contentType) {
        header['Content-Type'] = contentType;
      }
      return header;
    },

    goBack() { uni.navigateBack(); },

    isSelf(userId) { return parseInt(userId) === this.myUserId; },

    copyCode() {
      uni.setClipboardData({
        data: this.inviteCode,
        success: () => uni.showToast({ title: '邀请码已复制', icon: 'success' })
      });
    },

    /* ===== 房间详情 ===== */
    async loadRoomDetail() {
      try {
        const [, res] = await uni.request({
          url: `http://127.0.0.1:8082/itinerary/collab/room/${this.roomId}`,
          method: 'GET',
          header: this.getAuthHeaders()
        });
        if (res.data && res.data.code === 1 && res.data.data) {
          const room = res.data.data;
          this.roomTitle = room.title || this.roomTitle;
          this.inviteCode = room.inviteCode || this.inviteCode;
          this.itineraryId = room.itineraryId || this.itineraryId;
          this.cacheCurrentRoom();
          if (parseInt(room.creatorId) === this.myUserId) {
            this.isOwner = true;
          }
        }
      } catch (e) {}
    },

    /* ===== 成员 ===== */
    async loadMembers() {
      try {
        const [, res] = await uni.request({
          url: `http://127.0.0.1:8082/itinerary/collab/members/${this.roomId}`,
          method: 'GET',
          header: this.getAuthHeaders()
        });
        if (res.data && res.data.code === 1) {
          this.members = res.data.data || [];
          const me = this.members.find(m => parseInt(m.userId) === this.myUserId);
          if (me) this.isOwner = me.role === 'owner';
        }
      } catch (e) {}
    },

    /* ===== 消息 ===== */
    async loadMessages() {
      try {
        const [, res] = await uni.request({
          url: `http://127.0.0.1:8082/itinerary/collab/${this.roomId}/messages`,
          method: 'GET',
          header: this.getAuthHeaders()
        });
        if (res.data && res.data.code === 1) {
          const msgs = res.data.data || [];
          const planMsg = [...msgs].reverse().find(m => m.msgType === 'ai-plan');
          if (planMsg) this.itineraryId = planMsg.itineraryId;
          this.messages = msgs;
          this.scrollToBottom();
        }
      } catch (e) {}
    },

    /* ===== 发送消息 ===== */
    async onSend() {
      const text = this.inputText.trim();
      if (!text || !this.myUserId) return;
      this.inputText = '';
      this.isAiReplying = true;
      // 乐观渲染
      this.messages.push({
        userId:   this.myUserId,
        role:     'user',
        content:  text,
        nickname: this.myNickname,
        avatar:   this.myAvatar,
        msgType:  'text'
      });
      this.scrollToBottom();
      try {
        const [, res] = await uni.request({
          url: `http://127.0.0.1:8082/itinerary/collab/${this.roomId}/ask`,
          method: 'POST',
          data: { userId: this.myUserId, content: text },
          header: this.getAuthHeaders('application/json')
        });
        if (res.data && res.data.code === 1 && res.data.data) {
          this.messages.push(res.data.data);
          this.scrollToBottom();
        } else {
          await this.askAiByModelFallback(text, (res.data && res.data.msg) || '');
        }
      } catch (e) {
        await this.askAiByModelFallback(text, (e && e.errMsg) || (e && e.message) || '');
      }
      finally {
        this.isAiReplying = false;
      }
    },

    async askAiByModelFallback(text, reason = '') {
      try {
        const result = await aiService.chat({
          userId: String(this.myUserId || ''),
          message: this.buildRoomContextPrompt(text),
          systemPrompt: this.buildCollabSystemPrompt()
        });
        const aiText = this.extractAiText(result);
        if (!aiText) {
          throw new Error('模型没有返回可用内容');
        }
        this.messages.push({
          id: 'local-ai-' + Date.now(),
          roomId: this.roomId,
          userId: 0,
          role: 'ai',
          content: aiText,
          msgType: 'ai-chat',
          nickname: 'AI助手'
        });
        this.scrollToBottom();
        if (reason) {
          uni.showToast({
            title: '已切换模型直连回复',
            icon: 'none',
            duration: 1800
          });
        }
      } catch (fallbackError) {
        uni.showToast({
          title: reason || (fallbackError && fallbackError.message) || 'AI 暂时没接上话，请重试',
          icon: 'none',
          duration: 2500
        });
        await this.loadMessages();
      }
    },

    buildCollabSystemPrompt() {
      return '你现在在一个多人旅行协作房间里担任 AI 助手。请用自然、像真人交流的中文回复，不要模板化，不要每句都很工整。'
        + '先直接回答当前问题，再结合房间里其他成员的偏好给建议。'
        + '如果信息还不够，就顺手追问 1 到 2 个最关键的问题。';
    },

    buildRoomContextPrompt(text) {
      const membersText = (this.members || []).map((member) => {
        return `${member.nickname || ('用户' + member.userId)}（${member.role === 'owner' ? '房主' : '成员'}）`;
      }).join('、');

      const recentMessages = (this.messages || [])
        .slice(-8)
        .map((msg) => {
          const speaker = msg.role === 'ai'
            ? 'AI'
            : (msg.nickname || msg.username || (this.isSelf(msg.userId) ? '我' : ('用户' + msg.userId)));
          return `${speaker}：${msg.content}`;
        })
        .join('\n');

      return [
        `房间名称：${this.roomTitle || '协作行程规划'}`,
        `邀请码：${this.inviteCode || '暂无'}`,
        `成员：${membersText || '暂未获取到成员信息'}`,
        recentMessages ? `最近聊天：\n${recentMessages}` : '',
        `当前提问：${text}`
      ].filter(Boolean).join('\n\n');
    },

    extractAiText(result) {
      if (!result) return '';
      if (typeof result === 'string') return result;
      if (result.response) return result.response;
      if (result.data && result.data.response) return result.data.response;
      if (result.message) return result.message;
      return '';
    },

    /* ===== 生成行程 ===== */
    async onGenerate() {
      if (this.isGenerating) return;
      uni.showModal({
        title: '✨ AI 综合生成行程',
        content: '将综合所有成员的偏好，生成最优行程，确认开始？',
        confirmText: '开始',
        success: async ({ confirm }) => {
          if (!confirm) return;
          this.isGenerating = true;
          try {
            const [, res] = await uni.request({
              url: `http://127.0.0.1:8082/itinerary/collab/${this.roomId}/generate`,
              method: 'POST',
              data: { userId: this.myUserId },
              header: this.getAuthHeaders('application/json')
            });
            if (res.data && res.data.code === 1) {
              this.itineraryId = res.data.data && res.data.data.itineraryId;
              await this.loadRoomDetail();
              await this.loadMessages();
            } else {
              uni.showToast({ title: (res.data && res.data.msg) || '生成失败', icon: 'none' });
            }
          } catch (e) {
            uni.showToast({ title: '生成失败，请重试', icon: 'none' });
          } finally {
            this.isGenerating = false;
          }
        }
      });
    },

    /* ===== 查看行程 ===== */
    viewItinerary() {
      if (this.itineraryId) {
        uni.navigateTo({ url: `/homePages/Strategy/Strategy?itineraryId=${this.itineraryId}` });
      }
    },

    /* ===== 轮询 ===== */
    startPolling() {
      this.wsTimer = setInterval(async () => {
        await this.loadRoomDetail();
        await this.loadMessages();
        await this.loadMembers();
      }, 4000);
    },
    stopPolling() {
      if (this.wsTimer) { clearInterval(this.wsTimer); this.wsTimer = null; }
    },

    cacheCurrentRoom() {
      if (!this.roomId) return;
      uni.setStorageSync('lastCollabRoom', {
        roomId: this.roomId,
        inviteCode: this.inviteCode || '',
        title: this.roomTitle || '协作行程规划',
        isOwner: this.isOwner ? 1 : 0
      });
    },

    scrollToBottom() {
      this.$nextTick(() => { this.scrollTarget = 'ic-bottom'; });
    }
  }
};
</script>

<style lang="scss" scoped>
// ===== 变量 =====
$blue:    #2563eb;
$purple:  #7c3aed;
$purple-l:#f5f3ff;
$bg:      #f3f4f6;
$white:   #ffffff;
$text:    #111827;
$text-s:  #6b7280;
$text-xs: #9ca3af;
$border:  #e5e7eb;
$r:       18rpx;

// ===== 根容器 =====
.ic-root {
  width: 100vw; height: 100vh;
  display: flex; flex-direction: column;
  background: $bg; overflow: hidden;
}

// ===== 导航栏 =====
.ic-nav {
  background: $white;
  border-bottom: 1rpx solid $border;
  display: flex; align-items: center;
  padding: 12rpx 20rpx 16rpx; gap: 16rpx;
  flex-shrink: 0;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,.04);

  &__back {
    width: 72rpx; height: 72rpx; border-radius: 14rpx;
    display: flex; align-items: center; justify-content: center;
    flex-shrink: 0; transition: background .12s;
    &:active { background: $bg; }
  }
  &__center { flex: 1; min-width: 0; }
  &__title { display: block; font-size: 30rpx; font-weight: 700; color: $text; }
  &__sub-row { display: flex; align-items: center; gap: 8rpx; margin-top: 4rpx; }
  &__sub { font-size: 22rpx; color: $text-s; }
  &__avatars {
    display: flex; align-items: center; padding: 6rpx;
    border-radius: 20rpx; cursor: pointer;
    &:active { background: $bg; }
  }
  &__avatar {
    width: 48rpx; height: 48rpx; border-radius: 50%;
    border: 2rpx solid $white;
    margin-left: -12rpx;
    &:first-child { margin-left: 0; }
  }
  &__more { font-size: 20rpx; color: $text-s; margin-left: 8rpx; }
}

.ic-online-dot {
  width: 12rpx; height: 12rpx; border-radius: 50%;
  background: #22c55e;
  box-shadow: 0 0 0 3rpx rgba(34,197,94,.2);
}

// ===== 邀请码条 =====
.ic-code-bar {
  display: flex; align-items: center; gap: 12rpx;
  background: $purple-l;
  border-bottom: 1rpx solid rgba(124,58,237,.12);
  padding: 14rpx 24rpx;
  flex-shrink: 0;

  &__label { font-size: 22rpx; color: $text-s; flex-shrink: 0; }
  &__code {
    flex: 1; font-size: 32rpx; font-weight: 900;
    color: $purple; letter-spacing: 8rpx;
  }
  &__copy {
    display: flex; align-items: center; gap: 6rpx;
    font-size: 22rpx; color: $purple; font-weight: 600;
    padding: 6rpx 16rpx; border: 1.5rpx solid $purple;
    border-radius: 20rpx; flex-shrink: 0;
    &:active { background: rgba(124,58,237,.1); }
  }
}

.ic-entry-notice {
  margin: 16rpx 20rpx 0;
  padding: 18rpx 22rpx;
  border-radius: 20rpx;
  background: linear-gradient(135deg, rgba(124,58,237,.12), rgba(37,99,235,.1));
  border: 1rpx solid rgba(124,58,237,.16);

  &__text {
    font-size: 24rpx;
    line-height: 1.7;
    color: $text;
  }
}

// ===== 成员抽屉 =====
.ic-members-drawer {
  background: $white; border-bottom: 1rpx solid $border;
  padding: 16rpx 28rpx; flex-shrink: 0;

  &__title { font-size: 22rpx; color: $text-s; font-weight: 600; margin-bottom: 12rpx; display: block; }
  &__close {
    text-align: center; font-size: 24rpx; color: $blue;
    padding: 12rpx 0 4rpx;
    &:active { opacity: .7; }
  }
}
.ic-member-row {
  display: flex; align-items: center; gap: 16rpx; padding: 10rpx 0;
  &__avatar { width: 60rpx; height: 60rpx; border-radius: 50%; flex-shrink: 0; }
  &__name { flex: 1; font-size: 28rpx; color: $text; font-weight: 500; }
  &__badge {
    font-size: 20rpx; color: $purple;
    background: rgba(124,58,237,.1);
    padding: 4rpx 14rpx; border-radius: 20rpx; font-weight: 600;
  }
}

// ===== 滚动区 =====
.ic-scroll { flex: 1; height: 0; }
.ic-msgs { padding: 20rpx 20rpx 16rpx; }

// ===== 欢迎提示 =====
.ic-welcome-tip {
  text-align: center; margin-bottom: 24rpx;
  &__text {
    font-size: 22rpx; color: $text-s;
    background: $white; padding: 10rpx 24rpx;
    border-radius: 24rpx; border: 1rpx solid $border;
  }
}

// ===== 消息组 =====
.ic-msg-group { margin-bottom: 24rpx; }

// ===== 系统消息 =====
.ic-sys-msg {
  text-align: center; margin: 4rpx 0;
  &__text {
    font-size: 22rpx; color: $text-xs;
    background: rgba(0,0,0,.04); padding: 6rpx 20rpx; border-radius: 20rpx;
  }
}

// ===== AI 消息 =====
.ic-ai-row {
  display: flex; gap: 16rpx; margin-bottom: 4rpx;
}
.ic-ai-avatar {
  width: 64rpx; height: 64rpx; border-radius: 50%;
  background: linear-gradient(135deg, $purple, #a855f7);
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
  &__icon { font-size: 32rpx; }
}
.ic-ai-body { flex: 1; min-width: 0; }
.ic-ai-name { display: block; font-size: 22rpx; color: $text-s; margin-bottom: 8rpx; }
.ic-ai-bubble {
  background: $white; border-radius: 0 $r $r $r;
  padding: 20rpx 24rpx; border: 1rpx solid $border;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,.04);
  display: inline-block; max-width: 80%;
  &--loading { opacity: .8; }
}
.ic-ai-content { font-size: 28rpx; color: $text; line-height: 1.75; white-space: pre-wrap; }
.ic-ai-action { margin-top: 12rpx; }
.ic-ai-action-btn {
  display: inline-flex; align-items: center;
  font-size: 24rpx; color: $purple; font-weight: 600;
  padding: 10rpx 22rpx; border: 1.5rpx solid $purple; border-radius: 24rpx;
  background: $purple-l;
  &:active { opacity: .75; }
}

// ===== 他人消息（左） =====
.ic-other-row { display: flex; gap: 14rpx; align-items: flex-start; }
.ic-other-avatar { width: 64rpx; height: 64rpx; border-radius: 50%; flex-shrink: 0; }
.ic-other-body { flex: 1; min-width: 0; max-width: 72%; }
.ic-other-name { display: block; font-size: 22rpx; color: $text-s; margin-bottom: 8rpx; }
.ic-other-bubble {
  background: $white; border-radius: 0 $r $r $r;
  padding: 18rpx 22rpx; border: 1rpx solid $border;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,.04);
  display: inline-block;
}

// ===== 自己消息（右） =====
.ic-self-row { display: flex; gap: 14rpx; align-items: flex-end; justify-content: flex-end; }
.ic-self-avatar { width: 64rpx; height: 64rpx; border-radius: 50%; flex-shrink: 0; }
.ic-self-bubble {
  background: $purple; border-radius: $r 0 $r $r;
  padding: 18rpx 22rpx; max-width: 72%;
  box-shadow: 0 4rpx 16rpx rgba(124,58,237,.25);
  display: inline-block;
}

// ===== 消息文字 =====
.ic-bubble-text { font-size: 28rpx; color: $text; line-height: 1.65; }
.ic-bubble-text--self { color: #fff; }

// ===== 打字动画 =====
.ic-typing {
  display: flex; align-items: center; gap: 8rpx; padding: 4rpx 0;
  &__dot {
    width: 12rpx; height: 12rpx; border-radius: 50%;
    background: $text-s;
    animation: icTyping 1.2s infinite ease-in-out;
    &:nth-child(1) { animation-delay: 0s; }
    &:nth-child(2) { animation-delay: .2s; }
    &:nth-child(3) { animation-delay: .4s; }
  }
}
@keyframes icTyping {
  0%, 80%, 100% { transform: scale(.6); opacity: .4; }
  40%            { transform: scale(1);  opacity: 1; }
}

// ===== 底部输入区 =====
.ic-footer {
  background: $white; border-top: 1rpx solid $border;
  padding: 12rpx 20rpx 16rpx; flex-shrink: 0;
  box-shadow: 0 -2rpx 12rpx rgba(0,0,0,.04);
}
.ic-gen-btn {
  display: flex; align-items: center; justify-content: center; gap: 10rpx;
  background: linear-gradient(135deg, $purple, #a855f7);
  border-radius: 44rpx; height: 72rpx;
  margin-bottom: 12rpx;
  box-shadow: 0 4rpx 16rpx rgba(124,58,237,.3);
  &:active { opacity: .85; }
  &--disabled { opacity: .5; }
  &__icon { font-size: 28rpx; line-height: 1; }
  &__text { font-size: 26rpx; font-weight: 700; color: #fff; }
}
.ic-input-row { display: flex; align-items: center; gap: 12rpx; }
.ic-input {
  flex: 1; height: 80rpx; background: $bg;
  border-radius: 40rpx; padding: 0 28rpx;
  font-size: 28rpx; color: $text; border: 1.5rpx solid $border;
  transition: border-color .15s;
  &:focus { border-color: $purple; }
}
.ic-send-btn {
  width: 80rpx; height: 80rpx; border-radius: 50%;
  background: #d1d5db; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  transition: background .15s;
  &--on { background: $purple; }
  &:active { opacity: .8; }
}
</style>
