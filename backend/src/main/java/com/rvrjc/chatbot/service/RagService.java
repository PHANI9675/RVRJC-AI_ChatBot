package com.rvrjc.chatbot.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Retrieval-Augmented Generation service.
 *
 * At startup it:
 *   1. Reads the RVRJC knowledge base text file.
 *   2. Splits it into overlapping chunks (~500 chars).
 *   3. Embeds each chunk via Gemini text-embedding-004.
 *   4. Stores the chunk + embedding in memory.
 *
 * At query time it embeds the user question and returns the top-K
 * most semantically similar chunks via cosine similarity.
 */
@Slf4j
@Service
public class RagService {

    private static final int CHUNK_SIZE = 500;
    private static final int CHUNK_OVERLAP = 80;
    private static final String KNOWLEDGE_FILE = "knowledge/rvrjc_college.txt";

    @Autowired
    private EmbeddingService embeddingService;

    // In-memory vector store
    private final List<Chunk> vectorStore = new ArrayList<>();

    @PostConstruct
    public void buildVectorStore() {
        log.info("Building RAG vector store from {}", KNOWLEDGE_FILE);
        try {
            ClassPathResource resource = new ClassPathResource(KNOWLEDGE_FILE);
            String fullText = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining("\n"));

            List<String> rawChunks = chunk(fullText, CHUNK_SIZE, CHUNK_OVERLAP);
            log.info("Created {} text chunks — embedding now...", rawChunks.size());

            for (String text : rawChunks) {
                float[] embedding = embeddingService.embed(text);
                if (embedding.length > 0) {
                    vectorStore.add(new Chunk(text, embedding));
                }
            }
            log.info("Vector store ready with {} embedded chunks", vectorStore.size());

        } catch (Exception e) {
            log.error("Failed to build vector store: {}", e.getMessage());
        }
    }

    /**
     * Returns the concatenated text of the top-K most relevant chunks for {@code query}.
     */
    public String retrieve(String query, int topK) {
        if (vectorStore.isEmpty()) {
            return "";
        }
        float[] queryEmb = embeddingService.embed(query);
        if (queryEmb.length == 0) {
            return "";
        }

        return vectorStore.stream()
                .map(c -> Map.entry(c, cosineSimilarity(queryEmb, c.embedding())))
                .sorted(Map.Entry.<Chunk, Double>comparingByValue().reversed())
                .limit(topK)
                .map(e -> e.getKey().text())
                .collect(Collectors.joining("\n\n---\n\n"));
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private List<String> chunk(String text, int size, int overlap) {
        List<String> result = new ArrayList<>();
        // Split on double newlines (paragraph boundaries) first
        String[] paragraphs = text.split("\n{2,}");
        StringBuilder buf = new StringBuilder();

        for (String para : paragraphs) {
            if (buf.length() > 0 && buf.length() + para.length() > size) {
                result.add(buf.toString().trim());
                // carry overlap
                String s = buf.toString();
                buf = new StringBuilder(s.substring(Math.max(0, s.length() - overlap)));
            }
            if (buf.length() > 0) buf.append("\n\n");
            buf.append(para);
        }
        if (buf.length() > 0) {
            result.add(buf.toString().trim());
        }
        return result;
    }

    private double cosineSimilarity(float[] a, float[] b) {
        if (a.length != b.length) return 0.0;
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot  += (double) a[i] * b[i];
            normA += (double) a[i] * a[i];
            normB += (double) b[i] * b[i];
        }
        double denom = Math.sqrt(normA) * Math.sqrt(normB);
        return denom == 0 ? 0.0 : dot / denom;
    }

    private record Chunk(String text, float[] embedding) {}
}
