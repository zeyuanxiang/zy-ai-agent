package com.xzy.zyaiagent.ai.rag.reader;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentReader;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 自定义 DocumentReader：读取 GitHub 仓库信息与 README 文档。
 * <p>
 * 使用 GitHub REST API，无需额外依赖（复用项目已有的 hutool）。
 * 未传 token 时读取环境变量 GITHUB_TOKEN，未配置则匿名访问（每小时限 60 次）。
 */
@Slf4j
public class GitHubDocumentReader implements DocumentReader {

    private static final String DEFAULT_API_URL = "https://api.github.com";

    private final String apiUrl;

    private final String owner;

    private final String repo;

    private final String branch;

    private final String token;

    private GitHubDocumentReader(Builder builder) {
        this.apiUrl = StrUtil.blankToDefault(builder.apiUrl, DEFAULT_API_URL);
        this.owner = builder.owner;
        this.repo = builder.repo;
        this.branch = builder.branch;
        this.token = StrUtil.blankToDefault(builder.token, System.getenv("GITHUB_TOKEN"));
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public List<Document> get() {
        List<Document> documents = new ArrayList<>();
        documents.add(readRepository());
        Document readme = readReadme();
        if (readme != null) {
            documents.add(readme);
        }
        return documents;
    }

    /**
     * 读取仓库基础信息，生成一个 Document。
     */
    private Document readRepository() {
        String url = apiUrl + "/repos/" + owner + "/" + repo;
        JSONObject json = getJson(url, "application/vnd.github+json");
        if (json == null) {
            throw new IllegalStateException("读取 GitHub 仓库信息失败: " + owner + "/" + repo);
        }

        String fullName = json.getStr("full_name", owner + "/" + repo);
        String description = StrUtil.blankToDefault(json.getStr("description"), "无");
        String language = StrUtil.blankToDefault(json.getStr("language"), "未知");
        String defaultBranch = json.getStr("default_branch", "main");
        String htmlUrl = json.getStr("html_url", "https://github.com/" + owner + "/" + repo);

        StringBuilder content = new StringBuilder();
        content.append("GitHub 仓库：").append(fullName).append("\n");
        content.append("描述：").append(description).append("\n");
        content.append("主要语言：").append(language).append("\n");
        content.append("默认分支：").append(defaultBranch).append("\n");
        content.append("Star 数：").append(json.getInt("stargazers_count", 0)).append("\n");
        content.append("Fork 数：").append(json.getInt("forks_count", 0)).append("\n");
        content.append("Watch 数：").append(json.getInt("subscribers_count", 0)).append("\n");
        content.append("开放 Issue 数：").append(json.getInt("open_issues_count", 0)).append("\n");
        content.append("Topics：").append(StrUtil.join(", ", json.getJSONArray("topics"))).append("\n");
        content.append("创建时间：").append(StrUtil.blankToDefault(json.getStr("created_at"), "未知")).append("\n");
        content.append("更新时间：").append(StrUtil.blankToDefault(json.getStr("updated_at"), "未知")).append("\n");
        content.append("主页：").append(StrUtil.blankToDefault(json.getStr("homepage"), "无")).append("\n");
        content.append("克隆地址：").append(StrUtil.blankToDefault(json.getStr("clone_url"), "无")).append("\n");
        content.append("仓库地址：").append(htmlUrl);

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("source", "github");
        metadata.put("github_type", "repository");
        metadata.put("github_owner", owner);
        metadata.put("github_repo", repo);
        metadata.put("github_full_name", fullName);
        metadata.put("github_url", json.getStr("url"));
        metadata.put("github_html_url", htmlUrl);
        metadata.put("github_default_branch", defaultBranch);
        metadata.put("github_language", language);

        return new Document(content.toString(), metadata);
    }

    /**
     * 读取仓库 README 内容，生成一个 Document；仓库没有 README 时返回 null。
     */
    private Document readReadme() {
        String url = apiUrl + "/repos/" + owner + "/" + repo + "/readme";
        if (StrUtil.isNotBlank(branch)) {
            url += "?ref=" + URLEncoder.encode(branch, StandardCharsets.UTF_8);
        }
        HttpResult result = request(url, "application/vnd.github.raw");
        if (result.status == 404) {
            log.warn("GitHub 仓库 {}/{} 没有 README 文件", owner, repo);
            return null;
        }
        if (result.status < 200 || result.status >= 300) {
            throw new IllegalStateException("读取 GitHub README 失败, status=" + result.status + ", body=" + result.body);
        }

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("source", "github");
        metadata.put("github_type", "readme");
        metadata.put("github_owner", owner);
        metadata.put("github_repo", repo);
        metadata.put("github_path", "README.md");
        metadata.put("github_html_url", "https://github.com/" + owner + "/" + repo + "#readme");
        return new Document(result.body, metadata);
    }

    private JSONObject getJson(String url, String accept) {
        HttpResult result = request(url, accept);
        if (result.status < 200 || result.status >= 300) {
            throw new IllegalStateException("请求 GitHub API 失败, status=" + result.status + ", body=" + result.body);
        }
        return JSONUtil.parseObj(result.body);
    }

    private HttpResult request(String url, String accept) {
        HttpRequest request = HttpRequest.get(url)
                .header("Accept", accept)
                .header("User-Agent", "zy-ai-agent")
                .timeout(15000);
        if (StrUtil.isNotBlank(token)) {
            request.header("Authorization", "Bearer " + token);
        }
        try (HttpResponse response = request.execute()) {
            return new HttpResult(response.getStatus(), response.body());
        }
    }

    private record HttpResult(int status, String body) {
    }

    public static class Builder {

        private String apiUrl;

        private String owner;

        private String repo;

        private String branch;

        private String token;

        /** 自定义 GitHub API 地址，默认为 https://api.github.com */
        public Builder apiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
            return this;
        }

        public Builder owner(String owner) {
            this.owner = owner;
            return this;
        }

        public Builder repo(String repo) {
            this.repo = repo;
            return this;
        }

        /** 可选，指定读取 README 的分支，默认使用仓库默认分支 */
        public Builder branch(String branch) {
            this.branch = branch;
            return this;
        }

        /** 可选，GitHub 访问令牌；不传则读取环境变量 GITHUB_TOKEN */
        public Builder token(String token) {
            this.token = token;
            return this;
        }

        public GitHubDocumentReader build() {
            if (StrUtil.isBlank(owner)) {
                throw new IllegalArgumentException("owner 不能为空");
            }
            if (StrUtil.isBlank(repo)) {
                throw new IllegalArgumentException("repo 不能为空");
            }
            return new GitHubDocumentReader(this);
        }
    }
}
