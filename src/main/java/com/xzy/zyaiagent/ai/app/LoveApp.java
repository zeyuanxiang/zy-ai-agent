package com.xzy.zyaiagent.ai.app;

import com.xzy.zyaiagent.ai.advisor.MyLoggerAdvisor;
import com.xzy.zyaiagent.ai.advisor.MyPermissionAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class LoveApp {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";

    public LoveApp(ChatModel dashscopeChatModel) {
        ChatMemory chatMemory = new InMemoryChatMemory();
        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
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
                .advisors(advisor -> advisor.param("chat_memory_conversation_id", chatId)
                        .param("chat_memory_response_size", 100)
                        .param(MyPermissionAdvisor.HAS_PERMISSION_KEY, hasPermission))
                .user(message)
                .call()
                .chatResponse();
        String content =  chatResponse.getResult().getOutput().getText();
        log.info("content:{}",content);
        return content;
    }


}
