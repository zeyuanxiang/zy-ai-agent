package com.xzy.zyaiagent.ai.app;

import cn.hutool.core.lang.UUID;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;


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

    @Test
    void testChatWithReport(){
        String chatId = UUID.randomUUID().toString();
        String message = "你好,我是小白，我想找寻我的另一半，我该如何做？";
        LoveApp.LoveReport loveReport = loveApp.doChatWithReport(message, chatId);
        Assertions.assertNotNull(loveReport);
    }

}