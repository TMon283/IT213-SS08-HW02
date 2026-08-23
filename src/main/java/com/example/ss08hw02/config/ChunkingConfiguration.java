package com.example.ss08hw02.config;

import java.util.List;

import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Chunking strategies used when CRM documents are ingested.
 */
@Configuration(proxyBeanMethods = false)
public class ChunkingConfiguration {

    /**
     * Suitable for step-by-step refund procedures (document type A).
     *
     * <p>The relatively large chunk and the 350-character punctuation boundary
     * keep adjacent short steps together in normal CRM procedures. A new line is
     * the only preferred cut point because every step occupies its own line.</p>
     */
    @Bean("refundProcedureTextSplitter")
    public TextSplitter refundProcedureTextSplitter() {
        return TokenTextSplitter.builder()
                .withChunkSize(600)
                .withMinChunkSizeChars(350)
                .withMinChunkLengthToEmbed(20)
                .withMaxNumChunks(100)
                .withKeepSeparator(true)
                .withPunctuationMarks(List.of('\n'))
                .build();
    }

    /**
     * Suitable for markdown policies organized by chapter and article
     * (document type B).
     */
    @Bean("loyaltyPolicyTextSplitter")
    public TextSplitter loyaltyPolicyTextSplitter() {
        return new MarkdownHeaderTextSplitter();
    }
}
