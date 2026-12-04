# Q1 計算機

Spring Boot 與 Vue 實作的計算機，支援四則運算、Clear、Undo 與 Redo。資料保存在後端記憶體，重新啟動後清除，不需要資料庫。

---

## 使用情境

- 支援加、減、乘、除、負數及小數；除法預設保留十位小數，使用 HALF_UP 捨入。
- Undo／Redo 使用後進先出歷史；Clear 可復原，Undo 後執行新運算會清除 Redo。
- 支援滑鼠及鍵盤操作，包括數字、四則運算、Enter、Backspace 與 Esc。
- 運算或驗證失敗時，不改變原有數值與歷史。

---

## 啟動

### Docker

需安裝並啟動 Docker Desktop。在專案目錄執行：

```powershell
docker compose up --build
```

啟動後開啟 [http://localhost:8080](http://localhost:8080)。停止時執行 `docker compose down`；也可使用 `scripts/start-docker.bat` 與 `scripts/stop-docker.bat`。

### Windows 本機

需要 JDK 17 或 21、Maven 與 Node.js。在專案目錄的 PowerShell 執行：

```powershell
.\scripts\start-local.bat
```

前後端啟動後開啟 [http://localhost:5173](http://localhost:5173)；關閉腳本開啟的視窗即可停止。

首次啟動會安裝前端依賴；若提示依賴不完整，請先關閉使用該前端的程序，再於 `frontend` 執行 `npm ci`。

預設埠衝突時，可設定 `Q1_BACKEND_PORT`、`Q1_FRONTEND_PORT` 後執行腳本；Docker 可設定 `Q1_DOCKER_PORT`。環境變數只影響目前視窗及子程序。

### IntelliJ

開啟 `backend`，載入 Maven 並設定 JDK 17 或 21，執行 `Application`。前端另於 `frontend` 執行 `npm ci --include=dev` 及 `npm run dev`。

---

## API 與錯誤訊息

啟動後可開啟 [Swagger 文件](http://localhost:8080/swagger-ui/index.html) 查看路由、參數與回應。若調整後端連接埠，請同步修改網址。

- 錯誤回應使用固定 `code` 與顯示訊息 `error`；例如除以零為 `CALC_003`。
- `Accept-Language` 支援 `zh-TW`、`en-US`；未指定或不支援時預設繁體中文。畫面其他文字以中文為主。

---

## 測試

### Postman

匯入 [Q1 Postman Collection](postman/Q1.postman_collection.json)，確認 Collection 變數 `baseUrl` 為後端網址，再依編號順序執行；也可使用 Collection Runner 一次執行。

預設網址為 `http://localhost:18080`；使用標準啟動埠時改為 `http://localhost:8080`。集合會建立並刪除測試計算器。

測試情境包含四則運算、正負數與小數、Undo／Redo、清除及復原，以及除以零、無效輸入與空歷史。

### 單元與整合測試

在專案目錄執行：

```powershell
mvn -f backend/pom.xml test
```

2026-12-05 使用 JDK 17 執行測試：**26 項通過，0 失敗、0 跳過**。測試涵蓋：

- 加減乘除、負數、零、循環小數與第六位精度。
- Undo／Redo、Clear、歷史上限與新運算後清除 Redo。
- 無效輸入、除以零及失敗後狀態不變。
- API 操作與單一後端程序內的並行更新。

---

## 設計與限制

運算與狀態管理分離；使用有上限的狀態快照保存 Undo／Redo 歷史，避免歷史無限制增長。

計算器狀態僅保存在單一後端程序的記憶體，重啟後清除；並行測試未涵蓋跨節點共享狀態。
