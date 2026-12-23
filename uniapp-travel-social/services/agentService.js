// services/agentService.js
const BASE_URL = 'http://127.0.0.1:8082';

const request = (url, method = 'GET', data = {}) => {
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
        reject(new Error(res.data?.error || `request failed: ${res.statusCode}`));
      },
      fail: (error) => {
        reject(new Error(error?.errMsg || 'network error'));
      }
    });
  });
};

const uploadFile = (filePath) => {
  return new Promise((resolve, reject) => {
    if (!filePath) {
      reject(new Error('filePath is required'));
      return;
    }
    const token = uni.getStorageSync('token');
    uni.uploadFile({
      url: BASE_URL + '/upload',
      filePath,
      name: 'file',
      header: {
        'Authorization': token ? `Bearer ${token}` : ''
      },
      success: (res) => {
        try {
          const body = typeof res.data === 'string' ? JSON.parse(res.data) : res.data;
          const url = body?.data || body?.url || body?.path || body?.message || '';
          if (res.statusCode >= 200 && res.statusCode < 300 && url) {
            resolve(url);
            return;
          }
          reject(new Error(body?.msg || body?.error || 'upload failed'));
        } catch (error) {
          reject(new Error('upload response parse failed'));
        }
      },
      fail: (error) => {
        reject(new Error(error?.errMsg || 'upload failed'));
      }
    });
  });
};

const uploadAudio = (filePath) => {
  return new Promise((resolve, reject) => {
    if (!filePath) {
      reject(new Error('filePath is required'));
      return;
    }
    const token = uni.getStorageSync('token');
    uni.uploadFile({
      url: BASE_URL + '/api/agent/voice/text',
      filePath,
      name: 'audio',
      header: {
        'Authorization': token ? `Bearer ${token}` : ''
      },
      success: (res) => {
        try {
          const body = typeof res.data === 'string' ? JSON.parse(res.data) : res.data;
          if (res.statusCode >= 200 && res.statusCode < 300) {
            resolve(body);
            return;
          }
          reject(new Error(body?.error || body?.msg || 'voice recognition failed'));
        } catch (error) {
          reject(new Error('voice recognition response parse failed'));
        }
      },
      fail: (error) => {
        reject(new Error(error?.errMsg || 'voice recognition failed'));
      }
    });
  });
};

const normalizePayload = (params = {}, scene) => {
  if (!params.userId) {
    throw new Error('userId is required');
  }
  if (!params.message || !params.message.trim()) {
    throw new Error('message is required');
  }

  return {
    userId: String(params.userId).trim(),
    sessionId: params.sessionId || undefined,
    scene: params.scene || scene,
    currentPage: params.currentPage || '',
    message: params.message.trim(),
    context: params.context || {}
  };
};

export const agentService = {
  chat(params) {
    return request('/api/agent/chat', 'POST', normalizePayload(params, 'general_chat'));
  },

  checkStatus() {
    return request('/api/ai/status', 'GET');
  },

  createSession(params = {}) {
    if (!params.userId) {
      throw new Error('userId is required');
    }
    return request('/api/agent/sessions', 'POST', {
      userId: String(params.userId).trim(),
      title: params.title || '新对话'
    });
  },

  getSessions(userId) {
    if (!userId || !String(userId).trim()) {
      throw new Error('userId is required');
    }
    return request(`/api/agent/sessions/${String(userId).trim()}`, 'GET');
  },

  getRecords(sessionId) {
    if (!sessionId) {
      throw new Error('sessionId is required');
    }
    return request(`/api/agent/records/${sessionId}`, 'GET');
  },

  deleteSession(params = {}) {
    if (!params.sessionId) {
      throw new Error('sessionId is required');
    }
    if (!params.userId) {
      throw new Error('userId is required');
    }
    return request(`/api/agent/sessions/${params.sessionId}/${params.userId}`, 'DELETE');
  },

  clearRecords(params = {}) {
    if (!params.sessionId) {
      throw new Error('sessionId is required');
    }
    if (!params.userId) {
      throw new Error('userId is required');
    }
    return request(`/api/agent/records/${params.sessionId}/${params.userId}`, 'DELETE');
  },

  renameSession(params = {}) {
    if (!params.sessionId) {
      throw new Error('sessionId is required');
    }
    if (!params.title) {
      throw new Error('title is required');
    }
    return request(`/api/agent/sessions/${params.sessionId}/rename`, 'PUT', {
      userId: params.userId,
      title: params.title
    });
  },

  routeRecommend(params) {
    return request('/api/agent/route/recommend', 'POST', normalizePayload(params, 'route_recommend'));
  },

  generateRouteDraft(params = {}) {
    return request('/api/agent/route/generate-draft', 'POST', {
      userId: params.userId ? Number(params.userId) : undefined,
      sessionId: params.sessionId ? Number(params.sessionId) : undefined,
      question: params.question || params.message || '',
      startCity: params.startCity || '',
      destination: params.destination || '',
      days: params.days || undefined,
      budget: params.budget || undefined,
      preferences: Array.isArray(params.preferences) ? params.preferences : [],
      count: params.count || 1
    });
  },

  shopAssistant(params) {
    return request('/api/agent/shop/assistant', 'POST', normalizePayload(params, 'shop_customer_service'));
  },

  prepareOrderAction(params = {}) {
    if (!params.userId) {
      throw new Error('userId is required');
    }
    if (!params.orderId) {
      throw new Error('orderId is required');
    }
    return request('/api/agent/tools/order/prepare-action', 'POST', {
      userId: String(params.userId).trim(),
      sessionId: params.sessionId || undefined,
      orderId: Number(params.orderId),
      actionType: params.actionType || '',
      context: params.context || {}
    });
  },

  searchFareTickets(params = {}) {
    if (!params.userId) {
      throw new Error('userId is required');
    }
    return request('/api/agent/tools/fare/search', 'POST', {
      userId: String(params.userId).trim(),
      sessionId: params.sessionId || undefined,
      departureCity: params.departureCity || '',
      arrivalCity: params.arrivalCity || '',
      travelDate: params.travelDate || '',
      seatType: params.seatType || '',
      context: params.context || {}
    });
  },

  createFarePendingOrder(params = {}) {
    if (!params.userId) {
      throw new Error('userId is required');
    }
    if (!params.fareId) {
      throw new Error('fareId is required');
    }
    return request('/api/agent/tools/fare/create-pending-order', 'POST', {
      userId: String(params.userId).trim(),
      sessionId: params.sessionId || undefined,
      fareId: Number(params.fareId),
      context: params.context || {}
    });
  },

  createFareOrderConfirmed(params = {}) {
    if (!params.userId) {
      throw new Error('userId is required');
    }
    if (!params.fareId) {
      throw new Error('fareId is required');
    }
    return request('/fareOrder/createOrder', 'POST', {
      userId: Number(params.userId),
      fareId: Number(params.fareId)
    });
  },

  productRecommend(params) {
    return request('/api/agent/shop/recommend', 'POST', normalizePayload(params, 'product_recommend'));
  },

  analyzeProductImage(params = {}) {
    if (!params.imageUrl && !params.productId) {
      throw new Error('imageUrl or productId is required');
    }
    return request('/api/agent/vision/product', 'POST', {
      userId: params.userId ? String(params.userId).trim() : '',
      productId: params.productId || undefined,
      imageUrl: params.imageUrl || '',
      productName: params.productName || '',
      scene: params.scene || 'product_image',
      prompt: params.prompt || '',
      context: params.context || {}
    });
  },

  uploadFile,

  voiceToText(params = {}) {
    return uploadAudio(params.filePath);
  },

  analyzeBlogMaterial(params = {}) {
    if (!params.imageUrl) {
      throw new Error('imageUrl is required');
    }
    return request('/api/agent/vision/blog-material', 'POST', {
      userId: params.userId ? String(params.userId).trim() : '',
      imageUrl: params.imageUrl,
      scene: params.scene || 'blog_material',
      prompt: params.prompt || '',
      context: params.context || {}
    });
  },

  analyzeScenicImage(params = {}) {
    if (!params.imageUrl) {
      throw new Error('imageUrl is required');
    }
    return request('/api/agent/vision/scenic', 'POST', {
      userId: params.userId ? String(params.userId).trim() : '',
      imageUrl: params.imageUrl,
      scene: params.scene || 'scenic_image',
      prompt: params.prompt || '',
      context: params.context || {}
    });
  },

  ocrImage(params = {}) {
    if (!params.imageUrl) {
      throw new Error('imageUrl is required');
    }
    return request('/api/agent/vision/ocr', 'POST', {
      userId: params.userId ? String(params.userId).trim() : '',
      imageUrl: params.imageUrl,
      scene: params.scene || 'ocr',
      prompt: params.prompt || '',
      context: params.context || {}
    });
  },

  ragQuery(params = {}) {
    if (!params.userId) {
      throw new Error('userId is required');
    }
    if (!params.query || !params.query.trim()) {
      throw new Error('query is required');
    }
    return request('/api/agent/rag/query', 'POST', {
      userId: String(params.userId).trim(),
      sessionId: params.sessionId || undefined,
      scene: params.scene || 'general_rag',
      query: params.query.trim(),
      topK: params.topK || undefined,
      filters: params.filters || {},
      context: params.context || {}
    });
  },

  ragStatus() {
    return request('/api/agent/rag/status', 'GET');
  },

  ragExport(params = {}) {
    return request('/api/agent/rag/export', 'POST', {
      userId: params.userId ? String(params.userId).trim() : '',
      scene: params.scene || 'anythingllm_knowledge_export',
      format: params.format || 'markdown',
      blogLimit: params.blogLimit || undefined,
      goodsLimit: params.goodsLimit || undefined,
      routeLimit: params.routeLimit || undefined,
      maxContentLength: params.maxContentLength || undefined,
      includeBlogs: params.includeBlogs !== false,
      includeGoods: params.includeGoods !== false,
      includeRoutes: params.includeRoutes !== false,
      includeFaqs: params.includeFaqs !== false,
      includeScenicNotices: params.includeScenicNotices !== false,
      includeCustomerRules: params.includeCustomerRules !== false
    });
  },

  ragSync(params = {}) {
    return request('/api/agent/rag/sync', 'POST', {
      userId: params.userId ? String(params.userId).trim() : '',
      scene: params.scene || 'anythingllm_knowledge_sync',
      dryRun: params.dryRun !== false,
      blogLimit: params.blogLimit || undefined,
      goodsLimit: params.goodsLimit || undefined,
      routeLimit: params.routeLimit || undefined,
      maxContentLength: params.maxContentLength || undefined,
      includeBlogs: params.includeBlogs !== false,
      includeGoods: params.includeGoods !== false,
      includeRoutes: params.includeRoutes !== false,
      includeFaqs: params.includeFaqs !== false,
      includeScenicNotices: params.includeScenicNotices !== false,
      includeCustomerRules: params.includeCustomerRules !== false
    });
  },

  runtimeStatus() {
    return request('/api/agent/runtime/status', 'GET');
  },

  runtimeRun(params = {}) {
    if (!params.userId) {
      throw new Error('userId is required');
    }
    if (!params.task || !params.task.trim()) {
      throw new Error('task is required');
    }
    return request('/api/agent/runtime/run', 'POST', {
      userId: String(params.userId).trim(),
      sessionId: params.sessionId || undefined,
      scene: params.scene || 'travel_executor',
      task: params.task.trim(),
      context: params.context || {}
    });
  },

  browserResearch(params = {}) {
    if (!params.userId) {
      throw new Error('userId is required');
    }
    if (!params.query || !params.query.trim()) {
      throw new Error('query is required');
    }
    if (!Array.isArray(params.urls) || !params.urls.length) {
      throw new Error('urls is required');
    }
    return request('/api/agent/runtime/browser-research', 'POST', {
      userId: String(params.userId).trim(),
      query: params.query.trim(),
      urls: params.urls,
      context: params.context || {}
    }).then((res) => {
      const data = res && res.data ? res.data : {};
      return {
        ...res,
        sources: data.sources || [],
        sourcePolicy: data.sourcePolicy || {},
        externalResearch: data.externalResearch || {}
      };
    });
  },

  blogGenerate(params) {
    return request('/api/agent/blog/generate', 'POST', normalizePayload(params, 'blog_generate'));
  },

  hotelRecommend(params) {
    return request('/api/agent/chat', 'POST', normalizePayload(params, 'hotel_recommend'));
  },

  foodRecommend(params) {
    return request('/api/agent/chat', 'POST', normalizePayload(params, 'food_recommend'));
  },

  taxiService(params) {
    return request('/api/agent/chat', 'POST', normalizePayload(params, 'taxi_service'));
  },

  walletQuery(params) {
    return request('/api/agent/chat', 'POST', normalizePayload(params, 'wallet_query'));
  }
};

export default agentService;
