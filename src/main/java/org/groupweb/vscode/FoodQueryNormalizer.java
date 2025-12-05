package org.groupweb.vscode;

import org.springframework.stereotype.Service;

@Service
public class FoodQueryNormalizer {

    // 多語言食物關鍵詞
    private static final String MULTI_FOOD_KEYWORDS = 
        "food 美食 食べ物 음식 comida nourriture";

    // 將使用者輸入轉成一定要包含食物相關的查詢
    public String normalizeToFood(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            return MULTI_FOOD_KEYWORDS;
        }

        // 移除明顯亂碼，只保留文字與數字
        String cleaned = userInput.replaceAll("[^\\p{L}\\p{N}]+", " ").trim();

        // 若文字太短或看起來亂碼 → 補上食物關鍵詞
        if (cleaned.length() <= 1) {
            return MULTI_FOOD_KEYWORDS;
        }

        // 永遠加上多語言食物關鍵詞
        return cleaned + " " + MULTI_FOOD_KEYWORDS;
    }
}


