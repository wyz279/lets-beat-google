package org.groupweb.vscode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.*;

@RestController
public class SearchController {

    private final SearchService searchService;
    private final LlmService llmService;             // 1. 改用 LlmService
    private final LanguageProcessor languageProcessor; // 用來拿通用的英文食物詞庫

    @Autowired
    public SearchController(SearchService searchService, 
                            LlmService llmService,
                            LanguageProcessor languageProcessor) {
        this.searchService = searchService;
        this.llmService = llmService;
        this.languageProcessor = languageProcessor;
    }

    /**
     * 一般搜尋 (不爬蟲)
     */
    @GetMapping("/search")
    public Map<String, String> search(@RequestParam(name = "q") String q) {
        if (q == null || q.trim().isEmpty()) return Collections.emptyMap();
        
        // 1. LLM 翻譯：把 "火鍋" -> "Hot Pot"
        String translatedQuery = llmService.translateToEnglishSearchTerm(q);
        System.out.println("DEBUG: LLM 翻譯 [" + q + "] -> [" + translatedQuery + "]");

        // 2. 用英文去搜
        return searchService.searchAsMap(translatedQuery);
    }

    /**
     * 進階搜尋 (爬蟲 + 算分)
     */
    @GetMapping("/crawlSearch")
    public List<Map<String, Object>> crawlSearch(
            @RequestParam(name = "q") String q,
            @RequestParam(name = "depth", defaultValue = "2") int depth) {

        if (q == null || q.trim().isEmpty()) return Collections.emptyList();

        try {
            // ==========================================
            // Step 1: LLM 翻譯 (核心修改)
            // ==========================================
            // 把使用者的輸入 (不管是中文、印尼文) 通通轉成英文關鍵字
            String translatedQuery = llmService.translateToEnglishSearchTerm(q);
            System.out.println("DEBUG: LLM 翻譯 [" + q + "] -> [" + translatedQuery + "]");

            // ==========================================
            // Step 2: Google 搜尋 (用英文)
            // ==========================================
            Map<String, String> googleResults = searchService.searchAsMap(translatedQuery);
            
            if (googleResults == null || googleResults.isEmpty()) {
                return Collections.emptyList();
            }

            // 取得第一筆網址當作爬蟲起點
            String seedUrl = googleResults.values().iterator().next();

            // ==========================================
            // Step 3: 建立「評分用」的關鍵字列表 (全英文)
            // ==========================================
            List<Keyword> scoringKeywords = new ArrayList<>();

            // 3.1 加入 LLM 翻譯好的核心關鍵字 (例如 "Hot Pot")，權重最高
            scoringKeywords.add(new Keyword(translatedQuery, 5.0));

            // 3.2 加入通用的英文美食詞庫 (例如 "delicious", "restaurant"...)
            // 這樣可以確保如果是食記或餐廳網頁，分數會更高
            List<String> enFoodWords = languageProcessor.getFoodKeywords("en");
            if (enFoodWords != null) {
                for (String word : enFoodWords) {
                    scoringKeywords.add(new Keyword(word, 1.0));
                }
            }

            // ==========================================
            // Step 4: 執行爬蟲與評分
            // ==========================================
            // 傳入的是英文網址 (seedUrl) 和 英文關鍵字 (scoringKeywords)
            // 這樣 WordCounter 就完全不需要擔心中文亂碼問題了！
            return searchService.searchWithCrawl(translatedQuery, seedUrl, depth, scoringKeywords);

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}