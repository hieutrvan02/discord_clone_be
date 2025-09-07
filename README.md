# Discord-like Permission System

Hệ thống phân quyền giống Discord được xây dựng bằng Spring Boot với JWT authentication và AOP-based permission checking.

## Tính năng chính

- **JWT Authentication**: Xác thực người dùng bằng JWT tokens
- **Role-based Access Control (RBAC)**: Hệ thống phân quyền dựa trên vai trò
- **AOP Permission Checking**: Kiểm tra quyền tự động bằng Aspect-Oriented Programming
- **Flexible Permission System**: Hỗ trợ kiểm tra một hoặc nhiều quyền cùng lúc

## Cấu trúc dự án

```
src/main/java/com/example/auth/
├── annotation/
│   └── HasPermission.java          # Annotation để đánh dấu method cần kiểm tra quyền
├── config/
│   ├── HasPermissionAspect.java    # Aspect để intercept và kiểm tra quyền
│   ├── HasPermissionEvaluator.java # Logic đánh giá quyền
│   ├── DataInitializer.java        # Khởi tạo dữ liệu mẫu
│   └── SecurityConfiguration.java  # Cấu hình Spring Security
├── controller/
│   ├── AuthenticationController.java # API đăng nhập/đăng ký
│   ├── DemoController.java         # API demo để test phân quyền
│   └── RoleController.java         # API quản lý roles
├── entity/
│   ├── Permission.java             # Enum định nghĩa các quyền
│   ├── Role.java                   # Entity vai trò
│   ├── User.java                   # Entity người dùng
│   └── UserRole.java               # Entity quan hệ User-Role
└── service/
    ├── AuthenticationService.java  # Service xử lý authentication
    ├── JwtService.java             # Service xử lý JWT
    └── RoleService.java            # Service quản lý roles
```

## Cách sử dụng

### 1. Đánh dấu method cần kiểm tra quyền

```java
@RestController
public class MyController {
    
    // Yêu cầu một quyền
    @GetMapping("/user-data")
    @HasPermission({Permission.USER_READ})
    public ResponseEntity<String> getUserData() {
        return ResponseEntity.ok("User data");
    }
    
    // Yêu cầu một trong các quyền (OR)
    @GetMapping("/server-data")
    @HasPermission({Permission.SERVER_READ, Permission.SERVER_MANAGE_MEMBERS})
    public ResponseEntity<String> getServerData() {
        return ResponseEntity.ok("Server data");
    }
    
    // Yêu cầu tất cả các quyền (AND)
    @GetMapping("/admin-data")
    @HasPermission(value = {Permission.ADMIN_READ, Permission.SYSTEM_MANAGE}, requireAll = true)
    public ResponseEntity<String> getAdminData() {
        return ResponseEntity.ok("Admin data");
    }
}
```

### 2. Các quyền có sẵn

```java
public enum Permission {
    // User permissions
    USER_READ, USER_CREATE, USER_UPDATE, USER_DELETE,
    
    // Server permissions
    SERVER_READ, SERVER_CREATE, SERVER_UPDATE, SERVER_DELETE, SERVER_MANAGE_MEMBERS,
    
    // Channel permissions
    CHANNEL_READ, CHANNEL_CREATE, CHANNEL_UPDATE, CHANNEL_DELETE,
    
    // Message permissions
    MESSAGE_READ, MESSAGE_CREATE, MESSAGE_UPDATE, MESSAGE_DELETE,
    
    // Admin permissions
    ADMIN_READ, ADMIN_CREATE, ADMIN_UPDATE, ADMIN_DELETE,
    
    // System permissions
    SYSTEM_MANAGE, SYSTEM_CONFIG
}
```

### 3. API Endpoints

#### Authentication
- `POST /api/v1/auth/register` - Đăng ký
- `POST /api/v1/auth/login` - Đăng nhập

#### Server Management
- `POST /api/servers` - Tạo server mới (cần SERVER_CREATE)
- `PUT /api/servers/{serverId}` - Cập nhật server (cần SERVER_UPDATE)
- `DELETE /api/servers/{serverId}` - Xóa server (cần SERVER_DELETE)
- `GET /api/servers` - Lấy tất cả servers (cần SERVER_READ)
- `GET /api/servers/public` - Lấy public servers (không cần auth)
- `GET /api/servers/{serverId}` - Lấy server theo ID (cần SERVER_READ)
- `GET /api/servers/my-servers` - Lấy servers của user (cần SERVER_READ)
- `GET /api/servers/{serverId}/members` - Lấy members của server (cần SERVER_READ)
- `POST /api/servers/{serverId}/members` - Thêm member vào server (cần SERVER_MANAGE_MEMBERS)
- `DELETE /api/servers/{serverId}/members/{userId}` - Xóa member khỏi server (cần SERVER_MANAGE_MEMBERS)
- `PUT /api/servers/{serverId}/members/{userId}/role` - Cập nhật role của member (cần SERVER_MANAGE_MEMBERS)

#### Demo Endpoints (để test)
- `GET /api/v1/demo/public` - Không cần authentication
- `GET /api/v1/demo/user` - Cần USER_READ permission
- `GET /api/v1/demo/admin` - Cần ADMIN_READ permission
- `GET /api/v1/demo/server-manager` - Cần SERVER_READ hoặc SERVER_MANAGE_MEMBERS
- `GET /api/v1/demo/super-admin` - Cần cả ADMIN_READ và SYSTEM_MANAGE

#### Role Management
- `GET /api/v1/roles` - Lấy tất cả roles (cần ADMIN_READ)
- `POST /api/v1/roles` - Tạo role mới (cần ADMIN_CREATE)
- `PUT /api/v1/roles/{roleId}` - Cập nhật role (cần ADMIN_UPDATE)
- `DELETE /api/v1/roles/{roleId}` - Xóa role (cần ADMIN_DELETE)
- `GET /api/v1/roles/permissions` - Lấy tất cả permissions có sẵn
- `POST /api/v1/roles/{roleId}/users/{userId}` - Gán role cho user (cần ADMIN_UPDATE)
- `DELETE /api/v1/roles/{roleId}/users/{userId}` - Gỡ role khỏi user (cần ADMIN_UPDATE)

### 4. Users mẫu

Khi khởi động ứng dụng, hệ thống sẽ tự động tạo các users mẫu:

- **user@example.com** / password - Có role USER
- **admin@example.com** / password - Có role ADMIN  
- **superadmin@example.com** / password - Có role SUPER_ADMIN

### 5. Cách test

1. **Đăng nhập để lấy JWT token:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"password"}'
```

2. **Sử dụng token để gọi API:**
```bash
curl -X GET http://localhost:8080/api/v1/demo/admin \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Cấu hình

### application.yml
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
  h2:
    console:
      enabled: true

jwt:
  secret: your-secret-key-here-make-it-long-and-secure
  expiration: 86400000 # 24 hours
```

## Chạy ứng dụng

```bash
# Build project
mvn clean install

# Chạy ứng dụng
mvn spring-boot:run
```

Ứng dụng sẽ chạy tại `http://localhost:8080`

## H2 Database Console

Truy cập `http://localhost:8080/h2-console` để xem database:
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (để trống) 