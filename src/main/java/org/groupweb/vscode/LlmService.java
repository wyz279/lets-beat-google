package org.groupweb.vscode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.*;

@Service
public class LlmService {

    @Value("${gemini.api.key}") 
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    public String translateToEnglishSearchTerm(String userInput) {
        // 1. 基本防呆
        if (userInput == null || userInput.trim().isEmpty()) return "food";

        // 使用 gemini-1.5-flash (目前最穩定且免費)
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;

        // 2. 設定 Prompt：教 AI 區分亂碼、非食物和食物
        String prompt = "You are a query optimizer for a food search engine. Analyze the input: '" + userInput + "'.\n" +
                        "Follow these rules strictly:\n" +
                        "1. If the input is **gibberish, random characters, senseless symbols, or just numbers** (e.g., 'asdf', '12345', '%%##'), output exactly 'food'.\n" +
                        "2. If the input is a **meaningful word/concept but strictly non-food related** (e.g., 'Tesla', 'Python', 'Chair'), output the input translated to English followed by ' food' (e.g., 'Tesla food').\n" +
                        "3. If the input is **food-related** (in any language), translate it to specific English food keywords (max 3 words).\n" +
                        "Output ONLY the result string, no explanation.";

        // 3. 建構 Request JSON
        Map<String, Object> requestBody = Map.of(
            "contents", List.of(
                Map.of("parts", List.of(
                    Map.of("text", prompt)
                ))
            )
        );

        try {
            // 4. 發送請求
            Map response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            // 5. 解析回傳資料
            // 結構: candidates[0] -> content -> parts[0] -> text
            List<Map> candidates = (List<Map>) response.get("candidates");
            Map content = (Map) candidates.get(0).get("content");
            List<Map> parts = (List<Map>) content.get("parts");
            String text = (String) parts.get(0).get("text");

            return text.trim();

        } catch (Exception e) {
            e.printStackTrace();
            // 如果 API 失敗 (例如斷網或額度滿)，回傳安全值 "food" 避免程式崩潰
            return "food"; 
        }
    }
}