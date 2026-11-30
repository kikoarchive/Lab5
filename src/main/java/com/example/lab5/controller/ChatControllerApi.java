package com.example.lab5.controller;

import com.example.lab5.model.SaveArticleToEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientResponseException;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Controller
@RequiredArgsConstructor
public class ChatControllerApi {
    private static final ClassPathResource TEMPLATE = new ClassPathResource("prompts/article-prompt.st");
    private static final Pattern FENCE = Pattern.compile("(?is)^```(?:json)?\\h*\\R(.*?)\\R\\h*```$");
    private static final Locale UKRAINIAN = Locale.forLanguageTag("uk-UA");

    private final OpenAiChatModel chatModel;
    private final ObjectMapper objectMapper;

    @Value("${spring.ai.openai.chat.options.model}")
    private String modelName;

    @ModelAttribute("modelName")
    public String modelName() {
        return modelName;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/generate-all")
    public String generateAll(@RequestParam(defaultValue = "") String message, Model model) {
        model.addAttribute("message", message);
        if (message.isBlank()) {
            model.addAttribute("error", "Введіть бібліографічний опис статті.");
            return "index";
        }

        Prompt prompt = new PromptTemplate(TEMPLATE).create(Map.of("message", message));
        ChatResponse response;
        long generationStart = System.nanoTime();
        try {
            response = chatModel.call(prompt);
        } catch (RuntimeException exception) {
            model.addAttribute("error", apiError(exception));
            return "index";
        }
        model.addAttribute("generationTime", elapsedSeconds(generationStart));
        if (response == null || response.getResult() == null || response.getResult().getOutput() == null
                || response.getResult().getOutput().getText() == null || response.getResult().getOutput().getText().isBlank()) {
            model.addAttribute("error", "Модель повернула порожню відповідь. Спробуйте ще раз.");
            return "index";
        }

        String cleanedJson = cleanMarkdown(response.getResult().getOutput().getText());
        try {
            SaveArticleToEntity article = objectMapper.readValue(cleanedJson, SaveArticleToEntity.class);
            if (article == null) {
                model.addAttribute("error", "Очікувався JSON-об’єкт із полями статті.");
                return "index";
            }
            model.addAttribute("json", objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(article));
            model.addAttribute("article", article);
        } catch (JsonProcessingException exception) {
            model.addAttribute("error", "Відповідь моделі не вдалося прочитати як JSON-об’єкт статті.");
        }
        return "index";
    }

    static String cleanMarkdown(String response) {
        String trimmed = response.strip();
        Matcher fence = FENCE.matcher(trimmed);
        return fence.matches() ? fence.group(1).strip() : trimmed;
    }

    private static String elapsedSeconds(long start) {
        return String.format(UKRAINIAN, "%.2f", (System.nanoTime() - start) / 1_000_000_000.0);
    }

    private static String apiError(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            // Spring AI also wraps HTTP errors in AI exceptions with the status in their message.
            String detail = String.valueOf(cause.getMessage());
            int status = cause instanceof RestClientResponseException http ? http.getStatusCode().value() : 0;
            if (status == 401 || detail.contains("HTTP 401") || detail.contains("invalid_api_key")) {
                return "Google відхилив API-ключ. Перевірте GEMINI_API_KEY і перезапустіть застосунок.";
            }
            if (status == 429 || detail.contains("HTTP 429") || detail.contains("insufficient_quota")
                    || detail.contains("rate_limit_exceeded")) {
                return "Досягнуто ліміту Google Gemini. Перевірте квоту або повторіть запит пізніше.";
            }
            if (status == 403 || detail.contains("HTTP 403")) {
                return "Доступ до моделі відхилено. Перевірте дозволи ключа Google Gemini.";
            }
        }
        return "Не вдалося отримати відповідь Google Gemini. Перевірте з’єднання та доступність сервісу.";
    }
}
