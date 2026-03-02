package com.springAI.OpenAi;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.JedisPooled;

@Configuration
public class AppConfig {

    @Bean
    public JedisPooled jedisPooled(){
        return new JedisPooled("localhost",6379);

    }

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel){
        return RedisVectorStore.builder(new JedisPooled(),embeddingModel)
                .indexName("product-index")
                .initializeSchema(true)
                .build();
    }
}
