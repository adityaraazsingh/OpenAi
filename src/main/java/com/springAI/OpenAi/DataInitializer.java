package com.springAI.OpenAi;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Component
public class DataInitializer {
    @Autowired
    private VectorStore vectorStore;

    // 500,30,20,500,false
    @PostConstruct //?????
    public void initData(){
        TextReader textReader = new TextReader(new ClassPathResource("products.txt"));
        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter(false );
        List<Document> documents = tokenTextSplitter.split(textReader.get());

        vectorStore.add(documents);
    }

}
