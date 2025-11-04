import java.util.*;

public class LanguageProcessor {

    // Multilingual Lexicon Map 
    private final Map<String, List<String>> FOOD_KEYWORDS = new HashMap<>();

    public LanguageProcessor() {

        // English
        FOOD_KEYWORDS.put("en", Arrays.asList("food", "restaurant", "cuisine", "meal", "dining", "tasty", "delicious",
                "snack", "dessert", "drink", "coffee", "tea", "cake", "bread", "pizza", "burger", "barbecue", "recipe",
                "cook", "menu", "buffet", "street food", "eat", "bake", "spice", "seafood", "breakfast", "lunch", "dinner"));
 

    }
}

