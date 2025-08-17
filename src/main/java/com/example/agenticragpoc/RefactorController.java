package com.example.agenticragpoc;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RefactorController {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private ToolCallingManager toolCallingManager;

    @Autowired
    private ToolCallingChatOptions chatOptions;

    @PostMapping("/refactor")
    public String refactor(@RequestBody RefactorRequest request) {
        // System prompt to guide full multi-step agentic behavior, now including repoUrl
        String systemPrompt = """
                You are an agentic refactoring assistant. Repo: {repoUrl}. For the query: {query}
                Reason step-by-step: Call tools as needed in sequence (e.g., fetch first, then parse, then analyze).
                If a tool result requires follow-up, call another tool. Continue until you can provide a full refactor.
                """;

        SystemPromptTemplate template = new SystemPromptTemplate(systemPrompt);
        Prompt prompt = template.create(Map.of("query", request.getQuery(), "repoUrl", request.getRepoUrl()), chatOptions);

        ChatResponse chatResponse = chatClient.prompt(prompt).call().chatResponse();

        // Iterative loop for multi-step tool calling
        while (chatResponse.hasToolCalls()) {
            ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, chatResponse);
            // Update prompt with conversation history for next iteration
            prompt = new Prompt(toolExecutionResult.conversationHistory(), chatOptions);
            chatResponse = chatClient.prompt(prompt).call().chatResponse();
        }

        AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
        return assistantMessage.getText();

    }
}