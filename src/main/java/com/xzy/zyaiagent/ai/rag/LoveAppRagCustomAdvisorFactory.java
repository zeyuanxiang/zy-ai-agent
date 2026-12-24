package com.xzy.zyaiagent.ai.rag;

import com.alibaba.cloud.ai.advisor.RetrievalRerankAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

@Slf4j
public class LoveAppRagCustomAdvisorFactory {

    public static Advisor createAdvisor(VectorStore dashscopeVectorStore,String status) {
        Filter.Expression expressionBuilder = new FilterExpressionBuilder()
                .eq("status", status)
                .build();

        VectorStoreDocumentRetriever retriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(dashscopeVectorStore)
                .filterExpression(expressionBuilder)
                .similarityThreshold(0.5)
                .topK(5)
                .build();
        return RetrievalAugmentationAdvisor.builder().documentRetriever(retriever).build();
    }
}
