# Let's Beat Google 美食搜尋引擎

> 資料結構課程期末專案

結合 LLM 查詢優化與網頁爬蟲，以樹狀結構對搜尋結果重新計分排序的美食搜尋引擎。

## 運作流程

1. **查詢優化**：使用者輸入中文或英文，由 Gemini 2.5 Flash 轉換成精準的美食搜尋關鍵字
2. **初步搜尋**：透過 Google Custom Search API 取得搜尋結果
3. **建立網頁樹**：用 Jsoup 爬取每個結果網頁及其子連結，建成樹狀結構（最大深度 2、最多 50 個節點）
4. **計算分數**：依關鍵字出現次數 × 權重計算每頁分數，再以後序走訪把子節點分數乘上衰減係數 0.6 加總到父節點
5. **重新排序**：依總分排序後回傳結果

## 技術

- **後端**：Java、Spring Boot、Maven、Jsoup
- **API**：Google Custom Search API、Gemini API
- **前端**：HTML、JavaScript

## 執行方式

1. 在 `src/main/resources/application.properties` 填入自己的 API Key：
   ```
   google.cse.apiKey=你的 Google API Key
   google.cse.cx=你的搜尋引擎 ID
   gemini.api.key=你的 Gemini API Key
   ```
2. 執行 `mvn spring-boot:run`
3. 開啟瀏覽器前往 `http://localhost:8080`


