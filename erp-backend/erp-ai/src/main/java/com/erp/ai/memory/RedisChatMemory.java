package com.erp.ai.memory;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 基于Redis的对话记忆
 * 支持多会话管理和历史记录
 */
@Component
@ConditionalOnProperty(prefix = "erp.ai", name = "enabled", havingValue = "true", matchIfMissing = false)
public class RedisChatMemory {

    // Redis Key 前缀
    private static final String CHAT_MEMORY_PREFIX = "erp:ai:chat:";
    private static final String CHAT_HISTORY_PREFIX = "erp:ai:history:";
    private static final String CHAT_TITLE_PREFIX = "erp:ai:title:";
    
    private static final int MAX_MESSAGES = 20;  // 每个会话最多保留20条消息
    private static final long EXPIRE_HOURS = 24; // 24小时过期

    private final RedisTemplate<String, String> redisTemplate;

    public RedisChatMemory(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // ==================== 会话历史管理方法 ====================

    /**
     * 保存会话到用户的历史列表
     */
    public void saveToHistory(String userId, String conversationId, String title) {
        String historyKey = CHAT_HISTORY_PREFIX + userId;
        String titleKey = CHAT_TITLE_PREFIX + conversationId;
        
        // 使用 ZSET 存储会话ID，score 为时间戳
        double score = System.currentTimeMillis();
        redisTemplate.opsForZSet().add(historyKey, conversationId, score);
        
        // 存储会话标题
        redisTemplate.opsForValue().set(titleKey, title);
        
        // 设置过期时间
        redisTemplate.expire(historyKey, 7, TimeUnit.DAYS);
        redisTemplate.expire(titleKey, 7, TimeUnit.DAYS);
    }

    /**
     * 获取用户的会话历史列表
     */
    public List<ChatHistoryItem> getChatHistory(String userId) {
        String historyKey = CHAT_HISTORY_PREFIX + userId;
        
        // 按时间倒序获取会话ID
        Set<String> chatIds = redisTemplate.opsForZSet().reverseRange(historyKey, 0, 49);
        if (chatIds == null || chatIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<ChatHistoryItem> historyList = new ArrayList<>();
        for (String chatId : chatIds) {
            String titleKey = CHAT_TITLE_PREFIX + chatId;
            String title = redisTemplate.opsForValue().get(titleKey);
            
            // 获取会话的最后更新时间
            Double score = redisTemplate.opsForZSet().score(historyKey, chatId);
            long timestamp = score != null ? score.longValue() : System.currentTimeMillis();
            
            historyList.add(new ChatHistoryItem(chatId, title != null ? title : "新对话", timestamp));
        }
        
        return historyList;
    }

    /**
     * 删除会话
     */
    public void deleteChat(String userId, String conversationId) {
        String historyKey = CHAT_HISTORY_PREFIX + userId;
        String titleKey = CHAT_TITLE_PREFIX + conversationId;
        String chatKey = CHAT_MEMORY_PREFIX + conversationId;
        
        redisTemplate.opsForZSet().remove(historyKey, conversationId);
        redisTemplate.delete(titleKey);
        redisTemplate.delete(chatKey);
    }

    /**
     * 重命名会话
     */
    public void renameChat(String conversationId, String newTitle) {
        String titleKey = CHAT_TITLE_PREFIX + conversationId;
        redisTemplate.opsForValue().set(titleKey, newTitle);
    }

    /**
     * 获取会话的所有消息（用于前端展示历史）
     */
    public List<ChatMessageItem> getAllMessages(String conversationId) {
        String key = CHAT_MEMORY_PREFIX + conversationId;
        List<String> jsonMessages = redisTemplate.opsForList().range(key, 0, -1);
        
        if (jsonMessages == null || jsonMessages.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<ChatMessageItem> messages = new ArrayList<>();
        for (String jsonStr : jsonMessages) {
            JSONObject msgJson = JSON.parseObject(jsonStr);
            String type = msgJson.getString("type");
            String content = msgJson.getString("content");
            String timestamp = msgJson.getString("timestamp");
            
            // 只返回用户和助手的消息
            if ("USER".equals(type) || "ASSISTANT".equals(type)) {
                messages.add(new ChatMessageItem(
                    "USER".equals(type) ? "user" : "assistant",
                    content,
                    timestamp
                ));
            }
        }
        
        return messages;
    }

    /**
     * 更新会话的最后活动时间
     */
    public void updateChatActivity(String userId, String conversationId) {
        String historyKey = CHAT_HISTORY_PREFIX + userId;
        double score = System.currentTimeMillis();
        redisTemplate.opsForZSet().add(historyKey, conversationId, score);
    }

    /**
     * 添加单条消息（简化方法）
     */
    public void addMessage(String conversationId, String role, String content) {
        String key = CHAT_MEMORY_PREFIX + conversationId;
        
        JSONObject msgJson = new JSONObject();
        msgJson.put("type", role.toUpperCase());
        msgJson.put("content", content);
        msgJson.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        redisTemplate.opsForList().rightPush(key, msgJson.toJSONString());
        
        // 保持消息数量限制
        Long size = redisTemplate.opsForList().size(key);
        if (size != null && size > MAX_MESSAGES) {
            redisTemplate.opsForList().trim(key, size - MAX_MESSAGES, -1);
        }
        
        // 设置过期时间
        redisTemplate.expire(key, EXPIRE_HOURS, TimeUnit.HOURS);
    }

    // ==================== 内部数据类 ====================

    public record ChatHistoryItem(String chatId, String title, long timestamp) {}
    
    public record ChatMessageItem(String role, String content, String timestamp) {}
}
