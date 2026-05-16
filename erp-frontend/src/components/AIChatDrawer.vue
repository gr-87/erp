<template>
  <div class="ai-chat-wrapper">
    <!-- 悬浮按钮 -->
    <div class="ai-fab" @click="openDrawer">
      <el-icon :size="24"><ChatDotRound /></el-icon>
    </div>

    <!-- 聊天抽屉 -->
    <el-drawer v-model="drawerVisible" direction="rtl" size="480px" :with-header="false" class="ai-drawer">
      <div class="chat-container">
        <!-- 头部 -->
        <div class="chat-header">
          <div class="header-content">
            <div class="header-left">
              <div class="avatar-wrapper">
                <el-icon :size="20"><ChatDotRound /></el-icon>
              </div>
              <div class="header-info">
                <h3>ERP智能助手</h3>
                <p class="status"><span class="status-dot"></span>在线</p>
              </div>
            </div>
            <div class="header-actions">
              <el-tooltip content="新建对话" placement="bottom">
                <el-button text @click="createNewConversation">
                  <el-icon :size="18"><Plus /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="历史记录" placement="bottom">
                <el-button text @click="showHistory = !showHistory">
                  <el-icon :size="18"><Clock /></el-icon>
                </el-button>
              </el-tooltip>
              <el-button text @click="drawerVisible = false">
                <el-icon :size="20"><Close /></el-icon>
              </el-button>
            </div>
          </div>
          <p class="header-desc">基于 Spring AI 构建，支持业务数据查询和智能问答</p>
        </div>

        <!-- 会话历史侧边栏 -->
        <transition name="slide">
          <div v-if="showHistory" class="history-sidebar">
            <div class="history-header">
              <span>历史对话</span>
              <el-button text size="small" @click="showHistory = false">
                <el-icon><Close /></el-icon>
              </el-button>
            </div>
            <div class="history-list">
              <div v-if="chatHistory.length === 0" class="empty-history">
                暂无历史对话
              </div>
              <div 
                v-for="item in chatHistory" 
                :key="item.chatId"
                :class="['history-item', { active: item.chatId === currentChatId }]"
                @click="switchChat(item.chatId)"
              >
                <div class="history-title">{{ item.title }}</div>
                <div class="history-time">{{ item.createTime }}</div>
                <el-dropdown trigger="click" @command="handleHistoryCommand($event, item.chatId)">
                  <el-button text size="small" class="history-more" @click.stop>
                    <el-icon><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="delete">删除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </div>
        </transition>

        <!-- 消息列表 -->
        <div class="message-list" ref="messageListRef">
          <div v-if="messages.length === 0" class="welcome-message">
            <div class="message assistant">
              <div class="message-avatar">
                <el-avatar :size="32" class="ai-avatar"><el-icon><ChatDotRound /></el-icon></el-avatar>
              </div>
              <div class="message-content">
                <div class="message-text">
                  您好！我是ERP智能助手"小智"。我可以帮您：<br><br>
                  📦 <b>查询库存</b> - 商品库存、库存预警<br>
                  💰 <b>财务查询</b> - 应收账款、应付账款<br>
                  📊 <b>销售统计</b> - 今日销售、销售报表<br>
                  📖 <b>系统指导</b> - 操作流程、业务规范<br><br>
                  请问有什么可以帮您的？
                </div>
              </div>
            </div>
          </div>

          <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
            <div class="message-avatar">
              <el-avatar v-if="msg.role === 'user'" :size="32" class="user-avatar" :src="currentUser.avatar || undefined">
                <template v-if="!currentUser.avatar">{{ currentUser.nickname.charAt(0) }}</template>
              </el-avatar>
              <el-avatar v-else :size="32" class="ai-avatar">
                <el-icon><ChatDotRound /></el-icon>
              </el-avatar>
            </div>
            <div class="message-content">
              <!-- 流式响应中显示打字指示器 -->
              <div v-if="msg.role === 'assistant' && loading && index === messages.length - 1 && !msg.content" class="typing-indicator">
                <span></span><span></span><span></span>
              </div>
              <div v-else class="message-text" v-html="formatMessage(msg.content)"></div>
            </div>
          </div>

          <div ref="messagesEndRef"></div>
        </div>

        <!-- 输入区域 -->
        <div class="input-area">
          <div class="input-wrapper">
            <el-input 
              v-model="inputMessage" 
              placeholder="输入问题，如：查询苹果的库存..." 
              @keyup.enter="sendMessage" 
              :disabled="loading"
              :rows="1"
              type="textarea"
              resize="none"
              autosize
            />
            <el-button 
              type="primary" 
              :icon="Promotion" 
              :loading="loading" 
              :disabled="!inputMessage.trim() || loading" 
              @click="sendMessage" 
              class="send-btn" 
            />
          </div>
          <div class="quick-questions">
            <el-button size="small" round @click="setQuickQuestion('查询库存预警商品')">
              <el-icon><Warning /></el-icon> 库存预警
            </el-button>
            <el-button size="small" round @click="setQuickQuestion('查询库存总览')">
              <el-icon><Box /></el-icon> 库存总览
            </el-button>
            <el-button size="small" round @click="setQuickQuestion('怎么创建采购订单？')">
              <el-icon><TrendCharts /></el-icon> 操作指南
            </el-button>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, watch, computed } from 'vue'
import { ChatDotRound, Close, Promotion, Plus, Clock, MoreFilled, Warning, TrendCharts, Box } from '@element-plus/icons-vue'
import { chatStream, getChatHistory, getChatMessages, deleteChat, createNewChat } from '@/api/ai/chat'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

interface Message { 
  role: 'user' | 'assistant'
  content: string 
}

interface ChatHistoryItem {
  chatId: string
  title: string
  timestamp: number
  createTime: string
}

const userStore = useUserStore()

// 用户信息
const currentUser = computed(() => {
  const info = userStore.userInfo || userStore.restoreUserInfo()
  return {
    nickname: info?.nickname || '用户',
    avatar: info?.avatar || ''
  }
})

const drawerVisible = ref(false)
const showHistory = ref(false)
const inputMessage = ref('')
const messages = ref<Message[]>([])
const loading = ref(false)
const messagesEndRef = ref<HTMLElement>()
const currentChatId = ref<string>('')
const chatHistory = ref<ChatHistoryItem[]>([])

const scrollToBottom = () => { 
  nextTick(() => { 
    messagesEndRef.value?.scrollIntoView({ behavior: 'smooth' }) 
  }) 
}

watch(messages, () => { scrollToBottom() }, { deep: true })

// 打开抽屉时加载历史
const openDrawer = async () => {
  drawerVisible.value = true
  await loadChatHistory()
}

// 加载会话历史
const loadChatHistory = async () => {
  try {
    chatHistory.value = await getChatHistory()
  } catch (e) {
    console.error('加载历史失败', e)
  }
}

// 创建新对话
const createNewConversation = async () => {
  try {
    const result = await createNewChat()
    currentChatId.value = result.chatId
    messages.value = []
    await loadChatHistory()
    showHistory.value = false
    ElMessage.success('新对话已创建')
  } catch (e: any) {
    console.error('创建对话失败:', e)
    ElMessage.error('创建对话失败: ' + (e.message || '未知错误'))
  }
}

// 切换会话
const switchChat = async (chatId: string) => {
  if (chatId === currentChatId.value) return
  
  currentChatId.value = chatId
  try {
    const chatMessages = await getChatMessages(chatId)
    messages.value = chatMessages.map((msg: any) => ({
      role: msg.role,
      content: msg.content
    }))
    showHistory.value = false
  } catch (e) {
    ElMessage.error('加载消息失败')
  }
}

// 处理历史记录操作
const handleHistoryCommand = async (command: string, chatId: string) => {
  if (command === 'delete') {
    try {
      await ElMessageBox.confirm('确定删除这个对话吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await deleteChat(chatId)
      if (chatId === currentChatId.value) {
        currentChatId.value = ''
        messages.value = []
      }
      await loadChatHistory()
      ElMessage.success('删除成功')
    } catch (e) {
      // 取消删除
    }
  }
}

// 发送消息（流式）
const sendMessage = async () => {
  if (!inputMessage.value.trim() || loading.value) return
  
  const userMsg = inputMessage.value
  inputMessage.value = ''
  messages.value.push({ role: 'user', content: userMsg })
  
  // 添加空的助手消息用于流式填充
  messages.value.push({ role: 'assistant', content: '' })
  const lastIndex = messages.value.length - 1
  
  loading.value = true
  
  chatStream(
    userMsg,
    currentChatId.value || undefined,
    // onMessage
    (text: string) => {
      messages.value[lastIndex].content += text
      scrollToBottom()
    },
    // onComplete
    async (newChatId?: string) => {
      loading.value = false
      // 如果返回了新的 chatId，更新当前会话ID
      if (newChatId) {
        currentChatId.value = newChatId
        await loadChatHistory()
      }
    },
    // onError
    () => {
      loading.value = false
      messages.value[lastIndex].content = '连接服务失败，请检查网络连接后重试。'
    }
  )
}

const setQuickQuestion = (question: string) => { 
  inputMessage.value = question
  sendMessage() 
}

const formatMessage = (content: string) => {
  if (!content) return ''
  
  let formatted = content
  
  // 处理代码块 ```code```
  formatted = formatted.replace(/```(\w*)\n?([\s\S]*?)```/g, '<pre class="code-block"><code>$2</code></pre>')
  
  // 处理行内代码 `code`
  formatted = formatted.replace(/`([^`]+)`/g, '<code class="inline-code">$1</code>')
  
  // 智能换行处理：
  // 1. 在数字序号前换行 (如 1. 2. 3.)
  formatted = formatted.replace(/(\S)\s*(\d+)\.\s+/g, '$1<br><br>$2. ')
  
  // 2. 在 - 列表项前换行
  formatted = formatted.replace(/(\S)\s*-\s+/g, '$1<br>• ')
  
  // 3. 在冒号后面如果紧跟内容，添加换行（适用于标题:内容 格式）
  formatted = formatted.replace(/：\s*(?=[^\s<])/g, '：<br>')
  
  // 4. 处理已有的换行符
  formatted = formatted.replace(/\n\n/g, '<br><br>')
  formatted = formatted.replace(/\n/g, '<br>')
  
  // 5. 清理多余的换行
  formatted = formatted.replace(/(<br>){3,}/g, '<br><br>')
  formatted = formatted.replace(/^(<br>)+/, '')
  
  return formatted
}
</script>

<style lang="scss" scoped>
.ai-chat-wrapper {
  .ai-fab {
    position: fixed;
    bottom: 24px;
    right: 24px;
    width: 56px;
    height: 56px;
    background: linear-gradient(135deg, #2563eb, #4f46e5);
    border-radius: 50%;
    box-shadow: 0 8px 24px rgba(37, 99, 235, 0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    cursor: pointer;
    z-index: 1000;
    transition: all 0.3s ease;
    animation: bounce 2s infinite;
    
    &:hover {
      transform: scale(1.1);
      box-shadow: 0 12px 32px rgba(37, 99, 235, 0.5);
    }
  }
}

.chat-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f8fafc;
  position: relative;
}

.chat-header {
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  padding: 16px 20px;
  color: #fff;
  flex-shrink: 0;
  
  .header-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 8px;
  }
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;
  }
  
  .avatar-wrapper {
    width: 40px;
    height: 40px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  
  .header-info {
    h3 {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
    }
    
    .status {
      margin: 4px 0 0;
      font-size: 12px;
      color: rgba(255, 255, 255, 0.8);
      display: flex;
      align-items: center;
      gap: 4px;
      
      .status-dot {
        width: 6px;
        height: 6px;
        background: #4ade80;
        border-radius: 50%;
        animation: pulse 2s infinite;
      }
    }
  }
  
  .header-actions {
    display: flex;
    gap: 4px;
  }
  
  .header-desc {
    margin: 0;
    font-size: 12px;
    color: rgba(255, 255, 255, 0.7);
    line-height: 1.5;
  }
  
  :deep(.el-button) {
    color: rgba(255, 255, 255, 0.7);
    
    &:hover {
      color: #fff;
      background: rgba(255, 255, 255, 0.1);
    }
  }
}

// 历史记录侧边栏
.history-sidebar {
  position: absolute;
  top: 0;
  left: 0;
  width: 240px;
  height: 100%;
  background: #fff;
  border-right: 1px solid #e2e8f0;
  z-index: 10;
  display: flex;
  flex-direction: column;
  
  .history-header {
    padding: 16px;
    border-bottom: 1px solid #e2e8f0;
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
    color: #1e293b;
  }
  
  .history-list {
    flex: 1;
    overflow-y: auto;
    padding: 8px;
  }
  
  .empty-history {
    padding: 20px;
    text-align: center;
    color: #94a3b8;
    font-size: 14px;
  }
  
  .history-item {
    padding: 12px;
    border-radius: 8px;
    cursor: pointer;
    position: relative;
    margin-bottom: 4px;
    
    &:hover {
      background: #f1f5f9;
      
      .history-more {
        opacity: 1;
      }
    }
    
    &.active {
      background: #e0f2fe;
    }
    
    .history-title {
      font-size: 14px;
      color: #1e293b;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      padding-right: 24px;
    }
    
    .history-time {
      font-size: 12px;
      color: #94a3b8;
      margin-top: 4px;
    }
    
    .history-more {
      position: absolute;
      right: 8px;
      top: 50%;
      transform: translateY(-50%);
      opacity: 0;
      transition: opacity 0.2s;
    }
  }
}

.slide-enter-active,
.slide-leave-active {
  transition: transform 0.3s ease;
}

.slide-enter-from,
.slide-leave-to {
  transform: translateX(-100%);
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message {
  display: flex;
  gap: 12px;
  
  &.user {
    flex-direction: row-reverse;
    
    .message-content .message-text {
      background: #2563eb;
      color: #fff;
      border-radius: 16px 16px 4px 16px;
    }
  }
  
  &.assistant .message-content .message-text {
    background: #fff;
    color: #1e293b;
    border: 1px solid #e2e8f0;
    border-radius: 16px 16px 16px 4px;
  }
  
  .message-avatar {
    flex-shrink: 0;
    
    .user-avatar {
      background: linear-gradient(135deg, #667eea, #764ba2);
      color: #fff;
      font-size: 14px;
      font-weight: 600;
    }
    
    .ai-avatar {
      background: #2563eb;
      color: #fff;
    }
  }
  
  .message-content {
    max-width: 85%;
    
    .message-text {
      padding: 10px 14px;
      font-size: 13px;
      line-height: 1.6;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
      
      :deep(.code-block) {
        background: #1e293b;
        color: #e2e8f0;
        padding: 10px;
        border-radius: 6px;
        margin: 6px 0;
        overflow-x: auto;
        font-family: 'Monaco', 'Menlo', monospace;
        font-size: 12px;
        
        code {
          background: none;
          padding: 0;
        }
      }
      
      :deep(.inline-code) {
        background: #f1f5f9;
        color: #e11d48;
        padding: 1px 4px;
        border-radius: 3px;
        font-family: 'Monaco', 'Menlo', monospace;
        font-size: 12px;
      }
    }
  }
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 16px 16px 16px 4px;
  
  span {
    width: 6px;
    height: 6px;
    background: #94a3b8;
    border-radius: 50%;
    animation: typing 1.4s infinite ease-in-out;
    
    &:nth-child(2) {
      animation-delay: 0.2s;
    }
    
    &:nth-child(3) {
      animation-delay: 0.4s;
    }
  }
}

.input-area {
  padding: 16px 20px 20px;
  background: #fff;
  border-top: 1px solid #e2e8f0;
  flex-shrink: 0;
  
  .input-wrapper {
    display: flex;
    gap: 8px;
    align-items: flex-end;
    
    :deep(.el-textarea) {
      flex: 1;
      
      .el-textarea__inner {
        border-radius: 12px;
        background: #f1f5f9;
        box-shadow: none;
        padding: 12px 16px;
        min-height: 44px !important;
        max-height: 120px;
        
        &:focus {
          box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.2);
        }
      }
    }
    
    .send-btn {
      width: 44px;
      height: 44px;
      border-radius: 12px;
      box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
      flex-shrink: 0;
    }
  }
  
  .quick-questions {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 12px;
    
    :deep(.el-button) {
      font-size: 12px;
      background: #f1f5f9;
      border: none;
      color: #64748b;
      
      .el-icon {
        margin-right: 4px;
      }
      
      &:hover {
        background: #e0f2fe;
        color: #2563eb;
      }
    }
  }
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8px);
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

@keyframes typing {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-4px);
  }
}
</style>
