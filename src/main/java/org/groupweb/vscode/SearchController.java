package org.groupweb.vscode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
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
            // 原本搜尋結果
            Map<String, String> res = searchService.search(q);

            // ---- 延伸功能：抓 Google 建議搜尋並存進 LanguageProcessor ----
            List<String> relatedKeywords = googleQuery.fetchRelatedKeywords(q);
            if (!relatedKeywords.isEmpty()) {
                LanguageProcessor lp = new LanguageProcessor();
                lp.expandQuery(q, relatedKeywords);  // 僅存資料，不影響回傳
            }
            // ----------------------------------------------------------------

            // 原本回傳結果不變
            if (res != null && !res.isEmpty()) return res;
            return googleQuery.queryByApi(q);
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }
   /*@GetMapping("/search")
    public Map<String, String> search(@RequestParam(name = "q", required = false) String q) {
        if (q == null || q.trim().isEmpty()) return Collections.emptyMap();

        try {
            Map<String, String> res = searchService.search(q);

            // ---- 測試用：抓下方建議搜尋，暫時顯示在最前面 ----
            List<String> footerSuggestions = googleQuery.fetchFooterSuggestions(q);
            if (!footerSuggestions.isEmpty()) {
                String suggestionsStr = String.join(" | ", footerSuggestions);
                res.put("🔑 建議搜尋", suggestionsStr); // 只做測試顯示
            }
            // ----------------------------------------------------------------

            if (res != null && !res.isEmpty()) return res;
            return googleQuery.queryByApi(q);
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }*/
}
