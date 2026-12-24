package com.xzy.zyaiagent.ai.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformer.KeywordMetadataEnricher;
import org.springframework.ai.transformer.SummaryMetadataEnricher;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MyKeyWordMetadataEnricher {

    @Resource
    private ChatModel dashscopeChatModel;

    @Resource
    private LoveAppDocumentLoader loveAppDocumentLoader;

    //关键词元信息增强器
    public List<Document> enricherByKeyWord(List<Document> documents) {
        KeywordMetadataEnricher keywordMetadataEnricher = new KeywordMetadataEnricher(dashscopeChatModel, 5);
        return keywordMetadataEnricher.apply(documents);
    }

    //摘要元信息增强器
    public List<Document> enricherBySummary(List<Document> documents) {
        SummaryMetadataEnricher summaryMetadataEnricher = new SummaryMetadataEnricher(dashscopeChatModel,
                List.of(SummaryMetadataEnricher.SummaryType.PREVIOUS, SummaryMetadataEnricher.SummaryType.CURRENT, SummaryMetadataEnricher.SummaryType.NEXT));
        return summaryMetadataEnricher.apply(documents);
    }

    @Bean
    public VectorStore loveAppVectorStore(EmbeddingModel dashscopeEmbeddingModel) {
        VectorStore vectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel).build();

        List<Document> documents = loveAppDocumentLoader.loadMarkdowns();
        List<Document> enrichereDocs = enricherByKeyWord(documents);
        vectorStore.add(enrichereDocs);

        return vectorStore;
    }


}
