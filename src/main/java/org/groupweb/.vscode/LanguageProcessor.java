import java.util.*;

public class LanguageProcessor {

    // Multilingual Lexicon Map 
    private final Map<String, List<String>> FOOD_KEYWORDS = new HashMap<>();

    public LanguageProcessor() {

        // English
        FOOD_KEYWORDS.put("en", Arrays.asList("food", "restaurant", "cuisine", "meal", "dining", "tasty", "delicious",
                "snack", "dessert", "drink", "coffee", "tea", "cake", "bread", "pizza", "burger", "barbecue", "recipe",
                "cook", "menu", "buffet", "street food", "eat", "bake", "spice", "seafood", "breakfast", "lunch", "dinner"));

        // Chinese (Traditional / Simplified)
        FOOD_KEYWORDS.put("zh", Arrays.asList("美食", "餐廳", "料理", "食物", "吃", "喝", "飲料", "甜點", "蛋糕", "咖啡", "晚餐",
                "午餐", "早餐", "夜市", "燒烤", "火鍋", "小吃", "烹飪", "食譜", "美味", "推薦", "必吃", "便當", "壽司", "拉麵",
                "牛排", "海鮮", "炸雞", "飲品", "下午茶"));

    }
}


