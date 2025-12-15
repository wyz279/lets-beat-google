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

        // 使用 gemini-2.5-flash (快速且免費)
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;

        // 2. 設定 Prompt：讓 AI 根據語言「原地擴充」關鍵字，而不是強制翻譯
        String prompt = "You are a keyword generator for a food search engine. Analyze the input: '" + userInput + "'.\n" +
                        "Tasks:\n" +
                        "1. Identify the language of the input.\n" +
                        "2. If input is **gibberish/random** (e.g., 'asdf', '1234'), output 'food'.\n" +
                        "3. If input is **food-related**, output the input keyword PLUS 5 related adjectives or nouns in the **SAME LANGUAGE**.\n" +
                        "   (e.g., input '火鍋' -> output '火鍋 推薦 美食 餐廳 好吃 必吃')\n" +
                        "   (e.g., input 'Bakso' -> output 'Bakso enak resep warung terbaik')\n" +
                        "4. If input is **NOT food-related** (e.g., 'Tesla'), output the input followed by 'food' (e.g., 'Tesla food').\n" +
                        "5. Output ONLY the space-separated keywords string, no explanation.";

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
            List<Map> candidates = (List<Map>) response.get("candidates");
            Map content = (Map) candidates.get(0).get("content");
            List<Map> parts = (List<Map>) content.get("parts");
            String text = (String) parts.get(0).get("text");

            return text.trim();

        } catch (Exception e) {
            e.printStackTrace();
            return userInput; // 失敗時回傳原文，至少還能搜
        }
    }
}