package com.example.ss08_btvn.config;


import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChunkingConfig {

    @Bean("tokenTextSplitter")
    public TextSplitter tokenTextSplitter() {
        return TokenTextSplitter.builder()
                .withChunkSize(600)
                .withMinChunkSizeChars(120)
                .withMinChunkLengthToEmbed(5)
                .withKeepSeparator(true)
                .withMaxNumChunks(10000)
                .build();
    }
}