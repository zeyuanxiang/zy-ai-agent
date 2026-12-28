package com.xzy.zyaiagent.ai.register;

import com.xzy.zyaiagent.ai.tools.*;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbacks;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 配置类，用于注册各种工具
 * 该类负责创建和配置所有需要的工具实例，并将它们注册为Spring Bean
 */
@Configuration
public class ToolRegistration {

    /**
     * 从配置文件中注入搜索API的密钥
     * 使用@Value注解从配置文件中获取search-api.api-key的值
     */
    @Value("${search-api.api-key}")
    private String searchApiKey;

    /**
     * 创建并返回所有工具的回调数组
     * 该方法初始化各种工具实例，并通过ToolCallbacks.from()方法将它们转换为回调数组
     *
     * @return 包含所有工具回调的数组
     */
    @Bean
    public ToolCallback[] allTools() {
        // 创建文件操作工具实例
        FileOperationTool fileOperationTool = new FileOperationTool();
        // 创建网络搜索工具实例，并传入API密钥
        WebSearchTool webSearchTool = new WebSearchTool(searchApiKey);
        // 创建网页抓取工具实例
        WebScrapingTool webScrapingTool = new WebScrapingTool();
        // 创建资源下载工具实例
        ResourceDownloadTool resourceDownloadTool = new ResourceDownloadTool();
        // 创建终端操作工具实例
        TerminalOperationTool terminalOperationTool = new TerminalOperationTool();
        // 创建PDF生成工具实例
        PDFGenerationTool pdfGenerationTool = new PDFGenerationTool();
        // 将所有工具实例转换为回调数组并返回
        return ToolCallbacks.from(
                fileOperationTool,
                webSearchTool,
                webScrapingTool,
                resourceDownloadTool,
                terminalOperationTool,
                pdfGenerationTool
        );
    }
}
