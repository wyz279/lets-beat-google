package org.groupweb.vscode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.*;

@RestController
public class SearchController {

    private final SearchService searchService;
    private final LlmService llmService;

    @Autowired
    public SearchController(SearchService searchService, LlmService llmService) {
        this.searchService = searchService;
        this.llmService = llmService;
    }

    /**
     * 一般搜尋 (只回傳 Google 結果，不爬蟲)
     */
    @GetMapping("/search")
    public Map<String, String> search(@RequestParam(name = "q") String q) {
        if (q == null || q.trim().isEmpty()) return Collections.emptyMap();
        
        // 直接用原文搜，或者也可以用 LLM 擴充後再搜，這裡示範用原文保持精準
        return searchService.searchAsMap(q);
    }

    /**
     * 進階搜尋 (爬蟲 + LLM 擴充關鍵字算分)
     */
    @GetMapping("/crawlSearch")
    public List<Map<String, Object>> crawlSearch(
            @RequestParam(name = "q") String q,
            @RequestParam(name = "depth", defaultValue = "2") int depth) {

        if (q == null || q.trim().isEmpty()) return Collections.emptyList();

        try {
            // ==========================================
            // Step 1: LLM 擴充關鍵字 (獲取評分標準)
            // ==========================================
            // 輸入 "火鍋" -> 回傳 "火鍋 推薦 美食 餐廳 好吃"
            String expandedQuery = llmService.translateToEnglishSearchTerm(q);
            System.out.println("DEBUG: LLM 建議關鍵字: [" + expandedQuery + "]");

            // ==========================================
            // Step 2: Google 搜尋 (取得種子網頁)
            // ==========================================
            // 這裡用原文 q 去搜比較準，因為 Google 本身就很強
            Map<String, String> googleResults = searchService.searchAsMap(q);
            
            if (googleResults == null || googleResults.isEmpty()) {
                return Collections.emptyList();
            }

            String seedUrl = googleResults.values().iterator().next();

            // ==========================================
            // Step 3: 建立評分關鍵字列表
            // ==========================================
            List<Keyword> scoringKeywords = new ArrayList<>();
            
            // 把 LLM 給的一長串字切開，每個字都變成一個評分項目
            String[] words = expandedQuery.split("\\s+");
            for (String word : words) {
                // 如果是使用者原本輸入的字，權重高一點 (5.0)，其他建議詞 (1.0)
                double weight = word.equalsIgnoreCase(q) ? 5.0 : 1.0;
                scoringKeywords.add(new Keyword(word, weight));
            }

            // ==========================================
            // Step 4: 執行爬蟲與評分
            // ==========================================
            return searchService.searchWithCrawl(q, seedUrl, depth, scoringKeywords);

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}