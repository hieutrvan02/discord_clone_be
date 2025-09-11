# Hệ thống Phân quyền (Permission System)

## Tổng quan

Hệ thống phân quyền được thiết kế với 3 lớp bảo mật:

1. **Role-based Access Control (RBAC)** - Phân quyền theo vai trò
2. **Permission-based Access Control (PBAC)** - Phân quyền theo quyền cụ thể
3. **Custom Authorization Manager** - Quản lý phân quyền tùy chỉnh

## Cấu trúc

### 1. Roles (Vai trò)
- **USER**: Người dùng cơ bản
- **MODERATOR**: Người điều hành
- **ADMIN**: Quản trị viên
- **SUPER_ADMIN**: Siêu quản trị viên

### 2. Permissions (Quyền)
```java
// User permissions
USER_READ, USER_CREATE, USER_UPDATE, USER_DELETE

// Server permissions  
SERVER_READ, SERVER_CREATE, SERVER_UPDATE, SERVER_DELETE, SERVER_MANAGE_MEMBERS

// Channel permissions
CHANNEL_READ, CHANNEL_CREATE, CHANNEL_UPDATE, CHANNEL_DELETE

// Message permissions
MESSAGE_READ, MESSAGE_CREATE, MESSAGE_UPDATE, MESSAGE_DELETE

// Admin permissions
ADMIN_READ, ADMIN_CREATE, ADMIN_UPDATE, ADMIN_DELETE

// System permissions
SYSTEM_MANAGE, SYSTEM_CONFIG
```

## Cách sử dụng

### 1. Sử dụng @PreAuthorize (Spring Security)
```java
@PreAuthorize("hasAuthority('SERVER_CREATE') or hasRole('ADMIN')")
public ResponseEntity<ServerResponse> createServer(@RequestBody ServerRequest request) {
    // Method implementation
}
```

### 2. Sử dụng @HasPermission (Custom Annotation)
```java
@HasPermission({Permission.SERVER_CREATE})
public ResponseEntity<ServerResponse> createServer(@RequestBody ServerRequest request) {
    // Method implementation
}

// Yêu cầu nhiều quyền (cần tất cả)
@HasPermission({Permission.SERVER_READ, Permission.SERVER_UPDATE}, requireAll = true)
public ResponseEntity<ServerResponse> updateServer(@RequestBody ServerRequest request) {
    // Method implementation
}
```

### 3. Sử dụng CustomAuthorizationManager
Tự động được áp dụng cho các endpoint:
- `/api/servers/**`
- `/api/users/**` 
- `/api/channels/**`
- `/api/messages/**`
- `/api/admin/**`

## Cấu hình

### SecurityConfiguration
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfiguration {
    // Cấu hình bảo mật
}
```

### DataInitializer
Tự động tạo các role và permission mặc định khi khởi động ứng dụng.

## Ví dụ thực tế

### ServerController
```java
@RestController
@RequestMapping("/api/servers")
public class ServerController {
    
    @PostMapping
    @PreAuthorize("hasAuthority('SERVER_CREATE') or hasRole('ADMIN')")
    public ResponseEntity<ServerResponse> createServer(@RequestBody ServerRequest request) {
        // Tạo server mới
    }
    
    @GetMapping
    @PreAuthorize("hasAuthority('SERVER_READ') or hasRole('ADMIN')")
    public ResponseEntity<List<ServerResponse>> getAllServers() {
        // Lấy danh sách server
    }
}
```

### RoleController
```java
@RestController
@RequestMapping("/api/roles")
public class RoleController {
    
    @PostMapping
    @HasPermission({Permission.ADMIN_CREATE})
    public ResponseEntity<UserRole> createRole(@RequestParam String name, 
                                             @RequestParam String description,
                                             @RequestBody Set<Permission> permissions) {
        // Tạo role mới
    }
}
```

## Lưu ý quan trọng

1. **Thứ tự ưu tiên**: ADMIN/SUPER_ADMIN có tất cả quyền
2. **Permission mapping**: Tự động map HTTP method với permission tương ứng
3. **AspectJ**: Cần dependency `spring-boot-starter-aop` để sử dụng `@HasPermission`
4. **Database**: Roles và permissions được lưu trong database và tự động khởi tạo

## Testing

Để test hệ thống phân quyền:

```java
@Test
@WithMockUser(authorities = {"SERVER_CREATE"})
public void testCreateServerWithPermission() {
    // Test tạo server với quyền SERVER_CREATE
}

@Test
@WithMockUser(roles = {"ADMIN"})
public void testCreateServerWithAdminRole() {
    // Test tạo server với role ADMIN
}
``` 