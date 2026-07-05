# Quản lý công việc (Todo List) - Intern Developer Test

Dự án ứng dụng Quản lý công việc (Todo List) được xây dựng với kiến trúc Frontend và Backend tách biệt, đáp ứng hoàn toàn và vượt mức các yêu cầu của bài test Intern Developer.

## 🚀 Công nghệ sử dụng

- **Backend:** Java 17, Spring Boot 3, Spring Data JPA, Spring Security (JWT)
- **Frontend:** ReactJS (Vite), Axios, Vanilla CSS (Thiết kế Dark Mode, Glassmorphism cao cấp)
- **Database:** PostgreSQL 15
- **Deployment:** Docker & Docker Compose

---

## ⭐ Các tính năng đã hoàn thiện

### Yêu cầu cơ bản (Bắt buộc)
- [x] **Hiển thị danh sách công việc:** Giao diện lưới hiện đại, hiển thị rõ ràng thông tin (Tiêu đề, Độ ưu tiên, Deadline).
- [x] **Thêm / Chỉnh sửa / Xóa công việc:** Form tạo/sửa dùng popup Modal tinh tế. Xóa công việc an toàn.
- [x] **Đánh dấu hoàn thành:** Dễ dàng thay đổi trạng thái chỉ bằng 1 thao tác click checkbox.
- [x] **Tìm kiếm và lọc:** Thanh công cụ tìm kiếm theo từ khóa (keyword), lọc theo trạng thái (Pending, In Progress, Completed) và Độ ưu tiên (Urgent, High, Medium, Low).
- [x] **Xử lý dữ liệu không hợp lệ:** Backend bắt lỗi validation (`@Valid`), trả về chuẩn Exception handling toàn cục (Global Exception Handler).

### Yêu cầu nâng cao (Khuyến khích)
- [x] **Phân trang và sắp xếp:** Xử lý phân trang chuẩn từ Backend lên Frontend, tối ưu truy vấn dữ liệu lớn.
- [x] **Responsive giao diện:** Giao diện tương thích hoàn hảo trên mọi kích thước màn hình (Mobile, Tablet, Desktop).
- [x] **Docker:** Hệ thống được đóng gói bằng Docker Multi-stage build (tối ưu kích thước ảnh) và khởi chạy hoàn toàn tự động chỉ với 1 lệnh `docker-compose`.
- [x] **Unit Test:** Áp dụng Unit Test với JUnit / Mockito cho các Controller/Service quan trọng.
- [x] **Bảo mật JWT:** Hệ thống yêu cầu Đăng ký/Đăng nhập, bảo vệ API bằng JSON Web Token.

---

## 📂 Cấu trúc mã nguồn

Dự án được chia thành 2 thư mục chính:
- `/Todo` : Chứa mã nguồn Backend Spring Boot và file `docker-compose.yml`.
- `/Todo-FE` : Chứa mã nguồn Frontend ReactJS và `Dockerfile`.

---

## 🛠 Hướng dẫn chạy dự án

Dự án đã được tích hợp Docker toàn diện. Bạn **không cần** cài đặt Node.js hay Java/Maven trên máy, chỉ cần máy có cài đặt **Docker** và **Docker Compose**.

### Bước 1: Khởi chạy hệ thống bằng Docker
1. Mở Terminal / Command Prompt.
2. Di chuyển vào thư mục `Todo` (nơi chứa file `docker-compose.yml`):
   ```bash
   cd Todo
   ```
3. Chạy lệnh sau để build và khởi động tất cả (Database, Backend, Frontend):
   ```bash
   docker-compose up -d --build
   ```

### Bước 2: Trải nghiệm ứng dụng
Hệ thống sẽ mất vài giây để khởi động. Sau khi hoàn tất, bạn có thể truy cập:

- **Giao diện Web (Frontend):** [http://localhost:5173](http://localhost:5173)
- **API Backend (Local):** [http://localhost:8080/api](http://localhost:8080/api)

*Lưu ý: Lần đầu tiên truy cập, bạn hãy sử dụng chức năng "Sign Up" để tạo một tài khoản mới và sử dụng ứng dụng.*

### Bước 3: Tắt hệ thống
Khi không muốn chạy nữa, bạn gõ lệnh:
```bash
docker-compose down
```

---

