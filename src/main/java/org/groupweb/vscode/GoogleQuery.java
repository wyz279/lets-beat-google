/*package org.groupweb.vscode;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * GoogleQuery Service for fetching search results.
 * Supports both Jsoup scraping and Google Custom Search API.
 */

/*@Service
public class GoogleQuery {

    private final RestTemplate restTemplate;

    // read values from application.properties (keys used in this project)
    @Value("${google.cse.apiKey:}")
    private String apiKey;

    @Value("${google.cse.cx:}")
    private String cx;

    public GoogleQuery() {
        this.restTemplate = new RestTemplate();
    }

    public String searchKeyword;
    public String url;
    public String content;

    public GoogleQuery(String searchKeyword) {
        this();
        this.searchKeyword = searchKeyword;
        try {
            String encodeKeyword = URLEncoder.encode(searchKeyword, StandardCharsets.UTF_8.name());
            this.url = "https://www.google.com/search?q=" + encodeKeyword + "&oe=utf8&num=20";
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private String fetchContent() throws IOException {
        StringBuilder retVal = new StringBuilder();
        URL u = new URL(url);
        URLConnection conn = u.openConnection();
        conn.setRequestProperty("User-agent", "Chrome/107.0.5304.107");
        try (InputStream in = conn.getInputStream();
             InputStreamReader inReader = new InputStreamReader(in, StandardCharsets.UTF_8);
             BufferedReader bufReader = new BufferedReader(inReader)) {
            String line;
            while ((line = bufReader.readLine()) != null) {
                retVal.append(line);
            }
        }
        return retVal.toString();
    }

    // 原始 Jsoup 版本爬蟲 
    public HashMap<String, String> query() throws IOException {
        if (content == null) {
            content = fetchContent();
        }
        HashMap<String, String> retVal = new HashMap<>();
        Document doc = Jsoup.parse(content);
        Elements lis = doc.select("div").select(".kCrYT");
        for (Element li : lis) {
            try {
                String citeUrl = li.select("a").get(0).attr("href").replace("/url?q=", "");
                String title = li.select("a").get(0).select(".vvjwJb").text();
                if (title.isEmpty()) continue;
                retVal.put(title, citeUrl);
            } catch (IndexOutOfBoundsException ignored) {}
        }
        return retVal;
    }

    // ✅ 新增的 Google Custom Search API 版本 
    public Map<String, String> queryByApi(String query) {
        Map<String, String> results = new HashMap<>();

        if (apiKey == null || apiKey.isEmpty() || cx == null || cx.isEmpty()) {
            System.out.println("⚠️ Google API key or CX not configured in application.properties");
            return results;
        }

        try {
            String q = URLEncoder.encode(query, StandardCharsets.UTF_8.name());

            // ✔ 自動偵測語言
            String lang = detectLanguage(query);

            // ✔ 修正錯誤行（之前兩段黏在一起）
            String apiUrl =
                    "https://www.googleapis.com/customsearch/v1?key=" + apiKey +
                    "&cx=" + cx +
                    "&num=10&q=" + q +
                    "&lr=lang_" + lang +
                    "&hl=" + lang;

            ResponseEntity<Map<String, Object>> resp =
                    restTemplate.getForEntity(apiUrl,
                            (Class<Map<String, Object>>) (Class<?>) Map.class);

            Map<String, Object> body = resp.getBody();
            if (body == null) return results;

            Object itemsObj = body.get("items");
            if (itemsObj instanceof List) {
                List<?> items = (List<?>) itemsObj;
                for (Object itemObj : items) {
                    if (itemObj instanceof Map) {
                        Map<String, Object> item = (Map<String, Object>) itemObj;
                        String title = item.get("title") == null ? "" : item.get("title").toString();
                        String link = item.get("link") == null ? "" : item.get("link").toString();
                        if (!title.isEmpty() && !link.isEmpty()) {
                            results.put(title, link);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return results;
    }

    // ✔ 簡易語言偵測：依 Unicode 分類 
    private String detectLanguage(String text) {

        if (text.matches(".*[ก-๛].*")) return "th";       // 泰文
        if (text.matches(".*[ぁ-ゟ゠-ヿ].*")) return "ja"; // 日文
        if (text.matches(".*[가-힣].*")) return "ko";      // 韓文
        if (text.matches(".*[\\u4E00-\\u9FFF].*")) return "zh-TW"; // 中文
        if (text.matches(".*[А-Яа-яЁё].*")) return "ru";  // 俄文
        if (text.matches(".*[äöüß].*")) return "de";      // 德文特殊字
        if (text.matches(".*[áéíóúñ¿¡].*")) return "es";  // 西班牙語特殊字

        return "en";  // 預設英文
    }
}*/

package org.groupweb.vscode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.jsoup.nodes.Element;

/**
 * ✅ GoogleQuery
 * - 提供兩種搜尋功能：
 *   1. 使用 Google Custom Search API 取得標題、連結、摘要、日期
 *   2. 使用 Jsoup 抓取 Google 搜尋頁面中的相關關鍵字與建議搜尋
 */
@Service
public class GoogleQuery {

    private final RestTemplate restTemplate;

    @Value("${google.cse.apiKey:}")
    private String apiKey;

    @Value("${google.cse.cx:}")
    private String cx;

    public GoogleQuery() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * ✅ 使用 Google Custom Search API 查詢結果
     * 回傳每筆包含 title, link, snippet, date（若有）
     */
    public List<Map<String, String>> queryByApiWithDetails(String query) {
        List<Map<String, String>> results = new ArrayList<>();
        if (apiKey == null || apiKey.isEmpty() || cx == null || cx.isEmpty()) return results;

        try {
            String q = URLEncoder.encode(query, StandardCharsets.UTF_8.name());
            String apiUrl = "https://www.googleapis.com/customsearch/v1?key=" + apiKey +
                    "&cx=" + cx + "&num=10&q=" + q + "&hl=auto";

            ResponseEntity<Map<String, Object>> resp =
                    restTemplate.getForEntity(apiUrl,
                            (Class<Map<String, Object>>) (Class<?>) Map.class);

            Map<String, Object> body = resp.getBody();
            if (body == null) return results;

            Object itemsObj = body.get("items");
            if (itemsObj instanceof List<?>) {
    for (Object itemObj : (List<?>) itemsObj) {
        if (itemObj instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> itemMap = (Map<String, Object>) itemObj;

            String title = String.valueOf(itemMap.get("title") != null ? itemMap.get("title") : "");
            String link = String.valueOf(itemMap.get("link") != null ? itemMap.get("link") : "");
            String snippet = String.valueOf(itemMap.get("snippet") != null ? itemMap.get("snippet") : "");
            String date = "";

            // 嘗試抓日期 (從 metatags 內的 article:published_time)
            Object pagemap = itemMap.get("pagemap");
            if (pagemap instanceof Map<?, ?> pagemapMap) {
                Object metatagsObj = pagemapMap.get("metatags");
                if (metatagsObj instanceof List<?> metatagsList && !metatagsList.isEmpty()) {
                    Object meta0 = metatagsList.get(0);
                    if (meta0 instanceof Map<?, ?> metaMap) {
                        Object time = metaMap.get("article:published_time");
                        if (time != null) date = String.valueOf(time);
                    }
                }
            }

            if (!title.isEmpty() && !link.isEmpty()) {
                Map<String, String> resultItem = new LinkedHashMap<>();
                resultItem.put("title", title);
                resultItem.put("link", link);
                resultItem.put("snippet", snippet);
                if (!date.isEmpty()) resultItem.put("date", date);
                results.add(resultItem);
            }
        }
    }
}

        } catch (Exception e) {
            e.printStackTrace();
        }
        return results;
    }

    /**
     * ✅ 從 Google 頁面下方擷取「相關搜尋關鍵字」
     * （純爬蟲方式，無需 API key）
     */
    public List<String> fetchRelatedKeywords(String query) {
        List<String> related = new ArrayList<>();
        try {
            String content = fetchContent(query);
            Document doc = Jsoup.parse(content);
            Elements items = doc.select("a.K8tyEc"); // Google 建議搜尋的 class
            for (Element e : items) {
                String text = e.text();
                if (text != null && !text.isEmpty()) related.add(text);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return related;
    }

    /**
     * ✅ 抓取 Google 頁面 HTML
     */
    private String fetchContent(String query) throws Exception {
        String encodeKeyword = URLEncoder.encode(query, StandardCharsets.UTF_8.name());
        String url = "https://www.google.com/search?q=" + encodeKeyword + "&oe=utf8&num=20";
        return Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (compatible; WebSearcher/1.0)")
                .timeout(5000)
                .get()
                .html();
    }

    /**
     * ✅ 從 Google Suggest API 取得自動補齊建議
     */
    public List<String> getRelatedSuggestions(String query, int maxCount) {
        try {
            if (query == null || query.trim().isEmpty()) return Collections.emptyList();
            String url = "https://suggestqueries.google.com/complete/search?client=firefox&q="
                    + URLEncoder.encode(query, StandardCharsets.UTF_8.name());
            String resp = restTemplate.getForObject(url, String.class);
            if (resp == null || resp.isEmpty()) return Collections.emptyList();

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(resp);
            JsonNode suggestionsNode = root.path(1);
            if (!suggestionsNode.isArray()) return Collections.emptyList();

            List<String> suggestions = new ArrayList<>();
            for (JsonNode s : suggestionsNode) {
                suggestions.add(s.asText());
                if (suggestions.size() >= maxCount) break;
            }
            return suggestions.stream()
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .toList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    // Overload: 預設取 5 筆建議
    public List<String> getRelatedSuggestions(String query) {
        return getRelatedSuggestions(query, 5);
    }
}


