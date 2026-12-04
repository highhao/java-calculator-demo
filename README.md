# Q1 計算機

Spring Boot 與 Vue 計算機，支援四則運算、Clear、Undo、Redo；資料保存在後端記憶體，重新啟動後清除，不需要資料庫。

支援負數與至少六位小數的精度；除法預設保留十位小數並以 HALF_UP 捨入。每個計算器使用有上限的後進先出歷史，操作失敗不改變既有數值及歷史。

## 啟動

在 `Q1` 目錄選擇其中一種方式：

- **Windows 本機**：安裝 JDK 17 或 21、Maven、Node.js，執行 `scripts/start-local.bat`，待前後端啟動後開啟 http://localhost:5173 。
- **Docker**：啟動 Docker Desktop 後執行 `scripts/start-docker.bat` 或 `docker compose up --build`，開啟 http://localhost:8080；停止可執行 `scripts/stop-docker.bat`。
- **IntelliJ**：開啟 `Q1/backend` 並載入 Maven，設定 JDK 17 或 21，執行 `Application`。前端在 `frontend` 執行 `npm ci --include=dev`、`npm run dev`。

後端使用 8080；不同模式請勿同時啟動。支援滑鼠及數字、四則運算、Enter、Backspace、Esc 等鍵盤操作。Clear 可復原；Undo 後執行新運算會清除 Redo。

本機腳本會在依賴尚未安裝時執行 `npm ci`；已安裝時先檢查，不會每次清除 `node_modules`。若檢查失敗，請先關閉使用該前端的程序，再於 `frontend` 執行 `npm ci`。若預設連接埠已被使用，可在 PowerShell 設定後啟動：

```powershell
$env:Q1_BACKEND_PORT = "18092"
$env:Q1_FRONTEND_PORT = "15173"
.\scripts\start-local.bat
```

此例改開 http://localhost:15173；變數只影響目前視窗及其子程序。Docker 如需改連接埠，可在啟動前設定 `$env:Q1_DOCKER_PORT = "18090"`，再開啟對應連接埠。

## API 文件

啟動後端後，可開啟 [Swagger 文件](http://localhost:8080/swagger-ui/index.html) 查看 API、參數及回應。若調整後端連接埠，網址中的 `8080` 也需同步修改。

API 錯誤以 `code` 傳回固定字串代碼，例如除以零為 `CALC_003`；`error` 為顯示訊息。可用 `Accept-Language: zh-TW` 或 `en-US` 指定語言，未指定或不支援時預設繁體中文。

前端錯誤提示跟隨瀏覽器語言設定，畫面其他文字目前以中文為主。

## 測試

### Postman

匯入 [Q1 Postman Collection](postman/Q1.postman_collection.json)，確認 Collection 變數 `baseUrl` 為後端網址，再依編號順序執行；也可使用 Collection Runner 一次執行。

預設網址為 `http://localhost:18080`；使用標準啟動埠時改為 `http://localhost:8080`。集合會建立並刪除測試計算器。

測試情境包含四則運算、正負數與小數、Undo／Redo、清除及復原，以及除以零、無效輸入與空歷史。

### 單元測試

在 `Q1` 執行 `mvn -f backend/pom.xml test`。2026-12-05 使用 JDK 17 執行，26 項測試通過，無失敗或跳過。測試名稱以中文標示情境：

- [x] **運算與精度**：加減乘除、正負數與零、負零顯示；循環小數依設定捨入，並驗證第六位及負數捨入。
- [x] **操作歷史**：連續 Undo／Redo 依後進先出還原；Clear 可復原；Undo 後新運算會清除 Redo；歷史超過上限只保留較新的紀錄。
- [x] **錯誤與邊界**：除以零、無效輸入、空歷史及數值位數超限；確認失敗後數值與歷史不變。
- [x] **API 與並行**：建立、運算、復原、清除、刪除和無效請求；同一計算器並行加一 100 次，檢查結果沒有遺失。

單一計算器的狀態保存在記憶體；並行測試驗證同一後端程序內的操作，未涵蓋跨服務節點共享狀態。
