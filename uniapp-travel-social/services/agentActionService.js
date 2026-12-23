import agentService from './agentService.js';

const BASE_URL = 'http://127.0.0.1:8082';

/**
 * 发起独立业务 API 请求（不走 Agent 链路，直接调 Controller）
 * 用于 Execute 阶段：用户确认后调真正的业务接口
 */
const businessRequest = (url, method = 'POST', data = {}) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token');
    uni.request({
      url: BASE_URL + url,
      method,
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
      },
      data,
      success: (res) => {
        if (res.statusCode >= 200 && res.statusCode < 300) {
          resolve(res.data);
          return;
        }
        reject(new Error(res.data?.error || res.data?.msg || `请求失败: ${res.statusCode}`));
      },
      fail: (error) => {
        reject(new Error(error?.errMsg || '网络错误'));
      }
    });
  });
};

const needConfirmation = (action = {}) => {
  const payload = action.payload || {};
  return payload.requiresUserConfirmation === true || payload.autoExecute === false;
};

const modalConfirm = ({ title, content, confirmText = '确认' }) => {
  return new Promise((resolve) => {
    uni.showModal({
      title,
      content,
      confirmText,
      cancelText: '取消',
      success: (res) => resolve(Boolean(res.confirm)),
      fail: () => resolve(false)
    });
  });
};

// ===== 执行器：每个 action.type 对应一个 =====

const executeConfirmedFareOrder = async (action = {}) => {
  const payload = action.payload || {};
  if (!payload.userId || !payload.fareId) {
    throw new Error('车票下单参数不完整：缺少 userId 或 fareId');
  }
  return businessRequest('/fareOrder/createOrder', 'POST', {
    userId: Number(payload.userId),
    fareId: Number(payload.fareId)
  });
};

const executeConfirmedHotelOrder = async (action = {}) => {
  const payload = action.payload || {};
  if (!payload.userId || !payload.hotelId) {
    throw new Error('酒店下单参数不完整：缺少 userId 或 hotelId');
  }
  const body = {
    userId: Number(payload.userId),
    hotelId: Number(payload.hotelId),
    totalPrice: payload.totalPrice || 0,
    checkinDate: payload.checkinDate || '',
    checkoutDate: payload.checkoutDate || ''
  };
  return businessRequest('/hotelOrder/createOrder', 'POST', body);
};

const executeConfirmedFoodOrder = async (action = {}) => {
  const payload = action.payload || {};
  if (!payload.userId || !payload.foodId) {
    throw new Error('美食下单参数不完整：缺少 userId 或 foodId');
  }
  return businessRequest('/foodOrder/createOrder', 'POST', {
    userId: Number(payload.userId),
    foodId: Number(payload.foodId),
    price: payload.price || 0
  });
};

const executePayOrder = async (action = {}) => {
  const payload = action.payload || {};
  const orderType = payload.orderType || 'shop';
  if (!payload.orderId) {
    throw new Error('支付订单参数不完整：缺少 orderId');
  }
  const urlMap = {
    shop: '/order/updateOrderStatus/' + payload.orderId,
    fare: '/fareOrder/payOrder',
    hotel: '/hotelOrder/payOrder',
    food: '/foodOrder/payOrder'
  };
  const url = urlMap[orderType] || urlMap.shop;
  const body = orderType === 'shop'
    ? {}
    : { id: Number(payload.orderId) };
  const method = orderType === 'shop' ? 'PUT' : 'POST';
  return businessRequest(url, method, body);
};

const executeCancelOrder = async (action = {}) => {
  const payload = action.payload || {};
  const orderType = payload.orderType || 'shop';
  if (!payload.orderId) {
    throw new Error('取消订单参数不完整：缺少 orderId');
  }
  const urlMap = {
    fare: '/fareOrder/cancelOrder',
    hotel: '/hotelOrder/cancelOrder',
    food: '/foodOrder/cancelOrder',
    taxi: '/api/taxi/order/cancel/' + payload.orderId
  };
  const url = urlMap[orderType] || '/fareOrder/cancelOrder';
  const body = { id: Number(payload.orderId) };
  return businessRequest(url, 'POST', body);
};

const executeRefundOrder = async (action = {}) => {
  // 退款走取消订单接口（项目当前没有独立退款接口）
  return executeCancelOrder(action);
};

const executeViewRoute = async (action = {}) => {
  // 仅导航跳转，不调 API
  uni.navigateTo({ url: '/routePages/route-list' });
  return { data: '已跳转到路线页面' };
};

const executeViewHotel = async (action = {}) => {
  uni.navigateTo({ url: '/hotelPages/hotel-list' });
  return { data: '已跳转到酒店页面' };
};

const executeViewFood = async (action = {}) => {
  uni.navigateTo({ url: '/foodPages/food-list' });
  return { data: '已跳转到美食页面' };
};

const executeViewTaxi = async (action = {}) => {
  uni.navigateTo({ url: '/taxiPages/taxi-order' });
  return { data: '已跳转到打车页面' };
};

const executeViewWallet = async (action = {}) => {
  uni.navigateTo({ url: '/walletPages/my-wallet' });
  return { data: '已跳转到钱包页面' };
};

// ===== 执行器映射表 =====
const executorMap = {
  // 确认下单类（需要用户确认后调业务API）
  confirm_create_fare_order: executeConfirmedFareOrder,
  confirm_create_hotel_order: executeConfirmedHotelOrder,
  confirm_create_food_order: executeConfirmedFoodOrder,
  // 确认支付/取消/退款（高风险，需要确认）
  confirm_pay_order: executePayOrder,
  confirm_cancel_order: executeCancelOrder,
  confirm_refund_order: executeRefundOrder,
  // 导航跳转类（低风险，直接跳转）
  view_route: executeViewRoute,
  view_hotel: executeViewHotel,
  view_food: executeViewFood,
  view_taxi: executeViewTaxi,
  view_wallet: executeViewWallet,
  view_product: async (action) => {
    const payload = action.payload || {};
    const productId = payload.productId || payload.id;
    if (productId) {
      uni.navigateTo({ url: '/shop/goods-detail?id=' + productId });
    }
    return { data: '已跳转到商品详情' };
  },
  view_order: async (action) => {
    uni.navigateTo({ url: '/minePages/order' });
    return { data: '已跳转到订单页面' };
  },
  contact_service: async (action) => {
    uni.navigateTo({ url: '/minePages/service' });
    return { data: '已跳转到客服页面' };
  },
  // 通用下单（agent intent 检测到下单意图但未指定类型）
  create_fare_order: executeConfirmedFareOrder,
  create_hotel_order: executeConfirmedHotelOrder,
  create_food_order: executeConfirmedFoodOrder
};

export const agentActionService = {
  needConfirmation,

  async execute(action = {}, options = {}) {
    if (!action.type) {
      throw new Error('action.type 必须提供');
    }

    const executor = executorMap[action.type];

    // 低风险 action（导航跳转类）直接执行，不需要弹窗确认
    const lowRiskTypes = ['view_route', 'view_hotel', 'view_food', 'view_taxi',
                          'view_wallet', 'view_product', 'view_order', 'contact_service'];
    if (lowRiskTypes.includes(action.type)) {
      if (executor) {
        return await executor(action);
      }
      throw new Error(`不支持的低风险 action: ${action.type}`);
    }

    // 高风险 action 需要用户确认
    if (!needConfirmation(action)) {
      // 没有确认标记的高风险操作，强制要求确认
      // 仍然弹窗以保证安全
    }

    const confirmed = await modalConfirm({
      title: options.title || action.label || '确认操作',
      content: options.content || `是否执行「${action.label || action.type}」操作？此操作将调用业务接口完成执行。`,
      confirmText: options.confirmText || '确认执行'
    });
    if (!confirmed) {
      return { cancelled: true };
    }

    if (executor) {
      return await executor(action);
    }

    throw new Error(`不支持的 agent action: ${action.type}`);
  }
};

export default agentActionService;
