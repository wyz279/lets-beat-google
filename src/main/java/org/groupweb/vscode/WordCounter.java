package org.groupweb.vscode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale; // 引入 Locale
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

public class WordCounter {

    // attributes
    public WebNode root;

    // constructor
    public WordCounter(WebNode root) {
        this.root = root;
    }

    // Compute score based on keyword occurrences in page content.
    public double computeScore(ArrayList<Keyword> keywords) throws IOException {
        if (root == null || root.webPage == null || root.webPage.url == null) return 0.0;

        String url = root.webPage.url;
        
        // 1. 過濾非網頁檔案 (這步對所有語言都一樣重要)
        String lowerUrl = url.toLowerCase(Locale.ROOT);
        if (lowerUrl.endsWith(".pdf") || lowerUrl.endsWith(".jpg") || 
            lowerUrl.endsWith(".png") || lowerUrl.endsWith(".xml") || 
            lowerUrl.endsWith(".gz") || lowerUrl.endsWith(".csv") || 
            lowerUrl.endsWith(".doc") || lowerUrl.endsWith(".docx")) {
            System.out.println("   [略過檔案] " + url);
            return 0.0;
        }

        try {
            // 2. 爬取網頁
            // Jsoup 強大的地方在於它會自動讀取網頁的 Charset (UTF-8, Big5, Shift_JIS...)
            // 所以不管你是爬日本網頁還是泰國網頁，它都會自動轉成正確的 Java String
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/110.0.0.0 Safari/537.36")
                    .timeout(5000)
                    .ignoreContentType(true)
                    .get();

            // 3. 取得內容
            String text = doc.text(); 
            
            // Debug: 印出前 30 個字，讓你確認亂碼是否已解決
            // String preview = text.length() > 30 ? text.substring(0, 30) : text;
            // System.out.println("   [爬取] " + url + " | 內容: " + preview + "...");

            double score = 0.0;

            if (keywords != null) {
                for (Keyword k : keywords) {
                    if (k == null || k.getName() == null) continue;
                    
                    String keyword = k.getName();
                    double weight = k.getWeight();
                    
                    // 4. 計算次數 (通用邏輯)
                    int count = countOccurrences(text, keyword);
                    
                    if (count > 0) {
                        System.out.println("      + 命中: [" + keyword + "] " + count + " 次");
                        score += count * weight;
                    }
                }
            }
            return score;

        } catch (Exception e) {
            return 0.0;
        }
    }

    // ★★★ 核心：全語言通用的計數器 ★★★
    private int countOccurrences(String text, String keyword) {
        if (text == null || keyword == null || keyword.isEmpty()) return 0;
        
        // 1. 使用 Locale.ROOT 強制使用標準英文字母轉換規則
        // 這能避免在土耳其語(Turkish)等環境下，'i' 轉大寫變成 'İ' 導致比對失敗的問題
        // 對於中文、日文等沒有大小寫之分的語言，這個操作不會有任何負面影響，會直接回傳原字
        String contentUpper = text.toUpperCase(Locale.ROOT);
        String keywordUpper = keyword.toUpperCase(Locale.ROOT);

        int idx = 0, cnt = 0;
        
        // 2. 使用 indexOf 進行暴力比對
        // 這個方法不依賴「空白鍵」來斷詞，所以：
        // - 英文 "Apple Pie" 找 "Apple" -> 成功
        // - 中文 "台北火鍋推薦" 找 "火鍋" -> 成功 (因為不需空白)
        // - 泰文 "ต้มยำกุ้ง" (冬陰功) 找 "ต้มยำ" -> 成功
        while ((idx = contentUpper.indexOf(keywordUpper, idx)) != -1) {
            cnt++;
            idx += keyword.length();
        }
        return cnt;
    }
}