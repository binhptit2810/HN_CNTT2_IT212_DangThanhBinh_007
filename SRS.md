# Tài liệu Yêu cầu Đặc tả Phần mềm (SRS) - Tính năng Daily Limit

Tài liệu này đặc tả yêu cầu nghiệp vụ và thiết kế kỹ thuật cho tính năng **Daily Limit** (Hạn mức giao dịch trong ngày) trong hệ thống Core Banking hiện tại, tuân thủ kiến trúc phân lớp sẵn có.

---

## 1. Mục tiêu (Goal)
*   **Kiểm soát rủi ro**: Ngăn ngừa thất thoát tài chính bằng việc giới hạn tổng giá trị chuyển khoản đi của mỗi tài khoản ngân hàng trong phạm vi một ngày.
*   **Tính linh hoạt**: Cho phép điều chỉnh hạn mức giao dịch linh hoạt dựa trên nhu cầu của từng khách hàng và chính sách bảo mật của ngân hàng.

---

## 2. Functional Requirements (Yêu cầu Chức năng)
*   **FR-01 (Thuộc tính hạn mức ngày)**: Mỗi thực thể [BankAccount](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/entities/BankAccount.java) có cấu hình hạn mức giao dịch ngày riêng biệt (`dailyLimit`).
*   **FR-02 (Kiểm tra hạn mức giao dịch)**:
    *   Trước khi thực hiện giao dịch chuyển tiền, hệ thống tính tổng số tiền chuyển khoản thành công của tài khoản nguồn từ `00:00:00` đến thời điểm hiện tại trong ngày.
    *   Nếu `tổng số tiền đã giao dịch hôm nay + số tiền yêu cầu giao dịch mới > hạn mức ngày`, hệ thống sẽ từ chối giao dịch.
*   **FR-03 (Thay đổi hạn mức ngày & Cơ chế Maker-Checker)**:
    *   Hỗ trợ người dùng yêu cầu thay đổi hạn mức ngày (`dailyLimit`).
    *   **Phân quyền bảo mật**: Chỉ chủ tài khoản hoặc quản trị viên (Admin) mới có quyền gửi yêu cầu cập nhật hạn mức.
    *   **Cơ chế Maker-Checker (Kiểm soát 2 cấp)**:
        *   Đối với hạn mức dưới 100,000,000 VND: Khách hàng tự phê duyệt trực tiếp bằng cách nhập OTP.
        *   Đối với hạn mức trên 100,000,000 VND (Hành động nhạy cảm): Yêu cầu cập nhật hạn mức được gửi dưới dạng trạng thái "PENDING_APPROVAL" (Maker đề xuất). Quản trị viên/Kiểm soát viên của ngân hàng (Checker) sẽ phải duyệt yêu cầu này thông qua trang quản trị thì hạn mức mới chính thức có hiệu lực.
*   **FR-04 (Ghi nhận lịch sử giao dịch)**: Lưu trữ lịch sử tất cả giao dịch (kể cả thành công và thất bại) để phục vụ cho việc tính toán hạn mức và đối soát.

---

## 3. Non-Functional Requirements (Yêu cầu Phi chức năng)
*   **NFR-01 (Hiệu năng - Performance)**: Thời gian phản hồi API chuyển tiền khi có kiểm tra hạn mức phải dưới **200ms**. Chỉ mục (Index) cần được thiết lập trên cơ sở dữ liệu để việc truy vấn tính tổng tiền giao dịch diễn ra nhanh chóng.
*   **NFR-02 (Tính toàn vẹn - ACID)**:
    *   Luồng kiểm tra số dư, kiểm tra hạn mức, cập nhật số dư của tài khoản nguồn/đích và ghi nhận lịch sử giao dịch phải được thực thi trong một Transaction duy nhất (`@Transactional`).
    *   Bảo vệ chống ghi đè dữ liệu đồng thời (Race Condition) bằng khóa bi quan (Pessimistic Locking) hoặc khóa lạc quan (Optimistic Locking) khi cập nhật số dư tài khoản.
*   **NFR-03 (Bảo mật - Security)**: Các API mới phải được xác thực và phân quyền bằng JWT Token thông qua [SecurityConfig](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/security/SecurityConfig.java).

---

## 4. Database Design (Thiết kế Cơ sở dữ liệu)

### 4.1. Cập nhật bảng `bank_accounts`
Thêm cột cấu hình hạn mức giao dịch trong ngày:
*   `daily_limit` (DECIMAL(19, 4), NOT NULL, DEFAULT 50000000.0000): Hạn mức mặc định ban đầu là 50,000,000 VND.

### 4.2. Thêm mới bảng `transactions`
Lưu trữ thông tin lịch sử giao dịch:
*   `id` (BIGINT, Primary Key, Auto Increment)
*   `transaction_number` (VARCHAR(50), Unique, Not Null): Mã giao dịch sinh ngẫu nhiên duy nhất.
*   `source_account_id` (BIGINT, Foreign Key referencing `bank_accounts.id`, Not Null)
*   `target_account_id` (BIGINT, Foreign Key referencing `bank_accounts.id`, Not Null)
*   `amount` (DECIMAL(19, 4), Not Null): Số tiền giao dịch.
*   `description` (VARCHAR(255)): Nội dung giao dịch.
*   `status` (VARCHAR(20), Not Null): Trạng thái (`SUCCESS`, `FAILED`, `PENDING`).
*   `type` (VARCHAR(20), Not Null): Loại giao dịch (`TRANSFER`).
*   `created_at` (TIMESTAMP, Not Null): Thời gian phát sinh giao dịch.

---

## 5. API Design (Thiết kế API)

### 5.1. API Thực hiện chuyển tiền
*   **Endpoint**: `POST /api/v1/transfers`
*   **Header**: `Authorization: Bearer <JWT_TOKEN>`
*   **Request Body**:
    ```json
    {
      "sourceAccountNumber": "123456789",
      "targetAccountNumber": "987654321",
      "amount": 10000000.0000,
      "description": "Chuyen tien hoc phi"
    }
    ```
*   **Response (Thành công - 200 OK)**:
    ```json
    {
      "code": 200,
      "message": "Transfer completed successfully",
      "data": {
        "transactionNumber": "TXN84918239",
        "status": "SUCCESS"
      }
    }
    ```

### 5.2. API Cập nhật hạn mức ngày
*   **Endpoint**: `PUT /api/v1/bankAccounts/{accountNumber}/daily-limit`
*   **Header**: `Authorization: Bearer <JWT_TOKEN>`
*   **Request Body**:
    ```json
    {
      "dailyLimit": 100000000.0000
    }
    ```
*   **Response (Thành công - 200 OK)**:
    ```json
    {
      "code": 200,
      "message": "Daily limit updated successfully",
      "data": null
    }
    ```

---

## 6. Business Flow (Luồng nghiệp vụ)

```mermaid
graph TD
    A[Nhận yêu cầu chuyển tiền] --> B{Xác thực JWT Token?}
    B -- Không --> C[Trả về 401 Unauthorized]
    B -- Có --> D{Tài khoản nguồn & đích hợp lệ và ACTIVE?}
    D -- Không --> E[Ném BusinessException: Account invalid]
    D -- Có --> F[Tính tổng tiền đã chuyển khoản thành công trong ngày của TK nguồn]
    F --> G{Tổng + Số tiền mới > Hạn mức ngày?}
    G -- Có --> H[Ném DailyLimitExceededException]
    G -- Không --> I{Số dư khả dụng >= Số tiền chuyển?}
    I -- Không --> J[Ném BusinessException: Insufficient balance]
    I -- -- Có --> K[Trừ tiền tài khoản nguồn & Cộng tiền tài khoản đích]
    K --> L[Lưu thông tin giao dịch thành công trạng thái SUCCESS]
    L --> M[Trả về kết quả thành công cho Client]
```

---

## 7. Sequence xử lý (Trình tự xử lý)

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Controller as TransferController
    participant Service as TransferService
    participant RepoAccount as BankAccountRepository
    participant RepoTxn as TransactionRepository
    participant Database as MySQL

    Client->>Controller: POST /api/v1/transfers (Request Body & JWT)
    Note over Controller: Spring Security giải mã JWT & xác thực
    Controller->>Service: transfer(TransferRequest)
    
    rect rgb(240, 248, 255)
        Note over Service: Bắt đầu Transaction
        Service->>RepoAccount: findByAccountNumber (Tài khoản nguồn & đích)
        RepoAccount->>Database: Query SELECT bank_accounts
        Database-->>RepoAccount: Kết quả BankAccount
        
        Service->>RepoTxn: sumAmountBySourceAccountAndDate(accountId, startOfDay, endOfDay)
        RepoTxn->>Database: Query SUM(amount)
        Database-->>RepoTxn: Kết quả tổng số tiền (BigDecimal)
        
        Note over Service: So sánh (Tổng tiền trong ngày + tiền mới) với dailyLimit
        alt Vượt hạn mức ngày
            Service-->>Controller: Ném DailyLimitExceededException
            Controller-->>Client: Trả về HTTP 400 (Daily limit exceeded)
        else Trong hạn mức cho phép
            Note over Service: Kiểm tra số dư tài khoản nguồn
            alt Thiếu số dư
                Service-->>Controller: Ném BusinessException (Insufficient balance)
                Controller-->>Client: Trả về HTTP 400 (Insufficient balance)
            else Đủ số dư
                Service->>RepoAccount: Cập nhật số dư 2 tài khoản
                RepoAccount->>Database: UPDATE bank_accounts SET balance = ...
                Service->>RepoTxn: Lưu giao dịch thành công
                RepoTxn->>Database: INSERT INTO transactions
                Note over Service: Kết thúc Transaction (Commit)
                Service-->>Controller: Kết quả giao dịch thành công
                Controller-->>Client: Trả về HTTP 200 (ApiResponse SUCCESS)
            end
        end
    end
```

---

## 8. Pseudo Code (Mã giả)

### 8.1. Hàm lấy tổng tiền đã giao dịch trong ngày (Repository)
```text
FUNCTION sumAmountBySourceAccountAndDate(sourceAccountId, startOfDay, endOfDay):
    EXECUTE SQL:
        SELECT SUM(t.amount) 
        FROM transactions t 
        WHERE t.source_account_id = sourceAccountId 
          AND t.status = 'SUCCESS' 
          AND t.type = 'TRANSFER' 
          AND t.created_at BETWEEN startOfDay AND endOfDay
    
    IF result IS NULL:
        RETURN 0.0
    ELSE:
        RETURN result
```

### 8.2. Hàm xử lý nghiệp vụ chuyển khoản và kiểm tra hạn mức (Service)
```text
ANNOTATION @Transactional
FUNCTION executeTransfer(Request):
    // 1. Tải thông tin tài khoản
    sourceAccount = BankAccountRepository.findByAccountNumber(Request.sourceAccountNumber)
        IF sourceAccount IS NULL OR sourceAccount.status != 'ACTIVE':
            THROW BusinessException(400, "Source account is invalid or locked")

    targetAccount = BankAccountRepository.findByAccountNumber(Request.targetAccountNumber)
        IF targetAccount IS NULL OR targetAccount.status != 'ACTIVE':
            THROW BusinessException(400, "Target account is invalid or locked")

    // 2. Tính toán tổng hạn mức trong ngày
    startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0)
    endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59)
    
    totalSpentToday = TransactionRepository.sumAmountBySourceAccountAndDate(sourceAccount.id, startOfDay, endOfDay)
    
    // 3. Kiểm tra hạn mức ngày
    IF (totalSpentToday + Request.amount) > sourceAccount.dailyLimit:
        THROW DailyLimitExceededException(sourceAccount.dailyLimit)

    // 4. Kiểm tra số dư khả dụng
    IF sourceAccount.balance < Request.amount:
        THROW BusinessException(400, "Insufficient balance")

    // 5. Thực thi biến động số dư
    sourceAccount.balance = sourceAccount.balance - Request.amount
    targetAccount.balance = targetAccount.balance + Request.amount
    
    BankAccountRepository.save(sourceAccount)
    BankAccountRepository.save(targetAccount)

    // 6. Ghi nhận giao dịch lịch sử
    newTransaction = NEW Transaction()
    newTransaction.transactionNumber = GENERATE_UNIQUE_NUMBER()
    newTransaction.sourceAccount = sourceAccount
    newTransaction.targetAccount = targetAccount
    newTransaction.amount = Request.amount
    newTransaction.description = Request.description
    newTransaction.status = 'SUCCESS'
    newTransaction.type = 'TRANSFER'
    newTransaction.createdAt = LocalDateTime.now()
    
    TransactionRepository.save(newTransaction)
    
    RETURN newTransaction
```

---

## 9. Exception Handling (Xử lý Ngoại lệ)

*   **Lớp Exception mới**: `DailyLimitExceededException` kế thừa từ [BusinessException](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/exceptions/BusinessException.java).
*   **Xử lý toàn cục**:
    *   [GlobalExceptionHandler.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/advice/GlobalExceptionHandler.java) sẽ tự động bắt `DailyLimitExceededException` (do kế thừa từ `BusinessException`).
    *   Mã phản hồi HTTP trả về là `400 Bad Request` hoặc `429 Too Many Requests` (tùy chọn thiết kế nghiệp vụ).
    *   Nội dung phản hồi JSON định dạng theo [ApiResponse](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/advice/ApiResponse.java):
        ```json
        {
          "code": 400,
          "message": "Giao dịch thất bại: Vượt quá hạn mức giao dịch trong ngày của tài khoản (Hạn mức tối đa: 50,000,000 VND).",
          "data": null
        }
        ```
