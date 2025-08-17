package com.example.agenticragpoc;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.model.Generation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class StubChatModel implements ChatModel {

    @Autowired
    private RefactorTools tools;

    @Override
    public ChatResponse call(Prompt prompt) {
        String userPrompt = prompt.getInstructions().get(0).getText();  // Simplify for stub

        String responseContent;
        // Extract repoUrl from prompt (now included in system prompt)
        Pattern repoPattern = Pattern.compile("Repo: (\\S+)");
        Matcher repoMatcher = repoPattern.matcher(userPrompt);
        String repoUrl = repoMatcher.find() ? repoMatcher.group(1) : "sample-repo"; // Default if not found

        // Extract filePath if mentioned (common in prompts)
        Pattern filePattern = Pattern.compile("(\\w+\\.java)");
        Matcher fileMatcher = filePattern.matcher(userPrompt);
        String filePath = fileMatcher.find() ? fileMatcher.group(1) : "ShoppingCartEndpoint.java"; // Default

        String fetched = tools.fetchFile(repoUrl, filePath);
        String parsed = tools.parseCode(fetched);

        if (userPrompt.contains("analyze the current SOAP requirements")) {
            // Option 1: Dynamic parsing with regex for method name
            Pattern methodPattern = Pattern.compile("e\\.g\\.\\, (\\w+)");
            Matcher matcher = methodPattern.matcher(userPrompt);
            String method = matcher.find() ? matcher.group(1) : "addItem"; // Default
            // Option 5: Rule-based variation
            if (userPrompt.contains("getCart")) {
                responseContent = String.format("Analyzed requirements (parsed: %s): SOAP endpoints for getCart on Java 8/Spring Boot 2.x.\nFor REST on Java 17/Spring Boot 3.x, use GET /cart.\nSuggested endpoint outline: GET /cart returns JSON {items: [{productId: string, quantity: int}]}", parsed);
            } else {
                responseContent = String.format("Analyzed requirements (parsed: %s): SOAP endpoints for %s, getCart on Java 8/Spring Boot 2.x.\nFor REST on Java 17/Spring Boot 3.x, use POST /cart/add.\nSuggested endpoint outline: POST /cart/add with JSON {productId: string, quantity: int}.", parsed, method);
            }
        } else if (userPrompt.contains("Audit the SOAP implementation")) {
            // Option 1: Dynamic for file
            String file = filePath;
            // Option 5: Rule-based for config file
            if (userPrompt.contains("WebServiceConfig.java")) {
                responseContent = String.format("Audit complete for WebServiceConfig.java (parsed: %s): Dependencies on Spring WS in Java 8/Spring Boot 2.x.\nInefficiencies in WSDL config.\nMap to REST config in Spring Boot 3.x with @RestController.\nUpgrade notes: Use Java 17 features like sealed classes if applicable.", parsed);
            } else {
                responseContent = String.format("Audit complete for %s (parsed: %s): Dependencies on Spring WS in Java 8/Spring Boot 2.x.\nInefficiencies in XML parsing and state management.\nMap @PayloadRoot to REST endpoints like @PostMapping in Spring Boot 3.x.\nUpgrade notes: Use Java 17 features like records for data classes.", file, parsed);
            }
        } else if (userPrompt.contains("identify SOAP-specific patterns")) {
            // Option 1: Dynamic for pattern
            Pattern patternPattern = Pattern.compile("SOAP-specific patterns like (\\w+)");
            Matcher matcher = patternPattern.matcher(userPrompt);
            String pattern = matcher.find() ? matcher.group(1) : "@PayloadRoot";
            // Option 5: Rule-based variation for different patterns
            if (userPrompt.contains("@PayloadRoot")) {
                responseContent = String.format("Identified patterns: SOAP %s for addItem (parsed: %s).\nEquivalent in REST on Java 17/Spring Boot 3.x:\n@PostMapping(\"/cart/add\") public Boolean addItem(@RequestBody AddItemRequest request) { ... }.\nUse @GetMapping for getCart.", pattern, parsed);
            } else {
                responseContent = "Identified patterns: SOAP @PayloadRoot for addItem (parsed: " + parsed + ").\nEquivalent in REST on Java 17/Spring Boot 3.x:\n@PostMapping(\"/cart/add\") public Boolean addItem(@RequestBody AddItemRequest request) { ... }.\nUse @GetMapping for getCart.";
            }
        } else if (userPrompt.contains("Refactor the addItem method") && userPrompt.contains("REST")) {
            responseContent = "Refactored code for Java 17/Spring Boot 3.x:\nREST endpoint:\n@RestController public class CartController {\n    @PostMapping(\"/cart/add\") public Boolean addItem(@RequestBody AddItemRequest request) { /* logic */ return true; }\n}\nConfig: Use spring-boot-starter-web.";
        } else if (userPrompt.contains("Generate unit tests") && userPrompt.contains("REST")) {
            // Option 1: Dynamic for test type
            Pattern testPattern = Pattern.compile("tests for (\\w+ mutation)");
            Matcher matcher = testPattern.matcher(userPrompt);
            String testType = matcher.find() ? matcher.group(1) : "addItem";
            // Option 5: Rule-based for query vs mutation
            if (userPrompt.contains("getCart query")) {
                responseContent = "Generated tests for Java 17/Spring Boot 3.x:\n@SpringBootTest class CartControllerTest {\n    @Autowired MockMvc mvc;\n    @Test void testGetCart() {\n        mvc.perform(get(\"/cart\")).andExpect(status().isOk());\n    }\n}";
            } else {
                responseContent = String.format("Generated tests for Java 17/Spring Boot 3.x:\n@SpringBootTest class CartControllerTest {\n    @Autowired MockMvc mvc;\n    @Test void test%s() {\n        mvc.perform(post(\"/cart/add\").content(\"{\\\"productId\\\": \\\"P1\\\", \\\"quantity\\\": 2}\")).andExpect(status().isOk());\n    }\n}", testType.replace(" ", ""));
            }
        } else if (userPrompt.contains("analyze the current REST requirements")) {
            // Similar for REST to GraphQL
            Pattern methodPattern = Pattern.compile("e\\.g\\.\\, (\\w+)");
            Matcher matcher = methodPattern.matcher(userPrompt);
            String method = matcher.find() ? matcher.group(1) : "addItem";
            if (userPrompt.contains("getCart")) {
                responseContent = String.format("Analyzed requirements: REST endpoints for getCart on Java 17/Spring Boot 3.x.\nFor GraphQL, use queries.\nSchema outline:\ntype Query { getCart: [CartItem] };\ntype CartItem { productId: String, quantity: Int };");
            } else {
                responseContent = String.format("Analyzed requirements: REST endpoints for %s, getCart on Java 17/Spring Boot 3.x.\nFor GraphQL, use mutations/queries.\nSchema outline:\ntype Mutation { %s(productId: String!, quantity: Int!): Boolean };\ntype Query { getCart: [CartItem] };\ntype CartItem { productId: String, quantity: Int };", method, method);
            }
        } else if (userPrompt.contains("Audit the REST implementation")) {
            Pattern filePattern1 = Pattern.compile("Parse (\\w+\\.java)");
            Matcher matcher = filePattern1.matcher(userPrompt);
            String file = matcher.find() ? matcher.group(1) : "CartController.java";
            if (userPrompt.contains("WebServiceConfig.java")) {
                responseContent = String.format("Audit complete for WebServiceConfig.java: Dependencies on Spring Web in Java 17/Spring Boot 3.x.\nInefficiencies in REST config.\nMap to GraphQL config with spring-boot-starter-graphql.");
            } else {
                responseContent = String.format("Audit complete for %s: Dependencies on Spring Web in Java 17/Spring Boot 3.x.\nInefficiencies in JSON parsing.\nMap @PostMapping to GraphQL resolvers like @MutationMapping.", file);
            }
        } else if (userPrompt.contains("identify REST-specific patterns")) {
            Pattern patternPattern = Pattern.compile("REST-specific patterns like (\\w+)");
            Matcher matcher = patternPattern.matcher(userPrompt);
            String pattern = matcher.find() ? matcher.group(1) : "@PostMapping";
            if (userPrompt.contains("@PostMapping")) {
                responseContent = String.format("Identified patterns: REST %s for addItem.\nEquivalent in GraphQL:\n@MutationMapping public Boolean addItem(@Argument String productId, @Argument int quantity) { ... }.\nUse @QueryMapping for getCart.", pattern);
            } else {
                responseContent = "Identified patterns: REST @PostMapping for addItem.\nEquivalent in GraphQL:\n@MutationMapping public Boolean addItem(@Argument String productId, @Argument int quantity) { ... }.\nUse @QueryMapping for getCart.";
            }
        } else if (userPrompt.contains("Refactor the addItem method") && userPrompt.contains("GraphQL")) {
            responseContent = "Refactored code for GraphQL:\nGraphQL schema:\ntype Mutation { addItem(productId: String!, quantity: Int!): Boolean }\nResolver class:\n@Controller public class CartResolver {\n    @MutationMapping public Boolean addItem(@Argument String productId, @Argument int quantity) { /* logic */ return true; }\n}\nConfig: Add spring-boot-starter-graphql dependency.";
        } else if (userPrompt.contains("Generate unit tests") && userPrompt.contains("GraphQL")) {
            Pattern testPattern = Pattern.compile("tests for (\\w+ mutation)");
            Matcher matcher = testPattern.matcher(userPrompt);
            String testType = matcher.find() ? matcher.group(1) : "addItem";
            if (userPrompt.contains("getCart query")) {
                responseContent = "Generated tests:\n@SpringBootTest class CartResolverTest {\n    @Autowired GraphQlTester tester;\n    @Test void testGetCart() {\n        tester.document(\"query { getCart { productId quantity } }\").execute().path(\"getCart\").entityList(CartItem.class).hasSize(1);\n    }\n}";
            } else {
                responseContent = String.format("Generated tests:\n@SpringBootTest class CartResolverTest {\n    @Autowired GraphQlTester tester;\n    @Test void test%s() {\n        tester.document(\"mutation { %s(productId: \\\"P1\\\", quantity: 2) }\").execute().path(\"%s\").entity(Boolean.class).isEqualTo(true);\n    }\n}", testType.replace(" ", ""), testType, testType);
            }
        } else {
            responseContent = "Stub response for prompt: " + userPrompt;
        }

        AssistantMessage assistantMessage = new AssistantMessage(responseContent);
        Generation generation = new Generation(assistantMessage);
       ;
        return new ChatResponse(List.of(generation));
    }
}

