const BASE_URL = 'http://127.0.0.1:8082';

const request = (url, method = 'GET', data = {}) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token');

    uni.request({
      url: BASE_URL + url,
      method,
      data,
      header: {
        'Content-Type': 'application/json',
        'token': token || ''
      },
      success: (res) => {
        if (res.statusCode === 200) {
          resolve(res.data);
          return;
        }

        if (res.statusCode === 401) {
          uni.showToast({
            title: '登录已过期，请重新登录',
            icon: 'none'
          });
          reject(new Error('未授权，请重新登录'));
          return;
        }

        if (res.statusCode === 500) {
          reject(new Error('服务器内部错误，请稍后重试'));
          return;
        }

        const errorMessage =
          (res.data && (res.data.error || res.data.message || res.data.msg)) || '未知错误';
        reject(new Error(`请求失败：${res.statusCode} - ${errorMessage}`));
      },
      fail: (error) => {
        console.error('网络请求失败:', error);
        reject(new Error('网络连接失败，请检查网络后重试'));
      }
    });
  });
};

export const aiService = {
  async simpleChat(params) {
    try {
      if (!params) {
        throw new Error('请求参数不能为空');
      }
      if (!params.userId || String(params.userId).trim() === '') {
        throw new Error('用户ID不能为空');
      }
      if (!params.message || params.message.trim() === '') {
        throw new Error('消息内容不能为空');
      }
      if (params.message.length > 4000) {
        throw new Error('消息过长，请限制在 4000 字符以内');
      }

      const requestData = {
        userId: String(params.userId).trim(),
        message: params.message.trim()
      };

      if (params.sessionId) {
        requestData.sessionId = params.sessionId;
      }

      return await request('/api/ai/simple-chat', 'POST', requestData);
    } catch (error) {
      console.error('simpleChat 调用失败:', error);
      throw error;
    }
  },

  async chat(params) {
    try {
      if (!params || !params.userId || String(params.userId).trim() === '') {
        throw new Error('用户ID不能为空');
      }
      if (!params.message || params.message.trim() === '') {
        throw new Error('消息内容不能为空');
      }
      if (params.message.length > 4000) {
        throw new Error('消息过长，请限制在 4000 字符以内');
      }

      const requestData = {
        userId: String(params.userId).trim(),
        message: params.message.trim(),
        systemPrompt: params.systemPrompt || '你是一位懂旅行、也很会聊天的中文助手。回答自然一点，别太模板化，适当带一点口语衔接，但内容要准确、具体、可信。'
      };

      if (params.sessionId) {
        requestData.sessionId = params.sessionId;
      }

      return await request('/api/ai/chat', 'POST', requestData);
    } catch (error) {
      console.error('chat 调用失败:', error);
      throw error;
    }
  },

  async checkStatus() {
    try {
      return await request('/api/ai/status', 'GET');
    } catch (error) {
      console.error('checkStatus 调用失败:', error);
      return {
        status: 'error',
        error: error.message
      };
    }
  },

  async createSession(params) {
    try {
      if (!params || !params.userId || String(params.userId).trim() === '') {
        throw new Error('用户ID不能为空');
      }

      return await request('/api/ai/create-session', 'POST', {
        userId: String(params.userId).trim(),
        title: params.title || '新对话'
      });
    } catch (error) {
      console.error('createSession 调用失败:', error);
      throw error;
    }
  },

  async getSessions(userId) {
    try {
      if (!userId || String(userId).trim() === '') {
        throw new Error('用户ID不能为空');
      }

      return await request(`/api/ai/sessions/${String(userId).trim()}`, 'GET');
    } catch (error) {
      console.error('getSessions 调用失败:', error);
      throw error;
    }
  },

  async getRecords(sessionId) {
    try {
      if (!sessionId) {
        throw new Error('会话ID不能为空');
      }

      return await request(`/api/ai/records/${sessionId}`, 'GET');
    } catch (error) {
      console.error('getRecords 调用失败:', error);
      throw error;
    }
  },

  async deleteSession(params) {
    try {
      if (!params || !params.sessionId) {
        throw new Error('会话ID不能为空');
      }
      if (!params.userId || String(params.userId).trim() === '') {
        throw new Error('用户ID不能为空');
      }

      return await request(
        `/api/ai/session/${params.sessionId}/${String(params.userId).trim()}`,
        'DELETE'
      );
    } catch (error) {
      console.error('deleteSession 调用失败:', error);
      throw error;
    }
  },

  async clearRecords(params) {
    try {
      if (!params || !params.sessionId) {
        throw new Error('会话ID不能为空');
      }
      if (!params.userId || String(params.userId).trim() === '') {
        throw new Error('用户ID不能为空');
      }

      return await request(
        `/api/ai/records/${params.sessionId}/${String(params.userId).trim()}`,
        'DELETE'
      );
    } catch (error) {
      console.error('clearRecords 调用失败:', error);
      throw error;
    }
  },

  async renameSession(params) {
    try {
      if (!params || !params.sessionId) {
        throw new Error('会话ID不能为空');
      }
      if (!params.title || params.title.trim() === '') {
        throw new Error('标题不能为空');
      }

      return await request(`/api/ai/session/${params.sessionId}/rename`, 'PUT', {
        userId: params.userId,
        title: params.title.trim()
      });
    } catch (error) {
      console.error('renameSession 调用失败:', error);
      return { success: true };
    }
  },

  async ragChat(params) {
    try {
      if (!params || !params.userId || String(params.userId).trim() === '') {
        throw new Error('用户ID不能为空');
      }
      if (!params.message || params.message.trim() === '') {
        throw new Error('消息内容不能为空');
      }

      const requestData = {
        userId: String(params.userId).trim(),
        message: params.message.trim(),
        systemPrompt: params.systemPrompt || '你是一位专业但不生硬的中文旅行助手。请像真人正常聊天一样回答，表达自然、松弛一点，同时保持信息准确、建议具体。'
      };

      if (params.sessionId) {
        requestData.sessionId = params.sessionId;
      }
      if (params.keyword) {
        requestData.keyword = params.keyword;
      }

      return await request('/api/ai/rag-chat', 'POST', requestData);
    } catch (error) {
      console.error('ragChat 调用失败:', error);
      throw error;
    }
  },

  async multimodalChat(params) {
    try {
      if (!params || !params.userId || String(params.userId).trim() === '') {
        throw new Error('用户ID不能为空');
      }
      if (!params.images || !params.images.length) {
        throw new Error('图片不能为空');
      }

      const imageDesc = `[用户上传了 ${params.images.length} 张图片]`;
      const requestData = {
        userId: String(params.userId).trim(),
        message: imageDesc + (params.message ? params.message.trim() : '请帮我分析这张图片'),
        images: params.images,
        systemPrompt: '你是一位会看图也懂旅行的中文助手。请自然一点回答，像真人在解释图片里的内容，再顺手给出相关旅行建议。'
      };

      if (params.sessionId) {
        requestData.sessionId = params.sessionId;
      }

      return await request('/api/ai/chat', 'POST', requestData);
    } catch (error) {
      console.error('multimodalChat 调用失败:', error);
      throw error;
    }
  },

  /**
   * Agent 聊天（function calling 路径）
   * 让 DeepSeek 自主决定调用后端工具（预算/景点/天气/小众地点/周边服务/画像/游记RAG）
   * 与 chat/ragChat 的区别：前端不再做意图识别和 prompt 拼接，由模型自主编排
   */
  async agentChat(params) {
    try {
      if (!params || !params.userId || String(params.userId).trim() === '') {
        throw new Error('用户ID不能为空');
      }
      if (!params.message || params.message.trim() === '') {
        throw new Error('消息内容不能为空');
      }

      const requestData = {
        userId: String(params.userId).trim(),
        message: params.message.trim()
      };
      if (params.sessionId) {
        requestData.sessionId = params.sessionId;
      }

      return await request('/api/agent/chat', 'POST', requestData);
    } catch (error) {
      console.error('agentChat 调用失败:', error);
      throw error;
    }
  }
};

export default aiService;
