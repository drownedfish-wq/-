<template>
  <view class="ac-root" :class="{ 'ac-root--dark': isDarkMode }">
    <view class="ac-root__bg">
      <view class="ac-root__orb ac-root__orb--violet"></view>
      <view class="ac-root__orb ac-root__orb--cyan"></view>
      <view class="ac-root__grid"></view>
    </view>

    <!-- 顶部导航 -->
    <view class="ac-nav" :class="{ 'ac-nav--dark': isDarkMode }">
      <view class="ac-nav__back" @click="goBack">
        <uni-icons type="arrowleft" size="22" :color="isDarkMode ? '#8e8ea0' : '#374151'"></uni-icons>
      </view>
      <view class="ac-nav__center">
        <view class="ac-nav__logo-wrap">
          <text class="ac-nav__logo-text">AI</text>
        </view>
        <text class="ac-nav__title">AI 旅行助手</text>
      </view>
      <view class="ac-nav__actions">
        <view class="ac-nav__btn" @click="toggleHistoryPanel">
          <uni-icons type="list" size="20" :color="isDarkMode ? '#8e8ea0' : '#374151'"></uni-icons>
        </view>
        <view class="ac-nav__btn" @click="toggleTheme">
          <uni-icons :type="isDarkMode ? 'sun' : 'moon'" size="20" :color="isDarkMode ? '#8e8ea0' : '#374151'"></uni-icons>
        </view>
        <view class="ac-nav__btn" @click="goItinerary">
          <uni-icons type="calendar" size="20" :color="isDarkMode ? '#8e8ea0' : '#374151'"></uni-icons>
        </view>
      </view>
    </view>

    <!-- 历史记录抽屉 -->
    <view v-if="showHistoryPanel" class="ac-history-overlay" @click="showHistoryPanel = false"></view>
    <view class="ac-history-drawer" :class="{ 'ac-history-drawer--open': showHistoryPanel }">
      <view class="ac-history-header">
        <text class="ac-history-title">对话记录</text>
        <view class="ac-history-new" @click="createNewSession">
          <uni-icons type="plus" size="16" color="#2563eb"></uni-icons>
          <text>开启新对话</text>
        </view>
      </view>
      <scroll-view class="ac-history-list" scroll-y>
        <view v-if="loadingHistory" class="ac-history-loading">
          <text>正在读取...</text>
        </view>
        <view v-else-if="!sessions.length" class="ac-history-empty">
          <text>还没有任何对话记录</text>
        </view>
        <view
          v-else
          v-for="(session, si) in sessions"
          :key="session.id"
          class="ac-history-item"
          :class="{ 'ac-history-item--active': session.id === sessionId }"
          @click="loadSession(session)"
          @longpress="onSessionLongPress(session)"
        >
          <view class="ac-history-item__icon">
            <uni-icons type="chat" size="18" :color="isDarkMode ? '#64748b' : '#94a3b8'"></uni-icons>
          </view>
          <view class="ac-history-item__info">
            <text class="ac-history-item__title">{{ session.title || '新对话' }}</text>
            <text class="ac-history-item__time">{{ formatSessionTime(session.updateTime) }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 聊天区 -->
    <scroll-view
      class="ac-chat"
      scroll-y
      :scroll-into-view="scrollAnchor"
      scroll-with-animation
      :lower-threshold="60"
      @scroll="onChatScroll"
      @scrolltolower="onScrollLower"
    >
      <!-- 欢迎屏 -->
      <view v-if="!messages.length" class="ac-welcome">
        <view class="ac-welcome__hero">
          <image
            class="ac-welcome__bg"
            src="https://pic4.zhimg.com/80/v2-d1c477cac4f61e373ea95593b45ef253_1440w.webp"
            mode="aspectFill"
           />
          <view class="ac-welcome__overlay">
            <view class="ac-welcome__logo">
              <text class="ac-welcome__logo-text">AI</text>
            </view>
            <text class="ac-welcome__slogan">下一站，去哪里？</text>
            <text class="ac-welcome__desc">AI 实时感知 · 行程秒生成 · 全域服务直连</text>
            <!-- 定位状态 -->
            <view class="ac-location-row">
              <view v-if="locating" class="ac-location-row__spin"></view>
              <uni-icons v-else-if="currentCity" type="location" size="13" color="rgba(255,255,255,.8)"></uni-icons>
              <uni-icons v-else type="location-filled" size="13" color="rgba(255,255,255,.4)"></uni-icons>
              <text class="ac-location-row__text">
                {{ locating ? '正在感知位置...' : (currentCity ? currentCity + ' · 已就绪' : '位置未获取') }}
              </text>
              <view v-if="!locating && !currentCity" class="ac-location-row__retry" @click="_loadCurrentLocation">重新定位</view>
            </view>
          </view>
        </view>

        <!-- 快捷指令面板 -->
        <view class="ac-quick-section">
          <view class="ac-quick-header" @click="showQuickPanel = !showQuickPanel">
            <text class="ac-quick-title">快捷直达</text>
            <uni-icons :type="showQuickPanel ? 'up' : 'down'" size="14" :color="isDarkMode ? '#64748b' : '#94a3b8'"></uni-icons>
          </view>
          <view v-if="showQuickPanel" class="ac-quick-grid">
            <view
              v-for="(cmd, i) in quickCommandsComp"
              :key="i"
              class="ac-quick-btn"
              @click="sendQuickCommand(cmd)"
            >
              <uni-icons :type="cmd.icon" size="22" :color="isDarkMode ? '#60a5fa' : '#2563eb'"></uni-icons>
              <text class="ac-quick-btn__text">{{ cmd.label }}</text>
            </view>
          </view>
        </view>

        <!-- 热门问题 -->
        <view class="ac-quick-title">为你推荐</view>
        <view class="ac-quick-list">
          <view
            v-for="(q, i) in quickListComp"
            :key="i"
            class="ac-quick-card"
            :class="{ 'ac-quick-card--dark': isDarkMode }"
            @click="sendMsg(q.text)"
          >
            <text class="ac-quick-card__emoji">{{ q.emoji }}</text>
            <view class="ac-quick-card__body">
              <text class="ac-quick-card__title">{{ q.title }}</text>
              <text class="ac-quick-card__desc">{{ q.text }}</text>
            </view>
            <uni-icons type="arrowright" size="14" :color="isDarkMode ? '#64748b' : '#bbb'"></uni-icons>
          </view>
        </view>
      </view>

      <!-- 消息列表 -->
      <view
        v-for="(msg, idx) in messages"
        :key="msg.id"
        class="ac-msg"
        :class="['ac-msg--' + msg.role, { 'ac-msg--dark': isDarkMode }]"
      >
          <view class="ac-msg__body">
          <!-- Gemini 风格思考动画 -->
          <view v-if="msg.loading" class="ac-bubble ac-bubble--ai ac-bubble--loading" :class="{ 'ac-bubble--dark': isDarkMode }">
            <view class="ac-thinking" :class="{ 'ac-thinking--dark': isDarkMode, 'ac-thinking--expanded': msg.thinkingExpanded }">
              <!-- 动态光晕 -->
              <view class="ac-thinking__aurora"></view>
              <view class="ac-thinking__aurora ac-thinking__aurora--slow"></view>
              <!-- 网格纹理 -->
              <view class="ac-thinking__grid"></view>

              <!-- 头部：可折叠 -->
              <view class="ac-thinking__head" @click="toggleThinking(msg)">
                <!-- 核心动效球 -->
                <view class="ac-thinking__orb">
                  <view class="ac-thinking__orb-inner">
                    <view class="ac-thinking__orb-dot"></view>
                  </view>
                  <view class="ac-thinking__orb-wave ac-thinking__orb-wave--a"></view>
                  <view class="ac-thinking__orb-wave ac-thinking__orb-wave--b"></view>
                  <view class="ac-thinking__orb-wave ac-thinking__orb-wave--c"></view>
                </view>
                <view class="ac-thinking__meta">
                  <text class="ac-thinking__label">AI 正在思考</text>
                  <text class="ac-thinking__step">{{ msg.thinkingStep || '分析需求中...' }}</text>
                </view>
                <view class="ac-thinking__chevron">
                  <text class="ac-thinking__chevron-icon">{{ msg.thinkingExpanded ? '▾' : '▸' }}</text>
                </view>
              </view>

              <!-- 思考过程内容区 - 渐变流光文字 -->
              <view class="ac-thinking__body">
                <view class="ac-thinking__content">
                  <view class="ac-thinking__shimmer-wrap">
                    <text class="ac-thinking__shimmer-text">{{ msg.thinkingContent || '正在分析您的需求，结合实时信息进行多维推演...' }}</text>
                    <view class="ac-thinking__shimmer-overlay"></view>
                  </view>
                  <view class="ac-thinking__cursor-line">
                    <view class="ac-thinking__cursor-bar"></view>
                  </view>
                </view>
                <!-- Gemini 风格波形指示器 -->
                <view class="ac-thinking__waveform">
                  <view v-for="n in 16" :key="'w'+n" class="ac-thinking__wave-bar" :style="{ animationDelay: (n * 0.06) + 's', height: (12 + Math.sin(n * 0.7) * 8) + 'rpx' }"></view>
                </view>
              </view>

              <!-- 底部状态 -->
              <view class="ac-thinking__footer">
                <view class="ac-thinking__badge">
                  <view class="ac-thinking__badge-dot"></view>
                  <text class="ac-thinking__badge-text">推理中</text>
                </view>
                <view class="ac-thinking__typing">
                  <view class="ac-thinking__typing-dot"></view>
                  <view class="ac-thinking__typing-dot"></view>
                  <view class="ac-thinking__typing-dot"></view>
                </view>
              </view>
            </view>
          </view>

          <!-- 编辑模式 -->
          <view v-else-if="editingMsgId === msg.id" class="ac-edit-box" :class="{ 'ac-edit-box--dark': isDarkMode }">
            <textarea
              v-model="editContent"
              class="ac-edit-textarea"
              :maxlength="2000"
              auto-height
              :focus="true"
            ></textarea>
            <view class="ac-edit-actions">
              <view class="ac-edit-btn ac-edit-btn--cancel" @click="cancelEdit">取消</view>
              <view class="ac-edit-btn ac-edit-btn--save" @click="saveEdit(idx)">保存</view>
            </view>
          </view>

          <!-- 普通文本气泡 -->
          <view
            v-else-if="msg.type === 'text'"
            class="ac-bubble"
            :class="['ac-bubble--' + msg.role, { 'ac-bubble--dark': isDarkMode }]"
            @longpress="onMsgLongPress(msg, idx)"
          >
            <rich-text :nodes="renderText(msg.content)" class="ac-bubble__text" :class="{ 'ac-bubble__text--dark': isDarkMode }"></rich-text>
            <!-- 打字光标 -->
            <text v-if="msg.typing" class="ac-cursor">|</text>
          </view>

          <!-- 图片消息气泡 -->
          <view v-else-if="msg.type === 'image'" class="ac-img-bubble-wrap">
            <view class="ac-img-bubble">
              <image
                v-for="(img, ii) in msg.images"
                :key="ii"
                :src="img"
                mode="aspectFill"
                class="ac-img-thumb"
                @click="previewImg(img, msg.images)"
               />
            </view>
            <view v-if="msg.content" class="ac-bubble ac-bubble--user" :class="{ 'ac-bubble--dark': isDarkMode }" style="margin-top:8rpx;">
              <rich-text :nodes="renderText(msg.content)" class="ac-bubble__text ac-bubble__text--user"></rich-text>
            </view>
          </view>

          <!-- 景点图片流 -->
          <view v-else-if="msg.type === 'spot-photos'" class="ac-spot-photos">
            <view class="ac-spot-photos__title">📸 实景速览 · 点击查看详情</view>
            <scroll-view scroll-x class="ac-spot-photos__scroll">
              <view class="ac-spot-photos__row">
                <view
                  v-for="(spot, si) in msg.spots"
                  :key="si"
                  class="ac-spot-photo-card"
                  @click="onSpotPhotoTap(spot)"
                >
                  <view class="ac-spot-photo-card__img-wrap">
                    <image :src="spot.image" mode="aspectFill" class="ac-spot-photo-card__img" />
                    <view v-if="spot.province" class="ac-spot-photo-card__province">{{ spot.province }}</view>
                  </view>
                  <view class="ac-spot-photo-card__info">
                    <text class="ac-spot-photo-card__name">{{ spot.name }}</text>
                    <view class="ac-spot-photo-card__meta">
                      <text v-if="spot.rate" class="ac-spot-photo-card__rate">★ {{ spot.rate }}.0</text>
                      <text class="ac-spot-photo-card__price">{{ spot.price || '免费' }}</text>
                    </view>
                    <view class="ac-spot-photo-card__btn">查看详情 →</view>
                  </view>
                </view>
              </view>
            </scroll-view>
          </view>

          <!-- 卡片消息（景点/酒店卡片列表） -->
          <view v-else-if="msg.type === 'cards'" class="ac-cards">
            <view
              v-for="(card, ci) in msg.cards"
              :key="ci"
              class="ac-card"
              :class="{ 'ac-card--dark': isDarkMode }"
              @click="onCardTap(card)"
            >
              <image class="ac-card__img" :src="card.image" mode="aspectFill" />
              <view class="ac-card__info">
                <view class="ac-card__top">
                  <text class="ac-card__name">{{ card.name }}</text>
                  <view class="ac-card__tag" :class="'ac-card__tag--' + card.type">
                    {{ card.typeLabel }}
                  </view>
                </view>
                <text class="ac-card__desc">{{ card.desc }}</text>
                <view class="ac-card__bottom">
                  <view class="ac-card__rating">
                    <text class="ac-card__star">★</text>
                    <text class="ac-card__score">{{ card.rating }}</text>
                  </view>
                  <text class="ac-card__price">{{ card.price }}</text>
                </view>
              </view>
            </view>
            <view
              v-if="msg.cardGroupType === 'food' || msg.cardGroupType === 'hotel'"
              class="ac-cards__more"
              :class="{ 'ac-cards__more--dark': isDarkMode }"
              @click="openCardListPage(msg.cardGroupType, msg.keyword || '')"
            >
              <text>{{ msg.cardGroupType === 'food' ? '查看更多美食' : '查看更多酒店' }}</text>
            </view>
          </view>

          <!-- 地图消息 -->
          <view v-else-if="msg.type === 'map'" class="ac-map-wrap">
            <map
              class="ac-map"
              :latitude="msg.map.lat"
              :longitude="msg.map.lng"
              :markers="msg.map.markers"
              :scale="12"
              show-compass
            ></map>
            <text class="ac-map__label" :class="{ 'ac-map__label--dark': isDarkMode }">{{ msg.map.label }}</text>
          </view>

          <!-- 选项按钮消息 -->
          <view v-else-if="msg.type === 'options'" class="ac-options-wrap">
            <view class="ac-bubble ac-bubble--ai" :class="{ 'ac-bubble--dark': isDarkMode }">
              <rich-text :nodes="renderText(msg.content)" class="ac-bubble__text" :class="{ 'ac-bubble__text--dark': isDarkMode }"></rich-text>
            </view>
            <view class="ac-options">
              <view
                v-for="(opt, oi) in msg.options"
                :key="oi"
                class="ac-option"
                :class="{ 'ac-option--selected': opt.selected, 'ac-option--disabled': optionLocked, 'ac-option--dark': isDarkMode }"
                @click="onOptionTap(idx, oi, opt)"
              >
                <text>{{ opt.label }}</text>
              </view>
            </view>
          </view>

          <!-- RAG 游记来源卡片 -->
          <view v-else-if="msg.type === 'rag-sources'" class="ac-rag-sources" :class="{ 'ac-rag-sources--dark': isDarkMode }">
            <view class="ac-rag-sources__header">
              <uni-icons type="search" size="13" :color="isDarkMode ? '#60a5fa' : '#2563eb'"></uni-icons>
              <text class="ac-rag-sources__label">已检索平台 {{ msg.sources.length }} 篇真实攻略</text>
            </view>
            <scroll-view scroll-x class="ac-rag-sources__scroll">
              <view class="ac-rag-sources__row">
                <view
                  v-for="(src, si) in msg.sources"
                  :key="si"
                  class="ac-rag-src-card"
                  :class="{ 'ac-rag-src-card--dark': isDarkMode }"
                  @click="onRagSourceTap(src)"
                >
                  <view class="ac-rag-src-card__top">
                    <text class="ac-rag-src-card__title" :numberOfLines="2">{{ src.title }}</text>
                  </view>
                  <view class="ac-rag-src-card__meta">
                    <text class="ac-rag-src-card__author">{{ src.authorName }}</text>
                    <view class="ac-rag-src-card__like">
                      <uni-icons type="heart" size="11" :color="isDarkMode ? '#f87171' : '#ff4757'"></uni-icons>
                      <text>{{ src.liked }}</text>
                    </view>
                  </view>
                  <text class="ac-rag-src-card__excerpt">{{ src.excerpt }}</text>
                  <view v-if="src.location" class="ac-rag-src-card__loc">
                    <uni-icons type="location" size="11" :color="isDarkMode ? '#64748b' : '#94a3b8'"></uni-icons>
                    <text>{{ src.location }}</text>
                  </view>
                </view>
              </view>
            </scroll-view>
          </view>

          <!-- 周边服务卡片 -->
          <view v-else-if="msg.type === 'service-card'" class="ac-service-card">
            <view class="ac-service-card__header">
              <text class="ac-service-card__title">⚡ 为你匹配周边服务</text>
            </view>
            <view v-for="(group, gi) in msg.services" :key="gi" class="ac-service-group">
              <text class="ac-service-group__label">{{ group.typeLabel }}</text>
              <view
                v-for="(item, ii) in group.items"
                :key="ii"
                class="ac-service-item"
                :class="{ 'ac-service-item--dark': isDarkMode }"
                @click="onServiceCardTap(item)"
              >
                <image
                  class="ac-service-item__avatar"
                  :src="item.avatar || item.imageUrl || '/static/images/avatar-default.png'"
                  mode="aspectFill"
                 />
                <view class="ac-service-item__info">
                  <text class="ac-service-item__name">{{ item.name }}</text>
                  <text class="ac-service-item__meta">⭐{{ item.rating || '4.8' }}  {{ item.priceDesc || '价格面议' }}</text>
                  <text v-if="item.city" class="ac-service-item__city">📍{{ item.city }}</text>
                </view>
                <view class="ac-service-item__btn">立即查看 →</view>
              </view>
            </view>
          </view>

          <!-- 预算卡片 -->
          <view v-else-if="msg.type === 'budget-card'" class="ac-budget-card" :class="{ 'ac-budget-card--dark': isDarkMode }">
            <!-- 标题行 -->
            <view class="ac-budget-card__header">
              <view class="ac-budget-card__title-row">
                <text class="ac-budget-card__icon">💰</text>
                <text class="ac-budget-card__title">{{ msg.budget.city }} · {{ msg.budget.days }}天{{ msg.budget.persons }}人预算</text>
              </view>
              <view class="ac-budget-card__theme-tag">{{ themeLabel(msg.budget.theme) }}</view>
            </view>
            <!-- 总价 -->
            <view class="ac-budget-card__total">
              <view class="ac-budget-card__total-main">
                <text class="ac-budget-card__currency">¥</text>
                <text class="ac-budget-card__amount">{{ msg.budget.total }}</text>
              </view>
              <text class="ac-budget-card__per-person">人均 ¥{{ msg.budget.totalPerPerson }}</text>
            </view>
            <!-- 分类条形图 -->
            <view class="ac-budget-bars">
              <view
                v-for="(item, key) in msg.budget.breakdown"
                :key="key"
                class="ac-budget-bar-item"
              >
                <text class="ac-budget-bar-label">{{ item.label }}</text>
                <view class="ac-budget-bar-track">
                  <view
                    class="ac-budget-bar-fill"
                    :class="'ac-budget-bar-fill--' + key"
                    :style="{ width: Math.round(item.totalYuan / msg.budget.total * 100) + '%' }"
                  ></view>
                </view>
                <text class="ac-budget-bar-amount">¥{{ item.totalYuan }}</text>
              </view>
            </view>
            <!-- 省钱建议 -->
            <view v-if="msg.budget.savingTips && msg.budget.savingTips.length" class="ac-budget-tips">
              <text class="ac-budget-tips__title">💡 省钱建议</text>
              <view v-for="(tip, ti) in msg.budget.savingTips" :key="ti" class="ac-budget-tip-item">
                <text class="ac-budget-tip-dot">·</text>
                <text class="ac-budget-tip-text">{{ tip }}</text>
              </view>
            </view>
            <!-- 重新计算按钮 -->
            <view class="ac-budget-card__footer">
              <view class="ac-budget-recalc-btn" @click="onBudgetRecalc(msg, idx)">
                <uni-icons type="refreshempty" size="14" color="#2563eb"></uni-icons>
                <text>调整人数/天数重算</text>
              </view>
            </view>
          </view>

          <!-- 本地达人私藏卡片 -->
          <view v-else-if="msg.type === 'local-spot-card'" class="ac-local-spot-card">
            <view class="ac-local-spot-card__header">
              <text class="ac-local-spot-card__title">🏮 达人私藏 · 独家线报</text>
              <text class="ac-local-spot-card__sub">仅限本平台内测推荐</text>
            </view>
            <view
              v-for="(spot, si) in msg.spots"
              :key="si"
              class="ac-local-spot-item"
              :class="{ 'ac-local-spot-item--dark': isDarkMode }"
              @click="onLocalSpotTap(spot)"
            >
              <view class="ac-local-spot-item__left">
                <image
                  v-if="spot.imageUrl"
                  :src="spot.imageUrl"
                  mode="aspectFill"
                  class="ac-local-spot-item__img"
                 />
                <view v-else class="ac-local-spot-item__img ac-local-spot-item__img--placeholder">
                  <text>📍</text>
                </view>
              </view>
              <view class="ac-local-spot-item__body">
                <view class="ac-local-spot-item__name-row">
                  <text class="ac-local-spot-item__name">{{ spot.name }}</text>
                  <view v-if="spot.isVerified" class="ac-local-spot-item__badge">✓ 已认证</view>
                  <view v-if="spot.isFeatured" class="ac-local-spot-item__featured">精选</view>
                </view>
                <view class="ac-local-spot-item__meta">
                  <text v-if="spot.address" class="ac-local-spot-item__addr">📍 {{ spot.address }}</text>
                  <text class="ac-local-spot-item__category">{{ spot.categoryLabel }} · {{ spot.bestSeason || '全年' }}可游</text>
                </view>
                <text class="ac-local-spot-item__tips" v-if="spot.tips">{{ spot.tips.length > 50 ? spot.tips.slice(0,50)+'...' : spot.tips }}</text>
                <view v-if="spot.sourceUser && spot.sourceUser.name" class="ac-local-spot-item__source">
                  <text>来自达人 {{ spot.sourceUser.name }}</text>
                  <text v-if="spot.sourceBlogId" class="ac-local-spot-item__source-link"> · 查看攻略 →</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 天气预警卡片 -->
          <view v-else-if="msg.type === 'weather-card'" class="ac-weather-card" :class="['ac-weather-card--' + (msg.level || 'normal'), { 'ac-weather-card--dark': isDarkMode }]">
            <view class="ac-weather-card__header">
              <text class="ac-weather-card__icon">{{ msg.level === 'warning' ? '⚠️' : '🌤' }}</text>
              <text class="ac-weather-card__title">{{ msg.title }}</text>
            </view>
            <text class="ac-weather-card__body">{{ msg.body }}</text>
            <view v-if="msg.tags && msg.tags.length" class="ac-weather-card__tags">
              <text v-for="(tag, ti) in msg.tags" :key="ti" class="ac-weather-card__tag">{{ tag }}</text>
            </view>
          </view>

          <!-- 操作行 -->
          <view v-if="!msg.loading && msg.role === 'ai'" class="ac-actions">
            <view class="ac-act" :class="{ 'ac-act--dark': isDarkMode }" @click="copyMsg(msg.content || '')">
              <uni-icons type="paperclip" size="13" :color="isDarkMode ? '#64748b' : '#aaa'"></uni-icons>
              <text>复制</text>
            </view>
            <view class="ac-act" :class="{ 'ac-act--dark': isDarkMode }" @click="regenMsg(idx)">
              <uni-icons type="refreshempty" size="13" :color="isDarkMode ? '#64748b' : '#aaa'"></uni-icons>
              <text>重新生成</text>
            </view>
            <view v-if="msg.type === 'text'" class="ac-act" @click="generateItinerary(msg.content)">
              <uni-icons type="calendar" size="13" color="#2563eb"></uni-icons>
              <text class="ac-act--blue">生成行程</text>
            </view>
            <view v-if="msg.type === 'text'" class="ac-act" @click="showItineraryBtn = true">
              <uni-icons type="map" size="13" color="#FF6B35"></uni-icons>
              <text style="color:#FF6B35">查看行程</text>
            </view>
            <!-- 业务动作引导（订票/订酒店/订美食等，接入 agentActionService） -->
            <view v-if="msg.action" class="ac-act" @click="executeMsgAction(msg.action)">
              <uni-icons type="paperplane" size="13" color="#16a34a"></uni-icons>
              <text class="ac-act--green">{{ msg.action.label || '去办理' }}</text>
            </view>
            <!-- 分享到游记 -->
            <view v-if="msg.type === 'text'" class="ac-act ac-act--share" :class="{ 'ac-act--dark': isDarkMode }" @click="onShareToBlog(msg)">
              <text class="ac-act__share-icon">✈</text>
              <text class="ac-act--green">发布游记</text>
            </view>
          </view>
        </view>


      </view>

      <!-- 生成行程悬浮提示 -->
      <view v-if="showItineraryBtn && messages.length" class="ac-itinerary-tip" :class="{ 'ac-itinerary-tip--dark': isDarkMode }" @click="goItinerary">
        <uni-icons type="map" size="18" color="#4e84ff"></uni-icons>
        <text class="ac-itinerary-tip__text">行程已就绪，点击展开</text>
        <uni-icons type="arrowright" size="16" color="#4e84ff"></uni-icons>
      </view>

      <view id="ac-bottom-anchor" style="height:1rpx;"></view>
    </scroll-view>

    <!-- 回到底部 -->
    <view v-if="showScrollBtn" class="ac-to-bottom" @click="resumeAutoScroll">
      <uni-icons type="arrowdown" size="16" color="#fff"></uni-icons>
    </view>

    <!-- 语音录制浮层 -->
    <view v-if="voiceRecording" class="ac-voice-overlay">
      <view class="ac-voice-panel">
        <view class="ac-voice-anim">
          <view v-for="n in 5" :key="n" class="ac-voice-bar" :style="{ animationDelay: (n * 0.1) + 's' }"></view>
        </view>
        <text class="ac-voice-tip">{{ voiceCountdown > 0 ? '松手即停，剩余 ' + voiceCountdown + 's' : '声纹捕获中...' }}</text>
        <text class="ac-voice-hint">最长 60s · 松手自动转文字</text>
        <view class="ac-voice-cancel" @click="cancelVoice">放弃</view>
      </view>
    </view>

    <!-- 图片预览条（选图后等待发送） -->
    <view v-if="pendingImages.length" class="ac-img-preview-bar" :class="{ 'ac-img-preview-bar--dark': isDarkMode }">
      <view v-for="(img, pi) in pendingImages" :key="pi" class="ac-img-preview-item">
        <image :src="img" mode="aspectFill" class="ac-img-preview-thumb" />
        <view class="ac-img-preview-del" @click="removePendingImage(pi)">
          <uni-icons type="closeempty" size="12" color="#fff"></uni-icons>
        </view>
      </view>
    </view>

    <!-- 输入区 -->
    <view class="ac-input-area" :class="{ 'ac-input-area--dark': isDarkMode }" :style="{ paddingBottom: safeBottom + 'px' }">

      <!-- 深度推演 / 激活标签行 -->
      <view v-if="deepThinkMode" class="ac-mode-tags">
        <view class="ac-mode-tag ac-mode-tag--think" @click="onToggleDeepThink">
          <text class="ac-mode-tag__icon">🧠</text>
          <text class="ac-mode-tag__label">深度推演</text>
          <text class="ac-mode-tag__close">×</text>
        </view>
      </view>

      <view class="ac-input-row">
        <!-- + 展开按钮 -->
        <view
          class="ac-plus-btn"
          :class="{ 'ac-plus-btn--active': showToolMenu, 'ac-plus-btn--dark': isDarkMode }"
          @click="onToggleToolMenu"
        >
          <text class="ac-plus-btn__icon">{{ showToolMenu ? '×' : '+' }}</text>
        </view>

        <view class="ac-input-box" :class="{ focused: inputFocused, 'ac-input-box--dark': isDarkMode }">
          <textarea
            v-model="inputText"
            :disabled="isLoading"
            :placeholder="deepThinkMode ? '深度推演模式，AI 将展开多维分析...' : '目的地、攻略、行程……告诉我吧'"
            placeholder-class="ac-textarea-placeholder"
            maxlength="2000"
            :cursor-spacing="20"
            :show-confirm-bar="false"
            :adjust-position="true"
            :auto-blur="true"
            @focus="onInputFocus"
            @blur="onInputBlur"
            @linechange="onLineChange"
            @confirm="onSend"
            class="ac-textarea"
            :class="{ 'ac-textarea--dark': isDarkMode }"
            auto-height
          ></textarea>
          <text v-if="inputText.length > 0" class="ac-char-count" :class="{ 'ac-char-count--dark': isDarkMode }">{{ inputText.length }}/2000</text>
        </view>
        <view
          v-if="isLoading"
          class="ac-send-btn ac-send-btn--stop"
          @click="onStop"
        >
          <view class="ac-stop-icon"></view>
        </view>
        <view
          v-else
          class="ac-send-btn"
          :class="{ 'ac-send-btn--on': inputText.trim().length > 0 || pendingImages.length > 0 }"
          @click="onSend"
        >
          <uni-icons type="paperplane" size="18" color="#fff"></uni-icons>
        </view>
      </view>
      <text class="ac-input-hint" :class="{ 'ac-input-hint--dark': isDarkMode }">内容仅供参考，出行请提前核实信息</text>
    </view>

    <!-- 工具菜单浮层（点击空白关闭） -->
    <view v-if="showToolMenu" class="ac-tool-overlay" @click="showToolMenu = false"></view>

    <!-- 分享到游记 底部弹窗 -->
    <view v-if="shareModal.show" class="ac-share-overlay" @click.self="shareModal.show = false"></view>
    <view class="ac-share-panel" :class="{ 'ac-share-panel--show': shareModal.show, 'ac-share-panel--dark': isDarkMode }">
      <view class="ac-share-panel__handle"></view>
      <view class="ac-share-panel__header">
        <text class="ac-share-panel__title">✈ 分享到游记区</text>
        <view class="ac-share-panel__close" @click="shareModal.show = false">
          <uni-icons type="closeempty" size="18" :color="isDarkMode ? '#8e8ea0' : '#9ca3af'"></uni-icons>
        </view>
      </view>

      <!-- 标题 -->
      <view class="ac-share-field">
        <text class="ac-share-field__label">标题</text>
        <input
          v-model="shareModal.title"
          class="ac-share-input"
          :class="{ 'ac-share-input--dark': isDarkMode }"
          placeholder="给这篇旅行攻略起个名字..."
          placeholder-class="ac-share-placeholder"
          maxlength="50"
        />
        <text class="ac-share-field__count">{{ shareModal.title.length }}/50</text>
      </view>

      <!-- 内容预览 -->
      <view class="ac-share-field">
        <text class="ac-share-field__label">内容</text>
        <textarea
          v-model="shareModal.content"
          class="ac-share-textarea"
          :class="{ 'ac-share-textarea--dark': isDarkMode }"
          placeholder="AI 回答内容，可编辑..."
          placeholder-class="ac-share-placeholder"
          maxlength="3000"
          auto-height
        ></textarea>
        <text class="ac-share-field__count">{{ shareModal.content.length }}/3000</text>
      </view>

      <!-- 标签 + 地点 -->
      <view class="ac-share-row">
        <view class="ac-share-field ac-share-field--half">
          <text class="ac-share-field__label">标签（可选）</text>
          <input
            v-model="shareModal.tag"
            class="ac-share-input"
            :class="{ 'ac-share-input--dark': isDarkMode }"
            placeholder="旅行,攻略,..."
            placeholder-class="ac-share-placeholder"
            maxlength="30"
          />
        </view>
        <view class="ac-share-field ac-share-field--half">
          <text class="ac-share-field__label">地点（可选）</text>
          <input
            v-model="shareModal.location"
            class="ac-share-input"
            :class="{ 'ac-share-input--dark': isDarkMode }"
            placeholder="如：成都、杭州..."
            placeholder-class="ac-share-placeholder"
            maxlength="30"
          />
        </view>
      </view>

      <!-- 类型选择 -->
      <view class="ac-share-type-row">
        <view
          class="ac-share-type-btn"
          :class="{ 'ac-share-type-btn--active': shareModal.type === '游记', 'ac-share-type-btn--dark': isDarkMode }"
          @click="shareModal.type = '游记'"
        >
          <text>📖 游记</text>
        </view>
        <view
          class="ac-share-type-btn"
          :class="{ 'ac-share-type-btn--active': shareModal.type === '攻略', 'ac-share-type-btn--dark': isDarkMode }"
          @click="shareModal.type = '攻略'"
        >
          <text>🗺 攻略</text>
        </view>
      </view>

      <!-- 发布按钮 -->
      <view
        class="ac-share-submit"
        :class="{ 'ac-share-submit--disabled': shareModal.submitting }"
        @click="confirmShare"
      >
        <text v-if="shareModal.submitting">发布中...</text>
        <text v-else>发布到游记区 →</text>
      </view>
    </view>

    <view v-if="shareSuccessModal.show" class="ac-share-success-overlay" @click.self="shareSuccessModal.show = false"></view>
    <view class="ac-share-success" :class="{ 'ac-share-success--show': shareSuccessModal.show, 'ac-share-success--dark': isDarkMode }">
      <view class="ac-share-success__glow"></view>
      <view class="ac-share-success__icon-wrap">
        <view class="ac-share-success__icon-core"></view>
        <view class="ac-share-success__icon-ring ac-share-success__icon-ring--one"></view>
        <view class="ac-share-success__icon-ring ac-share-success__icon-ring--two"></view>
      </view>
      <text class="ac-share-success__title">已发布到游记区</text>
      <text class="ac-share-success__desc">你的 AI 游记已经生成完成，现在可以去专区浏览，也可以去我的发布查看详情。</text>
      <view class="ac-share-success__actions">
        <view class="ac-share-success__btn ac-share-success__btn--primary" @click="goTravelPublishZone">
          <text>去游记专区</text>
        </view>
        <view class="ac-share-success__btn ac-share-success__btn--ghost" @click="goMyPublishTravelList">
          <text>去我的发布</text>
        </view>
      </view>
      <view class="ac-share-success__close" @click="shareSuccessModal.show = false">
        <text>稍后查看</text>
      </view>
    </view>

    <!-- 工具菜单面板 -->
    <view v-if="showToolMenu" class="ac-tool-menu" :class="{ 'ac-tool-menu--dark': isDarkMode }">
      <!-- 上传图片 -->
      <view class="ac-tool-item" @click="onToolUploadImage">
        <view class="ac-tool-item__icon ac-tool-item__icon--blue">
          <text>🖼</text>
        </view>
        <view class="ac-tool-item__info">
          <text class="ac-tool-item__label">上传图片</text>
          <text class="ac-tool-item__desc">发送图片让AI分析景点/菜品</text>
        </view>
        <view v-if="pendingImages.length" class="ac-tool-item__badge">{{ pendingImages.length }}</view>
      </view>
      <!-- 上传文件 -->
      <view class="ac-tool-item" @click="onUploadFile">
        <view class="ac-tool-item__icon ac-tool-item__icon--green">
          <text>📄</text>
        </view>
        <view class="ac-tool-item__info">
          <text class="ac-tool-item__label">上传文件</text>
          <text class="ac-tool-item__desc">PDF / Word 行程文件解析</text>
        </view>
        <view class="ac-tool-item__soon">即将上线</view>
      </view>
      <!-- 深度推演 -->
      <view class="ac-tool-item" @click="onToggleDeepThink">
        <view class="ac-tool-item__icon ac-tool-item__icon--purple">
          <text>🧠</text>
        </view>
        <view class="ac-tool-item__info">
          <text class="ac-tool-item__label">深度推演</text>
          <text class="ac-tool-item__desc">多维拆解，复杂行程首选</text>
        </view>
        <view class="ac-tool-item__toggle" :class="{ 'ac-tool-item__toggle--on': deepThinkMode }">
          <view class="ac-tool-item__toggle-dot"></view>
        </view>
      </view>
      <!-- 语音输入 -->
      <view class="ac-tool-item"
        @touchstart.prevent="onToolStartVoice"
        @touchend.prevent="onToolStopVoice"
        @touchcancel.prevent="cancelVoice"
      >
        <view class="ac-tool-item__icon" :class="voiceRecording ? 'ac-tool-item__icon--red' : 'ac-tool-item__icon--orange'">
          <text>{{ voiceRecording ? '🔴' : '🎙' }}</text>
        </view>
        <view class="ac-tool-item__info">
          <text class="ac-tool-item__label">{{ voiceRecording ? '松手结束' : '语音输入' }}</text>
          <text class="ac-tool-item__desc">{{ voiceRecording ? '录音中，松手即转文字...' : '长按说话，松手自动识别' }}</text>
        </view>
      </view>
      <!-- 多人协作 -->
      <view class="ac-tool-item" @click="onOpenCollabPanel">
        <view class="ac-tool-item__icon ac-tool-item__icon--violet">
          <text>👥</text>
        </view>
        <view class="ac-tool-item__info">
          <text class="ac-tool-item__label">多人协作规划</text>
          <text class="ac-tool-item__desc">进入独立房间，大家一起问 AI</text>
        </view>
        <view class="ac-tool-item__arrow">›</view>
      </view>
    </view>

    <!-- ===== 多人协作面板 ===== -->
    <view v-if="collabPanel.show" class="ac-collab-overlay" @click.self="collabPanel.show = false"></view>
    <view class="ac-collab-panel" :class="{ 'ac-collab-panel--show': collabPanel.show, 'ac-collab-panel--dark': isDarkMode }">
      <view class="ac-collab-panel__handle"></view>
      <view class="ac-collab-panel__header">
        <text class="ac-collab-panel__title">👥 多人协作规划</text>
        <view class="ac-collab-panel__close" @click="collabPanel.show = false">
          <uni-icons type="closeempty" size="18" :color="isDarkMode ? '#8e8ea0' : '#9ca3af'"></uni-icons>
        </view>
      </view>
      <text class="ac-collab-panel__desc">邀请好友加入同一协作房间，共同向 AI 表达偏好，由房主一键生成最优行程。</text>

      <!-- Tab 切换 -->
      <view class="ac-collab-tabs">
        <view
          class="ac-collab-tab"
          :class="{ 'ac-collab-tab--active': collabPanel.tab === 'create', 'ac-collab-tab--dark': isDarkMode }"
          @click="collabPanel.tab = 'create'"
        ><text>✨ 创建房间</text></view>
        <view
          class="ac-collab-tab"
          :class="{ 'ac-collab-tab--active': collabPanel.tab === 'join', 'ac-collab-tab--dark': isDarkMode }"
          @click="collabPanel.tab = 'join'"
        ><text>🔑 加入房间</text></view>
      </view>

      <!-- 创建房间 -->
      <view v-if="collabPanel.tab === 'create'" class="ac-collab-form">
        <view class="ac-collab-field">
          <text class="ac-collab-field__label">房间名称</text>
          <input
            v-model="collabPanel.createTitle"
            class="ac-collab-input"
            :class="{ 'ac-collab-input--dark': isDarkMode }"
            placeholder="如：云南自驾游、日本亲子游..."
            placeholder-class="ac-share-placeholder"
            maxlength="30"
          />
        </view>
        <view class="ac-collab-info-row">
          <view class="ac-collab-info-item">
            <text class="ac-collab-info-item__icon">⏱</text>
            <text class="ac-collab-info-item__text">房间有效期 24 小时</text>
          </view>
          <view class="ac-collab-info-item">
            <text class="ac-collab-info-item__icon">🔢</text>
            <text class="ac-collab-info-item__text">自动生成 6 位邀请码</text>
          </view>
          <view class="ac-collab-info-item">
            <text class="ac-collab-info-item__icon">🤖</text>
            <text class="ac-collab-info-item__text">房主可触发 AI 综合生成</text>
          </view>
        </view>
        <view
          class="ac-collab-submit ac-collab-submit--create"
          :class="{ 'ac-collab-submit--disabled': collabPanel.loading }"
          @click="onCreateCollab"
        >
          <text v-if="collabPanel.loading">创建中...</text>
          <text v-else>创建协作房间 →</text>
        </view>
      </view>

      <!-- 加入房间 -->
      <view v-if="collabPanel.tab === 'join'" class="ac-collab-form">
        <view class="ac-collab-field">
          <text class="ac-collab-field__label">输入邀请码</text>
          <input
            v-model="collabPanel.joinCode"
            class="ac-collab-input ac-collab-input--code"
            :class="{ 'ac-collab-input--dark': isDarkMode }"
            placeholder="输入 6 位邀请码"
            placeholder-class="ac-share-placeholder"
            maxlength="6"
            :style="{ letterSpacing: '10rpx', textAlign: 'center', fontSize: '40rpx', fontWeight: '700' }"
          />
        </view>
        <view
          class="ac-collab-submit ac-collab-submit--join"
          :class="{ 'ac-collab-submit--disabled': collabPanel.loading }"
          @click="onJoinCollabByCode"
        >
          <text v-if="collabPanel.loading">加入中...</text>
          <text v-else>进入协作房间 →</text>
        </view>
      </view>
    </view>

  </view>
</template>

<script>
import { aiService } from '../services/aiService.js';
import { agentService } from '../../services/agentService.js';
import { agentActionService } from '../../services/agentActionService.js';
import RecorderManager from '../lib/RecorderManager.js';

// 默认占位卡片数据（当真实接口返回数据时会被替换）
const FALLBACK_CARDS = {
  beach: [
    { name: '三亚亚龙湾', typeLabel: '海滩', type: 'spot', image: 'https://img1.baidu.com/it/u=2088174616,3635390284&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', desc: '国家级旅游度假区，水清沙白', rating: 4.8, price: '免费', id: null },
    { name: '鼓浪屿', typeLabel: '岛屿', type: 'spot', image: 'https://img0.baidu.com/it/u=2503607256,3726476996&fm=253&fmt=auto&app=138&f=JPEG?w=889&h=500', desc: '世界文化遗产，钢琴之岛', rating: 4.7, price: '¥60/人', id: null },
    { name: '普陀山', typeLabel: '景区', type: 'spot', image: 'https://img2.baidu.com/it/u=3337975473,3893768897&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', desc: '中国四大佛教名山之一', rating: 4.6, price: '¥160/人', id: null }
  ],
  hotel: [
    { name: '三亚万豪度假酒店', typeLabel: '五星', type: 'hotel', image: 'https://img2.baidu.com/it/u=1098898581,2945820820&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', desc: '直面亚龙湾海滩，无边泳池', rating: 4.9, price: '¥1280起/晚', id: null },
    { name: '厦门悦华酒店', typeLabel: '五星', type: 'hotel', image: 'https://img0.baidu.com/it/u=3695843776,1124543489&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', desc: '坐拥筼筐湖，城市度假胜地', rating: 4.7, price: '¥688起/晚', id: null }
  ],
  food: [
    { name: '老北京炸酱面', typeLabel: '地方特色', type: 'food', image: 'https://img0.baidu.com/it/u=574209561,4003702069&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', desc: '正宗北京传统面食，浓郁酱香', rating: 4.8, price: '¥35/人', id: null },
    { name: '成都担担面', typeLabel: '小吃美食', type: 'food', image: 'https://img1.baidu.com/it/u=1870131071,2527826971&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', desc: '麻辣鲜香，成都街头经典', rating: 4.7, price: '¥28/人', id: null },
    { name: '西湖醋鱼', typeLabel: '地方特色', type: 'food', image: 'https://img2.baidu.com/it/u=3825547521,1140552824&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', desc: '杭州名菜，酸甜适口', rating: 4.6, price: '¥78/人', id: null },
    { name: '广州早茶', typeLabel: '甜品饮品', type: 'food', image: 'https://img2.baidu.com/it/u=3370155684,3186785090&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500', desc: '叹茶食点心，地道粤式早茶', rating: 4.9, price: '¥60/人', id: null }
  ]
};

export default {
  data() {
    return {
      userId: '',
      userAvatar: '/static/images/avatar-user.png',
      sessionId: null,
      messages: [],
      inputText: '',
      inputFocused: false,
      isLoading: false,
      stopFlag: false,
      // 滚动锚点
      scrollAnchor: '',
      // 用户是否正在手动上滑查看历史（若是，停止自动追底）
      userScrolling: false,
      _userScrollTimer: null,
      showScrollBtn: false,
      safeBottom: 20,
      showItineraryBtn: false,
      optionLocked: false,
      chatContext: {
        userProfile: null  // 用户旅行偏好画像，onLoad 时静默拉取
      },
      // 当前位置信息（静默获取，失败不阻塞）
      currentCity: '',
      currentLocation: null,
      locating: false,     // 正在定位中
      quickList: [],   // 占位，实际由 computed.quickListComp 驱动
      // 快捷指令
      showQuickPanel: true,
      quickCommands: [],  // 占位，实际由 computed.quickCommandsComp 驱动
      // 语音
      voiceRecording: false,
      voiceCountdown: 0,
      _voiceTimer: null,
      _recorder: null,
      // 图片预选
      pendingImages: [],
      // 行程生成弹窗
      showItineraryModal: false,
      generatingItinerary: false,
      // ===== 新增功能 =====
      // 主题模式
      isDarkMode: false,
      // 历史记录
      showHistoryPanel: false,
      sessions: [],
      loadingHistory: false,
      // 消息编辑
      editingMsgId: null,
      editContent: '',
      // 打字效果
      typingTimer: null,
      typingSpeed: 30,
      // 输入历史
      inputHistory: [],
      historyIndex: -1,
      // 周边服务卡片防重复缓存
      _lastServiceCardKey: null,
      _lastServiceCardTime: 0,
      // 预算上下文缓存（意图识别后存入，打字完成后消费）
      _budgetCtx: null,
      // ===== 工具菜单 =====
      showToolMenu: false,       // + 工具面板展开状态
            // 分享到游记弹窗状态
            shareModal: {
              show: false,
              title: '',
              content: '',
              tag: 'AI旅行,攻略',
              location: '',
              type: '游记',       // '游记' | '攻略'
              submitting: false
            },
      shareSuccessModal: {
        show: false
      },
      deepThinkMode: false,      // 深度思考模式开关
      useAgent: true,            // Agent 模式开关（function calling），false 时回退到旧的拼 prompt 路径
            // ===== 多人协作面板 =====
            collabPanel: {
              show: false,
              tab: 'create',          // 'create' | 'join'
              createTitle: '',        // 创建时的房间名
              joinCode: '',           // 加入时输入的邀请码
              loading: false
            },
    };
  },

  onLoad(opts) {
    this.getUserId();
    this.getSafeBottom();
    this.loadTheme();
    this.loadSessions();
    // 静默拉取用户偏好画像（不阻塞页面加载）
    this._loadUserProfile();
    // 静默获取当前地理位置（不阻塞）
    this._loadCurrentLocation();
    const q = opts.q ? decodeURIComponent(opts.q) : '';
    if (q) {
      this.$nextTick(() => this.sendMsg(q));
    }
  },

  onUnload() {
    // 清理定时器
    if (this.typingTimer) {
      clearInterval(this.typingTimer);
      this.typingTimer = null;
    }
  },

  onShow() {
    // 页面显示时绑定键盘事件（H5环境）
    // #ifdef H5
    document.addEventListener('keydown', this.onKeyDown);
    // #endif
  },

  onHide() {
    // #ifdef H5
    document.removeEventListener('keydown', this.onKeyDown);
    // #endif
  },

  computed: {
    // 热门问题：根据当前城市动态生成
    quickListComp() {
      const city = this.currentCity;
      const nearby = city ? city : '附近';
      const around = city ? (city + '周边') : '周边';
      return [
        { emoji: '📍', title: '附近景点', text: `推荐${nearby}有哪些热门景点值得去` },
        { emoji: '🗺️', title: '三天行程', text: `帮我规划${nearby}三天两夜的旅行行程` },
        { emoji: '🌟', title: '周末短途', text: `${around}有什么适合周末的短途旅游` },
        { emoji: '🍜', title: '特色美食', text: `推荐${nearby}最值得打卡的特色美食` }
      ];
    },
    // 快捷指令：根据当前城市动态生成
    quickCommandsComp() {
      const city = this.currentCity;
      const loc = city ? city : '当地';
      return [
        { icon: 'map',      label: '景点推荐', prompt: `推荐${loc}热门景点` },
        { icon: 'shop',     label: '美食攻略', prompt: `推荐${loc}特色美食` },
        { icon: 'hotel',    label: '酒店查询', prompt: `推荐${loc}性价比高的酒店` },
        { icon: 'calendar', label: '行程规划', prompt: `帮我规划${loc}三天行程` },
        { icon: 'wallet',   label: '预算估算', prompt: `估算去${loc}旅行的预算` },
        { icon: 'fire',     label: '热门打卡', prompt: `${loc}最火的网红打卡地` }
      ];
    }
  },

  methods: {
    getAuthHeaders(contentType = 'application/json') {
      const token = uni.getStorageSync('token') || '';
      const header = { token };
      if (contentType) {
        header['Content-Type'] = contentType;
      }
      return header;
    },

    getUserId() {
      try {
        const id = uni.getStorageSync('userId');
        this.userId = id ? String(id).trim() : '';
        const av = uni.getStorageSync('userAvatar');
        if (av) this.userAvatar = av;
      } catch (e) { this.userId = ''; }
    },

    // 静默拉取用户偏好画像，失败不影响正常聊天
    async _loadUserProfile() {
      try {
        const userId = uni.getStorageSync('userId');
        if (!userId) return;
        const [, res] = await uni.request({
          url: 'http://127.0.0.1:8082/user/preference/' + userId,
          method: 'GET'
        });
        if (res.statusCode === 200 && res.data && res.data.code === 1 && res.data.data) {
          this.chatContext.userProfile = res.data.data;
          // 若用户有历史旅行记录，展示个性化欢迎语
          const profile = res.data.data;
          if (profile.lastTripCity && this.messages.length === 0) {
            this.$nextTick(() => {
              this.addMsg({
                role: 'ai',
                type: 'text',
                content: `欢迎回来！您上次去了${profile.lastTripCity}，这次想去哪里探索？`,
                loading: false
              });
            });
          }
        }
      } catch (e) {
        // 静默失败
      }
    },

    // 静默获取当前地理位置，通过逆地理编码将坐标转为城市名称
    _loadCurrentLocation() {
      if (this.locating) return;
      this.locating = true;
      this.currentCity = '';
      // #ifdef H5
      // H5环境用浏览器定位API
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
      // 小程序中需要用户授权位置权限
      uni.authorize({
        scope: 'scope.userLocation',
        success: () => {
          uni.getLocation({
            type: 'gcj02',
            success: (res) => {
              this.currentLocation = { lat: res.latitude, lng: res.longitude };
              // 调用腾讯地图逆地理编码 API 获取城市名
              this._reverseGeocode(res.latitude, res.longitude);
            },
            fail: () => { this.locating = false; /* 静默失败 */ }
          });
        },
        fail: () => { this.locating = false; /* 用户拒绝授权，静默失败 */ }
      });
      // #endif
    },
    
    // 调用腾讯地图逆地理编码获取城市名
    _reverseGeocode(lat, lng) {
      const key = 'Y4UBZ-LCECM-2PK6P-6ECDH-QMWUH-JCFAK';
      uni.request({
        url: 'https://apis.map.qq.com/ws/geocoder/v1/',
        data: { location: lat + ',' + lng, key: key, output: 'json' },
        success: (res) => {
          try {
            const result = res.data && res.data.result;
            if (result && result.address_component) {
              const comp = result.address_component;
              // 取市级名称，如"北京市"去掉"市"后缀
              const city = (comp.city || comp.province || '').replace(/市$/, '');
              this.currentCity = city;
            }
          } catch (e) { /* 静默失败 */ }
          this.locating = false;
        },
        fail: () => { this.locating = false; /* 静默失败 */ }
      });
    },

    getSafeBottom() {
      try {
        const info = uni.getSystemInfoSync();
        this.safeBottom = info.safeAreaInsets ? info.safeAreaInsets.bottom : 0;
      } catch (e) { this.safeBottom = 0; }
    },

    // ===== 主题管理 =====
    loadTheme() {
      try {
        const theme = uni.getStorageSync('aiChatTheme');
        if (theme === 'dark') {
          this.isDarkMode = true;
        } else if (theme === 'auto') {
          // 跟随系统
          const info = uni.getSystemInfoSync();
          this.isDarkMode = info.theme === 'dark';
        }
      } catch (e) {}
    },
    toggleTheme() {
      this.isDarkMode = !this.isDarkMode;
      try {
        uni.setStorageSync('aiChatTheme', this.isDarkMode ? 'dark' : 'light');
      } catch (e) {}
    },

    // ===== 历史记录管理 =====
    async loadSessions() {
      if (!this.userId) return;
      this.loadingHistory = true;
      try {
        const res = await aiService.getSessions(this.userId);
        if (res.success && res.data) {
          this.sessions = Array.isArray(res.data) ? res.data : (res.data.list || []);
        }
      } catch (e) {
        console.error('加载会话列表失败:', e);
      } finally {
        this.loadingHistory = false;
      }
    },
    toggleHistoryPanel() {
      this.showHistoryPanel = !this.showHistoryPanel;
      if (this.showHistoryPanel) {
        this.loadSessions();
      }
    },
    async loadSession(session) {
      if (session.id === this.sessionId) {
        this.showHistoryPanel = false;
        return;
      }
      this.sessionId = session.id;
      this.messages = [];
      this.showHistoryPanel = false;
      this.showItineraryBtn = false;
      this.showQuickPanel = false;
      // 加载历史消息
      try {
        uni.showLoading({ title: '加载中...' });
        const res = await aiService.getRecords(session.id);
        if (res.success && res.data) {
          const records = Array.isArray(res.data) ? res.data : (res.data.list || []);
          this.messages = records.map(r => ({
            id: r.id || Date.now().toString(36) + Math.random().toString(36).slice(2),
            role: r.role === 'user' ? 'user' : 'ai',
            type: 'text',
            content: r.content,
            loading: false
          }));
          this.$nextTick(() => this.scrollToBottom());
        }
      } catch (e) {
        uni.showToast({ title: '加载失败', icon: 'none' });
      } finally {
        uni.hideLoading();
      }
    },
    async createNewSession() {
      this.sessionId = null;
      this.messages = [];
      this.showHistoryPanel = false;
      this.showItineraryBtn = false;
      this.showQuickPanel = true;
      this.chatContext = {};
      uni.showToast({ title: '已创建新对话', icon: 'none' });
    },
    onSessionLongPress(session) {
      const items = ['重命名', '删除'];
      uni.showActionSheet({
        itemList: items,
        success: async ({ tapIndex }) => {
          if (tapIndex === 0) {
            // 重命名
            uni.showModal({
              title: '重命名会话',
              editable: true,
              placeholderText: '请输入新名称',
              success: async (res) => {
                if (res.confirm && res.content) {
                  try {
                    await aiService.renameSession({ sessionId: session.id, userId: this.userId, title: res.content });
                    session.title = res.content;
                    uni.showToast({ title: '已重命名', icon: 'success' });
                  } catch (e) {
                    uni.showToast({ title: '重命名失败', icon: 'none' });
                  }
                }
              }
            });
          } else if (tapIndex === 1) {
            // 删除
            uni.showModal({
              title: '确认删除',
              content: '删除后无法恢复，确定删除该会话？',
              success: async (res) => {
                if (res.confirm) {
                  try {
                    await aiService.deleteSession({ sessionId: session.id, userId: this.userId });
                    this.sessions = this.sessions.filter(s => s.id !== session.id);
                    if (this.sessionId === session.id) {
                      this.createNewSession();
                    }
                    uni.showToast({ title: '已删除', icon: 'success' });
                  } catch (e) {
                    uni.showToast({ title: '删除失败', icon: 'none' });
                  }
                }
              }
            });
          }
        }
      });
    },
    formatSessionTime(time) {
      if (!time) return '';
      const t = new Date(time);
      const now = new Date();
      const diff = now - t;
      const days = Math.floor(diff / (1000 * 60 * 60 * 24));
      if (days === 0) {
        return `${t.getHours().toString().padStart(2, '0')}:${t.getMinutes().toString().padStart(2, '0')}`;
      } else if (days === 1) {
        return '昨天';
      } else if (days < 7) {
        return `${days}天前`;
      } else {
        return `${t.getMonth() + 1}/${t.getDate()}`;
      }
    },

    goBack() { uni.navigateBack(); },

    // 切换思考过程展开/折叠
    toggleThinking(msg) {
      msg.thinkingExpanded = !msg.thinkingExpanded;
    },
    goItinerary(summary = '') {
      // 行程预填：将对话中提取的信息传递到行程页
      const ctx = this.chatContext || {};
      const params = new URLSearchParams();
      if (ctx.destination) params.set('dest', ctx.destination);
      if (ctx.days) params.set('days', ctx.days);
      if (ctx.theme) params.set('theme', ctx.theme);
      if (ctx.hotelPref) params.set('hotelPref', ctx.hotelPref);
      const summaryText = (summary || ctx.lastMsg || '').slice(0, 500);
      if (summaryText) params.set('summary', summaryText);
      const query = params.toString();
      uni.navigateTo({ url: '/homePages/itinerary/itinerary' + (query ? '?' + query : '') });
    },

    // 渲染 Markdown 文本
    renderText(text) {
      if (!text) return '';
      return text
        .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/`([^`]+)`/g, '<code style="background:#f0f0f0;padding:2px 5px;border-radius:4px;font-size:.88em">$1</code>')
        .replace(/^#{1,2} (.*$)/gm, '<strong style="display:block;font-size:1.05em;margin:8px 0 4px">$1</strong>')
        .replace(/^[-*] (.*)/gm, '<span style="display:block;padding-left:14px">• $1</span>')
        .replace(/\n/g, '<br>');
    },

    // 添加消息
    addMsg(data) {
      const id = Date.now().toString(36) + Math.random().toString(36).slice(2);
      const defaults = {
        id, role: 'user', type: 'text', content: '', loading: false, typing: false,
        thinkingExpanded: true, thinkingContent: '', thinkingStep: ''
      };
      const msg = { ...defaults, ...data };
      // AI 加载消息自动设置思考初始状态
      if (msg.loading && msg.role === 'ai') {
        if (!msg.thinkingStep) msg.thinkingStep = '分析需求中...';
        if (msg.thinkingExpanded === undefined) msg.thinkingExpanded = true;
      }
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
      if (this.typingTimer) {
        clearInterval(this.typingTimer);
      }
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

    // ===== 快捷指令 =====
    sendQuickCommand(cmd) {
      // 先将内容填入输入框让用户可见，再发送
      this.inputText = cmd.prompt;
      this.$nextTick(() => {
        this.sendMsg(cmd.prompt);
        this.inputText = '';
      });
    },

    // ===== 输入框事件 =====
    onInputFocus() {
      this.inputFocused = true;
    },
    onInputBlur() {
      this.inputFocused = false;
      this.historyIndex = -1;
    },
    onLineChange(e) {
      // 可以在这里处理行高变化
    },

    // ===== 消息编辑 =====
    onMsgLongPress(msg, idx) {
      if (!msg.content && msg.type !== 'image') return;
      const isUser = msg.role === 'user';
      const items = isUser
        ? ['编辑', '撤回', '重新发送', '复制']
        : ['复制', '重新生成', '分享到圈子', '生成行程'];

      uni.showActionSheet({
        itemList: items,
        success: ({ tapIndex }) => {
          if (isUser) {
            if (tapIndex === 0) this.startEdit(msg, idx); // 编辑
            else if (tapIndex === 1) this.recallMsg(idx); // 撤回
            else if (tapIndex === 2) this.resendMsg(idx); // 重新发送
            else if (tapIndex === 3) this.copyMsg(msg.content || ''); // 复制
          } else {
            if (tapIndex === 0) this.copyMsg(msg.content || ''); // 复制
            else if (tapIndex === 1) this.regenMsg(idx); // 重新生成
            else if (tapIndex === 2) this.shareToCircle(msg.content); // 分享
            else if (tapIndex === 3) this.generateItinerary(msg.content); // 生成行程
          }
        }
      });
    },
    startEdit(msg, idx) {
      this.editingMsgId = msg.id;
      this.editContent = msg.content || '';
    },
    cancelEdit() {
      this.editingMsgId = null;
      this.editContent = '';
    },
    saveEdit(idx) {
      const msg = this.messages[idx];
      if (msg && this.editContent.trim()) {
        msg.content = this.editContent.trim();
        uni.showToast({ title: '已修改', icon: 'success' });
      }
      this.cancelEdit();
    },
    recallMsg(idx) {
      uni.showModal({
        title: '确认撤回',
        content: '确定撤回这条消息？',
        success: (res) => {
          if (res.confirm) {
            this.messages.splice(idx, 1);
            uni.showToast({ title: '已撤回', icon: 'success' });
          }
        }
      });
    },
    resendMsg(idx) {
      const msg = this.messages[idx];
      if (msg && msg.content) {
        this.messages.splice(idx, 1);
        this.$nextTick(() => this.sendMsg(msg.content));
      }
    },
    shareToCircle(content) {
      if (!content) return;
      uni.navigateTo({ url: '/circlePages/create?summary=' + encodeURIComponent(content.slice(0, 300)) });
    },

    // 发送消息
    // 工具名转中文标签（展示给用户看 AI 调用了哪些工具）
    _toolLabel(name) {
      const map = {
        estimate_budget: '预算',
        search_attractions: '景点',
        search_local_spot: '小众地点',
        get_trip_context: '天气节假日',
        get_nearby_services: '周边服务',
        get_user_preference: '你的偏好',
        search_blog_rag: '真实游记'
      };
      return map[name] || name;
    },

    // Agent 路径：function calling，让模型自主调后端工具
    async _sendToAgent(content, aiId, updateThinking) {
      updateThinking('Agent 正在分析...', '正在调用工具获取真实数据...');
      try {
        const res = await aiService.agentChat({
          userId: this.userId,
          sessionId: this.sessionId,
          message: content
        });
        // 后端返回 R 类 {code, msg, data}
        if (res && res.code === 1 && res.data) {
          // 首次创建会话时同步 sessionId
          if (res.data.sessionId && !this.sessionId) {
            this.sessionId = res.data.sessionId;
          }
          // 展示工具调用过程
          const toolCalls = res.data.toolCalls;
          if (toolCalls && toolCalls.length) {
            const labels = [...new Set(toolCalls.map(t => this._toolLabel(t.tool)))];
            updateThinking('已查询', '调用了：' + labels.join('、'));
          }
          const reply = res.data.response || '（无回复）';
          // 检测回复中的业务动作意图（订票/订酒店/订美食/打车等），附加可点击动作
          const action = this._detectActionFromReply(reply);
          this.updateMsg(aiId, { content: reply, loading: false, thinkingStep: '', action: action || null });
        } else {
          this.updateMsg(aiId, { content: (res && res.msg) || 'AI 出错了，请稍后重试', loading: false, thinkingStep: '' });
        }
      } catch (e) {
        console.error('Agent 调用失败', e);
        this.updateMsg(aiId, { content: 'AI 出错了，请稍后重试', loading: false, thinkingStep: '' });
      } finally {
        this.isLoading = false;
      }
    },

    // 图片分析：上传本地图片拿 URL → 调后端视觉端点（智谱 glm-4.6v）真实分析
    async _sendWithImage(content, images, aiId, updateThinking) {
      try {
        updateThinking('上传图片...', '正在上传图片到服务器...');
        // 依次上传图片，拿到可访问 URL
        const imageUrls = [];
        for (const filePath of images) {
          try {
            const url = await agentService.uploadFile(filePath);
            if (url) imageUrls.push(url);
          } catch (e) {
            console.warn('图片上传失败，跳过', e);
          }
        }
        if (!imageUrls.length) {
          this.updateMsg(aiId, { content: '图片上传失败，请重试', loading: false, thinkingStep: '' });
          return;
        }

        updateThinking('识别图片内容...', '正在分析图片，提取关键视觉信息...');
        // 用第一张图片做景点/场景分析（多图时取首图）
        const res = await agentService.analyzeScenicImage({
          userId: this.userId,
          imageUrl: imageUrls[0],
          prompt: content || '请分析这张旅行图片的景点或场景，并给出相关旅行建议'
        });

        if (res && res.code === 1 && res.data && res.data.result) {
          this.updateMsg(aiId, { content: res.data.result, loading: false, thinkingStep: '' });
        } else {
          this.updateMsg(aiId, { content: (res && res.msg) || '图片分析失败，请重试', loading: false, thinkingStep: '' });
        }
      } catch (e) {
        console.error('图片分析失败', e);
        this.updateMsg(aiId, { content: '图片分析出错了，请稍后重试', loading: false, thinkingStep: '' });
      } finally {
        this.isLoading = false;
      }
    },

    // 检测 AI 回复中的业务动作意图，返回可执行的 action（配合 agentActionService）
    _detectActionFromReply(reply) {
      if (!reply) return null;
      const ACTION_INTENT_MAP = [
        { type: 'view_hotel',  label: '去订酒店', keywords: ['订酒店', '订房', '预订酒店', '订民宿', '帮你订住宿', '住宿'] },
        { type: 'view_food',   label: '去找美食', keywords: ['订餐', '订餐厅', '订美食', '帮你订', '推荐餐厅', '美食'] },
        { type: 'view_taxi',   label: '去叫车',   keywords: ['叫车', '打车', '网约车', '叫辆', '帮你叫'] },
        { type: 'view_route',  label: '去订路线', keywords: ['订路线', '订行程', '帮你规划路线', '路线'] },
        { type: 'view_wallet', label: '去钱包',   keywords: ['钱包', '余额', '充值', '积分'] },
        { type: 'view_order',  label: '查订单',   keywords: ['查订单', '订单', '我的订单', '订单状态'] }
      ];
      for (const item of ACTION_INTENT_MAP) {
        if (item.keywords.some(kw => reply.includes(kw))) {
          return { type: item.type, label: item.label };
        }
      }
      return null;
    },

    // 执行消息附加的业务动作（跳转引导），走 agentActionService 统一入口
    async executeMsgAction(action) {
      if (!action || !action.type) return;
      try {
        await agentActionService.execute(action);
      } catch (e) {
        console.warn('执行动作失败', e);
        uni.showToast({ title: '暂时无法跳转，请稍后重试', icon: 'none' });
      }
    },

    async sendMsg(text) {
      const content = (text || this.inputText).trim();
      const images = [...this.pendingImages];
      if (!content && !images.length || this.isLoading) return;
      if (!this.userId) return uni.showToast({ title: '请先登录', icon: 'none' });

      // 保存输入历史
      if (content && !this.inputHistory.includes(content)) {
        this.inputHistory.unshift(content);
        if (this.inputHistory.length > 20) this.inputHistory.pop();
      }

      this.inputText = '';
      this.pendingImages = [];
      this.showItineraryBtn = false;
      this.showQuickPanel = false;

      // 用户消息气泡
      if (images.length) {
        this.addMsg({ role: 'user', type: 'image', content, images });
      } else {
        this.addMsg({ role: 'user', type: 'text', content });
      }
      const aiId = this.addMsg({ role: 'ai', type: 'text', content: '', loading: true, thinkingStep: '分析需求中...' });
      this.isLoading = true;
      this.stopFlag = false;

      // 模拟思考步骤更新（渐进式，如 Gemini）
      const updateThinking = (step, content) => {
        const patch = {};
        if (step) patch.thinkingStep = step;
        if (content !== undefined) patch.thinkingContent = content;
        if (Object.keys(patch).length) this.updateMsg(aiId, patch);
      };

      // Agent 路径：无图片时走 function calling，让模型自主调工具
      if (this.useAgent && !images.length) {
        return this._sendToAgent(content, aiId, updateThinking);
      }

      try {
        let res;
        if (images.length) {
          updateThinking('识别图片内容...', '正在上传并分析图片，提取关键视觉信息...');
          await this._sendWithImage(content, images, aiId, updateThinking);
          return;
        } else {
          // 构建系统提示词：注入用户偏好画像 + 当前位置
          let systemPrompt = '你是一位很懂旅行、也很会沟通的中文旅行助手。回答时请像真人正常说话，不要模板腔，不要每句话都特别工整，也不要为了显得专业而堆很多空话。可以适当加入轻微的语气衔接，比如“其实”“如果你更在意”“顺手提醒你一句”这类自然表达，但别太多，保持松弛、顺口、可信。内容要准确，建议要具体，能落到真实地点、路线、价格区间、时间安排和避坑提醒上。除非用户明确要求，否则不要写成生硬公文，也不要过度分点；优先自然分段，让人读起来像一个靠谱的人在认真聊天。';
          // 深度思考模式：要求更详细、多维度推理
          if (this.deepThinkMode) {
            systemPrompt += '\n\n【深度推演模式已激活】可以答得更深入一些，但还是要像真人在解释，不要机械分条。请把问题拆开讲清楚，给出几种可选方案，顺带说明各自适合什么人，最后明确给出你更推荐的选择。';
          }
          // 注入当前城市/位置
          if (this.currentCity) {
            systemPrompt += '\n\n【用户实时位置】' + this.currentCity + '。涉及地点推荐时，优先围绕用户所在城市展开，适当延伸至周边区域。';
          } else if (this.currentLocation) {
            systemPrompt += '\n\n【用户坐标】纬度' + this.currentLocation.lat.toFixed(4) + '，经度' + this.currentLocation.lng.toFixed(4) + '，地点推荐可结合此坐标计算距离与方向。';
          }
          const profile = this.chatContext && this.chatContext.userProfile;
          if (profile && profile.aiSummary) {
            systemPrompt += '\n\n【用户画像】\n' + profile.aiSummary;
          }

          // 行程上下文注入：识别城市+日期则静默拉取天气/节假日，注入 systemPrompt
          const tripDetect = this._detectCityAndDate(content);
          if (tripDetect.city && tripDetect.date) {
            try {
              const tripCtx = await this._fetchTripContext(tripDetect.city, tripDetect.date, tripDetect.days || 3);
              if (tripCtx && tripCtx.aiContext) {
                systemPrompt += '\n\n【实时出行上下文】\n' + tripCtx.aiContext;
                // 缓存到 chatContext 供后续追加天气卡片
                this.chatContext = this.chatContext || {};
                this.chatContext.tripContext = tripCtx;
              }
            } catch (e) {
              // 静默失败，不影响正常聊天
            }
          }

          // 预算意图识别：识别到预算关键词时，静默拉取真实数据注入 AI 上下文
          const budgetIntent = this._detectBudgetIntent(content);
          if (budgetIntent.hit) {
            try {
              const bd = await this._fetchBudget(
                budgetIntent.city || tripDetect.city || this.currentCity || '',
                budgetIntent.days    || tripDetect.days    || 3,
                budgetIntent.persons || 2,
                'couple'
              );
              if (bd && bd.aiSummary) {
                systemPrompt += '\n\n【参考预算数据】\n' + bd.aiSummary;
                this.chatContext = this.chatContext || {};
                this.chatContext._budgetCtx = bd;
              }
            } catch (e) { /* 静默失败 */ }
          }

          // 小众地点意图识别：识别到私藏/小众等关键词时，查本地知识库注入 AI 上下文
          const localSpotIntent = this._detectLocalSpotIntent(content);
          if (localSpotIntent.hit) {
            try {
              const spotCity = localSpotIntent.city || tripDetect.city || this.currentCity || '';
              const spotData = await this._fetchLocalSpots(spotCity, content);
              if (spotData && spotData.aiContext) {
                systemPrompt += '\n\n【本平台本地达人私藏】\n' + spotData.aiContext;
                this.chatContext = this.chatContext || {};
                this.chatContext._localSpotCtx = spotData;
              }
            } catch (e) { /* 静默失败 */ }
          }

          // RAG 选路：包含攻略类关键词则走 rag-chat，否则走普通 chat
          if (this._shouldUseRag(content)) {
            const keyword = this._extractKeyword(content);
            updateThinking('检索平台真实攻略...', '正在搜索本平台相关游记和攻略，结合真实旅行经验为您解答...');
            res = await aiService.ragChat({
              userId: this.userId,
              sessionId: this.sessionId,
              message: content,
              keyword,
              systemPrompt
            });
          } else {
            updateThinking('AI 深度分析中...', '结合实时信息与旅行偏好进行多维度推演...');
            res = await aiService.chat({
              userId: this.userId,
              sessionId: this.sessionId,
              message: content,
              systemPrompt
            });
          }
        }
        if (this.stopFlag) {
          this.updateMsg(aiId, { content: '已中止本次生成', loading: false, typing: false, thinkingExpanded: false });
          return;
        }
        if (res.success) {
          updateThinking('整理回答中...', '正在组织语言，为您生成最优建议...');
          if (res.sessionId) this.sessionId = res.sessionId;
          const aiText = res.response || '';
          const lc = content.toLowerCase();
          const intent = res.intent || '';

          const isSpot = intent === 'spot_recommend' || (!intent && (lc.includes('海边') || lc.includes('景点') || lc.includes('推荐') || lc.includes('城市')));
          const isHotel = intent === 'hotel_recommend' || (!intent && !isSpot && (lc.includes('酒店') || lc.includes('住宿')));
          const isFood  = intent === 'food_recommend'  || (!intent && !isSpot && !isHotel && (lc.includes('美食') || lc.includes('餐厅') || lc.includes('吃') || lc.includes('小吃') || lc.includes('饭店') || lc.includes('特色菜')));

          this.updateMsg(aiId, { loading: false, thinkingExpanded: false });
          // 如果是 RAG 响应，缓存 sources 用于打字完成后展示
          const ragSources = res.sources && res.sources.length ? res.sources : null;
          this.typeWriter(aiText, aiId, () => {
            // 打字完成后添加卡片和选项
            if (isSpot) {
              this._fetchAndAppendCards('spot', content);
              this.$nextTick(() => {
                this.addMsg({
                  role: 'ai', type: 'options', loading: false,
                  content: '您想进一步了解哪个方向？',
                  options: [
                    { label: '📅 生成详细行程' },
                    { label: '🏨 推荐附近酒店' },
                    { label: '🗺️ 查看地图' },
                    { label: '💰 预算估算' }
                  ]
                });
              });
            } else if (isHotel) {
              this._fetchAndAppendCards('hotel', content);
            } else if (isFood) {
              this._fetchAndAppendCards('food', content);
            }
            // RAG 来源卡片：有 sources 则展示
            if (ragSources) {
              this.$nextTick(() => {
                this.addMsg({ role: 'ai', type: 'rag-sources', loading: false, content: '', sources: ragSources });
              });
            }
            // 天气卡片：有预警时追加橙色警告卡；有节假日高峰时追加提示卡
            const tripCtx = this.chatContext && this.chatContext.tripContext;
            if (tripCtx) {
              this.$nextTick(() => {
                const weather  = tripCtx.weather  || {};
                const holiday  = tripCtx.holiday  || {};
                if (weather.hasWarning && weather.warningText) {
                  this.addMsg({
                    role: 'ai', type: 'weather-card', loading: false, content: '',
                    level: 'warning',
                    title: '天气预警',
                    body:  weather.warningText,
                    tags:  ['注意安全', '出行谨慎']
                  });
                } else if (holiday.isPeakSeason && holiday.peakLevel >= 2) {
                  const tips = (holiday.tips || []).slice(0, 3);
                  this.addMsg({
                    role: 'ai', type: 'weather-card', loading: false, content: '',
                    level: 'peak',
                    title: (holiday.holidayNames || '节假日') + ' · 出行高峰',
                    body:  tips.join('；') || '景区人流较大，建议提前规划',
                    tags:  ['提前预约', '避峰出行']
                  });
                }
              });
            }
            // 提取 AI 回复中的景点名称，自动拉取并展示图片
            this._fetchSpotPhotos(aiText);
            // 周边服务意图识别：捕摄影师/代驾/酒店/美食等关键词
            const serviceTypes = this._detectServiceIntent(aiText);
            if (serviceTypes.length > 0) {
              const detectedCity = (this.chatContext && this.chatContext.detectedCity) || '';
              this._fetchNearbyServices(serviceTypes, detectedCity);
            }
            // 预算卡片：有预算上下文时追加 budget-card
            const budgetCtx = this.chatContext && this.chatContext._budgetCtx;
            if (budgetCtx) {
              this.$nextTick(() => {
                this.addMsg({ role: 'ai', type: 'budget-card', loading: false, content: '', budget: budgetCtx });
                this.chatContext._budgetCtx = null; // 消费后清空，避免重复追加
              });
            }
            // 本地小众地点卡片：有私藏上下文时追加 local-spot-card
            const localSpotCtx = this.chatContext && this.chatContext._localSpotCtx;
            if (localSpotCtx && localSpotCtx.items && localSpotCtx.items.length > 0) {
              this.$nextTick(() => {
                this.addMsg({ role: 'ai', type: 'local-spot-card', loading: false, content: '', spots: localSpotCtx.items });
                this.chatContext._localSpotCtx = null;
              });
            }
          });

          this._updateChatContext(content, aiText);
          // 触发行程提示
          if (!images.length) this.showItineraryBtn = true;
          // 刷新会话列表
          this.loadSessions();
        } else {
          this.updateMsg(aiId, { content: '生成失败：' + (res.error || '请稍后重试'), loading: false, thinkingExpanded: false });
        }
      } catch (e) {
        this.updateMsg(aiId, { content: '请求失败：' + (e.message || '请稍后重试'), loading: false, thinkingExpanded: false });
      } finally {
        this.isLoading = false;
        this.stopFlag = false;
        this.scrollToBottom();
      }
    },

    // 智能补充卡片
    async _fetchAndAppendCards(type, keyword) {
      try {
        let cards = [];
        if (type === 'hotel') {
          const { data } = await uni.$http.get('/hotel/list', {
            keyword: keyword.slice(0, 20),
            page: 1,
            pageSize: 3
          });
          if (data && data.code === 1 && data.data) {
            const list = Array.isArray(data.data) ? data.data : (data.data.list || []);
            cards = list.slice(0, 3).map(h => ({
              name: h.name || h.hotelName || '推荐酒店',
              typeLabel: `${h.star || h.hotelStar || 3} Star`,
              type: 'hotel',
              image: h.imageUrl || h.hotelImage || h.hotelImg || h.image || '/static/images/hotel-default.png',
              desc: h.address || h.hotelAddress || h.hotelDesc || h.desc || 'Open detail page to view hotel information',
              rating: h.score || h.rating || 4.5,
              price: h.price || h.minPrice ? `¥${h.price || h.minPrice}/晚` : '到店咨询',
              id: h.id || h.hotelId || null
            }));
          }
        } else if (type === 'food') {
          const city = this.currentCity || '';
          const kw = city || keyword.slice(0, 20);
          const { data } = await uni.$http.get('/food/getFoodByCategory', {
            category: '全部',
            keyword: kw
          });
          if (data && data.code === 1) {
            const list = Array.isArray(data.data) ? data.data : [];
            cards = list.slice(0, 4).map(f => ({
              name: f.name || '推荐餐厅',
              typeLabel: f.category || 'Restaurant',
              type: 'food',
              image: f.displayImage || f.image || '/static/images/food-default.png',
              desc: f.description || f.location || 'Open detail page to view restaurant information',
              rating: f.rating || 4.5,
              price: f.avgPrice || f.price ? `¥${f.avgPrice || f.price}/人` : '到店咨询',
              id: f.id || f.foodId || null
            }));
          }
        } else {
          const [, res] = await uni.request({ url: 'http://127.0.0.1:8082/destination/list', method: 'GET', data: { keyword: keyword.slice(0, 20), pageSize: 3 } });
          if (res.statusCode === 200 && res.data && res.data.data) {
            const list = res.data.data.list || res.data.data;
            cards = (Array.isArray(list) ? list.slice(0, 3) : []).map(d => ({
              name: d.destinationName || d.name, typeLabel: d.type || '景点', type: 'spot',
              image: d.destinationImg || d.image || 'https://img1.baidu.com/it/u=2088174616,3635390284&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500',
              desc: d.destinationDesc || d.desc || '', rating: d.score || d.rating || 4.5,
              price: d.price || '待确认', id: d.destinationId || d.id || null
            }));
          }
        }
        if (!cards.length) cards = type === 'hotel' ? FALLBACK_CARDS.hotel : (type === 'food' ? FALLBACK_CARDS.food : FALLBACK_CARDS.beach);
        this.$nextTick(() => this.addMsg({ role: 'ai', type: 'cards', content: '', loading: false, cards, cardGroupType: type, keyword }));
      } catch (e) {
        const cards = type === 'hotel' ? FALLBACK_CARDS.hotel : (type === 'food' ? FALLBACK_CARDS.food : FALLBACK_CARDS.beach);
        this.$nextTick(() => this.addMsg({ role: 'ai', type: 'cards', content: '', loading: false, cards, cardGroupType: type, keyword }));
      }
    },
    // ===== 周边服务意图识别 =====
    _detectServiceIntent(aiText) {
      if (!aiText) return [];
      const SERVICE_INTENT_MAP = {
        photographer: ['摄影', '拍照', '跟拍', '旅拍', '拍写真', '摄影师', '大片'],
        driver:       ['代驾', '司机', '驾车', '开车', '接送'],
        taxi:         ['打车', '出租', '网约车', '叫车', '滴滴', '出行'],
        hotel:        ['住宿', '酒店', '民宿', '宾馆', '住哪', '订房'],
        food:         ['餐厅', '美食', '吃饭', '用餐', '饭店', '推荐吃']
      };
      const matched = [];
      for (const type in SERVICE_INTENT_MAP) {
        if (SERVICE_INTENT_MAP[type].some(kw => aiText.includes(kw))) {
          matched.push(type);
        }
      }
      return matched;
    },

    // ===== 拉取周边服务并追加卡片 =====
    async _fetchNearbyServices(types, city) {
      if (!types || !types.length) return;
      // 防重复：同一类型在最近15分钟内不重复推送
      const cacheKey = types.sort().join(',');
      const now = Date.now();
      if (this._lastServiceCardKey === cacheKey && (now - this._lastServiceCardTime) < 15 * 60 * 1000) return;
      this._lastServiceCardKey  = cacheKey;
      this._lastServiceCardTime = now;
      try {
        const typesStr = types.join(',');
        const url = 'http://127.0.0.1:8082/getRecommend/nearby-services'
          + '?types=' + encodeURIComponent(typesStr)
          + (city ? '&city=' + encodeURIComponent(city) : '')
          + '&limit=3';
        const [err, res] = await uni.request({ url, method: 'GET' });
        if (!err && res.data && res.data.code === 1) {
          const data = res.data.data;
          if (data && data.services && data.services.length > 0) {
            this.$nextTick(() => {
              this.addMsg({
                role: 'ai',
                type: 'service-card',
                loading: false,
                content: '',
                services: data.services
              });
            });
          }
        }
      } catch (e) {
        // 静默失败，不影响聊天
      }
    },

    // 提取 AI 回复中的地名/景点名，拉取图片展示
    async _fetchSpotPhotos(aiText) {
      if (!aiText) return;

      // ① **加粗** 和 【书名号】内的词
      const boldMatches = [...aiText.matchAll(/\*{1,2}([\u4e00-\u9fa5]{2,12})\*{1,2}/g)].map(m => m[1]);
      const bracketMatches = [...aiText.matchAll(/[《》【】「」（）]([\u4e00-\u9fa5]{2,12})[《》【】「」（）]/g)].map(m => m[1]);

      // ② 数字序号后紧跟的地名（如 "1. 九寨沟" / "① 黄山"）
      const numberedMatches = [...aiText.matchAll(/(?:^|\n)\s*(?:\d+[.、．]|[①②③④⑤⑥⑦⑧⑨⑩])\s*([\u4e00-\u9fa5]{2,12})/gm)].map(m => m[1]);

      // ③ 常见景点后缀词兜底提取
      const SPOT_SUFFIXES = ['山', '岛', '湖', '湾', '寺', '庙', '海', '滩', '林', '公园', '古镇', '古城', '古街',
        '景区', '景点', '峡谷', '瀑布', '草原', '沙漠', '冰川', '温泉', '故宫', '长城', '天池', '高原', '盆地',
        '丘陵', '地质', '梯田', '村落', '民宿', '民族村', '博物馆', '遗址', '石窟', '石林', '雪山', '海湾'];
      const suffixMatches = [];
      for (const suffix of SPOT_SUFFIXES) {
        const reg = new RegExp(`[\\u4e00-\\u9fa5]{1,6}${suffix}`, 'g');
        const m = aiText.match(reg) || [];
        suffixMatches.push(...m);
      }

      // 合并去重，最多取 6 个关键词
      const keywords = [...new Set([...boldMatches, ...bracketMatches, ...numberedMatches, ...suffixMatches])]
        .filter(w => w.length >= 2 && w.length <= 12)
        .slice(0, 6);

      if (!keywords.length) return;

      const spots = [];
      const seenIds = new Set();
      for (const kw of keywords) {
        try {
          const [, res] = await uni.request({
            url: `http://127.0.0.1:8082/attractions/getAttractionByName/${encodeURIComponent(kw)}`,
            method: 'GET'
          });
          if (res.statusCode === 200 && res.data && res.data.code === 1) {
            const list = Array.isArray(res.data.data) ? res.data.data : [];
            list.slice(0, 2).forEach(a => {
              if (a.image && !seenIds.has(a.id)) {
                seenIds.add(a.id);
                spots.push({
                  id: a.id,
                  name: a.name,
                  image: a.image.split(',')[0], // 多张图只取第一张
                  price: a.price,
                  province: a.province,
                  rate: a.rate,
                  address: a.address
                });
              }
            });
          }
        } catch (e) {}
        if (spots.length >= 6) break; // 最多展示6个
      }

      if (spots.length > 0) {
        this.$nextTick(() => {
          this.addMsg({ role: 'ai', type: 'spot-photos', loading: false, content: '', spots });
        });
      }
    },

    // 点击景点图片卡片跳转详情
    onSpotPhotoTap(spot) {
      if (spot.id) {
        uni.navigateTo({ url: '/searchPages/attractionInfo?attractionId=' + spot.id });
      } else {
        uni.showToast({ title: spot.name, icon: 'none' });
      }
    },

    // 点击 RAG 游记来源卡片，跳转博客详情页
    onRagSourceTap(src) {
      if (src.blogId) {
        uni.navigateTo({ url: '/circlePages/blogger?id=' + src.blogId });
      } else {
        uni.showToast({ title: src.title || '游记', icon: 'none' });
      }
    },

    // 判断是否应该使用 RAG 接口（消息包含攻略类关键词）
    _shouldUseRag(text) {
      if (!text) return false;
      const RAG_KEYWORDS = [
        '攻略', '注意事项', '推荐', '怎么玩', '好玩', '避坑',
        '经验', '游记', '心得', '实测', '债心推荐',
        '当地人', '包括什么', '吃什么', '玩什么', '彡什么',
        '有心', '那里有', '尝过', '去过', '旅游建议'
      ];
      return RAG_KEYWORDS.some(kw => text.includes(kw));
    },

    // 从用户消息中提取检索关键词（用于 RAG 检索）
    _extractKeyword(text) {
      if (!text) return '';
      // 去除常见虚词，提取实词
      const stopWords = new Set([
        '我', '你', '他', '她', '想', '去', '的', '了', '在', '有', '是', '不',
        '什么', '哪些', '怎么', '如何', '怎样', '请问', '能否',
        '推荐', '攻略', '游记', '心得', '注意事项'
      ]);
      // 将标点符号替换为空格，再按空格分割
      const words = text
        .replace(/[，。？！,?!\s]/g, ' ')
        .split(' ')
        .map(w => w.trim())
        .filter(w => w.length >= 2 && !stopWords.has(w));
      // 去重 + 取前 4 个单词，用逗号拼接
      return [...new Set(words)].slice(0, 4).join(',');
    },

    // 从用户消息中识别城市名 + 出行日期（方案③核心方法）
    _detectCityAndDate(text) {
      if (!text) return {};
      // --- 城市识别：常见热门城市 + 省会词典 ---
      const CITIES = [
        '北京','上海','广州','深圳','成都','杭州','西安','武汉','南京','重庆',
        '厦门','三亚','丽江','大理','桂林','青岛','苏州','长沙','天津','哈尔滨',
        '昆明','贵阳','南昌','福州','郑州','合肥','石家庄','太原','兰州','银川',
        '呼和浩特','乌鲁木齐','拉萨','西宁','海口','南宁','沈阳','长春','济南',
        '张家界','九寨沟','黄山','凤凰','阳朔','敦煌','稻城亚丁','色达','甘南',
        '泸沽湖','香格里拉','腾冲','瑞丽','西双版纳','漠河','北海','三清山'
      ];
      let city = null;
      for (const c of CITIES) {
        if (text.includes(c)) { city = c; break; }
      }

      // --- 日期识别：口语 → yyyy-MM-dd ---
      const now = new Date();
      const pad = n => String(n).padStart(2, '0');
      const fmt = d => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;

      let date = null;
      let days = 3;

      // 行程天数提取
      const daysMatch = text.match(/(\d+|[三四五六七八九十])\s*[天日夜]/);
      if (daysMatch) {
        const map = { '三':3,'四':4,'五':5,'六':6,'七':7,'八':8,'九':9,'十':10 };
        days = map[daysMatch[1]] || parseInt(daysMatch[1]) || 3;
      }

      // 固定节日
      const year = now.getFullYear();
      if (text.includes('五一'))   { date = `${year}-05-01`; days = days > 3 ? days : 5; }
      else if (text.includes('国庆')) { date = `${year}-10-01`; days = days > 3 ? days : 7; }
      else if (text.includes('春节')) { date = `${year + (now.getMonth() >= 10 ? 1 : 0)}-01-28`; days = days > 3 ? days : 7; }
      else if (text.includes('清明')) { date = `${year}-04-04`; days = days > 3 ? days : 3; }
      else if (text.includes('端午')) { date = `${year}-06-02`; days = days > 3 ? days : 3; }
      // 相对日期
      else if (text.includes('明天')) { const d = new Date(now); d.setDate(d.getDate() + 1); date = fmt(d); }
      else if (text.includes('后天')) { const d = new Date(now); d.setDate(d.getDate() + 2); date = fmt(d); }
      else if (text.includes('下周')) { const d = new Date(now); d.setDate(d.getDate() + 7); date = fmt(d); }
      else if (text.includes('下个月')) { const d = new Date(now); d.setMonth(d.getMonth() + 1); date = fmt(d); }
      // 精确日期 yyyy-MM-dd 或 M月D日
      else {
        const isoMatch = text.match(/(\d{4})[年-](\d{1,2})[月-](\d{1,2})[日]?/);
        if (isoMatch) {
          date = `${isoMatch[1]}-${pad(isoMatch[2])}-${pad(isoMatch[3])}`;
        } else {
          const mDMatch = text.match(/(\d{1,2})月(\d{1,2})[日号]?/);
          if (mDMatch) {
            date = `${year}-${pad(mDMatch[1])}-${pad(mDMatch[2])}`;
          }
        }
      }
      return { city, date, days };
    },

    // 静默拉取行程上下文（天气 + 节假日 + aiContext）
    async _fetchTripContext(city, startDate, days) {
      // 同一城市+日期在当前会话内只拉取一次
      const cacheKey = city + '_' + startDate;
      if (this.chatContext && this.chatContext._tripCacheKey === cacheKey) {
        return this.chatContext.tripContext;
      }
      const [, res] = await uni.request({
        url: 'http://127.0.0.1:8082/trip/context',
        method: 'GET',
        data: { city, startDate, days }
      });
      if (res.statusCode === 200 && res.data && res.data.code === 1) {
        const ctx = res.data.data;
        this.chatContext = this.chatContext || {};
        this.chatContext._tripCacheKey = cacheKey;
        return ctx;
      }
      return null;
    },

    // 更新对话上下文
    _updateChatContext(userMsg, aiReply) {
      const ctx = this.chatContext || {};
      const daysMatch = userMsg.match(/(三|四|五|六|七|八|[0-9]+)[天夜]/);
      if (daysMatch) ctx.days = { '三': 3, '四': 4, '五': 5, '六': 6, '七': 7, '八': 8 }[daysMatch[1]] || parseInt(daysMatch[1]) || 3;
      const destMatch = userMsg.match(/[北京上海广州成都辦州三亚厦门北海丽江九寨江贵州西安杨州天津张家界漓水空桠泳平山海南海口应大也雷州吉隆伦敦煌底天水丽江]/u);
      if (destMatch) ctx.destination = destMatch[0];
      if (userMsg.includes('酒店') || userMsg.includes('五星')) ctx.hotelPref = '五星酒店';
      if (userMsg.includes('海边') || userMsg.includes('海滩')) ctx.theme = '海边度假';
      if (userMsg.includes('美食')) ctx.theme = '美食打卡';
      ctx.lastMsg = aiReply.slice(0, 200);
      this.chatContext = ctx;
    },

    onSend() { this.sendMsg(); },
    onStop() {
      this.stopFlag = true;
      this.isLoading = false;
      uni.showToast({ title: '已停止', icon: 'none' });
    },

    /* ===== 加入协作房间 ===== */
    onJoinCollab() {
      // 保留旧入口兼容外部调用，改为跳转到独立协作房间页
      uni.navigateTo({
        url: '/homePages/itinerary/collab-home?tab=join'
      });
      this.showToolMenu = false;
    },

    // ===== 多人协作面板 =====
    onOpenCollabPanel() {
      if (!uni.getStorageSync('token')) {
        uni.$showMsg('请先登录才能使用协作功能~');
        return;
      }
      uni.navigateTo({
        url: '/homePages/itinerary/collab-home?tab=create'
      });
      this.showToolMenu = false;
    },

    /** 创建协作房间 */
    async onCreateCollab() {
      if (this.collabPanel.loading) return;
      const title = this.collabPanel.createTitle.trim() || 'AI 协作行程规划';
      const userId = uni.getStorageSync('userId');
      if (!userId) { uni.$showMsg('请先登录~'); return; }
      this.collabPanel.loading = true;
      try {
        const [err, res] = await uni.request({
          url: 'http://127.0.0.1:8082/itinerary/collab/create',
          method: 'POST',
          data: { creatorId: parseInt(userId), title },
          header: this.getAuthHeaders()
        });
        if (!err && res.data && res.data.code === 1) {
          const d = res.data.data;
          this.collabPanel.show = false;
          // 先弹窗展示邀请码，再跳转
          uni.showModal({
            title: '🎉 房间创建成功',
            content: `邀请码：${d.inviteCode}\n\n将邀请码分享给好友，好友在"多人协作"处输入即可加入！`,
            confirmText: '进入房间',
            cancelText: '复制邀请码',
            success: (e) => {
              if (e.confirm) {
                uni.navigateTo({
                  url: `/homePages/itinerary/itinerary-collab?roomId=${d.roomId}&inviteCode=${d.inviteCode}&title=${encodeURIComponent(title)}&isOwner=1`
                });
              } else {
                uni.setClipboardData({
                  data: d.inviteCode,
                  success: () => uni.showToast({ title: '邀请码已复制', icon: 'success' })
                });
              }
            }
          });
        } else {
          uni.$showMsg((res.data && res.data.msg) || '创建失败，请重试');
        }
      } catch (ex) {
        uni.$showMsg('网络异常，请重试');
      } finally {
        this.collabPanel.loading = false;
      }
    },

    /** 通过邀请码加入协作房间 */
    async onJoinCollabByCode() {
      if (this.collabPanel.loading) return;
      const code = (this.collabPanel.joinCode || '').trim().toUpperCase();
      if (!code || code.length !== 6) {
        uni.$showMsg('请输入正确的 6 位邀请码');
        return;
      }
      const userId = uni.getStorageSync('userId');
      if (!userId) { uni.$showMsg('请先登录~'); return; }
      this.collabPanel.loading = true;
      try {
        const [err, res] = await uni.request({
          url: `http://127.0.0.1:8082/itinerary/collab/join/${code}`,
          method: 'POST',
          data: { userId: parseInt(userId) },
          header: this.getAuthHeaders()
        });
        if (!err && res.data && res.data.code === 1) {
          const d = res.data.data;
          this.collabPanel.show = false;
          uni.navigateTo({
            url: `/homePages/itinerary/itinerary-collab?roomId=${d.roomId}&inviteCode=${code}&title=${encodeURIComponent(d.title || '协作行程规划')}`
          });
        } else {
          uni.$showMsg((res.data && res.data.msg) || '加入失败，邀请码可能已过期');
        }
      } catch (ex) {
        uni.$showMsg('加入失败，请重试');
      } finally {
        this.collabPanel.loading = false;
      }
    },

    /* ===== 本地小众地点 ===== */

    /** 检测用户消息是否包含小众/本地达人意图 */
    _detectLocalSpotIntent(text) {
      if (!text) return { hit: false };
      const LOCAL_KEYWORDS = ['小众', '不为人知', '本地人', '冷门', '私藏', '宝藏', '隐秘', '避开人群', '特别的地方', '不一样', '当地人推荐', '本地推荐', '当地人去', '没人知道'];
      const hit = LOCAL_KEYWORDS.some(kw => text.includes(kw));
      if (!hit) return { hit: false };
      // 复用城市识别
      const CITIES = [
        '北京','上海','广州','深圳','成都','杭州','西安','武汉','南京','重庆',
        '厦门','三亚','丽江','大理','桂林','青岛','苏州','长沙','天津','哈尔滨',
        '昆明','贵阳','福州','郑州','合肥','张家界','黄山'
      ];
      let city = null;
      for (const c of CITIES) { if (text.includes(c)) { city = c; break; } }
      return { hit: true, city };
    },

    /** 拉取本地小众地点数据 */
    async _fetchLocalSpots(city, keyword) {
      try {
        const params = { limit: 5 };
        if (city)    params.city    = city;
        if (keyword) params.keyword = keyword.slice(0, 30);
        const [err, res] = await uni.request({
          url: 'http://127.0.0.1:8082/local-spot/search',
          method: 'GET',
          data: params
        });
        if (!err && res.data && res.data.code === 1) {
          return res.data.data; // { total, items, aiContext }
        }
      } catch (e) { /* 静默 */ }
      return null;
    },

    /** 本地小众地点卡片点击 */
    onLocalSpotTap(spot) {
      if (!spot) return;
      if (spot.sourceBlogId) {
        uni.navigateTo({ url: `/circlePages/blogger?id=${spot.sourceBlogId}` });
      } else {
        uni.showToast({ title: spot.name + '\n' + (spot.address || ''), icon: 'none', duration: 3000 });
      }
    },

    /* ===== 预算智能拆解 ===== */

    /** 检测用户消息是否包含预算意图，并提取城市/天数/人数 */
    _detectBudgetIntent(text) {
      if (!text) return { hit: false };
      const BUDGET_KEYWORDS = ['预算', '花多少钱', '费用', '多少钱', '要花', '报价', '价格', '贵不贵', '便宜吗', '要多少', '大概多少', '开销'];
      const hit = BUDGET_KEYWORDS.some(kw => text.includes(kw));
      if (!hit) return { hit: false };

      // 复用城市识别
      const CITIES = [
        '北京','上海','广州','深圳','成都','杭州','西安','武汉','南京','重庆',
        '厦门','三亚','丽江','大理','桂林','青岛','苏州','长沙','天津','哈尔滨',
        '昆明','贵阳','福州','郑州','合肥','张家界','黄山','香格里拉','西双版纳'
      ];
      let city = null;
      for (const c of CITIES) { if (text.includes(c)) { city = c; break; } }

      // 天数
      let days = 3;
      const daysMatch = text.match(/(\d+)\s*[天日夜]/);
      if (daysMatch) days = parseInt(daysMatch[1]) || 3;

      // 人数
      let persons = 2;
      const personsMatch = text.match(/(\d+)\s*[人口]/);
      if (personsMatch) persons = parseInt(personsMatch[1]) || 2;

      return { hit: true, city, days, persons };
    },

    /** 调用后端 /budget/estimate 接口拉取预算数据 */
    async _fetchBudget(city, days, persons, theme) {
      try {
        const [err, res] = await uni.request({
          url: 'http://127.0.0.1:8082/budget/estimate',
          method: 'POST',
          data: { city: city || '', days: days || 3, persons: persons || 2, theme: theme || 'couple' },
          header: { 'Content-Type': 'application/json' }
        });
        if (!err && res.data && res.data.code === 1) {
          return res.data.data;
        }
      } catch (e) { /* 静默 */ }
      return null;
    },

    /** 预算卡片"调整重算"按钮 */
    onBudgetRecalc(msg, idx) {
      const budget = msg.budget || {};
      uni.showModal({
        title: '调整出行参数',
        content: `当前：${budget.days || 3}天 ${budget.persons || 2}人\n请输入新的天数和人数（格式：天数,人数）`,
        editable: true,
        placeholderText: `${budget.days || 3},${budget.persons || 2}`,
        success: async (e) => {
          if (!e.confirm || !e.content) return;
          const parts = e.content.trim().split(/[,，\s]+/);
          const newDays    = parseInt(parts[0]) || budget.days    || 3;
          const newPersons = parseInt(parts[1]) || budget.persons || 2;
          uni.showLoading({ title: '重新计算中...' });
          try {
            const bd = await this._fetchBudget(budget.city, newDays, newPersons, budget.theme || 'couple');
            if (bd) {
              // 原地刷新，不新增消息
              this.$set(this.messages[idx], 'budget', bd);
              this.scrollToBottom();
            }
          } finally {
            uni.hideLoading();
          }
        }
      });
    },

    /** 主题名称映射（模板中直接调用） */
    themeLabel(theme) {
      const map = { backpacker: '背包客', couple: '情侣/标准', family: '亲子家庭', luxury: '豪华' };
      return map[theme] || '标准';
    },

    /* ===== 周边服务卡片点击跳转 ===== */
    onServiceCardTap(item) {
      if (!item) return;
      const type = item.serviceType || item.type || '';
      const id   = item.id || item.sheyingshiId || item.driverId || item.hotelId || item.foodId;
      if (type === 'photographer' && id) {
        uni.navigateTo({ url: `/followshootpages/follow-shoot-booking?id=${id}` });
      } else if (type === 'hotel' && id) {
        uni.navigateTo({ url: `/hotelPages/hotel-detail?id=${id}` });
      } else if (type === 'food' && id) {
        uni.navigateTo({ url: `/foodPages/food-detail?id=${id}` });
      } else if ((type === 'driver' || type === 'taxi') && id) {
        uni.navigateTo({ url: `/taxiPages/taxi-order?driverId=${id}` });
      } else {
        uni.showToast({ title: '暂时无详情页，敬请期待', icon: 'none' });
      }
    },

    // 图片预览
    previewImg(current, urls) {
      uni.previewImage({ current, urls: urls || [current] });
    },

    // 上传图片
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

    // ===== 工具菜单方法 =====
    onToggleToolMenu() {
      this.showToolMenu = !this.showToolMenu;
    },

    // ===== 分享到游记 =====
    onShareToBlog(msg) {
      if (!uni.getStorageSync('token')) {
        this.promptLoginForShare();
        return;
      }
      // 从最近的用户消息中提取可能的城市/地点作为预填
      const lastUserMsg = [...this.messages].reverse().find(m => m.role === 'user');
      const locMatch = lastUserMsg ? (lastUserMsg.content || '').match(/[\u4e00-\u9fa5]{2,5}(?:市|省|景区|古镇|岛|山|湖|县)/) : null;
      const guessLoc = locMatch ? locMatch[0] : '';

      // 生成默认标题（取内容前20字）
      const rawContent = (msg.content || '').replace(/[#*`>]/g, '').trim();
      const defaultTitle = rawContent.substring(0, 20).replace(/\n/g, '') + (rawContent.length > 20 ? '...' : '');

      this.shareModal = {
        show: true,
        title: defaultTitle,
        content: rawContent,
        tag: 'AI旅行,攻略',
        location: guessLoc,
        type: '游记',
        submitting: false
      };
    },

    async confirmShare() {
      if (this.shareModal.submitting) return;
      if (!uni.getStorageSync('token')) {
        this.promptLoginForShare();
        return;
      }
      if (!this.shareModal.title.trim()) {
        uni.$showMsg('请输入游记标题~');
        return;
      }
      if (!this.shareModal.content.trim()) {
        uni.$showMsg('内容不能为空哦~');
        return;
      }
      this.shareModal.submitting = true;
      try {
        const { data } = await uni.$http.post('/blog/save', {
          title: this.shareModal.title.trim(),
          content: this.shareModal.content.trim(),
          images: '',
          location: this.shareModal.location.trim(),
          tag: this.shareModal.tag.trim(),
          musicUrl: '',
          type: this.shareModal.type
        });
        if (data.code === 1) {
          this.cachePublishedTrip(data.data || {
            title: this.shareModal.title.trim(),
            content: this.shareModal.content.trim(),
            location: this.shareModal.location.trim(),
            tag: this.shareModal.tag.trim(),
            type: this.shareModal.type,
            images: '',
            liked: 0
          });
          this.shareModal.show = false;
          uni.showToast({ title: '🎉 已发布到游记区！', icon: 'none', duration: 1800 });
          setTimeout(() => {
            this.shareSuccessModal.show = true;
          }, 350);
        } else if (this.isShareLoginError(data)) {
          this.promptLoginForShare();
        } else {
          uni.$showMsg(data.msg || '发布失败，请重试');
        }
      } catch (e) {
        if (this.isShareLoginError(e)) {
          this.promptLoginForShare();
        } else {
          uni.$showMsg('网络异常，请重试');
        }
      } finally {
        this.shareModal.submitting = false;
      }
    },

    promptLoginForShare() {
      this.shareModal.submitting = false;
      uni.removeStorageSync('token');
      uni.removeStorageSync('userId');
      uni.$showMsg('请返回登录');
      setTimeout(() => {
        uni.redirectTo({
          url: '/homePages/login/login'
        });
      }, 700);
    },

    isShareLoginError(res) {
      const msg = String((res && res.msg) || (res && res.data && res.data.msg) || '');
      return (res && res.statusCode === 401) ||
        msg.includes('请先登录') ||
        msg.includes('未登录') ||
        msg.includes('登录失效') ||
        msg.includes('服务器异常');
    },

    goTravelPublishZone() {
      this.shareSuccessModal.show = false;
      uni.navigateTo({
        url: '/activityPages/travelPages/travelPages'
      });
    },

    goMyPublishTravelList() {
      this.shareSuccessModal.show = false;
      uni.navigateTo({
        url: '/interestPages/publish?current=0'
      });
    },

    cachePublishedTrip(blog) {
      const storageKey = 'aiPublishedTrips';
      const userId = String(this.userId || uni.getStorageSync('userId') || '');
      const cached = uni.getStorageSync(storageKey);
      const list = Array.isArray(cached) ? cached : [];
      const normalized = {
        id: blog && blog.id ? blog.id : 'local-' + Date.now(),
        userId,
        title: blog && blog.title ? blog.title : this.shareModal.title.trim(),
        content: blog && blog.content ? blog.content : this.shareModal.content.trim(),
        location: blog && blog.location ? blog.location : this.shareModal.location.trim(),
        tag: blog && blog.tag ? blog.tag : this.shareModal.tag.trim(),
        type: blog && blog.type ? blog.type : this.shareModal.type,
        images: blog && blog.images ? blog.images : '',
        liked: blog && typeof blog.liked !== 'undefined' ? blog.liked : 0,
        createTime: blog && blog.createTime ? blog.createTime : new Date().toISOString(),
        username: this.username || '',
        avatar: this.userAvatar || '',
        source: 'ai'
      };
      const nextList = [normalized, ...list.filter(item => String(item.id) !== String(normalized.id))].slice(0, 50);
      uni.setStorageSync(storageKey, nextList);
    },

    onToolUploadImage() {
      this.showToolMenu = false;
      if (this.pendingImages.length >= 3) {
        uni.showToast({ title: '最多上传3张图片', icon: 'none' }); return;
      }
      uni.chooseImage({
        count: 3 - this.pendingImages.length,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.pendingImages = [...this.pendingImages, ...res.tempFilePaths].slice(0, 3);
          uni.showToast({ title: `已选 ${this.pendingImages.length} 张，输入问题后发送`, icon: 'none' });
        },
        fail: () => {}
      });
    },

    onUploadFile() {
      this.showToolMenu = false;
      uni.showModal({
        title: '功能开发中',
        content: '文件上传（PDF/Word行程单解析）即将上线，敬请期待！',
        showCancel: false,
        confirmText: '好的'
      });
    },

    onToggleDeepThink() {
      this.deepThinkMode = !this.deepThinkMode;
      this.showToolMenu = false;
      if (this.deepThinkMode) {
        uni.showToast({ title: '深度思考已开启', icon: 'success', duration: 1500 });
      } else {
        uni.showToast({ title: '深度思考已关闭', icon: 'none', duration: 1000 });
      }
    },

    onToolStartVoice() {
      // 不关闭面板，保持面板可见，复用 startVoice
      this.startVoice();
    },

    onToolStopVoice() {
      this.stopVoice();
      this.showToolMenu = false;
    },
    removePendingImage(idx) {
      this.pendingImages.splice(idx, 1);
    },

    // 语音录音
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
              uni.showToast({ title: '正在识别...', icon: 'none', duration: 1500 });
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
      // #ifdef MP-WEIXIN
      uni.uploadFile({
        url: 'http://127.0.0.1:8082/api/ai/voice2text',
        filePath,
        name: 'audio',
        success: (res) => {
          try {
            const data = JSON.parse(res.data);
            if (data.text) {
              this.inputText = data.text;
              uni.showToast({ title: '已转换为文字', icon: 'success' });
            } else {
              uni.showToast({ title: '未识别到内容，请重试', icon: 'none' });
            }
          } catch (e) {
            uni.showToast({ title: '识别失败，请手动输入', icon: 'none' });
          }
        },
        fail: () => {
          uni.showToast({ title: '语音识别服务不可用', icon: 'none' });
        }
      });
      // #endif
      // #ifndef MP-WEIXIN
      uni.showToast({ title: '当前环境暂不支持语音识别', icon: 'none' });
      // #endif
    },

    openSavedItinerary(itineraryId) {
      if (!itineraryId) return false;
      uni.navigateTo({
        url: '/homePages/Strategy/Strategy?itineraryId=' + itineraryId
      });
      return true;
    },

    _extractItineraryJson(rawText) {
      const text = String(rawText || '').trim();
      if (!text) return null;
      const candidates = [];
      const codeMatch = text.match(/```(?:json)?\s*([\s\S]*?)```/i);
      if (codeMatch && codeMatch[1]) {
        candidates.push(codeMatch[1].trim());
      }
      const jsonStart = text.indexOf('{');
      const jsonEnd = text.lastIndexOf('}');
      if (jsonStart !== -1 && jsonEnd > jsonStart) {
        candidates.push(text.slice(jsonStart, jsonEnd + 1));
      }
      candidates.push(text);

      for (let i = 0; i < candidates.length; i++) {
        try {
          return JSON.parse(candidates[i]);
        } catch (e) {}
      }
      return null;
    },

    _normalizeItineraryContent(rawText, fallbackDest, fallbackDays) {
      const parsed = this._extractItineraryJson(rawText);
      const text = String(rawText || '').trim();
      const daysList = parsed && Array.isArray(parsed.days_list) ? parsed.days_list : [];
      const destination = (parsed && (parsed.destination || parsed.dest || parsed.city)) || fallbackDest || '目的地';
      const parsedDays = parsed && (parsed.days || parsed.dayCount);
      const dayCount = Number(parsedDays || daysList.length || fallbackDays || 3);
      const title = (parsed && parsed.title) || `${destination}${dayCount}天AI行程`;

      if (!daysList.length) {
        return {
          title,
          destination,
          days: dayCount,
          content: text
        };
      }

      const lines = [];
      daysList.forEach((day, dayIndex) => {
        lines.push(day.title ? `第${dayIndex + 1}天 ${day.title}` : `第${dayIndex + 1}天`);
        if (day.date) lines.push(`日期：${day.date}`);

        const items = Array.isArray(day.items) ? day.items : [];
        items.forEach((item, itemIndex) => {
          const header = [];
          if (item.time) header.push(item.time);
          header.push(item.name || item.title || `行程${itemIndex + 1}`);
          if (item.type) header.push(`(${item.type})`);
          lines.push(header.join(' '));

          if (item.address) lines.push(`地点：${item.address}`);

          const details = [];
          if (item.desc) details.push(item.desc);
          if (item.duration) details.push(`时长：${item.duration}`);
          if (item.price || item.price === 0) details.push(`费用：${item.price}`);
          if (details.length) lines.push(details.join('；'));
        });

        if (day.tip) lines.push(`提示：${day.tip}`);
        if (day.summary) lines.push(`小结：${day.summary}`);
        if (dayIndex < daysList.length - 1) lines.push('');
      });

      return {
        title,
        destination,
        days: daysList.length || dayCount,
        content: lines.join('\n').trim() || text
      };
    },

    async saveGeneratedItinerary(rawText, fallbackDest, fallbackDays) {
      const normalized = this._normalizeItineraryContent(rawText, fallbackDest, fallbackDays);
      const ctx = this.chatContext || {};
      const budgetCtx = ctx._budgetCtx || {};
      const people = parseInt(budgetCtx.persons, 10);
      const payload = {
        userId: Number(this.userId),
        title: normalized.title,
        destination: normalized.destination || fallbackDest || ctx.destination || '',
        days: normalized.days,
        theme: ctx.theme || '',
        budget: budgetCtx.total ? `￥${budgetCtx.total}` : '',
        people: Number.isNaN(people) ? undefined : people,
        content: normalized.content || String(rawText || '').trim(),
        coverImg: '',
        sessionId: this.sessionId || undefined,
        isCollab: 0
      };

      const res = await uni.$http.post('/itinerary/save', payload);
      const wrap = res && res.data ? res.data : null;
      if (wrap && wrap.code === 1 && wrap.data) {
        const raw = wrap.data;
        return raw && typeof raw === 'object' ? raw.id : raw;
      }

      throw new Error((wrap && wrap.msg) || '保存行程失败');
    },

    // 一键生成行程（调用后端AI接口直接输出行程JSON）
    async generateItinerary(aiReply) {
      let generatedText = '';
      uni.showLoading({ title: 'AI 生成行程中...' });
      try {
        const ctx = this.chatContext || {};
        const dest = ctx.destination || '目的地';
        const days = ctx.days || 3;
        const prompt = `请根据以下旅行建议，为目的地「${dest}」生成一份${days}天的详细行程方案，以JSON格式返回，包含days_list数组，每天有title/date/items，items包含time/type/name/address/desc/duration/price字段。旅行建议：${(aiReply || '').slice(0, 500)}`;
        const res = await aiService.simpleChat({
          userId: this.userId,
          sessionId: this.sessionId,
          message: prompt
        });
        if (res.success && res.response) {
          generatedText = res.response;
          const itineraryId = await this.saveGeneratedItinerary(generatedText, dest, days);
          uni.hideLoading();
          uni.showToast({ title: '已保存到我的行程', icon: 'success' });
          this.showItineraryBtn = false;
          setTimeout(() => {
            if (!this.openSavedItinerary(itineraryId)) {
              this.goItinerary(generatedText);
            }
          }, 300);
          return;
        }

        uni.hideLoading();
        this.goItinerary(generatedText || aiReply);
      } catch (e) {
        uni.hideLoading();
        uni.showToast({ title: '自动保存失败，已打开预览', icon: 'none' });
        this.goItinerary(generatedText || aiReply);
      }
    },

    // 选项按钮点击
    onOptionTap(msgIdx, optIdx, opt) {
      if (this.optionLocked) return;
      this.optionLocked = true;
      this.messages[msgIdx].options[optIdx].selected = true;
      const label = opt.label.replace(/^[^\s]+\s/, '');
      if (label.includes('行程')) {
        this.goItinerary();
      } else if (label.includes('地图')) {
        // 动态根据对话上下文目的地定位
        const ctx = this.chatContext || {};
        const dest = ctx.destination || '三亚';
        const locationMap = {
          '三亚': { lat: 18.2479, lng: 109.5120, label: '三亚市 · 海南省' },
          '北京': { lat: 39.9042, lng: 116.4074, label: '北京市' },
          '上海': { lat: 31.2304, lng: 121.4737, label: '上海市' },
          '广州': { lat: 23.1291, lng: 113.2644, label: '广州市 · 广东省' },
          '成都': { lat: 30.5728, lng: 104.0668, label: '成都市 · 四川省' },
          '西安': { lat: 34.3416, lng: 108.9398, label: '西安市 · 陕西省' },
          '厦门': { lat: 24.4798, lng: 118.0894, label: '厦门市 · 福建省' },
          '丽江': { lat: 26.8721, lng: 100.2299, label: '丽江市 · 云南省' },
          '桂林': { lat: 25.2736, lng: 110.2900, label: '桂林市 · 广西' },
          '张家界': { lat: 29.1270, lng: 110.4793, label: '张家界 · 湖南省' },
        };
        const loc = locationMap[dest] || locationMap['三亚'];
        this.addMsg({
          role: 'ai', type: 'map', loading: false, content: '',
          map: {
            lat: loc.lat, lng: loc.lng, label: loc.label,
            markers: [{ id: 1, latitude: loc.lat, longitude: loc.lng, title: dest,
              callout: { content: dest, color: '#fff', bgColor: '#4e84ff', display: 'ALWAYS', borderRadius: 6, padding: 6 } }]
          }
        });
      } else {
        this.sendMsg(opt.label);
      }
      setTimeout(() => { this.optionLocked = false; }, 1500);
    },

    // 卡片点击
    onCardTap(card) {
      if (card.type === 'hotel') {
        if (card.id) {
          uni.navigateTo({ url: '/hotelPages/hotel-detail?id=' + card.id });
        } else {
          uni.navigateTo({ url: '/hotelPages/hotel-list' });
        }
      } else if (card.type === 'food') {
        if (card.id) {
          uni.navigateTo({ url: '/foodPages/food-detail?id=' + card.id });
        } else {
          uni.navigateTo({ url: '/foodPages/food-list' });
        }
      } else if (card.type === 'spot') {
        if (card.id) {
          uni.navigateTo({ url: '/searchPages/attractionInfo?attractionId=' + card.id });
        } else {
          uni.showToast({ title: card.name, icon: 'none' });
        }
      }
    },

    // 重试
    regenMsg(idx) {
      for (let i = idx - 1; i >= 0; i--) {
        if (this.messages[i].role === 'user') {
          const text = this.messages[i].content;
          this.messages.splice(idx, 1);
          this.$nextTick(() => this.sendMsg(text));
          return;
        }
      }
    },

    copyMsg(content) {
      uni.setClipboardData({
        data: content,
        success: () => uni.showToast({ title: '复制成功', icon: 'success' })
      });
    },

    scrollToBottom() {
      // 如果用户正在手动上滑查看历史，不强制追底
      if (this.userScrolling) return;
      // 通过 scroll-into-view 锚点到底部元素，不会经过顶部
      this.$nextTick(() => {
        this.scrollAnchor = '';
        this.$nextTick(() => {
          this.scrollAnchor = 'ac-bottom-anchor';
        });
      });
      this.showScrollBtn = false;
    },

    // 监听用户手动滚动：向上滑动时标记为手动溭览状态，停止自动追底
    onChatScroll(e) {
      const { scrollTop, scrollHeight, deltaY } = e.detail;
      // deltaY < 0 表示向上滑动
      if (e.detail.deltaY < 0 || e.detail.scrollTop < e.detail.scrollHeight - 200) {
        this.userScrolling = true;
        this.showScrollBtn = true;
        // 2秒内没有新消息则自动恢复追底（等待用户停下来）
        clearTimeout(this._userScrollTimer);
      }
    },
    onScrollLower() {
      // 滚到底部：恢复自动追底
      this.userScrolling = false;
      this.showScrollBtn = false;
    },

    // 点击“回到底部”按鈕：解除手动溭览状态并即刻追底
    resumeAutoScroll() {
      this.userScrolling = false;
      this.scrollToBottom();
    },

    // ===== 键盘快捷键（H5环境） =====
    onKeyDown(e) {
      // #ifdef H5
      const { key, ctrlKey, shiftKey, metaKey } = e;
      const isCmdOrCtrl = ctrlKey || metaKey;

      // Ctrl/Cmd + Enter: 发送消息
      if (isCmdOrCtrl && key === 'Enter') {
        e.preventDefault();
        this.onSend();
        return;
      }

      // Ctrl/Cmd + K: 清空输入
      if (isCmdOrCtrl && key === 'k') {
        e.preventDefault();
        this.inputText = '';
        return;
      }

      // Ctrl/Cmd + H: 切换历史面板
      if (isCmdOrCtrl && key === 'h') {
        e.preventDefault();
        this.toggleHistoryPanel();
        return;
      }

      // Ctrl/Cmd + D: 切换主题
      if (isCmdOrCtrl && key === 'd') {
        e.preventDefault();
        this.toggleTheme();
        return;
      }

      // Ctrl/Cmd + /: 显示快捷键帮助
      if (isCmdOrCtrl && key === '/') {
        e.preventDefault();
        this.showShortcutHelp();
        return;
      }

      // 上箭头: 查看上一条历史输入
      if (key === 'ArrowUp' && !this.inputFocused) {
        e.preventDefault();
        this.navigateHistory('up');
        return;
      }

      // 下箭头: 查看下一条历史输入
      if (key === 'ArrowDown' && !this.inputFocused) {
        e.preventDefault();
        this.navigateHistory('down');
        return;
      }

      // Esc: 关闭面板/取消操作
      if (key === 'Escape') {
        if (this.showHistoryPanel) {
          this.showHistoryPanel = false;
        }
        if (this.editingMsgId) {
          this.cancelEdit();
        }
        return;
      }
      // #endif
    },

    // ===== 导航输入历史 =====
    navigateHistory(direction) {
      if (direction === 'up') {
        if (this.historyIndex < this.inputHistory.length - 1) {
          this.historyIndex++;
          this.inputText = this.inputHistory[this.historyIndex];
        }
      } else if (direction === 'down') {
        if (this.historyIndex > 0) {
          this.historyIndex--;
          this.inputText = this.inputHistory[this.historyIndex];
        } else if (this.historyIndex === 0) {
          this.historyIndex = -1;
          this.inputText = '';
        }
      }
    },

    // ===== 快捷键帮助 =====
    showShortcutHelp() {
      uni.showModal({
        title: '键盘快捷键',
        content: `Ctrl/Cmd + Enter - 发送消息
Ctrl/Cmd + K - 清空输入
Ctrl/Cmd + H - 历史记录
Ctrl/Cmd + D - 切换主题
Ctrl/Cmd + / - 显示帮助
↑/↓ - 浏览输入历史
Esc - 关闭面板`,
        showCancel: false
      });
    }
  }
};
</script>

<style lang="scss" scoped>
// ===== 主题变量（Meridian Warm / 经线之暖）=====
// 陶土地平线 + 奶油纸 + 暖墨炭 + 单点冷灰绿，与 uni.scss 全站 token 对齐
$blue:    #C75B26;    // 陶土地平线：主强调色（变量名为历史兼容保留）
$blue-d:  #A8471C;    // 深陶土：按下态 / 渐变深端
$blue-l:  #F3E4D8;    // 陶土淡晕：选中底色
$warm:    #C75B26;    // 与主强调色合并，不再出现两个橙
$warm-l:  #F9EFE5;    // 极淡陶土
$bg:      #F7F1E6;    // 奶油纸：页面底色
$white:   #ffffff;
$text:    #2A2622;    // 暖墨炭：主文字
$text-s:  rgba(42, 38, 34, 0.60);
$text-xs: rgba(42, 38, 34, 0.45);
$border:  rgba(42, 38, 34, 0.08);
$radius:  24rpx;
$nav-h:   #FBF7EF;    // 浅奶油：导航底

// 暗色模式变量
$dark-bg:     #1A1714;
$dark-card:   #2A2622;
$dark-text:   #DDD4C8;
$dark-text-s: #8B8378;
$dark-border: #3A342E;

// ===== 根容器 =====
.ac-root {
  width: 100vw;
  height: 100vh;
  position: relative;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background:
    radial-gradient(circle at 85% 5%, rgba(255, 145, 86, 0.12) 0%, transparent 38%),
    radial-gradient(circle at 15% 65%, rgba(138, 154, 130, 0.10) 0%, transparent 38%),
    linear-gradient(180deg, #FBF7EF 0%, #F2EBDF 28%, $bg 100%);
  transition: background .3s;

  &--dark {
    background:
      radial-gradient(circle at 85% 5%, rgba(255, 145, 86, 0.08) 0%, transparent 38%),
      radial-gradient(circle at 15% 65%, rgba(138, 154, 130, 0.06) 0%, transparent 38%),
      linear-gradient(180deg, #14110F 0%, #1A1714 28%, $dark-bg 100%);
  }

  &__bg {
    position: absolute;
    inset: 0;
    overflow: hidden;
    pointer-events: none;
  }

  &__orb {
    position: absolute;
    border-radius: 50%;
    filter: blur(60rpx);
    opacity: .7;

    &--violet {
      top: 20rpx;
      right: -100rpx;
      width: 340rpx;
      height: 340rpx;
      background: radial-gradient(circle, rgba(199,91,38,.15) 0%, rgba(199,91,38,0) 72%);
    }

    &--cyan {
      top: 440rpx;
      left: -120rpx;
      width: 280rpx;
      height: 280rpx;
      background: radial-gradient(circle, rgba(255,107,53,.10) 0%, rgba(255,107,53,0) 72%);
    }
  }

  &__grid {
    position: absolute;
    inset: 0;
    background-image:
      linear-gradient(rgba(199,91,38,.03) 1rpx, transparent 1rpx),
      linear-gradient(90deg, rgba(199,91,38,.03) 1rpx, transparent 1rpx);
    background-size: 40rpx 40rpx;
    mask-image: linear-gradient(180deg, rgba(0,0,0,.5), rgba(0,0,0,.1) 55%, transparent 85%);
  }
}

// ===== 导航栏（首页风格玻璃态） =====
.ac-nav {
  height: 100rpx;
  position: relative;
  z-index: 2;
  margin: 16rpx 20rpx 0;
  background: rgba(255,255,255,.82);
  border: 1rpx solid rgba(255,255,255,.9);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 22rpx;
  flex-shrink: 0;
  border-radius: 34rpx;
  backdrop-filter: blur(28rpx);
  box-shadow:
    0 2rpx 0 rgba(255,255,255,.7) inset,
    0 16rpx 36rpx rgba(42,38,34,.08);
  transition: background .3s, border-color .3s, box-shadow .3s;

  &--dark {
    background: rgba(26,23,20,.78);
    border-color: rgba(139,131,120,.10);
    box-shadow:
      0 2rpx 0 rgba(139,131,120,.06) inset,
      0 16rpx 36rpx rgba(20,17,15,.28);
  }

  &__back, &__btn {
    width: 66rpx; height: 66rpx;
    display: flex; align-items: center; justify-content: center;
    border-radius: 20rpx;
    background: rgba(241,245,249,.6);
    transition: background .15s, transform .15s;
    &:active { background: rgba(241,245,249,.9); transform: scale(.94); }
    .ac-nav--dark & {
      background: rgba(139,131,120,.06);
      &:active { background: rgba(139,131,120,.12); }
    }
  }

  &__actions {
    display: flex;
    align-items: center;
    gap: 6rpx;
  }

  &__center {
    flex: 1;
    display: flex; align-items: center; justify-content: center; gap: 12rpx;
  }
  &__logo-wrap {
    width: 50rpx; height: 50rpx;
    border-radius: 16rpx;
    background: linear-gradient(135deg, #C75B26 0%, #D2703A 55%, #8A9A82 100%);
    display: flex; align-items: center; justify-content: center;
    box-shadow:
      0 12rpx 26rpx rgba(199,91,38,.22),
      inset 0 1rpx 0 rgba(255,255,255,.24);
  }
  &__logo-text { font-size: 22rpx; font-weight: 800; color: #fff; letter-spacing: .5rpx; }
  &__title {
    font-size: 30rpx; font-weight: 700; color: $text; letter-spacing: .6rpx;
    .ac-nav--dark & { color: $dark-text; }
  }
}

// ===== 历史记录抽屉 =====
.ac-history-overlay {
  position: fixed;
  inset: 0;
  background: rgba(20,17,15,.48);
  z-index: 100;
  backdrop-filter: blur(4rpx);
}
.ac-history-drawer {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  width: 600rpx;
  background: rgba(255,255,255,.92);
  z-index: 101;
  transform: translateX(-100%);
  transition: transform .32s cubic-bezier(.32,1,.24,1);
  display: flex;
  flex-direction: column;
  backdrop-filter: blur(32rpx);
  box-shadow: 24rpx 0 64rpx rgba(26,23,20,.14);
  border-right: 1rpx solid rgba(255,255,255,.6);

  &--open {
    transform: translateX(0);
  }
}
.ac-history-header {
  padding: 48rpx 28rpx 24rpx;
  border-bottom: 1rpx solid rgba(201,192,180,.5);
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.ac-history-title {
  font-size: 34rpx;
  font-weight: 700;
  color: $text;
  letter-spacing: .5rpx;
}
.ac-history-new {
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 14rpx 22rpx;
  background: linear-gradient(135deg, rgba(199,91,38,.08), rgba(138,154,130,.06));
  border-radius: 26rpx;
  border: 1rpx solid rgba(199,91,38,.12);
  transition: background .15s;
  &:active { background: rgba(199,91,38,.14); }
  text { font-size: 24rpx; color: $blue; font-weight: 600; }
}
.ac-history-list {
  flex: 1;
  overflow: hidden;
}
.ac-history-loading, .ac-history-empty {
  padding: 80rpx 40rpx;
  text-align: center;
  color: $text-s;
  font-size: 26rpx;
}
.ac-history-item {
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 24rpx 28rpx;
  border-bottom: 1rpx solid rgba(221,212,200,.5);
  transition: background .15s;
  &:active { background: rgba(199,91,38,.04); }

  &--active {
    background: linear-gradient(135deg, rgba(199,91,38,.08), rgba(255,107,53,.04));
    border-right: 4rpx solid $blue;
  }

  &__icon {
    width: 68rpx; height: 68rpx;
    background: linear-gradient(135deg, rgba(199,91,38,.10), rgba(138,154,130,.08));
    border-radius: 20rpx;
    display: flex; align-items: center; justify-content: center;
  }
  &__info { flex: 1; min-width: 0; }
  &__title {
    display: block;
    font-size: 28rpx;
    color: $text;
    font-weight: 500;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  &__time {
    display: block;
    font-size: 22rpx;
    color: $text-s;
    margin-top: 6rpx;
  }
}

// ===== 聊天区 =====
.ac-chat {
  flex: 1;
  height: 0;
  position: relative;
  z-index: 1;
  background: transparent;
  &--dark { background: transparent; }
}
.ac-chat__pad { height: 40rpx; }

// ===== 欢迎屏 =====
.ac-welcome {
  padding: 16rpx 24rpx 12rpx;
  &__hero {
    height: 440rpx;
    position: relative;
    overflow: hidden;
    border-radius: 36rpx;
    box-shadow:
      0 28rpx 56rpx rgba(42,38,34,.16),
      0 0 0 1rpx rgba(255,255,255,.4) inset;
    border: 1rpx solid rgba(255,255,255,.45);
  }
  &__bg {
    width: 100%; height: 100%;
    transform: scale(1.06);
  }
  &__overlay {
    position: absolute; inset: 0;
    background:
      radial-gradient(circle at 85% 15%, rgba(255,145,86,.22), transparent 32%),
      radial-gradient(circle at 15% 80%, rgba(138,154,130,.18), transparent 32%),
      linear-gradient(180deg, rgba(3,12,28,.18), rgba(6,16,36,.52) 55%, rgba(6,16,36,.84));
    display: flex; flex-direction: column;
    align-items: center; justify-content: center; gap: 14rpx;
  }
  &__logo {
    width: 76rpx; height: 76rpx;
    position: relative;
    border-radius: 24rpx;
    background: linear-gradient(135deg, #C75B26 0%, #D2703A 55%, #8A9A82 100%);
    display: flex; align-items: center; justify-content: center;
    margin-bottom: 6rpx;
    box-shadow:
      0 18rpx 38rpx rgba(199,91,38,.32),
      inset 0 1rpx 0 rgba(255,255,255,.28);

    &::before,
    &::after {
      content: '';
      position: absolute;
      border-radius: 26rpx;
      border: 1.5rpx solid rgba(255,255,255,.18);
      inset: -16rpx;
    }

    &::after {
      inset: -30rpx;
      border-color: rgba(138,154,130,.18);
    }
  }
  &__logo-text { font-size: 30rpx; font-weight: 800; color: #fff; }
  &__slogan {
    font-size: 52rpx; font-weight: 800; color: #fff;
    letter-spacing: 2rpx;
    text-shadow: 0 8rpx 28rpx rgba(0,0,0,.22);
  }
  &__desc {
    font-size: 24rpx;
    color: rgba(230,241,255,.84);
    letter-spacing: 1rpx;
    padding: 12rpx 20rpx;
    border-radius: 999rpx;
    background: rgba(255,255,255,.10);
    border: 1rpx solid rgba(255,255,255,.14);
    backdrop-filter: blur(8rpx);
  }
}

// ===== 定位状态行 =====
.ac-location-row {
  display: flex; align-items: center; gap: 8rpx;
  margin-top: 10rpx;
  padding: 10rpx 16rpx;
  border-radius: 999rpx;
  background: rgba(8,20,44,.18);
  border: 1rpx solid rgba(255,255,255,.12);
  &__spin {
    width: 24rpx; height: 24rpx;
    border: 3rpx solid rgba(255,255,255,.3);
    border-top-color: #fff;
    border-radius: 50%;
    animation: ac-spin .8s linear infinite;
  }
  &__text {
    font-size: 22rpx; color: rgba(255,255,255,.82);
  }
  &__retry {
    font-size: 20rpx; color: rgba(255,255,255,.6);
    border: 1rpx solid rgba(255,255,255,.35);
    border-radius: 16rpx;
    padding: 2rpx 14rpx; margin-left: 6rpx;
    &:active { background: rgba(255,255,255,.15); }
  }
}
@keyframes ac-spin {
  to { transform: rotate(360deg); }
}

// ===== 快捷指令 =====
.ac-quick-section {
  margin: 24rpx 24rpx 0;
  padding: 8rpx 22rpx 20rpx;
  border-radius: 32rpx;
  background: rgba(255,255,255,.78);
  border: 1rpx solid rgba(255,255,255,.85);
  box-shadow:
    0 18rpx 44rpx rgba(42,38,34,.06),
    0 0 0 1rpx rgba(255,255,255,.5) inset;
  backdrop-filter: blur(28rpx);
}
.ac-quick-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16rpx 8rpx 12rpx;
  cursor: pointer;
}
.ac-quick-title {
  font-size: 26rpx; font-weight: 700; color: #1f2d3d;
  padding: 32rpx 28rpx 14rpx;
  letter-spacing: .8rpx;
}
.ac-quick-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  padding: 12rpx 0 22rpx;
}
.ac-quick-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 28rpx 12rpx;
  background: linear-gradient(160deg, rgba(255,255,255,.9), rgba(246,249,252,.88));
  border-radius: 26rpx;
  border: 1rpx solid rgba(221,212,200,.8);
  box-shadow:
    0 10rpx 24rpx rgba(58,52,46,.06),
    inset 0 1rpx 0 rgba(255,255,255,.9);
  transition: all .18s;
  &:active {
    transform: translateY(2rpx) scale(.97);
    box-shadow: 0 6rpx 14rpx rgba(58,52,46,.06);
    border-color: rgba(199,91,38,.18);
  }

  &__text {
    font-size: 24rpx;
    color: $text;
    font-weight: 600;
  }
}

.ac-quick-list {
  padding: 0 24rpx 30rpx;
  display: flex; flex-direction: column; gap: 14rpx;
}

.ac-quick-card {
  background: rgba(255,255,255,.82);
  border-radius: 28rpx;
  padding: 26rpx 24rpx;
  display: flex; align-items: center; gap: 18rpx;
  border: 1rpx solid rgba(255,255,255,.9);
  box-shadow:
    0 12rpx 30rpx rgba(58,52,46,.06),
    inset 0 1rpx 0 rgba(255,255,255,.8);
  backdrop-filter: blur(24rpx);
  transition: all .18s;
  &:active {
    transform: scale(.985);
    border-color: rgba(199,91,38,.2);
    background: rgba(243,248,255,.92);
    box-shadow: 0 16rpx 36rpx rgba(199,91,38,.08);
  }

  &--dark {
    background: $dark-card;
    border-color: $dark-border;
    &:active { background: lighten($dark-card, 5%); border-color: rgba(219,145,102,.2); }
  }

  &__emoji {
    font-size: 36rpx;
    flex-shrink: 0;
    width: 76rpx;
    height: 76rpx;
    border-radius: 24rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, rgba(199,91,38,.08), rgba(138,154,130,.08));
  }
  &__body { flex: 1; min-width: 0; }
  &__title { display: block; font-size: 28rpx; font-weight: 700; color: $text; margin-bottom: 6rpx; }
  &__desc { display: block; font-size: 24rpx; color: $text-s; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
}



// ===== 消息 =====
.ac-msg {
  display: flex; align-items: flex-start;
  padding: 12rpx 32rpx;
  animation: msgIn .2s ease;

  // AI消息：左对齐，全宽，无气泡框背景
  &--ai {
    flex-direction: row;
    background: transparent;
  }
  // 用户消息：右对齐，窄气泡
  &--user {
    flex-direction: row-reverse;
    justify-content: flex-start;
  }

  &--dark {
    .ac-msg__time { color: $dark-text-s; }
  }

  // AI消息body全宽，用户消息body限宽
  &__body { display: flex; flex-direction: column; gap: 12rpx; }
  &--ai   &__body { width: 100%; align-items: flex-start; }
  &--user &__body { max-width: 72%; align-items: flex-end; }
}
@keyframes msgIn { from{opacity:0;transform:translateY(4rpx)} to{opacity:1;transform:none} }

// ===== 气泡 =====
.ac-bubble {
  word-break: break-word;
  transition: background .2s;

  // AI气泡：无背景无边框，直接显示文字（ChatGPT风格）
  &--ai {
    padding: 4rpx 0;
    background: transparent;
    border: none;
    box-shadow: none;

    &--dark { background: transparent; }
  }
  // 加载中状态恢复几个像素的内边距
  &--loading {
    padding: 18rpx 0 !important;
  }
  // 用户气泡：低饱和蓝色圆角，宽松内边距
  &--user {
    padding: 22rpx 30rpx;
    background: $blue;
    border-radius: 20rpx 4rpx 20rpx 20rpx;
    box-shadow: 0 2rpx 8rpx rgba(199,91,38,.18);
  }
  &__text {
    font-size: 28rpx; line-height: 1.85; color: $text;

    &--dark { color: $dark-text; }
  }
  .ac-bubble--user &__text { color: #fff; }
}

// ===== 打字光标 =====
.ac-cursor {
  animation: blink 1s infinite;
  color: $blue;
  font-weight: 300;
}
@keyframes blink { 0%,50% { opacity: 1; } 51%,100% { opacity: 0; } }

// ===== 打字动画 =====
.ac-typing {
  display: flex; align-items: center; gap: 8rpx; padding: 4rpx 0;
  &__dot {
    width: 12rpx; height: 12rpx; border-radius: 50%; background: $text-s;
    animation: tbounce 1.2s infinite;
    &:nth-child(2) { animation-delay: .2s; }
    &:nth-child(3) { animation-delay: .4s; }
  }
}
@keyframes tbounce { 0%,80%,100%{transform:translateY(0)} 40%{transform:translateY(-7rpx)} }

// =====================
// Gemini 风格思考动画
// =====================
.ac-thinking {
  position: relative;
  width: 100%;
  max-width: 560rpx;
  border-radius: 24rpx;
  overflow: hidden;
  background:
    linear-gradient(160deg, rgba(250, 251, 255, 0.98) 0%, rgba(244, 247, 252, 0.95) 100%);
  border: 1rpx solid rgba(184, 91, 46, 0.18);
  box-shadow:
    0 0 0 1rpx rgba(184, 91, 46, 0.06),
    0 8rpx 32rpx rgba(184, 91, 46, 0.08),
    0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);

  // Gemini 风格流动光晕
  &__aurora {
    position: absolute;
    border-radius: 50%;
    filter: blur(40rpx);
    pointer-events: none;
    // 主光晕 - 蓝紫
    top: -50rpx;
    right: -30rpx;
    width: 200rpx;
    height: 160rpx;
    background: radial-gradient(ellipse, rgba(184, 91, 46, 0.18) 0%, rgba(139, 92, 246, 0.06) 40%, transparent 70%);
    animation: acAuroraFloat 5s ease-in-out infinite;

    &--slow {
      top: auto;
      bottom: -40rpx;
      left: -40rpx;
      right: auto;
      width: 180rpx;
      height: 140rpx;
      background: radial-gradient(ellipse, rgba(199, 91, 38, 0.14) 0%, rgba(6, 182, 212, 0.05) 40%, transparent 70%);
      animation: acAuroraFloat 7s ease-in-out infinite reverse;
    }
  }

  &__grid {
    position: absolute;
    inset: 0;
    background-image:
      linear-gradient(rgba(184, 91, 46, 0.04) 1rpx, transparent 1rpx),
      linear-gradient(90deg, rgba(184, 91, 46, 0.04) 1rpx, transparent 1rpx);
    background-size: 24rpx 24rpx;
    mask-image: linear-gradient(180deg, rgba(0,0,0,.35), transparent 85%);
    pointer-events: none;
  }

  // 头部
  &__head {
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    gap: 16rpx;
    padding: 20rpx 22rpx;
    cursor: pointer;
    -webkit-tap-highlight-color: transparent;
    &:active { opacity: .85; }
  }

  // 核心动效球 - 多层波纹
  &__orb {
    position: relative;
    width: 64rpx;
    height: 64rpx;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__orb-inner {
    width: 28rpx;
    height: 28rpx;
    border-radius: 50%;
    background: linear-gradient(135deg, #C97A4E 0%, #B85B2E 50%, #B85B2E 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow:
      0 0 20rpx rgba(184, 91, 46, 0.5),
      0 0 40rpx rgba(184, 91, 46, 0.25),
      inset 0 1rpx 0 rgba(255, 255, 255, 0.5);
    animation: acOrbPulse 2s ease-in-out infinite;
    z-index: 2;
  }

  &__orb-dot {
    width: 8rpx;
    height: 8rpx;
    border-radius: 50%;
    background: #fff;
    box-shadow: 0 0 6rpx rgba(255, 255, 255, 0.8);
  }

  &__orb-wave {
    position: absolute;
    border-radius: 50%;
    border: 1.5rpx solid rgba(184, 91, 46, 0.25);

    &--a {
      width: 44rpx; height: 44rpx;
      animation: acWaveExpand 2.4s ease-out infinite;
    }
    &--b {
      width: 56rpx; height: 56rpx;
      animation: acWaveExpand 2.4s ease-out infinite 0.5s;
    }
    &--c {
      width: 68rpx; height: 68rpx;
      animation: acWaveExpand 2.4s ease-out infinite 1.0s;
    }
  }

  &__meta {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 4rpx;
  }

  &__label {
    font-size: 27rpx;
    font-weight: 700;
    color: #2A2622;
    letter-spacing: 0.5rpx;
    .ac-thinking--dark & { color: #e0e7ff; }
  }

  &__step {
    font-size: 20rpx;
    color: #B85B2E;
    letter-spacing: 0.3rpx;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    .ac-thinking--dark & { color: #E0BFA6; }
  }

  &__chevron {
    width: 40rpx;
    height: 40rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  &__chevron-icon {
    font-size: 24rpx;
    color: #B85B2E;
    transition: transform 0.3s ease;
    .ac-thinking--dark & { color: #E0BFA6; }
  }

  // 思考内容区
  &__body {
    position: relative;
    z-index: 1;
    margin: 0 22rpx 16rpx;
    padding: 18rpx 20rpx;
    border-radius: 16rpx;
    background: linear-gradient(180deg, rgba(184, 91, 46, 0.05) 0%, rgba(184, 91, 46, 0.02) 100%);
    border: 1rpx solid rgba(184, 91, 46, 0.1);
    max-height: 600rpx;
    overflow: hidden;
    transition: max-height 0.4s cubic-bezier(0.4, 0, 0.2, 1), opacity 0.35s ease, margin 0.35s ease, padding 0.35s ease;

    .ac-thinking--dark & {
      background: linear-gradient(180deg, rgba(184, 91, 46, 0.1) 0%, rgba(184, 91, 46, 0.04) 100%);
      border-color: rgba(184, 91, 46, 0.14);
    }
  }

  // 折叠状态
  &:not(&--expanded) &__body {
    max-height: 0;
    margin-top: 0;
    margin-bottom: 0;
    padding-top: 0;
    padding-bottom: 0;
    opacity: 0;
    border-width: 0;
  }

  // 思考内容
  &__content {
    position: relative;
    margin-bottom: 14rpx;
  }

  // Gemini 风格渐变流光文字包裹器
  &__shimmer-wrap {
    position: relative;
    overflow: hidden;
    border-radius: 8rpx;
  }

  &__shimmer-text {
    font-size: 24rpx;
    line-height: 1.65;
    color: #374151;
    word-break: break-word;
    // Gemini 核心: 动态渐变流光文字
    background: linear-gradient(
      110deg,
      #6b7280 0%,
      #6b7280 35%,
      #C97A4E 42%,
      #8A9A82 48%,
      #C97A4E 54%,
      #6b7280 60%,
      #6b7280 100%
    );
    background-size: 300% 100%;
    -webkit-background-clip: text;
    background-clip: text;
    -webkit-text-fill-color: transparent;
    animation: acShimmerFlow 3s ease-in-out infinite;
    .ac-thinking--dark & {
      background: linear-gradient(
        110deg,
        #8B8378 0%,
        #8B8378 35%,
        #E0BFA6 42%,
        #E0BFA6 48%,
        #E0BFA6 54%,
        #8B8378 60%,
        #8B8378 100%
      );
      background-size: 300% 100%;
      -webkit-background-clip: text;
      background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }

  // 流光覆盖层 - 额外的光泽扫过效果
  &__shimmer-overlay {
    position: absolute;
    top: 0;
    left: -100%;
    width: 60%;
    height: 100%;
    background: linear-gradient(
      90deg,
      transparent 0%,
      rgba(255, 255, 255, 0.3) 30%,
      rgba(255, 255, 255, 0.5) 50%,
      rgba(255, 255, 255, 0.3) 70%,
      transparent 100%
    );
    animation: acGlossSweep 2.8s ease-in-out infinite;
    pointer-events: none;
    .ac-thinking--dark & {
      background: linear-gradient(
        90deg,
        transparent 0%,
        rgba(255, 255, 255, 0.06) 30%,
        rgba(255, 255, 255, 0.1) 50%,
        rgba(255, 255, 255, 0.06) 70%,
        transparent 100%
      );
    }
  }

  // 闪烁光标行
  &__cursor-line {
    height: 3rpx;
    margin-top: 10rpx;
    position: relative;
    overflow: hidden;
    border-radius: 4rpx;
    background: rgba(184, 91, 46, 0.08);
  }

  &__cursor-bar {
    width: 60rpx;
    height: 100%;
    border-radius: 4rpx;
    background: linear-gradient(90deg, #B85B2E, #C97A4E, #8A9A82, #C97A4E, #B85B2E);
    background-size: 200% 100%;
    animation: acCursorGlide 1.8s ease-in-out infinite;
  }

  // Gemini 风格波形指示器
  &__waveform {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 4rpx;
    height: 36rpx;
    padding: 0 4rpx;
  }

  &__wave-bar {
    width: 5rpx;
    min-height: 6rpx;
    border-radius: 999rpx;
    background: linear-gradient(180deg, #C97A4E 0%, #B85B2E 100%);
    animation: acWaveBounce 0.9s ease-in-out infinite;
    box-shadow: 0 0 6rpx rgba(184, 91, 46, 0.25);
  }

  // 底部状态栏
  &__footer {
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 22rpx 18rpx;
  }

  &__badge {
    display: inline-flex;
    align-items: center;
    gap: 8rpx;
    padding: 6rpx 14rpx;
    border-radius: 20rpx;
    background: rgba(184, 91, 46, 0.08);
    border: 1rpx solid rgba(184, 91, 46, 0.12);
    .ac-thinking--dark & {
      background: rgba(184, 91, 46, 0.15);
      border-color: rgba(129, 140, 248, 0.2);
    }
  }

  &__badge-dot {
    width: 10rpx;
    height: 10rpx;
    border-radius: 50%;
    background: #22c55e;
    box-shadow: 0 0 8rpx rgba(34, 197, 94, 0.5);
    animation: acBadgePulse 1.8s ease-in-out infinite;
  }

  &__badge-text {
    font-size: 19rpx;
    color: #B85B2E;
    font-weight: 500;
    letter-spacing: 0.5rpx;
    .ac-thinking--dark & { color: #E0BFA6; }
  }

  &__typing {
    display: flex;
    align-items: center;
    gap: 7rpx;
  }

  &__typing-dot {
    width: 9rpx;
    height: 9rpx;
    border-radius: 50%;
    background: #B85B2E;
    animation: acTypingBounce 1.3s ease-in-out infinite;
    &:nth-child(2) { animation-delay: 0.18s; }
    &:nth-child(3) { animation-delay: 0.36s; }
    .ac-thinking--dark & { background: #E0BFA6; }
  }

  // 暗色模式
  &--dark {
    background:
      linear-gradient(160deg, rgba(15, 15, 30, 0.97) 0%, rgba(20, 20, 40, 0.95) 100%);
    border-color: rgba(184, 91, 46, 0.22);
    box-shadow:
      0 0 0 1rpx rgba(184, 91, 46, 0.08),
      0 8rpx 32rpx rgba(0, 0, 0, 0.3),
      0 2rpx 8rpx rgba(0, 0, 0, 0.15);
  }
}

// ===== Gemini 思考动画关键帧 =====

// 光晕浮动
@keyframes acAuroraFloat {
  0%, 100% { transform: translate(0, 0) scale(1); opacity: 0.7; }
  33% { transform: translate(-12rpx, 10rpx) scale(1.12); opacity: 1; }
  66% { transform: translate(8rpx, -6rpx) scale(0.92); opacity: 0.55; }
}

// 核心球脉冲
@keyframes acOrbPulse {
  0%, 100% { transform: scale(0.94); box-shadow: 0 0 20rpx rgba(184, 91, 46, 0.4), 0 0 40rpx rgba(184, 91, 46, 0.18); }
  50% { transform: scale(1.06); box-shadow: 0 0 28rpx rgba(184, 91, 46, 0.6), 0 0 56rpx rgba(184, 91, 46, 0.3); }
}

// 波纹扩散
@keyframes acWaveExpand {
  0% { transform: scale(0.7); opacity: 0.7; }
  60% { transform: scale(1.15); opacity: 0.15; }
  100% { transform: scale(1.3); opacity: 0; }
}

// Gemini 核心: 文字流光扫过
@keyframes acShimmerFlow {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

// 光泽扫过
@keyframes acGlossSweep {
  0% { left: -100%; }
  40% { left: 100%; }
  100% { left: 100%; }
}

// 光标滑动
@keyframes acCursorGlide {
  0% { transform: translateX(-100%); background-position: 0% 0; }
  100% { transform: translateX(calc(500rpx)); background-position: 200% 0; }
}

// 波形弹跳
@keyframes acWaveBounce {
  0%, 100% { transform: scaleY(0.35); opacity: 0.45; }
  50% { transform: scaleY(1.8); opacity: 1; }
}

// 徽章脉冲
@keyframes acBadgePulse {
  0%, 100% { transform: scale(0.9); opacity: 0.8; }
  50% { transform: scale(1.25); opacity: 1; }
}

// 打字点弹跳
@keyframes acTypingBounce {
  0%, 60%, 100% { transform: translateY(0) scale(0.85); opacity: 0.45; }
  30% { transform: translateY(-9rpx) scale(1.15); opacity: 1; }
}

// ===== 消息编辑 =====
.ac-edit-box {
  background: $white;
  border-radius: 16rpx;
  padding: 16rpx;
  border: 1rpx solid $blue;
  width: 100%;
  box-shadow: 0 4rpx 16rpx rgba(78,132,255,.15);

  &--dark {
    background: $dark-card;
    border-color: $blue;
  }
}
.ac-edit-textarea {
  width: 100%;
  min-height: 80rpx;
  font-size: 28rpx;
  line-height: 1.6;
  color: $text;
  background: transparent;
}
.ac-edit-actions {
  display: flex;
  justify-content: flex-end;
  gap: 16rpx;
  margin-top: 12rpx;
}
.ac-edit-btn {
  padding: 12rpx 28rpx;
  border-radius: 24rpx;
  font-size: 26rpx;

  &--cancel {
    background: #f3f4f6;
    color: $text-s;
  }
  &--save {
    background: $blue;
    color: #fff;
  }
}

// ===== 景点/酒店/美食卡片 =====
.ac-cards {
  display: flex; flex-direction: column; gap: 18rpx;
  width: 100%;
  max-width: 660rpx;
}
.ac-cards__more {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 76rpx;
  border-radius: 22rpx;
  background: linear-gradient(135deg, rgba(199,91,38,.06), rgba(138,154,130,.04));
  color: #C75B26;
  font-size: 26rpx;
  font-weight: 600;
  border: 1rpx solid rgba(199,91,38,.14);
  transition: all .15s;
  &:active { background: rgba(199,91,38,.1); transform: scale(.98); }

  &--dark {
    background: rgba(219,145,102,.10);
    color: #F3E4D8;
    border-color: rgba(219,145,102,.16);
  }
}
.ac-card {
  border-radius: 20rpx;
  overflow: hidden;
  background: $white;
  box-shadow:
    0 4rpx 18rpx rgba(0,0,0,.06),
    0 0 0 1rpx rgba(0,0,0,.03);
  display: flex; flex-direction: column;
  border: 1rpx solid $border;
  transition: all .18s;
  &:active { transform: scale(.985); box-shadow: 0 8rpx 24rpx rgba(0,0,0,.1); }

  &--dark {
    background: $dark-card;
    border-color: $dark-border;
    box-shadow: 0 4rpx 18rpx rgba(0,0,0,.16);
  }

  &__img { width: 100%; height: 240rpx; }

  &__info { padding: 22rpx; }
  &__top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10rpx; }
  &__name { font-size: 30rpx; font-weight: 700; color: $text; }
  &__tag {
    font-size: 20rpx; padding: 6rpx 16rpx; border-radius: 20rpx; font-weight: 600;
    &--spot  { background: #e0f2fe; color: #8A9A82; }
    &--hotel { background: #fef3c7; color: #d97706; }
    &--food  { background: #fce7f3; color: #db2777; }
  }
  &__desc { font-size: 24rpx; color: $text-s; margin-bottom: 14rpx; line-height: 1.5; }
  &__bottom { display: flex; align-items: center; justify-content: space-between; }
  &__rating { display: flex; align-items: center; gap: 6rpx; }
  &__star { color: #f59e0b; font-size: 24rpx; }
  &__score { font-size: 24rpx; font-weight: 600; color: $text; }
  &__price { font-size: 26rpx; font-weight: 700; color: #ef4444; }
}

// ===== 地图 =====
.ac-map-wrap {
  width: 100%;
  max-width: 660rpx;
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 6rpx 20rpx rgba(0,0,0,.08);
  border: 1rpx solid $border;
}
.ac-map { width: 100%; height: 320rpx; }
.ac-map__label {
  background: $white;
  padding: 18rpx 22rpx;
  font-size: 24rpx; color: $text-s;
  border-top: 1rpx solid $border;
  display: block;
  transition: background .2s, color .2s;

  &--dark {
    background: $dark-card;
    color: $dark-text-s;
    border-color: $dark-border;
  }
}

// ===== 选项按钮 =====
.ac-options-wrap { display: flex; flex-direction: column; gap: 14rpx; }
.ac-options { display: flex; flex-wrap: wrap; gap: 12rpx; }
.ac-option {
  padding: 16rpx 28rpx;
  border-radius: 40rpx;
  border: 1.5rpx solid $border;
  background: $white;
  font-size: 26rpx; color: $text-s;
  font-weight: 500;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,.03);
  transition: all .18s;
  &:active { border-color: $blue; color: $blue; background: $blue-l; transform: scale(.96); }
  &--selected { background: linear-gradient(135deg, $blue, #D2703A); color: #fff; border-color: $blue; box-shadow: 0 6rpx 18rpx rgba(199,91,38,.2); }
  &--disabled { opacity: .4; }
  &--dark {
    background: $dark-card;
    border-color: $dark-border;
    color: $dark-text-s;
  }
}

// ===== 操作行 =====
.ac-actions {
  display: flex; align-items: center; gap: 8rpx; flex-wrap: wrap;
}
.ac-act {
  display: flex; align-items: center; gap: 6rpx;
  padding: 8rpx 16rpx;
  border-radius: 22rpx;
  border: 1rpx solid $border;
  background: $white;
  box-shadow: 0 2rpx 6rpx rgba(0,0,0,.02);
  transition: all .15s;
  &:active { background: $bg; border-color: rgba(199,91,38,.25); transform: scale(.95); }
  text { font-size: 22rpx; color: $text-s; }
  &--blue { color: $blue !important; }
  &--green { color: #16a34a !important; }
  &__share-icon { font-size: 20rpx; color: #16a34a; }
  &--share { border-color: rgba(22,163,74,.25); background: rgba(22,163,74,.03); }

  &--dark {
    background: $dark-card;
    border-color: $dark-border;
    text { color: $dark-text-s; }
    &:active { background: lighten($dark-card, 4%); }
  }
}

// ===== 分享到游记底部弹窗 =====
$share-radius: 32rpx;
.ac-share-overlay {
  position: fixed; inset: 0;
  background: rgba(20,17,15,.5);
  z-index: 900;
  backdrop-filter: blur(4rpx);
}
.ac-share-panel {
  position: fixed; left: 0; right: 0; bottom: 0;
  background: rgba(255,255,255,.96);
  border-radius: $share-radius $share-radius 0 0;
  padding: 0 36rpx 44rpx;
  z-index: 901;
  transform: translateY(100%);
  transition: transform .32s cubic-bezier(.32,1,.24,1);
  max-height: 85vh;
  overflow-y: auto;
  backdrop-filter: blur(30rpx);
  box-shadow: 0 -16rpx 48rpx rgba(26,23,20,.12);

  &--show { transform: translateY(0); }

  &--dark {
    background: rgba(26,23,20,.96);
    .ac-share-field__label { color: $dark-text-s; }
    .ac-share-input, .ac-share-textarea {
      background: lighten($dark-card, 5%);
      border-color: $dark-border;
      color: $dark-text;
    }
    .ac-share-type-btn {
      background: $dark-bg;
      border-color: $dark-border;
      color: $dark-text-s;
    }
  }

  &__handle {
    width: 72rpx; height: 8rpx;
    background: #C9C0B4;
    border-radius: 4rpx;
    margin: 20rpx auto 22rpx;
  }
  &__header {
    display: flex; align-items: center; justify-content: space-between;
    margin-bottom: 26rpx;
  }
  &__title { font-size: 34rpx; font-weight: 700; color: $text; }
  &__close {
    width: 60rpx; height: 60rpx;
    display: flex; align-items: center; justify-content: center;
    border-radius: 50%; background: $bg;
    &:active { background: darken($bg, 5%); transform: scale(.92); }
  }
}
.ac-share-field {
  margin-bottom: 22rpx;
  position: relative;
  &__label {
    font-size: 24rpx; font-weight: 600; color: $text-s;
    margin-bottom: 10rpx; display: block;
  }
  &__count {
    position: absolute; right: 0; bottom: -18rpx;
    font-size: 20rpx; color: $text-xs;
  }
  &--half { flex: 1; }
}
.ac-share-row {
  display: flex; gap: 18rpx; margin-bottom: 22rpx;
}
.ac-share-input {
  width: 100%; height: 76rpx;
  background: $bg;
  border: 1.5rpx solid $border;
  border-radius: 16rpx;
  padding: 0 22rpx;
  font-size: 26rpx; color: $text;
  box-sizing: border-box;
  &--dark { background: $dark-bg; border-color: $dark-border; color: $dark-text; }
}
.ac-share-textarea {
  width: 100%; min-height: 160rpx;
  background: $bg;
  border: 1.5rpx solid $border;
  border-radius: 16rpx;
  padding: 18rpx 22rpx;
  font-size: 26rpx; color: $text;
  box-sizing: border-box; line-height: 1.6;
  &--dark { background: $dark-bg; border-color: $dark-border; color: $dark-text; }
}
.ac-share-placeholder { color: $text-xs; font-size: 26rpx; }
.ac-share-type-row {
  display: flex; gap: 18rpx; margin-bottom: 30rpx;
}
.ac-share-type-btn {
  flex: 1; height: 76rpx;
  display: flex; align-items: center; justify-content: center;
  border: 2rpx solid $border; border-radius: 18rpx;
  font-size: 26rpx; color: $text-s; font-weight: 500;
  background: $bg;
  transition: all .15s;
  &--active {
    border-color: $blue;
    background: $blue-l;
    color: $blue;
    font-weight: 700;
  }
  &--dark {
    background: $dark-bg; border-color: $dark-border; color: $dark-text-s;
    &.ac-share-type-btn--active {
      background: rgba(199,91,38,.15);
      border-color: $blue;
      color: $blue;
    }
  }
}
.ac-share-submit {
  width: 100%; height: 92rpx;
  background: linear-gradient(135deg, #C75B26, #D2703A 60%, #8A9A82);
  border-radius: 22rpx;
  display: flex; align-items: center; justify-content: center;
  font-size: 30rpx; color: $white; font-weight: 700;
  letter-spacing: 1rpx;
  box-shadow: 0 12rpx 28rpx rgba(199,91,38,.22);
  &:active { transform: scale(.98); opacity: .9; }
  &--disabled { opacity: .5; }
}

.ac-share-success-overlay {
  position: fixed;
  inset: 0;
  background: rgba(20, 17, 15, .52);
  z-index: 930;
}

.ac-share-success {
  position: fixed;
  left: 36rpx;
  right: 36rpx;
  top: 50%;
  transform: translateY(-50%) scale(.92);
  opacity: 0;
  pointer-events: none;
  padding: 40rpx 34rpx 30rpx;
  border-radius: 30rpx;
  overflow: hidden;
  background:
    linear-gradient(135deg, rgba(240, 247, 255, .98), rgba(255, 255, 255, .94)),
    linear-gradient(180deg, rgba(255,255,255,.95), rgba(255,255,255,.88));
  border: 1rpx solid rgba(219, 145, 102, .24);
  box-shadow: 0 24rpx 70rpx rgba(26, 23, 20, .22);
  z-index: 931;
  transition: all .28s cubic-bezier(.32, 1, .24, 1);

  &--show {
    opacity: 1;
    pointer-events: auto;
    transform: translateY(-50%) scale(1);
  }

  &--dark {
    background:
      linear-gradient(135deg, rgba(8, 19, 38, .98), rgba(15, 33, 63, .96)),
      linear-gradient(180deg, rgba(26,23,20,.95), rgba(30,41,59,.92));
    border-color: rgba(125, 211, 252, .16);

    .ac-share-success__title { color: #edf6ff; }
    .ac-share-success__desc { color: #C9C0B4; }
    .ac-share-success__btn--ghost {
      background: rgba(139, 131, 120, .08);
      border-color: rgba(139, 131, 120, .14);
      color: #dbeafe;
    }
    .ac-share-success__close { color: #B8AE9F; }
  }

  &__glow {
    position: absolute;
    right: -40rpx;
    top: -60rpx;
    width: 240rpx;
    height: 240rpx;
    border-radius: 50%;
    background: radial-gradient(circle, rgba(199,91,38,.24), rgba(199,91,38,0));
    filter: blur(8rpx);
  }

  &__icon-wrap {
    position: relative;
    width: 108rpx;
    height: 108rpx;
    margin: 0 auto 24rpx;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__icon-core {
    width: 42rpx;
    height: 42rpx;
    border-radius: 50%;
    background: radial-gradient(circle at 35% 35%, #bbf7d0, #22c55e 62%, #15803d);
    box-shadow: 0 0 28rpx rgba(34, 197, 94, .45);
    animation: acShareSuccessPulse 1.8s ease-in-out infinite;
  }

  &__icon-ring {
    position: absolute;
    border-radius: 50%;
    border: 2rpx solid rgba(34, 197, 94, .28);

    &--one {
      width: 74rpx;
      height: 74rpx;
      animation: acShareSuccessRing 2.1s linear infinite;
    }

    &--two {
      width: 108rpx;
      height: 108rpx;
      animation: acShareSuccessRing 2.1s linear infinite .5s;
    }
  }

  &__title {
    display: block;
    text-align: center;
    font-size: 36rpx;
    font-weight: 700;
    color: #16335f;
    margin-bottom: 12rpx;
  }

  &__desc {
    display: block;
    text-align: center;
    font-size: 24rpx;
    line-height: 1.7;
    color: #6580a7;
  }

  &__actions {
    display: flex;
    gap: 18rpx;
    margin-top: 28rpx;
  }

  &__btn {
    flex: 1;
    height: 84rpx;
    border-radius: 20rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28rpx;
    font-weight: 600;

    &--primary {
      color: #fff;
      background: linear-gradient(135deg, #C75B26, #8A9A82);
      box-shadow: 0 16rpx 28rpx rgba(199, 91, 38, .24);
    }

    &--ghost {
      color: #24476f;
      background: rgba(199, 91, 38, .06);
      border: 1rpx solid rgba(199, 91, 38, .12);
    }
  }

  &__close {
    margin-top: 22rpx;
    text-align: center;
    font-size: 22rpx;
    color: #6b7f99;
  }
}

@keyframes acShareSuccessPulse {
  0%, 100% { transform: scale(.94); opacity: .9; }
  50% { transform: scale(1.08); opacity: 1; }
}

@keyframes acShareSuccessRing {
  0% { transform: scale(.88); opacity: .16; }
  50% { opacity: .4; }
  100% { transform: scale(1.06); opacity: .06; }
}

// ===== 行程提示 =====
.ac-itinerary-tip {
  margin: 0 28rpx 18rpx;
  padding: 20rpx 26rpx;
  background: linear-gradient(135deg, rgba(199,91,38,.06), rgba(138,154,130,.04));
  border: 1rpx solid rgba(199,91,38,.16);
  border-radius: 24rpx;
  display: flex; align-items: center; gap: 14rpx;
  box-shadow: 0 6rpx 18rpx rgba(199,91,38,.06);
  backdrop-filter: blur(12rpx);
  &:active { background: rgba(199,91,38,.1); transform: scale(.985); }
  &__text { flex: 1; font-size: 26rpx; color: $blue; font-weight: 600; }

  &--dark {
    background: rgba(199,91,38,.10);
    border-color: rgba(199,91,38,.24);
  }
}

// ===== 回到底部 =====
.ac-to-bottom {
  position: fixed; right: 36rpx; bottom: 260rpx;
  width: 64rpx; height: 64rpx; border-radius: 50%;
  background: rgba(255,255,255,.9);
  border: 1rpx solid rgba(255,255,255,.6);
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4rpx 16rpx rgba(0,0,0,.12);
  backdrop-filter: blur(16rpx);
  z-index: 20;
  transition: transform .15s;
  &:active { transform: scale(.9); }
}

// ===== 输入区 =====
.ac-input-area {
  position: relative;
  z-index: 2;
  margin: 0 14rpx 12rpx;
  background: rgba(255,255,255,.82);
  border: 1rpx solid rgba(255,255,255,.9);
  border-radius: 32rpx 32rpx 28rpx 28rpx;
  padding: 18rpx 22rpx 0;
  flex-shrink: 0;
  backdrop-filter: blur(28rpx);
  box-shadow:
    0 -6rpx 30rpx rgba(42,38,34,.04),
    0 2rpx 0 rgba(255,255,255,.6) inset;
  transition: background .2s, border-color .2s;

  &--dark {
    background: rgba(26,23,20,.86);
    border-color: rgba(139,131,120,.08);
    box-shadow:
      0 -6rpx 30rpx rgba(20,17,15,.18),
      0 2rpx 0 rgba(139,131,120,.04) inset;
  }
}
.ac-input-row { display: flex; align-items: flex-end; gap: 12rpx; }
.ac-input-box {
  flex: 1;
  background: rgba(244,247,253,.9);
  border: 1.5rpx solid rgba(201,192,180,.7);
  border-radius: 28rpx;
  padding: 20rpx 24rpx;
  position: relative;
  box-shadow: inset 0 1rpx 0 rgba(255,255,255,.95);
  transition: border-color .2s, box-shadow .2s, background .2s;
  &.focused {
    border-color: rgba(199,91,38,.4);
    box-shadow:
      0 0 0 6rpx rgba(199,91,38,.06),
      0 14rpx 32rpx rgba(199,91,38,.08);
    background: $white;
  }

  &--dark {
    background: rgba(30,41,59,.8);
    border-color: $dark-border;
    box-shadow: inset 0 1rpx 0 rgba(139,131,120,.04);
    &.focused {
      border-color: rgba(219,145,102,.3);
      background: $dark-card;
    }
  }
}
.ac-textarea {
  width: 100%;
  font-size: 28rpx;
  line-height: 1.7;
  background: transparent;
  color: $text;
  min-height: 44rpx;
  max-height: 200rpx;

  &--dark { color: $dark-text; }
}
.ac-textarea-placeholder {
  color: $text-xs;
}
.ac-char-count {
  position: absolute;
  right: 18rpx;
  bottom: 10rpx;
  font-size: 20rpx;
  color: $text-xs;

  &--dark { color: $dark-text-s; }
}
.ac-send-btn {
  width: 74rpx; height: 74rpx; border-radius: 50%;
  background: rgba(201,192,180,.7);
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
  transition: all .2s;
  &--on   {
    background: linear-gradient(135deg, #C75B26 0%, #D2703A 55%, #8A9A82 100%);
    box-shadow: 0 12rpx 28rpx rgba(199,91,38,.26);
  }
  &--stop { background: #ef4444; }
  &:active { transform: scale(.9); }
}
.ac-stop-icon { width: 22rpx; height: 22rpx; background: #fff; border-radius: 4rpx; }
.ac-input-hint {
  display: block;
  text-align: center;
  font-size: 20rpx;
  color: $text-xs;
  padding: 12rpx 0 16rpx;

  &--dark { color: $dark-text-s; }
}

// ===== 工具栏按钮 =====
.ac-tb-btn {
  width: 60rpx; height: 60rpx;
  display: flex; align-items: center; justify-content: center;
  border-radius: 12rpx; flex-shrink: 0;
  transition: background .15s;
  &:active { background: $bg; }
  &--voice.ac-tb-btn--recording {
    background: $blue;
    animation: recordPulse 1s infinite;
  }

  &--dark {
    &:active { background: $dark-card; }
  }
}
@keyframes recordPulse {
  0%,100% { box-shadow: 0 0 0 0 rgba(199,91,38,.3); }
  50%      { box-shadow: 0 0 0 8rpx rgba(199,91,38,0); }
}

// ===== 语音录制浮层 =====
.ac-voice-overlay {
  position: fixed; inset: 0; z-index: 50;
  background: rgba(20,17,15,.58);
  display: flex; align-items: flex-end; justify-content: center;
  padding-bottom: 220rpx;
  backdrop-filter: blur(6rpx);
}
.ac-voice-panel {
  background: rgba(255,255,255,.96);
  border-radius: 36rpx;
  padding: 52rpx 64rpx 44rpx;
  display: flex; flex-direction: column; align-items: center;
  min-width: 500rpx;
  box-shadow: 0 24rpx 64rpx rgba(0,0,0,.22);
  backdrop-filter: blur(24rpx);
  border: 1rpx solid rgba(255,255,255,.8);
}
.ac-voice-anim {
  display: flex; align-items: flex-end; gap: 10rpx; height: 64rpx; margin-bottom: 30rpx;
}
.ac-voice-bar {
  width: 12rpx; border-radius: 12rpx;
  background: linear-gradient(180deg, #B85B2E, #C75B26);
  animation: voiceBar .8s infinite alternate ease-in-out;
  min-height: 12rpx;
  box-shadow: 0 0 10rpx rgba(199,91,38,.25);
}
@keyframes voiceBar { from { height: 16rpx; } to { height: 60rpx; } }
.ac-voice-tip  { font-size: 32rpx; color: $text; font-weight: 600; margin-bottom: 12rpx; }
.ac-voice-hint { font-size: 24rpx; color: $text-s; margin-bottom: 26rpx; }
.ac-voice-cancel {
  font-size: 26rpx; color: #ef4444; font-weight: 500;
  padding: 10rpx 36rpx;
  border: 1.5rpx solid rgba(239,68,68,.4);
  border-radius: 40rpx;
  &:active { opacity: .7; background: rgba(239,68,68,.05); }
}

// ===== 图片预览条 =====
.ac-img-preview-bar {
  display: flex; gap: 14rpx;
  padding: 14rpx 24rpx;
  background: rgba(255,255,255,.85);
  border-top: 1rpx solid $border;
  flex-shrink: 0;
  backdrop-filter: blur(16rpx);
  transition: background .2s, border-color .2s;

  &--dark {
    background: $dark-card;
    border-color: $dark-border;
  }
}
.ac-img-preview-item {
  position: relative; width: 104rpx; height: 104rpx;
  border-radius: 16rpx; overflow: hidden; flex-shrink: 0;
  border: 2rpx solid rgba(255,255,255,.5);
  box-shadow: 0 4rpx 12rpx rgba(0,0,0,.1);
}
.ac-img-preview-thumb { width: 100%; height: 100%; }
.ac-img-preview-del {
  position: absolute; top: 4rpx; right: 4rpx;
  width: 34rpx; height: 34rpx;
  background: rgba(0,0,0,.55); border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  backdrop-filter: blur(4px);
}

// ===== 图片气泡 =====
.ac-img-bubble-wrap { max-width: 82%; }
.ac-img-bubble {
  display: flex; flex-wrap: wrap; gap: 10rpx;
  max-width: 420rpx;
}
.ac-img-thumb {
  width: 184rpx; height: 184rpx;
  border-radius: 16rpx;
  box-shadow: 0 4rpx 14rpx rgba(0,0,0,.1);
  &:active { opacity: .8; transform: scale(.96); }
}

// ===== 景点图片流 =====
.ac-spot-photos {
  width: 100%;
  margin-top: 6rpx;

  &__title {
    font-size: 26rpx;
    font-weight: 600;
    color: $text;
    margin-bottom: 14rpx;
    padding: 0 6rpx;
  }

  &__scroll {
    width: 100%;
  }

  &__row {
    display: flex;
    flex-direction: row;
    gap: 18rpx;
    padding-bottom: 10rpx;
    white-space: nowrap;
  }
}

.ac-spot-photo-card {
  display: inline-flex;
  flex-direction: column;
  width: 228rpx;
  border-radius: 20rpx;
  overflow: hidden;
  background: $white;
  box-shadow: 0 6rpx 20rpx rgba(0,0,0,.08);
  border: 1rpx solid $border;
  flex-shrink: 0;
  transition: all .18s;
  &:active { transform: scale(.95); box-shadow: 0 10rpx 26rpx rgba(0,0,0,.12); }

  &__img-wrap {
    position: relative;
    width: 228rpx;
    height: 164rpx;
    flex-shrink: 0;
  }

  &__img {
    width: 220rpx;
    height: 160rpx;
    display: block;
  }

  &__province {
    position: absolute;
    bottom: 8rpx;
    left: 8rpx;
    background: rgba(0,0,0,.45);
    color: #fff;
    font-size: 18rpx;
    padding: 2rpx 10rpx;
    border-radius: 20rpx;
    backdrop-filter: blur(4px);
  }

  &__info {
    padding: 12rpx 14rpx 10rpx;
    display: flex;
    flex-direction: column;
    gap: 4rpx;
  }

  &__name {
    font-size: 24rpx;
    font-weight: 600;
    color: $text;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__meta {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  &__rate {
    font-size: 20rpx;
    color: #f59e0b;
    font-weight: 600;
  }

  &__price {
    font-size: 20rpx;
    color: #ef4444;
    font-weight: 500;
  }

  &__btn {
    margin-top: 6rpx;
    font-size: 20rpx;
    color: #C75B26;
    font-weight: 500;
    letter-spacing: 0.5rpx;
  }
}

// ===== RAG 游记来源卡片 =====
.ac-rag-sources {
  width: 100%;
  margin-top: 10rpx;
  padding: 18rpx 0 6rpx;
  border-top: 1rpx solid rgba(221,212,200,.6);

  &--dark { border-color: $dark-border; }

  &__header {
    display: flex;
    align-items: center;
    gap: 10rpx;
    margin-bottom: 18rpx;
    padding: 0 6rpx;
  }

  &__label {
    font-size: 24rpx;
    font-weight: 600;
    color: $text-s;
    .ac-rag-sources--dark & { color: $dark-text-s; }
  }

  &__scroll { width: 100%; }

  &__row {
    display: flex;
    flex-direction: row;
    gap: 16rpx;
    padding-bottom: 8rpx;
    white-space: nowrap;
  }
}

.ac-rag-src-card {
  display: inline-flex;
  flex-direction: column;
  width: 284rpx;
  flex-shrink: 0;
  border-radius: 20rpx;
  padding: 20rpx 22rpx;
  background: $white;
  border: 1rpx solid $border;
  box-shadow: 0 4rpx 16rpx rgba(0,0,0,.05);
  white-space: normal;
  vertical-align: top;
  transition: all .15s;
  &:active { opacity: .85; transform: scale(.97); }

  &--dark {
    background: $dark-card;
    border-color: $dark-border;
  }

  &__top { margin-bottom: 8rpx; }

  &__title {
    display: block;
    font-size: 26rpx;
    font-weight: 600;
    color: $text;
    line-height: 1.4;
    overflow: hidden;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    .ac-rag-src-card--dark & { color: $dark-text; }
  }

  &__meta {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 10rpx;
  }

  &__author {
    font-size: 22rpx;
    color: $text-s;
    max-width: 160rpx;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    .ac-rag-src-card--dark & { color: $dark-text-s; }
  }

  &__like {
    display: flex;
    align-items: center;
    gap: 4rpx;
    font-size: 22rpx;
    color: #ff4757;
  }

  &__excerpt {
    display: block;
    font-size: 22rpx;
    color: $text-s;
    line-height: 1.5;
    overflow: hidden;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    margin-bottom: 10rpx;
    .ac-rag-src-card--dark & { color: $dark-text-s; }
  }

  &__loc {
    display: flex;
    align-items: center;
    gap: 4rpx;
    font-size: 20rpx;
    color: #8B8378;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

// ===== 天气/节假日感知卡片 =====
.ac-weather-card {
  width: 100%;
  border-radius: 20rpx;
  padding: 22rpx 26rpx;
  margin-top: 10rpx;
  border-left: 6rpx solid #f59e0b;
  background: linear-gradient(160deg, #fffbeb, #fffef5);
  box-shadow: 0 4rpx 16rpx rgba(245,158,11,.06);

  &--dark {
    background: rgba(245,158,11,.10);
    border-color: #f59e0b;
  }

  // 天气预警：红橙色
  &--warning {
    border-color: #ef4444;
    background: #fef2f2;
    &.ac-weather-card--dark { background: rgba(239,68,68,.12); border-color: #ef4444; }
  }

  // 节假日高峰：琥珀色（默认）
  &--peak {
    border-color: #f59e0b;
    background: #fffbeb;
    &.ac-weather-card--dark { background: rgba(245,158,11,.12); }
  }

  // 普通天气提示：蓝色
  &--normal {
    border-color: #C75B26;
    background: #F9EFE5;
    &.ac-weather-card--dark { background: rgba(199,91,38,.12); border-color: #C75B26; }
  }

  &__header {
    display: flex;
    align-items: center;
    gap: 10rpx;
    margin-bottom: 12rpx;
  }

  &__icon {
    font-size: 32rpx;
  }

  &__title {
    font-size: 28rpx;
    font-weight: 600;
    color: #92400e;
    .ac-weather-card--warning & { color: #991b1b; }
    .ac-weather-card--normal  & { color: #A8471C; }
    .ac-weather-card--dark &   { color: #fbbf24; }
  }

  &__body {
    display: block;
    font-size: 24rpx;
    color: #78350f;
    line-height: 1.6;
    margin-bottom: 14rpx;
    .ac-weather-card--warning & { color: #7f1d1d; }
    .ac-weather-card--dark &   { color: #fde68a; }
  }

  &__tags {
    display: flex;
    flex-wrap: wrap;
    gap: 10rpx;
  }

  &__tag {
    font-size: 20rpx;
    padding: 4rpx 14rpx;
    border-radius: 20rpx;
    background: rgba(245,158,11,.18);
    color: #92400e;
    .ac-weather-card--warning & { background: rgba(239,68,68,.15); color: #991b1b; }
    .ac-weather-card--normal  & { background: rgba(199,91,38,.15); color: #A8471C; }
    .ac-weather-card--dark &   { background: rgba(251,191,36,.2);  color: #fbbf24; }
  }
}

// ===== 周边服务卡片 =====
.ac-service-card {
  margin: 18rpx 0;
  background: #fff;
  border-radius: 24rpx;
  overflow: hidden;
  box-shadow:
    0 8rpx 28rpx rgba(0,0,0,.06),
    0 0 0 1rpx rgba(0,0,0,.03);
  border: 1rpx solid #DDD4C8;

  &__header {
    padding: 26rpx 30rpx 14rpx;
    border-bottom: 1rpx solid #F2EBDF;
  }

  &__title {
    font-size: 28rpx;
    font-weight: 700;
    color: #2A2622;
  }
}

.ac-service-group {
  padding: 16rpx 0 0;

  &__label {
    display: block;
    font-size: 22rpx;
    color: #6B6358;
    font-weight: 600;
    padding: 0 28rpx 12rpx;
    text-transform: uppercase;
    letter-spacing: 1px;
  }
}

.ac-service-item {
  display: flex;
  align-items: center;
  gap: 22rpx;
  padding: 22rpx 30rpx;
  transition: all .15s;
  border-bottom: 1rpx solid rgba(241,245,249,.8);

  &:last-child { border-bottom: none; }

  &:active { background: rgba(248,250,252,.8); transform: scale(.99); }

  &--dark {
    background: #2A2622;
    border-bottom-color: #3A342E;
    &:active { background: #273548; }
  }

  &__avatar {
    width: 92rpx;
    height: 92rpx;
    border-radius: 50%;
    flex-shrink: 0;
    background: #F2EBDF;
  }

  &__info {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 6rpx;
  }

  &__name {
    font-size: 28rpx;
    font-weight: 600;
    color: #2A2622;
    .ac-service-item--dark & { color: #DDD4C8; }
  }

  &__meta {
    font-size: 22rpx;
    color: #6B6358;
    .ac-service-item--dark & { color: #8B8378; }
  }

  &__city {
    font-size: 20rpx;
    color: #8B8378;
    .ac-service-item--dark & { color: #6B6358; }
  }

  &__btn {
    flex-shrink: 0;
    font-size: 22rpx;
    color: #fff;
    font-weight: 600;
    padding: 12rpx 24rpx;
    background: linear-gradient(135deg, #C75B26, #D2703A);
    border-radius: 30rpx;
    white-space: nowrap;
    box-shadow: 0 4rpx 12rpx rgba(199,91,38,.18);
    transition: all .15s;
    &:active { transform: scale(.94); opacity: .85; }
  }
}

// ===== 预算卡片 =====
.ac-budget-card {
  margin: 18rpx 0;
  background: #fff;
  border-radius: 24rpx;
  overflow: hidden;
  box-shadow:
    0 8rpx 28rpx rgba(0,0,0,.06),
    0 0 0 1rpx rgba(0,0,0,.03);
  border: 1rpx solid #DDD4C8;

  &--dark {
    background: #2A2622;
    border-color: #3A342E;
    box-shadow: 0 8rpx 28rpx rgba(0,0,0,.18);
  }

  &__header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 26rpx 30rpx 18rpx;
    border-bottom: 1rpx solid #F2EBDF;
    .ac-budget-card--dark & { border-bottom-color: #3A342E; }
  }

  &__title-row {
    display: flex;
    align-items: center;
    gap: 10rpx;
  }

  &__icon { font-size: 32rpx; }

  &__title {
    font-size: 28rpx;
    font-weight: 700;
    color: #2A2622;
    .ac-budget-card--dark & { color: #DDD4C8; }
  }

  &__theme-tag {
    font-size: 20rpx;
    padding: 4rpx 16rpx;
    border-radius: 20rpx;
    background: #F9EFE5;
    color: #C75B26;
    font-weight: 600;
    .ac-budget-card--dark & { background: rgba(199,91,38,.15); color: #DB9166; }
  }

  &__total {
    padding: 24rpx 28rpx 16rpx;
    display: flex;
    align-items: flex-end;
    gap: 16rpx;
  }

  &__total-main {
    display: flex;
    align-items: baseline;
    gap: 4rpx;
  }

  &__currency {
    font-size: 28rpx;
    font-weight: 700;
    color: #D2703A;
  }

  &__amount {
    font-size: 56rpx;
    font-weight: 800;
    color: #D2703A;
    line-height: 1;
    .ac-budget-card--dark & { color: #DB9166; }
  }

  &__per-person {
    font-size: 22rpx;
    color: #8B8378;
    margin-bottom: 6rpx;
    .ac-budget-card--dark & { color: #6B6358; }
  }

  &__footer {
    padding: 16rpx 28rpx 24rpx;
    border-top: 1rpx solid #F2EBDF;
    .ac-budget-card--dark & { border-top-color: #3A342E; }
  }
}

.ac-budget-bars {
  padding: 0 28rpx 20rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.ac-budget-bar-item {
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.ac-budget-bar-label {
  width: 120rpx;
  font-size: 22rpx;
  color: #6B6358;
  flex-shrink: 0;
  .ac-budget-card--dark & { color: #8B8378; }
}

.ac-budget-bar-track {
  flex: 1;
  height: 12rpx;
  background: #F2EBDF;
  border-radius: 6rpx;
  overflow: hidden;
  .ac-budget-card--dark & { background: #3A342E; }
}

.ac-budget-bar-fill {
  height: 100%;
  border-radius: 6rpx;
  transition: width .4s ease;
  min-width: 4rpx;

  &--tickets   { background: linear-gradient(90deg, #f59e0b, #fbbf24); }
  &--hotel     { background: linear-gradient(90deg, #D2703A, #DB9166); }
  &--food      { background: linear-gradient(90deg, #10b981, #34d399); }
  &--transport { background: linear-gradient(90deg, #8b5cf6, #8A9A82); }
  &--misc      { background: linear-gradient(90deg, #8B8378, #C9C0B4); }
}

.ac-budget-bar-amount {
  width: 100rpx;
  font-size: 22rpx;
  color: #374151;
  text-align: right;
  flex-shrink: 0;
  font-weight: 600;
  .ac-budget-card--dark & { color: #C9C0B4; }
}

.ac-budget-tips {
  margin: 0 28rpx 20rpx;
  padding: 20rpx;
  background: #fffbeb;
  border-radius: 12rpx;
  border: 1rpx solid #fde68a;
  .ac-budget-card--dark & { background: rgba(251,191,36,.08); border-color: rgba(251,191,36,.2); }

  &__title {
    display: block;
    font-size: 24rpx;
    font-weight: 600;
    color: #92400e;
    margin-bottom: 12rpx;
    .ac-budget-card--dark & { color: #fbbf24; }
  }
}

.ac-budget-tip-item {
  display: flex;
  align-items: flex-start;
  gap: 8rpx;
  margin-bottom: 8rpx;
}

.ac-budget-tip-dot {
  color: #f59e0b;
  font-size: 24rpx;
  flex-shrink: 0;
}

.ac-budget-tip-text {
  font-size: 22rpx;
  color: #78350f;
  line-height: 1.6;
  .ac-budget-card--dark & { color: #fde68a; }
}

.ac-budget-recalc-btn {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  padding: 14rpx 30rpx;
  border: 1.5rpx solid $blue;
  border-radius: 32rpx;
  background: $blue-l;
  color: $blue;
  font-size: 24rpx;
  font-weight: 600;
  transition: all .15s;
  box-shadow: 0 4rpx 12rpx rgba(199,91,38,.08);
  .ac-budget-card--dark & { color: #DB9166; border-color: #DB9166; background: rgba(199,91,38,.08); }
  &:active { opacity: 0.7; transform: scale(.95); }
}

// ===== 本地达人私藏卡片 =====
.ac-local-spot-card {
  margin: 18rpx 0;
  background: linear-gradient(160deg, #FFF8F0, #FFFBF5);
  border-radius: 24rpx;
  overflow: hidden;
  box-shadow:
    0 8rpx 28rpx rgba(249,115,22,.06),
    0 0 0 1rpx rgba(249,115,22,.08);
  border-left: 6rpx solid #F97316;

  &__header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 20rpx 28rpx 14rpx;
    border-bottom: 1rpx solid #FED7AA;
  }

  &__title {
    font-size: 28rpx;
    font-weight: 700;
    color: #9a3412;
  }

  &__sub {
    font-size: 20rpx;
    color: #ea580c;
    background: rgba(249,115,22,.1);
    padding: 4rpx 14rpx;
    border-radius: 20rpx;
  }
}

.ac-local-spot-item {
  display: flex;
  gap: 20rpx;
  padding: 20rpx 28rpx;
  border-bottom: 1rpx solid #FED7AA;

  &:last-child { border-bottom: none; }

  &:active { background: #FEF3C7; }

  &--dark {
    background: #1c1208;
    border-bottom-color: #44220a;
    &:active { background: #2a1a0a; }
  }

  &__left { flex-shrink: 0; }

  &__img {
    width: 100rpx;
    height: 100rpx;
    border-radius: 12rpx;
    background: #FED7AA;
    display: flex;
    align-items: center;
    justify-content: center;

    &--placeholder {
      font-size: 40rpx;
    }
  }

  &__body {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 8rpx;
  }

  &__name-row {
    display: flex;
    align-items: center;
    gap: 10rpx;
    flex-wrap: wrap;
  }

  &__name {
    font-size: 28rpx;
    font-weight: 700;
    color: #2A2622;
    .ac-local-spot-item--dark & { color: #fde8c8; }
  }

  &__badge {
    font-size: 18rpx;
    padding: 2rpx 12rpx;
    border-radius: 20rpx;
    background: rgba(34,197,94,.12);
    color: #15803d;
    font-weight: 600;
  }

  &__featured {
    font-size: 18rpx;
    padding: 2rpx 12rpx;
    border-radius: 20rpx;
    background: rgba(249,115,22,.15);
    color: #c2410c;
    font-weight: 600;
  }

  &__meta {
    display: flex;
    flex-direction: column;
    gap: 4rpx;
  }

  &__addr {
    font-size: 22rpx;
    color: #6B6358;
    .ac-local-spot-item--dark & { color: #8B8378; }
  }

  &__category {
    font-size: 20rpx;
    color: #8B8378;
    .ac-local-spot-item--dark & { color: #6B6358; }
  }

  &__tips {
    font-size: 22rpx;
    color: #78350f;
    line-height: 1.5;
    font-style: italic;
    .ac-local-spot-item--dark & { color: #fbbf24; }
  }

  &__source {
    display: flex;
    align-items: center;
    font-size: 20rpx;
    color: #8B8378;
    margin-top: 4rpx;
    .ac-local-spot-item--dark & { color: #6B6358; }
  }

  &__source-link {
    color: #ea580c;
    .ac-local-spot-item--dark & { color: #fb923c; }
  }
}

// ===== + 展开按钮 =====
.ac-plus-btn {
  width: 74rpx; height: 74rpx;
  border-radius: 50%;
  border: 1.5rpx solid rgba(201,192,180,.7);
  background: rgba(255,255,255,.9);
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
  box-shadow:
    0 8rpx 20rpx rgba(58,52,46,.06),
    inset 0 1rpx 0 rgba(255,255,255,.9);
  transition: all .2s;
  &:active { background: $bg; transform: scale(.92); }

  &--active {
    border-color: $blue;
    background: linear-gradient(135deg, rgba(199,91,38,.1), rgba(138,154,130,.08));
    transform: rotate(45deg);
    box-shadow: 0 8rpx 22rpx rgba(199,91,38,.12);
  }

  &--dark {
    background: $dark-card;
    border-color: $dark-border;
    box-shadow: 0 8rpx 20rpx rgba(20,17,15,.16);
    &.ac-plus-btn--active { background: rgba(199,91,38,.15); border-color: $blue; }
  }

  &__icon {
    font-size: 38rpx;
    font-weight: 300;
    color: $text-s;
    line-height: 1;
    transition: color .15s;
    .ac-plus-btn--active & { color: $blue; }
    .ac-plus-btn--dark & { color: $dark-text-s; }
  }
}

// ===== 工具菜单浮层 =====
.ac-tool-overlay {
  position: fixed; inset: 0; z-index: 90;
  background: rgba(20,17,15,.25);
  backdrop-filter: blur(3rpx);
}

// ===== 工具菜单面板 =====
.ac-tool-menu {
  position: fixed;
  left: 24rpx; right: 24rpx;
  bottom: 170rpx;
  background: rgba(255,255,255,.94);
  border-radius: 28rpx;
  box-shadow:
    0 16rpx 48rpx rgba(26,23,20,.14),
    0 0 0 1rpx rgba(255,255,255,.6) inset;
  border: 1rpx solid rgba(255,255,255,.8);
  z-index: 91;
  overflow: hidden;
  backdrop-filter: blur(30rpx);
  animation: toolMenuIn .2s cubic-bezier(.32,1,.24,1);

  &--dark {
    background: rgba(26,23,20,.94);
    border-color: rgba(139,131,120,.08);
    box-shadow: 0 16rpx 48rpx rgba(20,17,15,.32);
  }
}
@keyframes toolMenuIn {
  from { opacity: 0; transform: translateY(16rpx) scale(.96); }
  to   { opacity: 1; transform: translateY(0) scale(1); }
}

// ===== 工具菜单项 =====
.ac-tool-item {
  display: flex;
  align-items: center;
  gap: 22rpx;
  padding: 26rpx 30rpx;
  border-bottom: 1rpx solid rgba(221,212,200,.5);
  transition: background .15s;
  &:last-child { border-bottom: none; }
  &:active { background: rgba(199,91,38,.04); }
  .ac-tool-menu--dark & { border-bottom-color: rgba(51,65,85,.4); }
  .ac-tool-menu--dark &:active { background: rgba(139,131,120,.06); }

  &__icon {
    width: 76rpx; height: 76rpx;
    border-radius: 20rpx;
    display: flex; align-items: center; justify-content: center;
    font-size: 34rpx; flex-shrink: 0;
    box-shadow: 0 4rpx 12rpx rgba(0,0,0,.04);

    &--blue   { background: linear-gradient(135deg, #F9EFE5, #dbeafe); }
    &--green  { background: linear-gradient(135deg, #f0fdf4, #dcfce7); }
    &--purple { background: linear-gradient(135deg, #faf5ff, #f3e8ff); }
    &--orange { background: linear-gradient(135deg, #fff7ed, #ffedd5); }
    &--red    { background: linear-gradient(135deg, #fef2f2, #fee2e2); }
    &--violet { background: linear-gradient(135deg, #f5f3ff, #ede9fe); }
  }

  &__info {
    flex: 1; min-width: 0;
    display: flex; flex-direction: column; gap: 6rpx;
  }

  &__label {
    font-size: 28rpx; font-weight: 600; color: $text;
    .ac-tool-menu--dark & { color: $dark-text; }
  }

  &__desc {
    font-size: 22rpx; color: $text-s;
    .ac-tool-menu--dark & { color: $dark-text-s; }
  }

  &__badge {
    min-width: 38rpx; height: 38rpx; border-radius: 19rpx;
    background: linear-gradient(135deg, $blue, #D2703A);
    color: #fff;
    font-size: 20rpx; font-weight: 700;
    display: flex; align-items: center; justify-content: center;
    padding: 0 12rpx;
    flex-shrink: 0;
    box-shadow: 0 4rpx 10rpx rgba(199,91,38,.25);
  }

  &__soon {
    font-size: 20rpx; color: $text-xs; font-weight: 500;
    background: $bg; border-radius: 22rpx;
    padding: 6rpx 16rpx; flex-shrink: 0;
    border: 1rpx solid $border;
    .ac-tool-menu--dark & { background: $dark-bg; color: $dark-text-s; border-color: $dark-border; }
  }

  &__toggle {
    width: 92rpx; height: 50rpx;
    border-radius: 25rpx;
    background: #C9C0B4;
    position: relative;
    flex-shrink: 0;
    transition: background .25s;

    &--on { background: $blue; }

    &-dot {
      position: absolute;
      top: 5rpx; left: 5rpx;
      width: 40rpx; height: 40rpx;
      border-radius: 50%;
      background: #fff;
      box-shadow: 0 2rpx 8rpx rgba(0,0,0,.16);
      transition: transform .25s cubic-bezier(.32,1,.24,1);
      .ac-tool-item__toggle--on & { transform: translateX(42rpx); }
    }
  }

  &__arrow {
    font-size: 38rpx; color: $text-xs; flex-shrink: 0;
    .ac-tool-menu--dark & { color: $dark-text-s; }
  }
}

// ===== 深度思考模式标签行 =====
.ac-mode-tags {
  display: flex; gap: 14rpx;
  padding: 0 0 12rpx;
  flex-wrap: wrap;
}
.ac-mode-tag {
  display: inline-flex; align-items: center; gap: 10rpx;
  padding: 10rpx 20rpx 10rpx 16rpx;
  border-radius: 32rpx;
  transition: all .15s;
  &:active { opacity: .7; transform: scale(.95); }

  &--think {
    background: linear-gradient(135deg, #faf5ff, #f3e8ff);
    border: 1.5rpx solid rgba(167,139,250,.3);
    box-shadow: 0 4rpx 12rpx rgba(138,154,130,.06);
  }

  &__icon { font-size: 26rpx; }
  &__label { font-size: 24rpx; font-weight: 600; color: #8A9A82; }
  &__close {
    font-size: 26rpx; color: #8A9A82; margin-left: 4rpx;
    font-weight: 700; line-height: 1;
  }
}

// ===== 多人协作面板 =====
$violet: #8A9A82;
$violet-l: #f5f3ff;
.ac-collab-overlay {
  position: fixed; inset: 0;
  background: rgba(20,17,15,.48);
  z-index: 900;
  backdrop-filter: blur(4rpx);
}
.ac-collab-panel {
  position: fixed; left: 0; right: 0; bottom: 0;
  background: rgba(255,255,255,.96);
  border-radius: 32rpx 32rpx 0 0;
  padding: 0 36rpx 52rpx;
  z-index: 901;
  transform: translateY(100%);
  transition: transform .32s cubic-bezier(.32,1,.24,1);
  backdrop-filter: blur(30rpx);
  box-shadow: 0 -16rpx 48rpx rgba(26,23,20,.14);

  &--show { transform: translateY(0); }

  &--dark {
    background: rgba(26,23,20,.96);
    .ac-collab-panel__desc { color: $dark-text-s; }
    .ac-collab-field__label { color: $dark-text-s; }
    .ac-collab-input { background: $dark-bg; border-color: $dark-border; color: $dark-text; }
    .ac-collab-info-item__text { color: $dark-text-s; }
  }

  &__handle {
    width: 72rpx; height: 8rpx; background: #C9C0B4;
    border-radius: 4rpx; margin: 20rpx auto 22rpx;
  }
  &__header {
    display: flex; align-items: center; justify-content: space-between;
    margin-bottom: 14rpx;
  }
  &__title { font-size: 34rpx; font-weight: 700; color: $text; }
  &__close {
    width: 60rpx; height: 60rpx;
    display: flex; align-items: center; justify-content: center;
    border-radius: 50%; background: $bg;
    &:active { background: darken($bg, 5%); transform: scale(.92); }
  }
  &__desc {
    font-size: 26rpx; color: $text-s; line-height: 1.6;
    margin-bottom: 26rpx; display: block;
  }
}

// Tab
.ac-collab-tabs {
  display: flex; gap: 14rpx; margin-bottom: 26rpx;
}
.ac-collab-tab {
  flex: 1; height: 76rpx;
  display: flex; align-items: center; justify-content: center;
  border: 2rpx solid $border; border-radius: 18rpx;
  font-size: 26rpx; color: $text-s; background: $bg; font-weight: 500;
  transition: all .15s;
  &--active {
    border-color: $violet; background: $violet-l; color: $violet; font-weight: 700;
    box-shadow: 0 4rpx 14rpx rgba(138,154,130,.1);
  }
  &--dark {
    background: $dark-bg; border-color: $dark-border; color: $dark-text-s;
    &.ac-collab-tab--active { background: rgba(138,154,130,.15); border-color: $violet; color: $violet; }
  }
}

// 表单
.ac-collab-form { /* container */ }
.ac-collab-field {
  margin-bottom: 22rpx;
  &__label { font-size: 24rpx; font-weight: 600; color: $text-s; margin-bottom: 10rpx; display: block; }
}
.ac-collab-input {
  width: 100%; height: 84rpx;
  background: $bg; border: 1.5rpx solid $border; border-radius: 16rpx;
  padding: 0 26rpx; font-size: 28rpx; color: $text;
  box-sizing: border-box;
  &--dark { background: $dark-bg; border-color: $dark-border; color: $dark-text; }
  &--code { font-size: 42rpx; font-weight: 700; text-align: center; letter-spacing: 10rpx; }
}

// 说明行
.ac-collab-info-row {
  display: flex; flex-direction: column; gap: 14rpx;
  margin-bottom: 30rpx;
  background: linear-gradient(135deg, $violet-l, rgba(237,233,254,.6));
  border-radius: 18rpx; padding: 22rpx 26rpx;
  border: 1rpx solid rgba(138,154,130,.12);
}
.ac-collab-info-item {
  display: flex; align-items: center; gap: 14rpx;
  &__icon { font-size: 28rpx; }
  &__text { font-size: 26rpx; color: $text-s; }
}

// 提交按钮
.ac-collab-submit {
  width: 100%; height: 92rpx;
  border-radius: 22rpx;
  display: flex; align-items: center; justify-content: center;
  font-size: 30rpx; font-weight: 700; color: $white;
  letter-spacing: 1rpx;
  transition: all .15s;
  &--create {
    background: linear-gradient(135deg, $violet, #a855f7);
    box-shadow: 0 10rpx 24rpx rgba(138,154,130,.22);
    &:active { opacity: .88; transform: scale(.98); }
  }
  &--join {
    background: linear-gradient(135deg, $blue, #D2703A);
    box-shadow: 0 10rpx 24rpx rgba(199,91,38,.22);
    &:active { opacity: .88; transform: scale(.98); }
  }
  &--disabled { opacity: .5; }
}
</style>
