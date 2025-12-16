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

    @GetMapping("/search")
    public Map<String, String> search(@RequestParam(name = "q") String q) {
        if (q == null || q.trim().isEmpty()) return Collections.emptyMap();
        return searchService.searchAsMap(q);
    }

    @GetMapping("/crawlSearch")
    public List<Map<String, Object>> crawlSearch(
            @RequestParam(name = "q") String q,
            @RequestParam(name = "depth", defaultValue = "2") int depth) {

        if (q == null || q.trim().isEmpty()) return Collections.emptyList();

        try {
            // 1. LLM 擴充
            String expandedQuery = llmService.translateToEnglishSearchTerm(q);
            System.out.println("DEBUG: LLM 擴充關鍵字: [" + expandedQuery + "]");

            // 2. Google 搜尋
            Map<String, String> googleResults = searchService.searchAsMap(q);
            
            // 3. 測謊區
            if (googleResults != null && !googleResults.isEmpty()) {
                String firstTitle = googleResults.keySet().iterator().next();
                String firstUrl = googleResults.values().iterator().next();
                System.out.println("DEBUG: Google API 回傳的第一筆資料 -> " + firstTitle + " : " + firstUrl);
            } else {
                System.out.println("DEBUG: Google API 沒回傳任何結果 (Empty)");
                return Collections.emptyList();
            }

            String seedUrl = googleResults.values().iterator().next();

            // 4. 建立評分關鍵字
            List<Keyword> scoringKeywords = new ArrayList<>();
            String[] words = expandedQuery.split("\\s+");
            for (String word : words) {
                double weight = word.equalsIgnoreCase(q) ? 5.0 : 1.0;
                scoringKeywords.add(new Keyword(word, weight));
            }

            // 5. 執行爬蟲
            return searchService.searchWithCrawl(q, seedUrl, depth, scoringKeywords);

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
} // <--- 這個大括號非常重要！一定要有！