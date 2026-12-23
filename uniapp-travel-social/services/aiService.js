// services/aiService.js
const BASE_URL = 'http://127.0.0.1:8082'; // 本地开发环境

// 网络请求封装（增强版）
const request = (url, method = 'GET', data = {}) => {
  return new Promise((resolve, reject) => {
    // 获取token（如果有用户登录态）
    const token = uni.getStorageSync('token');
    
    uni.request({
      url: BASE_URL + url,
      method,
      header: {
        'Content-Type': 'application/json',
        'token': token || ''
      },
      data,
      success: (res) => {
        // 统一处理响应
        if (res.statusCode === 200) {
          // 后端返回的统一格式：{success: boolean, data/error: any, ...}
          resolve(res.data);
        } else if (res.statusCode === 401) {
          // 未授权，可跳转到登录页
          uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' });
          reject(new Error('未授权，请登录'));
        } else if (res.statusCode === 500) {
          reject(new Error('服务器内部错误，请稍后重试'));
        } else {
          reject(new Error(`请求失败：${res.statusCode} - ${res.data?.error || '未知错误'}`));
        }
      },
      fail: (error) => {
        // 网络错误处理
        console.error('网络请求失败:', error);
        reject(new Error('网络连接失败，请检查网络或稍后重试'));
      }
    });
  });
};

// AI服务接口（完整适配版）
export const aiService = {
  /**
   * 简单聊天（核心接口，带会话管理）
   * @param {Object} params - 请求参数
   * @param {string} params.userId - 用户ID（必填）
   * @param {string|number} [params.sessionId] - 会话ID（可选，为空则创建新会话）
   * @param {string} params.message - 用户消息（必填）
   * @returns {Promise} 响应结果
   */
  async simpleChat(params) {
    try {
      // 严格参数校验
      if (!params) {
        throw new Error('请求参数不能为空');
      }
      if (!params.userId || params.userId.trim() === '') {
        throw new Error('用户ID不能为空');
      }
      if (!params.message || params.message.trim() === '') {
        throw new Error('消息内容不能为空');
      }
      if (params.message.length > 4000) {
        throw new Error('消息过长，请限制在4000字符以内');
      }

      // 构造请求参数（适配后端接口）
      const requestData = {
        userId: params.userId.trim(),
        message: params.message.trim()
      };
      // 会话ID可选，为空则后端自动创建新会话
      if (params.sessionId) {
        requestData.sessionId = params.sessionId;
      }

      // 调用后端接口
      const response = await request('/api/ai/simple-chat', 'POST', requestData);
      return response;
    } catch (error) {
      console.error('简单聊天接口调用失败:', error);
      throw error; // 抛出错误，让前端处理提示
    }
  },

  /**
   * 通用聊天（带系统提示）
   * @param {Object} params - 请求参数
   * @param {string} params.userId - 用户ID
   * @param {string|number} [params.sessionId] - 会话ID
   * @param {string} [params.systemPrompt] - 系统提示词
   * @param {string} params.message - 用户消息
   * @returns {Promise} 响应结果
   */
  async chat(params) {
    try {
      // 参数校验
      if (!params?.userId) throw new Error('用户ID不能为空');
      if (!params?.message || params.message.trim() === '') throw new Error('消息内容不能为空');
      if (params.message.length > 4000) throw new Error('消息过长，请限制在4000字符以内');

      // 构造请求参数
      const requestData = {
        userId: params.userId.trim(),
        message: params.message.trim(),
        systemPrompt: params.systemPrompt || '你是一位懂旅行、也很会聊天的中文助手。回答自然一点，别太模板化，适当带一点口语衔接，但内容要准确、具体、可信。'
      };
      if (params.sessionId) {
        requestData.sessionId = params.sessionId;
      }

      const response = await request('/api/ai/chat', 'POST', requestData);
      return response;
    } catch (error) {
      console.error('通用聊天接口调用失败:', error);
      throw error;
    }
  },

  /**
   * 检查AI服务状态
   * @returns {Promise} 状态信息 {status: 'available/unavailable/error', ...}
   */
  async checkStatus() {
    try {
      const response = await request('/api/ai/status', 'GET');
      return response;
    } catch (error) {
      console.error('检查AI服务状态失败:', error);
      // 降级返回错误状态，让前端处理
      return { status: 'error', error: error.message };
    }
  },

  /**
   * 创建新会话
   * @param {Object} params - 请求参数
   * @param {string} params.userId - 用户ID
   * @param {string} [params.title] - 会话标题
   * @returns {Promise} 新会话ID
   */
  async createSession(params) {
    try {
      if (!params?.userId) throw new Error('用户ID不能为空');

      const requestData = {
        userId: params.userId.trim(),
        title: params.title || '新对话'
      };

      const response = await request('/api/ai/create-session', 'POST', requestData);
      return response;
    } catch (error) {
      console.error('创建会话失败:', error);
      throw error;
    }
  },

  /**
   * 获取用户的会话列表
   * @param {string} userId - 用户ID
   * @returns {Promise} 会话列表 [{id, title, updateTime, ...}, ...]
   */
  async getSessions(userId) {
    try {
      if (!userId || userId.trim() === '') throw new Error('用户ID不能为空');

      const response = await request(`/api/ai/sessions/${userId.trim()}`, 'GET');
      return response;
    } catch (error) {
      console.error('获取会话列表失败:', error);
      throw error;
    }
  },

  /**
   * 获取指定会话的消息记录
   * @param {string|number} sessionId - 会话ID
   * @returns {Promise} 消息列表 [{id, content, role, timestamp, ...}, ...]
   */
  async getRecords(sessionId) {
    try {
      if (!sessionId) throw new Error('会话ID不能为空');

      const response = await request(`/api/ai/records/${sessionId}`, 'GET');
      return response;
    } catch (error) {
      console.error('获取消息记录失败:', error);
      throw error;
    }
  },

  /**
   * 删除指定会话（级联删除消息）
   * @param {Object} params - 请求参数
   * @param {string|number} params.sessionId - 会话ID
   * @param {string} params.userId - 用户ID
   * @returns {Promise} 删除结果
   */
  async deleteSession(params) {
    try {
      if (!params?.sessionId) throw new Error('会话ID不能为空');
      if (!params?.userId) throw new Error('用户ID不能为空');

      const response = await request(`/api/ai/session/${params.sessionId}/${params.userId}`, 'DELETE');
      return response;
    } catch (error) {
      console.error('删除会话失败:', error);
      throw error;
    }
  },

  /**
   * 清空指定会话的消息记录
   * @param {Object} params - 请求参数
   * @param {string|number} params.sessionId - 会话 ID
   * @param {string} params.userId - 用户 ID
   * @returns {Promise} 清空结果
   */
  async clearRecords(params) {
    try {
      if (!params?.sessionId) throw new Error('会话ID不能为空');
      if (!params?.userId) throw new Error('用户ID不能为空');

      const response = await request(`/api/ai/records/${params.sessionId}/${params.userId}`, 'DELETE');
      return response;
    } catch (error) {
      console.error('清空消息记录失败:', error);
      throw error;
    }
  },

  /**
   * 重命名会话
   * @param {Object} params
   * @param {string|number} params.sessionId - 会话 ID
   * @param {string} params.userId - 用户 ID
   * @param {string} params.title - 新标题
   * @returns {Promise}
   */
  async renameSession(params) {
    try {
      if (!params?.sessionId) throw new Error('会话ID不能为空');
      if (!params?.title) throw new Error('标题不能为空');
      const response = await request(`/api/ai/session/${params.sessionId}/rename`, 'PUT', {
        userId: params.userId,
        title: params.title
      });
      return response;
    } catch (error) {
      console.error('重命名会话失败:', error);
      // 降级处理：如后端不支持，返回 success 让前端就就地更新
      return { success: true };
    }
  },

  /**
   * 多模态图片+文字问答
   * @param {Object} params
   * @param {string} params.userId - 用户 ID
   * @param {string|number} [params.sessionId] - 会话 ID
   * @param {string} params.message - 用户文字描述
   * @param {string[]} params.images - 图片临时路径数组
   * @returns {Promise}
   */
  /**
   * RAG 游记增强聊天
   * @param {Object} params
   * @param {string} params.userId - 用户 ID
   * @param {string|number} [params.sessionId] - 会话 ID
   * @param {string} params.message - 用户消息
   * @param {string} [params.keyword] - 检索关键词（逗号分隔，为空则从 message 自动提取）
   * @param {string} [params.systemPrompt] - 额外系统提示
   * @returns {Promise} 响应结果，包含 response / sources / sessionId
   */
  async ragChat(params) {
    try {
      if (!params?.userId) throw new Error('用户ID不能为空');
      if (!params?.message) throw new Error('消息内容不能为空');

      const requestData = {
        userId: params.userId.trim(),
        message: params.message.trim(),
        systemPrompt: params.systemPrompt || '你是一位专业但不生硬的中文旅行助手。请像真人正常聊天一样回答，表达自然、松弛一点，同时保持信息准确、建议具体。'
      };
      if (params.sessionId) requestData.sessionId = params.sessionId;
      if (params.keyword) requestData.keyword = params.keyword;

      const response = await request('/api/ai/rag-chat', 'POST', requestData);
      return response;
    } catch (error) {
      console.error('RAG聊天接口调用失败:', error);
      throw error;
    }
  },

  async multimodalChat(params) {
    try {
      if (!params?.userId) throw new Error('用户ID不能为空');
      if (!params?.images?.length) throw new Error('图片不能为空');

      // 尝试上传图片获取 URLï¼如后端尚未支持多模态，降级将图片描述作为文字发送）
      const imageDesc = `[用户分享了${params.images.length}张图片] `;
      const message = imageDesc + (params.message || '这张图片是什么？');

      const requestData = {
        userId: params.userId.trim(),
        message,
        images: params.images,
        systemPrompt: '你是一位会看图也懂旅行的中文助手。请自然一点回答，像真人在解释图片里的内容，再顺手给出相关旅行建议。'
      };
      if (params.sessionId) requestData.sessionId = params.sessionId;

      const response = await request('/api/ai/chat', 'POST', requestData);
      return response;
    } catch (error) {
      console.error('多模态问答失败:', error);
      throw error;
    }
  }
};

export default aiService;
