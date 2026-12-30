package com.pao.ai.demo.config;

import org.springframework.ai.openai.http.okhttp.OpenAiHttpClientBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class OpenAiTimeoutConfig {

    @Bean
    public OpenAiHttpClientBuilderCustomizer openAiHttpClientBuilderCustomizer() {
        return builder -> builder.timeout(Duration.ofMinutes(10));
    }
}
