# Generic CRUD Base System

## 🎯 Tổng quan

Hệ thống Generic CRUD Base được thiết kế để **giảm boilerplate code** trong các CRUD operations, đồng thời **duy trì flexibility** cho business logic phức tạp.

## 🏗️ Kiến trúc

### 1. **BaseCrudService Interface**
```java
public interface BaseCrudService<T, ID> {
    T create(T entity);
    Optional<T> findById(ID id);
    T getById(ID id);
    List<T> findAll();
    Page<T> findAll(Pageable pageable);
    T update(ID id, T entity);
    void deleteById(ID id);
    boolean existsById(ID id);
    long count();
}
```

### 2. **BaseCrudServiceImpl Abstract Class**
- Cung cấp **default implementation** cho các CRUD operations cơ bản
- Có **hook methods** để override business logic
- **Validation hooks**: `validateBeforeCreate`, `validateBeforeUpdate`, `validateBeforeDelete`
- **Lifecycle hooks**: `afterCreate`, `afterUpdate`, `afterDelete`

### 3. **BaseCrudController Abstract Class**
- Cung cấp **REST endpoints** cơ bản
- Tự động có: GET, POST, PUT, DELETE, HEAD, COUNT
- Có thể override với **custom permissions**

## 🚀 Cách sử dụng

### Bước 1: Tạo Service
```java
@Service
@RequiredArgsConstructor
public class RoleCrudService extends BaseCrudServiceImpl<Role, Long, RoleRepository> {
    
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    
    public RoleCrudService(RoleRepository repository, 
                          UserRepository userRepository, 
                          UserRoleRepository userRoleRepository) {
        super(repository);
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
    }
    
    // ========== BUSINESS LOGIC METHODS ==========
    public Role createRoleWithPermissions(String name, String description, Set<Permission> permissions) {
        Role role = new Role();
        role.setName(name);
        role.setDescription(description);
        role.setPermissions(permissions);
        return create(role);
    }
    
    // ========== OVERRIDE HOOK METHODS ==========
    @Override
    protected void validateBeforeCreate(Role entity) {
        boolean nameExists = repository.existsByName(entity.getName());
        if (nameExists) {
            throw new RuntimeException("Role name already exists: " + entity.getName());
        }
    }
    
    @Override
    protected void copyProperties(Role source, Role target) {
        target.setName(source.getName());
        target.setDescription(source.getDescription());
        target.setPermissions(source.getPermissions());
    }
    
    @Override
    protected String getEntityName() {
        return "Role";
    }
}
```

### Bước 2: Tạo Controller
```java
@RestController
@RequestMapping("/api/v1/roles-crud")
@RequiredArgsConstructor
public class RoleCrudController extends BaseCrudController<Role, Long> {
    
    private final RoleCrudService roleCrudService;
    
    public RoleCrudController(RoleCrudService roleCrudService) {
        super(roleCrudService);
        this.roleCrudService = roleCrudService;
    }
    
    // ========== CUSTOM BUSINESS ENDPOINTS ==========
    @PostMapping("/with-permissions")
    @HasPermission({Permission.ADMIN_CREATE})
    public ResponseEntity<Role> createRoleWithPermissions(
            @RequestParam String name,
            @RequestParam String description,
            @RequestBody Set<Permission> permissions) {
        
        Role role = roleCrudService.createRoleWithPermissions(name, description, permissions);
        return ResponseEntity.ok(role);
    }
    
    // ========== OVERRIDE BASE ENDPOINTS WITH PERMISSIONS ==========
    @Override
    @PostMapping
    @HasPermission({Permission.ADMIN_CREATE})
    public ResponseEntity<Role> create(@RequestBody Role entity) {
        return super.create(entity);
    }
}
```

## 📋 API Endpoints tự động có sẵn

### CRUD Operations
- `POST /api/v1/roles-crud` - Tạo role mới
- `GET /api/v1/roles-crud/{id}` - Lấy role theo ID
- `GET /api/v1/roles-crud` - Lấy tất cả roles
- `GET /api/v1/roles-crud/page` - Lấy roles với pagination
- `PUT /api/v1/roles-crud/{id}` - Cập nhật role
- `DELETE /api/v1/roles-crud/{id}` - Xóa role
- `HEAD /api/v1/roles-crud/{id}` - Kiểm tra role có tồn tại
- `GET /api/v1/roles-crud/count` - Đếm số lượng roles

### Custom Business Endpoints
- `POST /api/v1/roles-crud/with-permissions` - Tạo role với permissions
- `POST /api/v1/roles-crud/{roleId}/users/{userId}` - Gán role cho user
- `DELETE /api/v1/roles-crud/{roleId}/users/{userId}` - Gỡ role khỏi user
- `GET /api/v1/roles-crud/users/{userId}/permissions` - Lấy permissions của user
- `GET /api/v1/roles-crud/users/{userId}/roles` - Lấy roles của user

## 🔧 Hook Methods

### Validation Hooks
```java
// Validate trước khi tạo
protected void validateBeforeCreate(T entity) {
    // Custom validation logic
}

// Validate trước khi update
protected void validateBeforeUpdate(ID id, T newEntity, T existingEntity) {
    // Custom validation logic
}

// Validate trước khi xóa
protected void validateBeforeDelete(ID id, T entity) {
    // Custom validation logic
}
```

### Lifecycle Hooks
```java
// Xử lý sau khi tạo
protected void afterCreate(T entity) {
    // Custom logic after creation
}

// Xử lý sau khi update
protected void afterUpdate(T entity) {
    // Custom logic after update
}

// Xử lý sau khi xóa
protected void afterDelete(ID id) {
    // Custom logic after deletion
}
```

### Required Methods
```java
// Copy properties từ source sang target
protected abstract void copyProperties(T source, T target);

// Tên entity để hiển thị trong error messages
protected abstract String getEntityName();
```

## ✅ Ưu điểm

1. **Giảm Boilerplate Code**: Không cần viết lại CRUD operations cơ bản
2. **Consistency**: Tất cả CRUD operations có cùng structure
3. **Flexibility**: Có thể override business logic khi cần
4. **Maintainability**: Dễ maintain và update logic chung
5. **Type Safety**: Generic types đảm bảo type safety
6. **Extensibility**: Dễ dàng thêm custom endpoints

## ⚠️ Lưu ý

1. **Không phù hợp cho tất cả cases**: Một số service có business logic quá phức tạp
2. **Learning Curve**: Team cần hiểu cách sử dụng hook methods
3. **Debugging**: Có thể khó debug khi có nhiều layers abstraction

## 🎯 Khi nào nên sử dụng

### ✅ **NÊN sử dụng khi:**
- CRUD operations đơn giản
- Có nhiều entities với pattern tương tự
- Cần consistency trong API design
- Team có kinh nghiệm với design patterns

### ❌ **KHÔNG nên sử dụng khi:**
- Business logic quá phức tạp
- Mỗi entity có logic hoàn toàn khác nhau
- Cần performance optimization cao
- Team mới với Spring Boot

## 🔄 Migration từ existing code

### Trước (RoleService cũ):
```java
@Service
public class RoleService {
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }
    
    public Role createRole(String name, String description, Set<Permission> permissions) {
        Role role = new Role();
        role.setName(name);
        role.setDescription(description);
        role.setPermissions(permissions);
        return roleRepository.save(role);
    }
    // ... nhiều boilerplate code khác
}
```

### Sau (RoleCrudService mới):
```java
@Service
public class RoleCrudService extends BaseCrudServiceImpl<Role, Long, RoleRepository> {
    // Chỉ cần implement business logic và hook methods
    // CRUD operations cơ bản đã có sẵn
}
```

## 📊 So sánh

| Aspect | Traditional CRUD | Generic CRUD Base |
|--------|------------------|-------------------|
| **Lines of Code** | ~200-300 lines | ~100-150 lines |
| **Consistency** | Không đảm bảo | Đảm bảo 100% |
| **Maintainability** | Khó maintain | Dễ maintain |
| **Flexibility** | Cao | Trung bình |
| **Learning Curve** | Thấp | Trung bình |
| **Performance** | Cao | Cao (không overhead) |

## 🚀 Kết luận

Generic CRUD Base System là một **excellent choice** cho project Discord của bạn vì:

1. **Có nhiều entities**: Server, Channel, Message, Role, User
2. **CRUD operations tương tự**: Tất cả đều có pattern giống nhau
3. **Cần consistency**: API design cần nhất quán
4. **Team có kinh nghiệm**: Có thể áp dụng design patterns

**Recommendation**: Sử dụng Generic CRUD Base cho các entities mới (Channel, Message) và gradually migrate existing services.

## 🧪 Testing

### Test Generic CRUD Base
```bash
# Test tạo role
curl -X POST http://localhost:8080/api/v1/roles-crud \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Role","description":"Test Description","permissions":["USER_READ"]}'

# Test lấy tất cả roles
curl -X GET http://localhost:8080/api/v1/roles-crud \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Test tạo channel
curl -X POST http://localhost:8080/api/v1/channels-crud/in-server \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d "name=general&type=text&serverId=1"
```

## 🔧 Customization

### Thêm Custom Repository Methods
```java
public interface ChannelRepository extends JpaRepository<Channel, Long> {
    List<Channel> findByServer(Server server);
    List<Channel> findByType(String type);
    boolean existsByNameAndServer(String name, Server server);
    boolean existsByNameAndServerAndIdNot(String name, Server server, Long id);
}
```

### Thêm Custom Business Logic
```java
@Service
public class ChannelCrudService extends BaseCrudServiceImpl<Channel, Long, ChannelRepository> {
    
    // Custom business methods
    public List<Channel> getActiveChannels(Long serverId) {
        return repository.findByServerAndActiveTrue(serverId);
    }
    
    public Channel archiveChannel(Long channelId) {
        Channel channel = getById(channelId);
        channel.setActive(false);
        return update(channelId, channel);
    }
}
```
