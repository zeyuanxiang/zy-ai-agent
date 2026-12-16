package com.xzy.zyaiagent.ai.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.*;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.core.Ordered;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 自定义权限 Advisor
 * 在调用大模型前校验权限，无权限时直接拒绝，不调用模型
 */
@Slf4j
public class MyPermissionAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {

    /**
     * 权限参数名，可通过 advisors(advisor -> advisor.param(...)) 动态传入
     */
    public static final String HAS_PERMISSION_KEY = "hasPermission";

    private static final String DEFAULT_DENY_RESPONSE = "抱歉，您暂无权限使用该功能，请联系管理员。";

    private final String denyResponse;

    public MyPermissionAdvisor() {
        this(DEFAULT_DENY_RESPONSE);
    }

    public MyPermissionAdvisor(String denyResponse) {
        this.denyResponse = denyResponse;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        // 权限校验放在最外层，最先执行
        return Ordered.HIGHEST_PRECEDENCE;
    }

    private boolean hasPermission(AdvisedRequest request) {
        Object permission = request.adviseContext().get(HAS_PERMISSION_KEY);
        // 未传权限参数时默认放行，传 false 时拒绝
        return permission == null || Boolean.TRUE.equals(permission);
    }

    private AdvisedResponse createDenyResponse(AdvisedRequest request) {
        ChatResponse response = new ChatResponse(List.of(
                new Generation(new AssistantMessage(this.denyResponse))));
        return new AdvisedResponse(response, request.adviseContext());
    }

    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        if (!hasPermission(advisedRequest)) {
            log.warn("权限校验未通过，拒绝请求: {}", advisedRequest.userText());
            return createDenyResponse(advisedRequest);
        }
        return chain.nextAroundCall(advisedRequest);
    }

    @Override
    public Flux<AdvisedResponse> aroundStream(AdvisedRequest advisedRequest, StreamAroundAdvisorChain chain) {
        if (!hasPermission(advisedRequest)) {
            log.warn("权限校验未通过，拒绝流式请求: {}", advisedRequest.userText());
            return Flux.just(createDenyResponse(advisedRequest));
        }
        return chain.nextAroundStream(advisedRequest);
    }
}
