# Server Management API Documentation

## Tổng quan
API quản lý Server với đầy đủ CRUD operations và member management.

## Base URL
```
http://localhost:8080/api/servers
```

## Authentication
Tất cả endpoints (trừ `/public`) yêu cầu JWT token trong header:
```
Authorization: Bearer <your-jwt-token>
```

## Endpoints

### 1. Tạo Server
**POST** `/api/servers`

**Permission:** `SERVER_CREATE`

**Request Body:**
```json
{
  "name": "My Gaming Server",
  "description": "A server for gamers",
  "isPrivate": false
}
```

**Response:**
```json
{
  "id": 1,
  "name": "My Gaming Server",
  "description": "A server for gamers",
  "isPrivate": false,
  "ownerName": "John Doe",
  "ownerId": 1,
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T10:00:00",
  "memberCount": 1,
  "members": [
    {
      "id": 1,
      "userId": 1,
      "userEmail": "john@example.com",
      "userName": "John Doe",
      "role": "owner",
      "joinedAt": "2024-01-01T10:00:00"
    }
  ]
}
```

### 2. Cập nhật Server
**PUT** `/api/servers/{serverId}`

**Permission:** `SERVER_UPDATE` (chỉ owner mới được update)

**Request Body:**
```json
{
  "name": "Updated Server Name",
  "description": "Updated description",
  "isPrivate": true
}
```

### 3. Xóa Server
**DELETE** `/api/servers/{serverId}`

**Permission:** `SERVER_DELETE` (chỉ owner mới được xóa)

### 4. Lấy tất cả Servers
**GET** `/api/servers`

**Permission:** `SERVER_READ`

### 5. Lấy Public Servers
**GET** `/api/servers/public`

**Permission:** Không cần (public endpoint)

### 6. Lấy Server theo ID
**GET** `/api/servers/{serverId}`

**Permission:** `SERVER_READ`

### 7. Lấy Servers của User
**GET** `/api/servers/my-servers`

**Permission:** `SERVER_READ`

### 8. Lấy Members của Server
**GET** `/api/servers/{serverId}/members`

**Permission:** `SERVER_READ`

**Response:**
```json
[
  {
    "id": 1,
    "userId": 1,
    "userEmail": "john@example.com",
    "userName": "John Doe",
    "role": "owner",
    "joinedAt": "2024-01-01T10:00:00"
  },
  {
    "id": 2,
    "userId": 2,
    "userEmail": "jane@example.com",
    "userName": "Jane Smith",
    "role": "member",
    "joinedAt": "2024-01-01T11:00:00"
  }
]
```

### 9. Thêm Member vào Server
**POST** `/api/servers/{serverId}/members?userEmail=jane@example.com&role=member`

**Permission:** `SERVER_MANAGE_MEMBERS`

**Parameters:**
- `userEmail`: Email của user cần thêm
- `role`: Vai trò (mặc định: "member")

### 10. Xóa Member khỏi Server
**DELETE** `/api/servers/{serverId}/members/{userId}`

**Permission:** `SERVER_MANAGE_MEMBERS` (chỉ owner hoặc admin)

### 11. Cập nhật Role của Member
**PUT** `/api/servers/{serverId}/members/{userId}/role?newRole=admin`

**Permission:** `SERVER_MANAGE_MEMBERS` (chỉ owner)

**Parameters:**
- `newRole`: Role mới ("owner", "admin", "member")

## Member Roles

### Owner
- Có tất cả quyền trong server
- Có thể update thông tin server
- Có thể xóa server
- Có thể quản lý tất cả members
- Có thể thay đổi role của members

### Admin
- Có thể quản lý members (thêm/xóa)
- Không thể thay đổi role của members
- Không thể update thông tin server
- Không thể xóa server

### Member
- Chỉ có quyền đọc thông tin server
- Không thể quản lý members
- Không thể update thông tin server

## Error Responses

### 400 Bad Request
```json
{
  "message": "User is already a member of this server"
}
```

### 403 Forbidden
```json
{
  "message": "Only server owner can update server information"
}
```

### 404 Not Found
```json
{
  "message": "Server not found"
}
```

## Ví dụ sử dụng

### 1. Tạo server mới
```bash
curl -X POST http://localhost:8080/api/servers \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "My Server",
    "description": "A test server",
    "isPrivate": false
  }'
```

### 2. Thêm member vào server
```bash
curl -X POST "http://localhost:8080/api/servers/1/members?userEmail=jane@example.com&role=member" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 3. Lấy danh sách members
```bash
curl -X GET http://localhost:8080/api/servers/1/members \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 4. Cập nhật role của member
```bash
curl -X PUT "http://localhost:8080/api/servers/1/members/2/role?newRole=admin" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Lưu ý quan trọng

1. **Owner Protection**: Không thể xóa owner khỏi server
2. **Role Hierarchy**: Owner > Admin > Member
3. **Private Servers**: Chỉ hiển thị cho members
4. **Cascade Delete**: Khi xóa server, tất cả members cũng bị xóa
5. **Audit Trail**: Tất cả actions đều được log với timestamp 