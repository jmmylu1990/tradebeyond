# TradeBeyond REST API Server

本專案是一個基於 **Spring Boot 3.3.3** 與 **Java 21** 開發的 RESTful API 伺服器，使用 **H2 記憶體資料庫 (In-Memory Database)** 與 **Spring Data JPA** 進行資料持久化。

面試官**不需要**安裝任何外部資料庫（如 MySQL 或 PostgreSQL），也不需要配置任何 Docker，僅需本機具備 **Java 21** 即可一鍵編譯、測試與運行專案。

---

## 開發環境與需求
* **Java 版本**: JDK 21
* **建置工具**: Maven (專案內含 `mvnw` 封裝檔，無須額外安裝 Maven)
* **資料庫**: H2 (記憶體型，自動建立 Schema)

---

## 快速啟動專案

專案目錄下包含 `mvnw` 腳本，可以直接使用以下指令啟動：

### 1. 執行單元與整合測試
```bash
./mvnw clean test
```
*這會自動驗證 DDL 結構、訂單金額公式計算邏輯、以及刪除使用者時的級聯 (Cascade) 刪除機制。*

### 2. 啟動伺服器
```bash
./mvnw spring-boot:run
```
啟動完成後，API 伺服器將監聽本機的 `http://localhost:8080`。

### 3. 使用 Docker 啟動
如果您的環境已安裝 Docker，專案也已備妥 `Dockerfile` 與 `docker-compose.yml`，可一鍵編譯並啟動：
```bash
docker compose up --build
```
啟動後，API 伺服器同樣會運行在 `http://localhost:8080`。

---

## 資料庫主控台 (H2 Console)

本專案啟用 H2 Web 主控台，方便您直接查詢資料表內容：
* **URL**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
* **JDBC URL**: `jdbc:h2:mem:tradebeyonddb`
* **User Name**: `sa`
* **Password**: *(留空)*

> **預填測試資料 (Seeding Data)**
> 專案啟動時，會透過 `DataInitializer` 自動寫入以下資料：
> * **Users**: `alice` (ID: 1), `bob` (ID: 2)
> * **Categories**: `Electronics` (5% 稅率), `Clothing` (8% 稅率), `Food` (0% 稅率)
> * **Products**: 
>   * 手機 (ID: 1): 單價 $1000.00 (屬電子類)
>   * 衣服 (ID: 2): 單價 $50.00 (屬服飾類)
>   * 麵包 (ID: 3): 單價 $10.00 (屬食品類)

---

## 核心金額計算公式
每筆訂單的總金額 (`totalCost`) 由系統在後台自動計算，其公式為：
$$\text{totalCost} = \text{order\_amount} \times \text{unit\_price} \times (1 + \text{tax\_rate})$$

---

## REST API 端點與 curl 測試範例

您可以使用以下 `curl` 指令對運作中的伺服器進行測試：

### 1. 查詢商品資訊 (Get Product by Id)
* **路徑**: `GET /api/product/{product_id}`
```bash
curl -s -X GET http://localhost:8080/api/product/1
```

### 2. 建立新訂單 (Create Order)
* **路徑**: `POST /api/order`
```bash
curl -s -X POST http://localhost:8080/api/order \
     -H "Content-Type: application/json" \
     -d '{"user_id": 1, "product_id": 1, "order_amount": 2}'
```
*預期計算：2 * 1000.00 * (1 + 0.05) = 2100.00*

### 3. 查詢特定使用者的訂單列表 (Get Order by User)
* **路徑**: `GET /api/order/{userId}`
```bash
curl -s -X GET http://localhost:8080/api/order/1
```

### 4. 修改訂單數量或商品 (Patch Order by order_id)
* **路徑**: `PATCH /api/order/{order_id}`
```bash
curl -s -X PATCH http://localhost:8080/api/order/1 \
     -H "Content-Type: application/json" \
     -d '{"order_amount": 3}'
```
*預期計算重新更新為：3 * 1000.00 * (1 + 0.05) = 3150.00*

### 5. 刪除特定訂單 (Delete Order by order_id)
* **路徑**: `DELETE /api/order/{order_id}`
```bash
curl -i -X DELETE http://localhost:8080/api/order/1
```

### 6. 刪除使用者及其所有訂單 (Delete User with cascade orders)
* **路徑**: `DELETE /api/user/{userId}`
```bash
curl -i -X DELETE http://localhost:8080/api/user/1
```
*刪除使用者時，資料庫會一併連帶清除該用戶關聯的所有訂單紀錄。*
