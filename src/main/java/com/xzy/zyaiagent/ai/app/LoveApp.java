package com.xzy.zyaiagent.ai.app;

import com.xzy.zyaiagent.ai.advisor.MyLoggerAdvisor;
import com.xzy.zyaiagent.ai.advisor.MyPermissionAdvisor;
import com.xzy.zyaiagent.ai.chatmemory.FileBasedChatMemory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

@Component
@Slf4j
public class LoveApp {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT_RESOURCE = "prompts/love-system-prompt.st";
    private static final String REPORT_PROMPT_RESOURCE = "prompts/love-report-prompt.st";

    private final PromptTemplate systemPromptTemplate;
    private final PromptTemplate reportPromptTemplate;

    record LoveReport(String title, List<String> suggestions) {
    }


    public LoveApp(ChatModel dashscopeChatModel) {
        //ChatMemory chatMemory = new InMemoryChatMemory();
        String fireDir = System.getProperty("user.dir") + "/chat-memory";
        ChatMemory chatMemory = new FileBasedChatMemory(fireDir);
        // 根据 PromptTemplate 从资源文件加载模板
        systemPromptTemplate = new PromptTemplate(new ClassPathResource(SYSTEM_PROMPT_RESOURCE));
        reportPromptTemplate = new PromptTemplate(new ClassPathResource(REPORT_PROMPT_RESOURCE));
        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(renderSystemPrompt("用户", "未知", "综合情感咨询"))
                .defaultAdvisors(
                        new MessageChatMemoryAdvisor(chatMemory)
                        ,new MyLoggerAdvisor()
                //        ,new MyPermissionAdvisor()
                )
                .build();
    }

    public String doChat(String message, String chatId) {
        return doChat(message, chatId, true);
    }

    public String doChat(String message, String chatId, boolean hasPermission) {
        ChatResponse chatResponse = chatClient.prompt()
                // 对话时动态设定拦截器参数，比如指定对话记忆的 id、长度和权限
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 100)
                        .param(MyPermissionAdvisor.HAS_PERMISSION_KEY, hasPermission))
                .user(message)
                .call()
                .chatResponse();
        String content =  chatResponse.getResult().getOutput().getText();
        log.info("content:{}",content);
        return content;
    }

    /**
     * 渲染系统提示词模板
     */
    public String renderSystemPrompt(String userName, String relationshipStatus, String focusArea) {
        Map<String, Object> params = Map.of(
                "expertDomain", "恋爱心理",
                "expertRole", "专家",
                "consultTopic", "恋爱",
                "userName", userName,
                "relationshipStatus", relationshipStatus,
                "focusArea", focusArea);
        return systemPromptTemplate.render(params);
    }

    public LoveReport doChatWithReport(String message, String chatId) {
        LoveReport loveReport = chatClient
                .prompt()
                .system(renderSystemPrompt("用户", "未知", "综合情感咨询")
                        + reportPromptTemplate.render(Map.of("userName", "用户")))
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 100))
                .call()
                .entity(LoveReport.class);
        log.info("loveReport: {}", loveReport);
        return loveReport;
    }



}
