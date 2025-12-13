package org.groupweb.vscode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
public class SearchController {

    private final SearchService searchService;
    private final GoogleQuery googleQuery;

    @Autowired
    public SearchController(SearchService searchService, GoogleQuery googleQuery) {
        this.searchService = searchService;
        this.googleQuery = googleQuery;
    }

    /**
     * ✅ 基本搜尋：使用 Google Custom Search API
     * GET /search?q=KEYWORD
     * 回傳 Map<title, link>
     */
    @GetMapping("/search")
    public Map<String, String> search(@RequestParam(name = "q", required = false) String q) {
        if (q == null || q.trim().isEmpty()) return Collections.emptyMap();

        try {
            Map<String, String> res = searchService.searchAsMap(q);
            return res != null && !res.isEmpty() ? res : Collections.emptyMap();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyMap();
        }
    }

    /**
     * ✅ 進階搜尋：爬取多層網頁並計算分數
     * GET /crawlSearch?q=KEYWORD&depth=2
     */
    @GetMapping("/crawlSearch")
    public List<Map<String, Object>> crawlSearch(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "depth", defaultValue = "2") int depth) {

        if (q == null || q.trim().isEmpty()) return Collections.emptyList();

        try {
            // Step 1: 取得 Google 結果作為種子 URL
            Map<String, String> googleResults = searchService.searchAsMap(q);
            if (googleResults == null || googleResults.isEmpty()) {
                return Collections.emptyList();
            }

            String seedUrl = googleResults.values().iterator().next();
            String seedTitle = googleResults.keySet().iterator().next();

            // Step 2: 建立關鍵字列表
            List<Keyword> keywords = buildKeywordListFromQuery(q);

            // Step 3: 爬取並計算結果
            List<Map<String, Object>> results = searchService.searchWithCrawl(q, seedUrl, depth, keywords);

            return results;

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /**
     * 將查詢字串切成關鍵字
     */
    private List<Keyword> buildKeywordListFromQuery(String q) {
        List<Keyword> keywords = new ArrayList<>();
        if (q == null || q.isEmpty()) return keywords;

        String[] terms = q.trim().split("\\s+");
        for (String term : terms) {
            if (!term.isEmpty()) {
                keywords.add(new Keyword(term, 1.0));
            }
        }
        return keywords;
    }
}
