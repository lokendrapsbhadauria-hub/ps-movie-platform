package com.ps.movie.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "llm")
@Getter
@Setter
public class LLMConfig {
    private String apiUrl = "https://api.groq.com/openai/v1/chat/completions";
    private String apiKey = "";
    private String model = "llama3-8b-8192";
}
