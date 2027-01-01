package com.xzy.zyaiagent.ai.agent;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.xzy.zyaiagent.ai.advisor.MyLoggerAdvisor;
import com.xzy.zyaiagent.ai.agent.model.AgentState;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.internal.StringUtil;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;
import java.util.stream.Collectors;

@Data
@EqualsAndHashCode(callSuper = true)
@Slf4j
public class ToolCallAgent extends ReActAgent{

    /**
     * 可调用的工具
     */
    private final ToolCallback[] availableTools;

    private ChatResponse chatResponse;

    private final ChatOptions chatOptions;

    private final ToolCallingManager toolCallingManager;

    public  ToolCallAgent(ToolCallback[] availableTools){
        super();
        this.availableTools = availableTools;
        this.chatOptions = DashScopeChatOptions.builder().withProxyToolCalls(true).build();
        this.toolCallingManager = ToolCallingManager.builder().build();
    }

    @Override
    public boolean think() {
        if(!StringUtil.isBlank(this.getNextStepPrompt())){
            this.getMessages().add(new UserMessage(this.getNextStepPrompt()));
        }

        try {
            List<Message> messageList = getMessages();
            Prompt prompt = new Prompt(messageList, chatOptions);
            this.chatResponse = this.getChatClient()
                    .prompt(prompt)
                    .system(this.getSystemPrompt())
                    .advisors(new MyLoggerAdvisor())
                    .tools(availableTools)
                    .call()
                    .chatResponse();
            AssistantMessage assistantMessage = chatResponse.getResult().getOutput();

            List<AssistantMessage.ToolCall> toolCalls = assistantMessage.getToolCalls();
            String toolCallInfo = toolCalls.stream()
                    .map(toolCall -> toolCall.name()+":"+toolCall.arguments())
                    .collect(Collectors.joining("\n"));
            log.info("工具调用信息:\n{}",toolCallInfo);
            if(CollUtil.isEmpty(toolCalls)){
                //不调用工具时需要记录助手消息
                messageList.add(assistantMessage);
                return false;
            }else{
                return true;
            }
        } catch (Exception e) {
            log.error(getName()+"思考过程中遇到了问题：",e.getMessage());
            getMessages().add(new AssistantMessage(getName()+"思考过程中遇到了问题："+e.getMessage()));
            return false;
        }
    }

    /**
     * 执行工具调用并处理结果
     *
     * @return 执行结果
     */
    @Override
    public String act() {
        if (!chatResponse.hasToolCalls()) {
            return "没有工具调用";
        }
        // 调用工具
        Prompt prompt = new Prompt(getMessages(), chatOptions);
        ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, chatResponse);
        // 记录消息上下文，conversationHistory 已经包含了助手消息和工具调用返回的结果
        setMessages(toolExecutionResult.conversationHistory());
        // 当前工具调用的结果
        ToolResponseMessage toolResponseMessage = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());
        String results = toolResponseMessage.getResponses().stream()
                .map(response -> "工具 " + response.name() + " 完成了它的任务！结果: " + response.responseData())
                .collect(Collectors.joining("\n"));
        log.info(results);
        return results;
    }

}
