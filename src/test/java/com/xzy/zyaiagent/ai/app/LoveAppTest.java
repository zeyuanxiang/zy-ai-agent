package com.xzy.zyaiagent.ai.app;

import cn.hutool.core.lang.UUID;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoveAppTest {

    @Resource
    private LoveApp loveApp;

    @Test
    void testChatMeremory() {
        String chatId = UUID.randomUUID().toString();
        //第一轮对话
        String message = "你好,我是小白";
        String answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
        //第二轮对话
        message = "如何寻找另一半？";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);

        //第三轮对话
        message = "我是谁？";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);

    }

}