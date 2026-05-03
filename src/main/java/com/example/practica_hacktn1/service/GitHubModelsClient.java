package com.example.practica_hacktn1.service;

import com.azure.ai.inference.ChatCompletionsClient;
import com.azure.ai.inference.ChatCompletionsClientBuilder;
import com.azure.ai.inference.models.ChatCompletions;
import com.azure.ai.inference.models.ChatCompletionsOptions;
import com.azure.ai.inference.models.ChatRequestMessage;
import com.azure.ai.inference.models.ChatRequestSystemMessage;
import com.azure.ai.inference.models.ChatRequestUserMessage;
import com.azure.core.credential.KeyCredential;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GitHubModelsClient {

    private final ChatCompletionsClient client;
    private final String modelId;

    // Spring inyecta las variables de entorno automáticamente aquí
    public GitHubModelsClient(
            @Value("${GITHUB_MODELS_URL}") String endpoint,
            @Value("${GITHUB_TOKEN}") String token,
            @Value("${MODEL_ID}") String modelId) {

        this.modelId = modelId;
        this.client = new ChatCompletionsClientBuilder()
                .credential(new KeyCredential(token))
                .endpoint(endpoint)
                .buildClient();
    }

    public String generateSummary(int totalUnits, double totalRevenue, String topSku, String topBranch) {
        List<ChatRequestMessage> chatMessages = new ArrayList<>();

        // System prompt exigido en el README
        chatMessages.add(new ChatRequestSystemMessage(
                "Eres un analista que escribe resúmenes breves y claros para emails corporativos."
        ));

        // User prompt dinámico con los datos
        String userPrompt = String.format(
                "Con estos datos: totalUnits=%d, totalRevenue=%.2f, topSku=%s, topBranch=%s. Devuelve un resumen ≤120 palabras para enviar por email.",
                totalUnits, totalRevenue, topSku, topBranch
        );
        chatMessages.add(new ChatRequestUserMessage(userPrompt));

        ChatCompletionsOptions options = new ChatCompletionsOptions(chatMessages);
        options.setModel(modelId);
        options.setMaxTokens(200);

        ChatCompletions completions = client.complete(options);
        return completions.getChoices().get(0).getMessage().getContent().toString();
    }
}