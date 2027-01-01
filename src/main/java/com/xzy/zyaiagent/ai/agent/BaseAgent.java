package com.xzy.zyaiagent.ai.agent;

import com.xzy.zyaiagent.ai.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.internal.StringUtil;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.ArrayList;
import java.util.List;

@Data
@Slf4j
public abstract class BaseAgent {

    private String name;

    private String systemPrompt;

    private String nextStepPrompt;

    private int currentStep = 0;
    private int maxStep = 10;

    private ChatClient chatClient;

    private List<Message> messages = new ArrayList<>();

    private AgentState state = AgentState.IDLE;

    public String run(String userPrompt){
        if(state != AgentState.IDLE){
            throw new RuntimeException("Agent state can not run: "+state);
        }
        if(StringUtil.isBlank(userPrompt)){
            throw new RuntimeException("userPrompt can not be blank");
        }
        state = AgentState.RUNNING;
        //维护消息列表
        messages.add(new UserMessage(userPrompt));
        List<String> results = new ArrayList<>();
        for (int i = 0; i < maxStep && state != AgentState.FINISHED; i++) {
            currentStep = i+1;
            String result = "Step "+currentStep+": "+ step();
            results.add(result);
            log.info("Agent step: "+currentStep);
        }
        if(currentStep >= maxStep){
            state = AgentState.FINISHED;
            results.add("Agent finished current step: "+currentStep);
        }
        return String.join("\n",results);
    }
    public abstract String step();
}
