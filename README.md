# ☕ CafePOS - Hệ thống quản lý quán cafe

Ứng dụng desktop quản lý quán cafe được xây dựng bằng **Java**, giao diện **Java Swing** và cơ sở dữ liệu **Microsoft SQL Server**.

## 📌 Công nghệ sử dụng

- **Java JDK 11+**
- **Java Swing** – giao diện desktop
- **JDBC** – kết nối cơ sở dữ liệu
- **Microsoft SQL Server**
- **SQL Server JDBC Driver 13.4.0**
- **Visual Studio Code** (có thể sử dụng IntelliJ IDEA/Eclipse nếu cấu hình tương đương)

## ✨ Chức năng chính

### 🔐 Đăng nhập
- Đăng nhập bằng tài khoản nhân viên.
- Phân quyền theo vai trò.
- Kiểm tra tài khoản đang hoạt động.

### 🪑 Quản lý bàn
- Xem trạng thái bàn.
- Theo dõi bàn trống, đang có khách và đã đặt.
- Chọn bàn để tạo/quản lý đơn hàng.

### 🍵 Quản lý thực đơn
- Thêm, sửa, xóa món.
- Quản lý danh mục món.
- Quản lý giá và trạng thái bán.
- Quản lý ca phục vụ.

### 🧾 Quản lý đơn hàng
- Tạo đơn hàng theo bàn.
- Thêm/xóa món trong đơn.
- Cập nhật số lượng.
- Tính tổng tiền.
- Thanh toán và cập nhật trạng thái đơn.

### 📦 Quản lý kho
- Quản lý nguyên liệu.
- Theo dõi số lượng tồn kho.
- Thiết lập mức tồn tối thiểu.
- Quản lý công thức món.
- Hỗ trợ trừ nguyên liệu theo công thức khi bán món.

### 👥 Quản lý nhân viên
- Quản lý thông tin nhân viên.
- Quản lý vai trò.
- Quản lý trạng thái hoạt động.
- Quản lý lịch làm việc/ca.

### 💰 Quản lý tài chính
- Theo dõi giao dịch thu/chi.
- Phân loại giao dịch.
- Quản lý dữ liệu tài chính phục vụ báo cáo.

### 📊 Báo cáo
- Dashboard tổng quan.
- Báo cáo doanh thu.
- Báo cáo bán hàng.
- Báo cáo tồn kho và các thông tin quản lý liên quan.

---

## 📂 Cấu trúc dự án

```text
quancafejava/
├── src/
│   ├── dao/             # Data Access Object - truy vấn SQL
│   ├── model/           # Các lớp mô hình dữ liệu
│   ├── service/         # Xử lý nghiệp vụ
│   ├── ui/              # Giao diện Java Swing
│   ├── util/            # Kết nối DB và tiện ích
│   ├── Main.java
│   └── MainGUI.java
│
├── lib/
│   └── mssql-jdbc-13.4.0.jre11.jar
│
├── bin/                 # File .class sau khi biên dịch
├── .vscode/
│   ├── launch.json
│   └── settings.json
└── README.md
```

## 🏗️ Kiến trúc chương trình

Dự án được tổ chức theo các tầng:

```text
UI
 │
 ▼
Service
 │
 ▼
DAO
 │
 ▼
SQL Server
```

### UI
Chịu trách nhiệm hiển thị giao diện và nhận thao tác từ người dùng.

### Service
Chứa logic nghiệp vụ, điều phối các thao tác giữa giao diện và DAO.

### DAO
Thực hiện truy vấn/thao tác dữ liệu với SQL Server bằng JDBC.

### Model
Biểu diễn các đối tượng nghiệp vụ như:

- Staff
- MenuItem
- Order
- OrderItem
- Ingredient
- RecipeItem
- Table
- WorkSchedule
- Shift
- FinanceTransaction

### Util
Chứa các thành phần dùng chung, đặc biệt là `DBConnection`.

---

# 🗄️ Cài đặt cơ sở dữ liệu

## 1. Yêu cầu

Cài đặt:

- Microsoft SQL Server
- SQL Server Management Studio (SSMS)

## 2. Tạo database

Mở file:

```text
btjava/quancafe.sql
```

Sau đó chạy toàn bộ script trong SSMS.

Script sẽ:

1. Kiểm tra database `CafePOS`.
2. Xóa database cũ nếu tồn tại.
3. Tạo database `CafePOS`.
4. Tạo các bảng, khóa chính, khóa ngoại, constraint và index.
5. Thêm dữ liệu mẫu.

> ⚠️ Lưu ý: script có thao tác `DROP DATABASE CafePOS`. Không chạy trên database đang chứa dữ liệu thật nếu chưa sao lưu.

---

# 🔌 Cấu hình kết nối SQL Server

Mở:

```text
src/util/DBConnection.java
```

Các thông số hiện tại:

```java
private static final String SERVER = "QUAAN\\SQLEXPRESS";
private static final int PORT = 1433;
private static final String DATABASE = "CafePOS";
private static final String USER = "sa";
private static final String PASS = "123456789";
```

Bạn cần thay đổi các giá trị này theo SQL Server trên máy của mình.

Ví dụ:

```java
private static final String SERVER = "localhost";
private static final int PORT = 1433;
private static final String DATABASE = "CafePOS";
private static final String USER = "sa";
private static final String PASS = "your_password";
```

### ⚠️ Khuyến nghị

Không nên lưu mật khẩu SQL Server trực tiếp trong source code khi triển khai thực tế.

Có thể chuyển sang:

- Environment Variables
- File cấu hình `.properties`
- Secret Manager

---

# ▶️ Chạy chương trình bằng VS Code

## Cách 1: Chạy bằng VS Code

1. Cài JDK 11 hoặc cao hơn.
2. Cài Extension Pack for Java.
3. Mở thư mục:

```text
quancafejava
```

4. Kiểm tra thư viện:

```text
lib/mssql-jdbc-13.4.0.jre11.jar
```

5. Kiểm tra cấu hình database trong `DBConnection.java`.
6. Chạy:

```text
src/MainGUI.java
```

## Cách 2: Biên dịch bằng Terminal

Từ thư mục `quancafejava`, có thể biên dịch theo cấu hình classpath phù hợp với hệ điều hành.

Windows:

```powershell
javac -cp "lib/mssql-jdbc-13.4.0.jre11.jar" -d bin (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
```

Sau đó chạy:

```powershell
java -cp "bin;lib/mssql-jdbc-13.4.0.jre11.jar" MainGUI
```

> Nếu project đã có file `.class` trong `bin`, có thể chạy trực tiếp mà không cần biên dịch lại, miễn là môi trường Java và database được cấu hình đúng.

---

# 🔑 Tài khoản đăng nhập

Thông tin tài khoản phụ thuộc vào dữ liệu được tạo trong `quancafe.sql`.

Nếu không đăng nhập được:

1. Mở database `CafePOS`.
2. Kiểm tra bảng `staff`.
3. Kiểm tra `username`, `password` và `active`.
4. Kiểm tra role của tài khoản.

Không nên mặc định rằng tài khoản mẫu trong database luôn giống nhau sau khi thay đổi dữ liệu.

---

# 🧪 Kiểm tra kết nối database

Project có các class tiện ích trong:

```text
src/util/
```

Ví dụ:

```text
testDB.java
testDao.java
```

Có thể dùng chúng để kiểm tra kết nối và DAO khi phát triển.

---

# 🛠️ Xử lý lỗi thường gặp

## Lỗi không kết nối được SQL Server

Kiểm tra:

- SQL Server đang chạy.
- SQL Server Browser/instance được cấu hình đúng nếu cần.
- TCP/IP đã được bật nếu sử dụng cổng TCP.
- Port `1433` có đúng với SQL Server không.
- `SERVER` trong `DBConnection.java` có đúng không.
- Username/password có chính xác không.
- Database `CafePOS` đã được tạo chưa.

## Lỗi không tìm thấy JDBC Driver

Kiểm tra file:

```text
lib/mssql-jdbc-13.4.0.jre11.jar
```

và classpath của project.

## Lỗi đăng nhập

Kiểm tra trực tiếp:

```sql
USE CafePOS;

SELECT id, name, username, role, active
FROM staff;
```

---

# 📋 Các package chính

| Package | Vai trò |
|---|---|
| `dao` | Truy cập dữ liệu |
| `model` | Mô hình đối tượng |
| `service` | Xử lý nghiệp vụ |
| `ui` | Giao diện |
| `util` | Tiện ích và kết nối DB |

## Một số class quan trọng

### DAO

```text
StaffDAO
MenuItemDAO
OrderDAO
OrderItemDAO
IngredientDAO
RecipeDAO
TableDAO
WorkScheduleDAO
FinanceTransactionDAO
```

### Service

```text
StaffService
MenuService
OrderService
BillService
InventoryService
TableService
FinanceService
ReportService
```

### UI

```text
LoginFrame
MainFrame
DashboardPanel
MenuPanel
OrderPanel
InventoryPanel
StaffPanel
TablePanel
FinancePanel
ReportPanel
```

---

# 🔄 Luồng xử lý cơ bản

Ví dụ khi nhân viên tạo đơn:

```text
Nhân viên
   ↓
OrderPanel
   ↓
OrderService
   ↓
OrderDAO / OrderItemDAO
   ↓
SQL Server
```

Khi thanh toán:

```text
Order
  ↓
BillService
  ↓
Tính tiền / giảm giá / phương thức thanh toán
  ↓
Cập nhật Order
  ↓
Cập nhật tồn kho theo Recipe
  ↓
SQL Server
```

---

# 🔒 Lưu ý bảo mật

Đây là project học tập. Khi triển khai thực tế cần cải thiện:

- Không hard-code mật khẩu database.
- Không lưu mật khẩu người dùng dạng plaintext.
- Hash mật khẩu bằng BCrypt/Argon2.
- Phân quyền ở cả UI và tầng service.
- Validate dữ liệu đầu vào.
- Sử dụng PreparedStatement để hạn chế SQL Injection.
- Quản lý transaction khi thanh toán và trừ kho.
- Không commit thông tin đăng nhập/mật khẩu lên Git.

---

# 👨‍💻 Mục đích dự án

Dự án được xây dựng nhằm thực hành:

- Java OOP
- Java Swing
- JDBC
- SQL Server
- DAO Pattern
- Service Layer
- Phân tách UI / Business Logic / Data Access
- Thiết kế và quản lý cơ sở dữ liệu
- Xây dựng phần mềm quản lý bán hàng

---

# 📄 License

Project phục vụ mục đích học tập và nghiên cứu.
