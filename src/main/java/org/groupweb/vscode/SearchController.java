package org.groupweb.vscode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.*;

@RestController
public class SearchController {

    private final SearchService searchService;
    private final LanguageProcessor languageProcessor;
    private final FoodQueryNormalizer foodQueryNormalizer;

    @Autowired
    public SearchController(SearchService searchService, 
                            LanguageProcessor languageProcessor,
                            FoodQueryNormalizer foodQueryNormalizer) {
        this.searchService = searchService;
        this.languageProcessor = languageProcessor;
        this.foodQueryNormalizer = foodQueryNormalizer;
    }

    @GetMapping("/crawlSearch")
    public List<Map<String, Object>> crawlSearch(
            @RequestParam(name = "q") String q,
            @RequestParam(name = "depth", defaultValue = "2") int depth) {

        if (q == null || q.trim().isEmpty()) return Collections.emptyList();

        try {
            // 1. 給 Google 的：乾淨的字串 (例如 "提拉米蘇 美食")
            String normalizedQuery = foodQueryNormalizer.normalizeToFood(q);
            Map<String, String> googleResults = searchService.searchAsMap(normalizedQuery);
            
            if (googleResults == null || googleResults.isEmpty()) return Collections.emptyList();

            // 2. 給爬蟲的：豐富的關鍵字 (例如 提拉米蘇, 美食, 好吃, 甜點...)
            List<Keyword> scoringKeywords = new ArrayList<>();
            scoringKeywords.add(new Keyword(q, 5.0)); // 使用者輸入的字權重最高

            String lang = languageProcessor.detectLanguage(q);
            List<String> extendedWords = languageProcessor.getFoodKeywords(lang);
            if (extendedWords != null) {
                for (String word : extendedWords) {
                    scoringKeywords.add(new Keyword(word, 1.0));
                }
            }

            // 3. 執行爬蟲
            String seedUrl = googleResults.values().iterator().next();
            return searchService.searchWithCrawl(q, seedUrl, depth, scoringKeywords);

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
    
    // search 路由也加上 normalizer
    @GetMapping("/search")
    public Map<String, String> search(@RequestParam(name = "q") String q) {
         return searchService.searchAsMap(foodQueryNormalizer.normalizeToFood(q));
    }
}