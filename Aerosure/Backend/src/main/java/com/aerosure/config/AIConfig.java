package com.aerosure.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.Collections;
import java.util.List;

@Configuration
public class AIConfig {

    @Bean
    public EmbeddingModel embeddingModel() {
        // Fallback Mock Embedding Model for Demo
        // Grok lacks an embeddings endpoint and local libraries can be environment-sensitive.
        // This mock allows the application to start and the AI Chat to work as a general assistant.
        return new EmbeddingModel() {
            @Override
            public List<Double> embed(String text) {
                List<Double> vector = new java.util.ArrayList<>(Collections.nCopies(1536, 0.0));
                vector.set(0, 1.0); // Non-zero magnitude to prevent division by zero in cosine similarity
                return vector;
            }

            @Override
            public List<Double> embed(org.springframework.ai.document.Document document) {
                return embed(document.getContent());
            }

            @Override
            public org.springframework.ai.embedding.EmbeddingResponse call(org.springframework.ai.embedding.EmbeddingRequest request) {
                return new org.springframework.ai.embedding.EmbeddingResponse(Collections.emptyList());
            }
        };
    }

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return new SimpleVectorStore(embeddingModel);
    }
}
