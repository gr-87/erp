package com.erp.ai;

import com.erp.ai.client.DashScopeClient;
import com.erp.ai.domain.dto.ChatMessage;
import com.erp.ai.domain.dto.DashScopeChatRequest;
import com.erp.ai.domain.dto.DashScopeChatResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

/**
 * DashScope 客户端测试
 */
@SpringBootTest
public class DashScopeClientTest {

    @Autowired(required = false)
    private DashScopeClient dashScopeClient;

    @Test
    public void testSimpleChat() {
        if (dashScopeClient == null) {
            System.out.println("DashScopeClient 未启用，跳过测试");
            return;
        }

        List<ChatMessage> messages = new ArrayList<>();
        messages.add(ChatMessage.system("你是一个有帮助的助手"));
        messages.add(ChatMessage.user("你好，请用一句话介绍你自己"));

        DashScopeChatRequest request = DashScopeChatRequest.builder()
                .messages(messages)
                .temperature(0.7)
                .build();

        System.out.println("开始测试 DashScope API...");
        
        try {
            DashScopeChatResponse response = dashScopeClient.chat(request)
                    .timeout(java.time.Duration.ofSeconds(30))
                    .block();

            if (response != null && response.getChoices() != null && !response.getChoices().isEmpty()) {
                String content = response.getChoices().get(0).getMessage().getContent();
                System.out.println("✅ API 调用成功！");
                System.out.println("响应内容: " + content);
            } else {
                System.out.println("❌ API 返回空响应");
            }
        } catch (Exception e) {
            System.out.println("❌ API 调用失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
