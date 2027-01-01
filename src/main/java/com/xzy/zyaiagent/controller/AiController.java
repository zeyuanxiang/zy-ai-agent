package com.xzy.zyaiagent.controller;

import com.xzy.zyaiagent.ai.agent.ZyManus;
import com.xzy.zyaiagent.ai.app.LoveApp;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;

@RestController()
@RequestMapping("/ai")
public class AiController {

    @Resource
    private LoveApp loveApp;

    @GetMapping("/chat")
    public String doChat(String message,String chatId) {
        return loveApp.doChat(message,chatId);
    }

    @GetMapping(path = "/chatByStream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> doChatBySteam(String message, String chatId) {
        return loveApp.doChatByStream(message,chatId);
    }

    @GetMapping(path = "/chat/sse")
    public Flux<ServerSentEvent<String>> doChatBySse(String message, String chatId) {
        return loveApp.doChatByStream(message,chatId).map(chunk->{
            return ServerSentEvent.builder(chunk).build();
        });
    }

    @GetMapping(path = "/chat/sse/emitter")
    public SseEmitter doChatBySseEmitter(String message, String chatId) {
        SseEmitter sseEmitter = new SseEmitter(50000L);
        loveApp.doChatByStream(message,chatId).subscribe(
                chunk->{
                    try {
                        sseEmitter.send(chunk);
                    } catch (IOException e) {
                        sseEmitter.completeWithError(e);
                    }
                },
                sseEmitter::completeWithError,
                sseEmitter::complete
        );
        return sseEmitter;
    }

    @Resource
    private ToolCallback[] allTools;

    @Resource
    private ChatModel dashscopeChatModel;

    @GetMapping("/chat/manus")
    public SseEmitter doChatWithManus(String message){
        ZyManus zyManus = new ZyManus(allTools, dashscopeChatModel);
        return zyManus.runStream(message);
    }
}
