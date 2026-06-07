# Employee Management System - Security Module

## Báo cáo tích hợp

### 1. Phân biệt Access Token và Refresh Token

- **Mục đích:**
    - **Access Token:** Được sử dụng để xác thực các yêu cầu API của người dùng. Nó chứa các thông tin (claims) như định danh người dùng và quyền hạn (roles).
    - **Refresh Token:** Được sử dụng để lấy một Access Token mới khi Access Token hiện tại hết hạn, mà không yêu cầu người dùng phải đăng nhập lại.

- **Vòng đời (Lifecycle):**
    - **Access Token:** Có thời gian sống ngắn (ví dụ: 15 phút đến 1 giờ) để giảm thiểu rủi ro nếu bị rò rỉ.
    - **Refresh Token:** Có thời gian sống dài hơn nhiều (ví dụ: 7 ngày đến 30 ngày).

- **Phương án lưu trữ an toàn:**
    - Phía Client (Browser), nên lưu trữ trong `HttpOnly` và `Secure` cookie để chống lại các cuộc tấn công XSS. Tránh lưu trong `localStorage`.

### 2. Rủi ro và Cơ chế Phòng ngự với bảng Token (revoked flag)

- **Rủi ro:** Nếu Access Token bị lộ, kẻ tấn công có thể mạo danh người dùng cho đến khi token hết hạn. Nếu Refresh Token bị lộ, kẻ tấn công có thể liên tục cấp mới Access Token.
- **Giải pháp phòng ngự (Bảng Token & cờ revoked):**
    - Hệ thống lưu trữ trạng thái token trong cơ sở dữ liệu. 
    - Khi một yêu cầu đến, ngoài việc kiểm tra tính hợp lệ của chữ ký JWT, hệ thống còn kiểm tra xem token đó đã bị thu hồi (`revoked = true`) trong DB hay chưa.
    - **Đăng xuất (Logout):** Khi người dùng đăng xuất, tất cả các token liên quan sẽ được đánh dấu là `revoked = true`. Điều này ngay lập tức vô hiệu hóa các token đó ngay cả khi chúng vẫn còn hạn về mặt thời gian trên chuỗi JWT.
    - **Phát hiện bất thường:** Nếu phát hiện hành vi chiếm đoạt, quản trị viên có thể thu hồi toàn bộ token của người dùng đó từ phía máy chủ, ngăn chặn truy cập trái phép ngay lập tức.

---

## API Testing (HTTP Client)

Sử dụng file `api-test.http` trong thư mục gốc hoặc nội dung dưới đây để test:

```http
### Register
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "username": "hoangluong",
  "password": "password123",
  "roles": ["ADMIN", "USER"]
}

> {% client.global.set("access_token", response.body.access_token); client.global.set("refresh_token", response.body.refresh_token); %}

### Login
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "hoangluong",
  "password": "password123"
}

> {% client.global.set("access_token", response.body.access_token); client.global.set("refresh_token", response.body.refresh_token); %}

### Call Secured API
GET http://localhost:8080/api/v1/demo
Authorization: Bearer {{access_token}}

### Refresh Token
POST http://localhost:8080/api/auth/refresh
Authorization: Bearer {{refresh_token}}

> {% client.global.set("access_token", response.body.access_token); %}

### Logout
POST http://localhost:8080/api/auth/logout
Authorization: Bearer {{access_token}}

### Call API after logout (Should be 403/401)
GET http://localhost:8080/api/v1/demo
Authorization: Bearer {{access_token}}
```
