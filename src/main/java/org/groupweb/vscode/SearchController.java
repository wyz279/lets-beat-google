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
     * Simple search: return Google results as-is (title -> url map).
     * GET /search?q=KEYWORD
     */
    @GetMapping("/search")
    public Map<String, String> search(@RequestParam(name = "q", required = false) String q) {
        if (q == null || q.trim().isEmpty()) return Collections.emptyMap();

        try {
            Map<String, String> res = searchService.search(q);
            return res != null && !res.isEmpty() ? res : googleQuery.queryByApi(q);
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    /**
     * Advanced search with crawl + scoring + ranking.
     * GET /crawlSearch?q=KEYWORD&depth=2
     * Returns list of {url, title, score} sorted by score descending.
     */
    @GetMapping("/crawlSearch")
    public List<Map<String, Object>> crawlSearch(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "depth", defaultValue = "2") int depth) {

        if (q == null || q.trim().isEmpty()) return Collections.emptyList();

        try {
            // Step 1: Get first Google result as seed URL
            Map<String, String> googleResults = searchService.search(q);
            if (googleResults == null || googleResults.isEmpty()) {
                return Collections.emptyList();
            }

            String seedUrl = googleResults.values().iterator().next();
            String seedTitle = googleResults.keySet().iterator().next();

            // Step 2: Build keyword list from query
            List<Keyword> keywords = buildKeywordListFromQuery(q);

            // Step 3: Crawl, score, and sort
            List<Map<String, Object>> results = searchService.searchWithCrawl(q, seedUrl, depth, keywords);

            return results;

        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /**
     * Simple keyword list: split query by spaces, each becomes a Keyword with weight 1.0.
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
