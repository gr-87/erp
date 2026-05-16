import request from '@/utils/request'

// 普通对话
export function chat(message: string, conversationId?: string) {
  return request({
    url: '/ai/chat',
    method: 'post',
    data: { message, conversationId }
  })
}

// 流式对话（SSE）
export function chatStream(
  message: string, 
  conversationId?: string, 
  onMessage?: (text: string) => void,
  onComplete?: (chatId?: string) => void,
  onError?: (error: Error) => void
) {
  const controller = new AbortController()
  let newChatId: string | undefined = undefined
  
  fetch('/api/v1/ai/chat/stream', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${localStorage.getItem('token')}`
    },
    body: JSON.stringify({ message, conversationId }),
    signal: controller.signal
  }).then(response => {
    if (!response.ok) {
      throw new Error('请求失败')
    }
    const reader = response.body?.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    
    function read() {
      reader?.read().then(({ done, value }) => {
        if (done) {
          onComplete?.(newChatId)
          return
        }
        
        // 解码并追加到缓冲区
        buffer += decoder.decode(value, { stream: true })
        
        // 按行分割处理 SSE 数据
        const lines = buffer.split('\n')
        // 保留最后一个可能不完整的行
        buffer = lines.pop() || ''
        
        for (const line of lines) {
          // 跳过空行
          if (!line.trim()) continue
          
          // 解析 SSE data: 前缀
          if (line.startsWith('data:')) {
            const content = line.slice(5) // 去掉 "data:" 前缀
            if (content) {
              // 检查是否是 chatId 消息
              if (content.startsWith('[CHAT_ID:') && content.endsWith(']')) {
                newChatId = content.slice(9, -1)
              } else {
                onMessage?.(content)
              }
            }
          }
        }
        
        read()
      }).catch(err => {
        onError?.(err)
      })
    }
    read()
  }).catch(err => {
    onError?.(err)
  })
  
  return controller
}

// 创建新会话
export function createNewChat() {
  return request({
    url: '/ai/history/new',
    method: 'post'
  })
}

// 获取会话历史列表
export function getChatHistory() {
  return request({
    url: '/ai/history',
    method: 'get'
  })
}

// 获取会话消息记录
export function getChatMessages(chatId: string) {
  return request({
    url: `/ai/history/${chatId}/messages`,
    method: 'get'
  })
}

// 删除会话
export function deleteChat(chatId: string) {
  return request({
    url: `/ai/history/${chatId}`,
    method: 'delete'
  })
}

// 重命名会话
export function renameChat(chatId: string, title: string) {
  return request({
    url: `/ai/history/${chatId}/title`,
    method: 'put',
    data: { title }
  })
}
