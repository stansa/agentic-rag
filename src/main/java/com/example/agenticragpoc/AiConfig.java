// src/main/java/com/example/agenticragpoc/AiConfig.java
package com.example.agenticragpoc;

//import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.tool.DefaultToolCallingManager;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.openai.OpenAiChatModel;
//import org.springframework.ai.model.function.ToolCallingManager;
//import org.springframework.ai.model.function.DefaultToolCallingManager;
//import org.springframework.ai.model.function.ToolCallingChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Value("${spring.ai.openai.api-key:stub}")
    private String openAiApiKey;

    @Bean
    public ChatClient chatClient(ChatModel chatModel, RefactorTools tools) {
        return ChatClient.builder(chatModel)
                .defaultTools(tools) // Updated for compatibility
                .build();
    }

    @Bean
    public ChatModel chatModel() {
        // For PoC: Use stub
        return new StubChatModel();

        // For production: Uncomment and use real LLM
        // return new OpenAiChatModel(openAiApiKey);
    }

    @Bean
    public ToolCallingManager toolCallingManager() {
        return DefaultToolCallingManager.builder().build();
    }

    @Bean
    public ToolCallingChatOptions chatOptions() {
        return ToolCallingChatOptions.builder()
                .internalToolExecutionEnabled(false) // User-controlled for multi-step
                .build();
    }
}
