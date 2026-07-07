# Nhật ký Lịch sử Prompts - Tính năng Daily Limit

Tài liệu này ghi lại toàn bộ các câu lệnh (prompts) đã sử dụng trong suốt quá trình phân tích, thiết kế và phát triển tính năng **Daily Limit** cho dự án Core Banking.

---

### Prompt 1: Phân tích Cấu trúc & Kiến trúc dự án
*   **Mục đích**: Phân tích cấu trúc thư mục dự án, giải thích kiến trúc các lớp nghiệp vụ hiện tại, xác định vị trí API chuyển khoản và đề xuất nơi tích hợp hạn mức giao dịch ngày (không viết code).
*   **Nội dung Prompt**:
    ```text
    Bạn là Senior Java Spring Boot Architect.
    Đây là toàn bộ source code của dự án Core Banking.
    Nhiệm vụ của bạn:
    1. Phân tích toàn bộ cấu trúc project.
    2. Giải thích kiến trúc hiện tại:
    - Controller
    - Service
    - Repository
    - Entity
    - Exception
    - Database
    3. Liệt kê toàn bộ Entity đang có.
    4. Chỉ ra API chuyển khoản hiện tại nằm ở đâu.
    5. Chỉ ra nơi phù hợp nhất để bổ sung tính năng Daily Limit.
    6. Không viết code.
    7. Chỉ phân tích.
    ```
*   **Kết quả đạt được**: Làm rõ sơ đồ kiến trúc MVC/layered và phân bổ thư mục dự án. Xác định dự án hiện tại chưa có tính năng chuyển khoản hay thực thể giao dịch, đề xuất cấu hình hạn mức giao dịch trong bảng `BankAccount` và tạo bảng `TransactionHistory` lưu vết giao dịch.

---

### Prompt 2: Đặc tả Yêu cầu Nghiệp vụ (SRS)
*   **Mục đích**: Tạo tài liệu đặc tả yêu cầu nghiệp vụ và mô tả luồng kỹ thuật bằng Markdown kết hợp biểu đồ Sequence/Business Flow.
*   **Nội dung Prompt**:
    ```text
    Dựa trên thiết kế vừa phân tích.
    Hãy tạo file SRS.md.
    Nội dung gồm:
    - Mục tiêu
    - Functional Requirements
    - Non Functional Requirements
    - Database Design
    - API Design
    - Business Flow
    - Sequence xử lý
    - Pseudo Code
    - Exception Handling
    Viết bằng Markdown.
    Ngắn gọn nhưng đầy đủ.
    ```
*   **Kết quả đạt được**: Tạo thành công tài liệu đặc tả [SRS.md](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/SRS.md) tại thư mục gốc dự án tích hợp sơ đồ Mermaid trực quan và thuật toán mã giả (Pseudo Code).

---

### Prompt 3: Thiết kế Database chuyên sâu
*   **Mục đích**: Thiết kế chi tiết cấu trúc Database cho hạn mức ngày, phân tích tối ưu vị trí lưu trữ hạn mức và giải pháp truy vấn tốc độ cao (sub-milliseconds).
*   **Nội dung Prompt**:
    ```text
    Dựa trên project hiện tại.
    Hãy thiết kế Database cho tính năng Daily Limit.
    Yêu cầu:
    - Có nên thêm cột daily_limit vào Customer hay tạo bảng mới?
    - Thiết kế Entity TransactionHistory.
    - Giải thích vì sao chọn thiết kế đó.
    - Đảm bảo truy vấn tổng tiền trong ngày nhanh nhất.
    Không viết code Java.
    Chỉ mô tả cấu trúc database.
    ```
*   **Kết quả đạt được**: Cung cấp tài liệu thiết kế database tối ưu. Đề xuất đặt cột `daily_limit` tại bảng `bank_accounts` thay vì `customers` để đảm bảo tính linh hoạt giữa các tài khoản, chi tiết hóa bảng `transaction_histories` và phương pháp tạo Composite Index kèm giải pháp Caching bằng Redis.

---

### Prompt 4: Sinh mã nguồn Thực thể (Entity)
*   **Mục đích**: Tạo mới Entity `TransactionHistory` và bổ sung trường `dailyLimit` vào `Customer` cũng như `BankAccount`.
*   **Nội dung Prompt**:
    ```text
    Dựa trên project hiện tại.
    Chỉ sinh code Entity.
    Yêu cầu:
    - Không sinh Repository.
    - Không sinh Controller.
    - Không sinh Service.
    Sinh:
    1. TransactionHistory Entity.
    2. Bổ sung DailyLimit vào Customer (nếu phù hợp).
    Đảm bảo annotation JPA đúng với project hiện tại.
    ```
*   **Kết quả đạt được**: Tạo mới tệp tin [TransactionHistory.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/entities/TransactionHistory.java) chứa khai báo `@Index` tối ưu hóa câu truy vấn và cập nhật thành công thuộc tính `dailyLimit` cho thực thể [Customer.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/entities/Customer.java) và [BankAccount.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/entities/BankAccount.java).

---

### Prompt 5: Sinh mã nguồn Repository và viết JPQL
*   **Mục đích**: Tạo lớp Repository và viết câu truy vấn JPQL tính tổng số tiền giao dịch chuyển khoản thành công của tài khoản trong ngày.
*   **Nội dung Prompt**:
    ```text
    Dựa trên Entity vừa tạo.
    Chỉ sinh Repository.
    Yêu cầu:
    Viết JPQL tối ưu để lấy tổng số tiền đã chuyển trong ngày.
    Sử dụng SUM().
    Sử dụng khoảng thời gian từ đầu ngày đến cuối ngày.
    Không sinh code khác.
    ```
*   **Kết quả đạt được**: Tạo thành công [TransactionHistoryRepository.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/repositories/TransactionHistoryRepository.java) chứa câu truy vấn JPQL tối ưu sử dụng `COALESCE(SUM(t.amount), 0)` giúp trả về giá trị an toàn tránh lỗi `NULL`.

---

### Prompt 6: Triển khai Nghiệp vụ Kiểm soát Hạn mức (Service)
*   **Mục đích**: Viết dịch vụ `TransferService` xử lý logic chuyển tiền tích hợp kiểm soát hạn mức.
*   **Nội dung Prompt**:
    ```text
    Dựa trên project hiện tại.
    Chỉ cập nhật TransferService.
    Yêu cầu:
    Luồng xử lý:
    1. Load tài khoản.
    2. Lấy Daily Limit.
    3. Query tổng tiền giao dịch hôm nay.
    4. Kiểm tra:
    todaySum + transferAmount > dailyLimit
    Nếu đúng:
    Throw DailyLimitExceededException.
    Nếu không:
    - Trừ tiền
    - Cộng tiền
    - Lưu TransactionHistory
    Không thay đổi logic cũ ngoài việc bổ sung Daily Limit.
    ```
*   **Kết quả đạt được**: Viết thành công [TransferService.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/services/TransferService.java) thực thi toàn bộ luồng xử lý xác thực tài khoản, kiểm tra hạn mức ngày, trừ/cộng tiền và lưu giao dịch trong `@Transactional` đồng nhất. Đồng thời bổ sung phương thức phụ trợ `findByAccountNumber` trong [BankAccountRepository.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/repositories/BankAccountRepository.java).

---

### Prompt 7: Sinh API Cập nhật Hạn mức (Controller & DTO)
*   **Mục đích**: Cung cấp API cập nhật hạn mức ngày bằng phương thức `PUT` tại endpoint `/daily-limit`.
*   **Nội dung Prompt**:
    ```text
    Dựa trên project hiện tại.
    Sinh API cập nhật Daily Limit.
    Yêu cầu:
    Method:
    PUT
    Endpoint:
    /daily-limit
    Body:
    {
        "dailyLimit":50000000
    }
    API chỉ cập nhật Daily Limit.
    Không ảnh hưởng chức năng khác.
    ```
*   **Kết quả đạt được**: Tạo DTO [UpdateDailyLimitRequest.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/dto/UpdateDailyLimitRequest.java), lớp dịch vụ [CustomerService.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/services/CustomerService.java) và lớp điều hướng [CustomerController.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/controllers/CustomerController.java) cung cấp API `PUT /api/v1/customers/daily-limit`.

---

### Prompt 8: Định nghĩa Ngoại lệ & Xử lý lỗi toàn cục
*   **Mục đích**: Thiết lập mã lỗi HTTP Status 429 và thông điệp lỗi tiếng Việt khi vượt hạn mức, đăng ký xử lý lỗi trong GlobalExceptionHandler.
*   **Nội dung Prompt**:
    ```text
    Dựa trên project hiện tại.
    Sinh:
    DailyLimitExceededException.
    Sau đó cập nhật GlobalExceptionHandler.
    Yêu cầu:
    HTTP Status:
    429 Too Many Requests
    Message:
    Quý khách đã vượt hạn mức giao dịch trong ngày
    Không sửa các Exception khác.
    ```
*   **Kết quả đạt được**: Tạo ngoại lệ [DailyLimitExceededException.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/exceptions/DailyLimitExceededException.java) và đăng ký xử lý lỗi trong [GlobalExceptionHandler.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/advice/GlobalExceptionHandler.java) để trả về mã phản hồi `429` kèm thông điệp nghiệp vụ.

---

### Prompt 9: Kiểm tra chéo chất lượng mã nguồn
*   **Mục đích**: Kiểm tra chéo toàn bộ hệ thống dựa trên 10 tiêu chuẩn lập trình an toàn để tránh các lỗi tiềm ẩn.
*   **Nội dung Prompt**:
    ```text
    Hãy kiểm tra toàn bộ code vừa sinh.
    Yêu cầu:
    1. Tìm lỗi compile.
    2. Tìm lỗi JPA.
    3. Tìm lỗi Repository.
    4. Tìm lỗi Transaction.
    5. Kiểm tra Dependency Injection.
    6. Kiểm tra Entity Mapping.
    7. Kiểm tra JPQL.
    8. Kiểm tra NullPointer.
    9. Kiểm tra vòng lặp vô hạn.
    10. Đảm bảo project có thể chạy.
    Nếu có lỗi hãy sửa nhưng KHÔNG thay đổi kiến trúc hiện tại.
    ```
*   **Kết quả đạt được**: Đã chủ động phát hiện và sửa lỗi tiềm ẩn `NullPointerException` tại [TransferService.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/services/TransferService.java) bằng cách thêm khối lệnh kiểm tra giá trị `null` của tổng tiền giao dịch ngày từ truy vấn DB. Biên dịch toàn bộ hệ thống thành công (`BUILD SUCCESSFUL`).

---

### Prompt 10: Xử lý lỗi khởi tạo context Hibernate 6.x
*   **Mục đích**: Giải quyết lỗi `SemanticException: Could not interpret path expression` khi Hibernate khởi tạo câu truy vấn JPQL chứa Enum viết cứng.
*   **Nội dung Prompt**:
    *(Thông báo lỗi stacktrace từ phía người dùng)*
*   **Kết quả đạt được**: Cấu hình lại câu truy vấn JPQL trong [TransactionHistoryRepository.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/repositories/TransactionHistoryRepository.java) để chuyển Enum thành tham số động `:status` và `:type`, cập nhật cuộc gọi trong [TransferService.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/CoreBanking-main/src/main/java/com/banking/models/services/TransferService.java), giúp ứng dụng khởi chạy thành công.

---
