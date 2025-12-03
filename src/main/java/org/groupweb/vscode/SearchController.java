package org.groupweb.vscode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
public class SearchController {

    private final SearchService searchService;
    private final GoogleQuery googleQuery;

    @Autowired
    public SearchController(SearchService searchService, GoogleQuery googleQuery) {
        this.searchService = searchService;
        this.googleQuery = googleQuery;
    }

    // Expose GET /search?q=... returning title->url map
    @GetMapping("/search")
    public Map<String, String> search(@RequestParam(name = "q", required = false) String q) {
        if (q == null || q.trim().isEmpty()) return Collections.emptyMap();
        try {
            Map<String, String> res = searchService.search(q);
            if (res != null && !res.isEmpty()) return res;
            return googleQuery.queryByApi(q);
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }
}
