package com.xzy.zyaiagent.ai.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;

public class MyVectorStoreWrite {

    @Resource
    public VectorStore vectorStore;

    public void write(List<Document> documents){
        vectorStore.accept(documents);
    }
}
