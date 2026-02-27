# 🚀 WebSocket Real-time Chat Guide

## 📋 Tổng quan

Hệ thống chat real-time được xây dựng với Spring Boot WebSocket và STOMP protocol, hỗ trợ:

- ✅ **Real-time messaging** - Gửi/nhận tin nhắn tức thì
- ✅ **Typing indicators** - Hiển thị khi user đang gõ
- ✅ **Channel management** - Quản lý nhiều channel
- ✅ **Message history** - Lưu trữ tin nhắn
- ✅ **Message editing/deletion** - Chỉnh sửa/xóa tin nhắn
- ✅ **Message pinning** - Ghim tin nhắn quan trọng
- ✅ **File attachments** - Đính kèm file/ảnh

## 🏗️ Kiến trúc

### 1. **WebSocket Configuration**
```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    // Cấu hình message broker và endpoints
}
```

### 2. **Message Entity**
```java
@Entity
public class Message {
    private Long id;
    private String content;
    private User sender;
    private Channel channel;
    private MessageType messageType;
    private Boolean isEdited;
    private Boolean isPinned;
    // ... các field khác
}
```

### 3. **WebSocket Controller**
```java
@Controller
public class WebSocketController {
    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/channel/{channelId}")
    public MessageResponse sendMessage(...) { }
}
```

## 🚀 Cách sử dụng

### **Bước 1: Khởi động ứng dụng**
```bash
mvn spring-boot:run
```

### **Bước 2: Truy cập demo page**
- **Chat Demo**: `http://localhost:8080/chat-demo.html`
- **WebSocket Test**: `http://localhost:8080/test-websocket.html`

### **Bước 3: Test WebSocket Connection**

#### **Sử dụng Chat Demo:**
1. Mở `http://localhost:8080/chat-demo.html`
2. Trang sẽ tự động kết nối WebSocket
3. Chọn channel và bắt đầu chat
4. Gõ tin nhắn và nhấn Enter hoặc click Send

#### **Sử dụng WebSocket Test:**
1. Mở `http://localhost:8080/test-websocket.html`
2. Click "Connect" để kết nối WebSocket
3. Test các chức năng:
   - Join Channel
   - Send Message
   - Typing Indicators

## 📡 WebSocket Endpoints

### **Client → Server (MessageMapping)**

| Endpoint | Mô tả | Payload |
|----------|-------|---------|
| `/app/chat.sendMessage/{channelId}` | Gửi tin nhắn | `MessageRequest` |
| `/app/chat.updateMessage/{channelId}` | Cập nhật tin nhắn | `{messageId, content}` |
| `/app/chat.deleteMessage/{channelId}` | Xóa tin nhắn | `{messageId}` |
| `/app/chat.typing/{channelId}` | Thông báo đang gõ | `{}` |
| `/app/chat.stopTyping/{channelId}` | Thông báo ngừng gõ | `{}` |
| `/app/chat.joinChannel/{channelId}` | Tham gia channel | `{}` |
| `/app/chat.leaveChannel/{channelId}` | Rời channel | `{}` |

### **Server → Client (Topic)**

| Topic | Mô tả | Message Type |
|-------|-------|--------------|
| `/topic/channel/{channelId}` | Tin nhắn trong channel | `MessageResponse` |
| `/topic/channel/{channelId}` | Typing indicators | `WebSocketMessage` |
| `/topic/channel/{channelId}` | User join/leave | `WebSocketMessage` |

## 🔧 REST API Endpoints

### **Message Management**
```bash
# Lấy messages của channel
GET /api/messages/channel/{channelId}?page=0&size=50

# Gửi message
POST /api/messages
{
  "content": "Hello World",
  "channelId": 1,
  "messageType": "TEXT"
}

# Cập nhật message
PUT /api/messages/{messageId}
{
  "content": "Updated message"
}

# Xóa message
DELETE /api/messages/{messageId}
```

## 💻 Frontend Integration

### **JavaScript Client**
```javascript
// Kết nối WebSocket
const socket = new SockJS('/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function (frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to channel messages
    stompClient.subscribe('/topic/channel/1', function (message) {
        const data = JSON.parse(message.body);
        handleMessage(data);
    });
});

// Gửi message
function sendMessage() {
    const message = {
        content: 'Hello World',
        channelId: 1,
        messageType: 'TEXT'
    };
    
    stompClient.send('/app/chat.sendMessage/1', {}, JSON.stringify(message));
}
```

### **React Integration**
```jsx
import SockJS from 'sockjs-client';
import Stomp from 'stompjs';

const useWebSocket = (channelId) => {
    const [stompClient, setStompClient] = useState(null);
    const [messages, setMessages] = useState([]);
    
    useEffect(() => {
        const socket = new SockJS('/ws');
        const client = Stomp.over(socket);
        
        client.connect({}, () => {
            setStompClient(client);
            
            client.subscribe(`/topic/channel/${channelId}`, (message) => {
                const data = JSON.parse(message.body);
                setMessages(prev => [...prev, data]);
            });
        });
        
        return () => client.disconnect();
    }, [channelId]);
    
    return { stompClient, messages };
};
```

## 🛡️ Security Considerations

### **Production Security**
```java
// Trong SecurityConfiguration
auth.requestMatchers("/ws/**").authenticated(); // Yêu cầu authentication
```

### **JWT Authentication cho WebSocket**
```javascript
// Kết nối với JWT token
stompClient.connect({
    'Authorization': 'Bearer ' + jwtToken
}, function (frame) {
    // Connected
});
```

## 🧪 Testing

### **Unit Tests**
```java
@Test
public void testSendMessage() {
    MessageRequest request = new MessageRequest();
    request.setContent("Test message");
    request.setChannelId(1L);
    
    MessageResponse response = messageService.sendMessage(request, "user@example.com");
    
    assertThat(response.getContent()).isEqualTo("Test message");
}
```

### **Integration Tests**
```java
@Test
public void testWebSocketConnection() {
    // Test WebSocket connection và message flow
}
```

## 🐛 Troubleshooting

### **Common Issues**

1. **WebSocket Connection Failed**
   - Kiểm tra CORS configuration
   - Đảm bảo WebSocket endpoint được expose
   - Check firewall settings

2. **Messages Not Received**
   - Verify subscription path
   - Check message broker configuration
   - Ensure proper topic mapping

3. **Authentication Issues**
   - Verify JWT token in WebSocket headers
   - Check security configuration
   - Ensure proper user session

### **Debug Mode**
```yaml
# application.yml
logging:
  level:
    org.springframework.web.socket: DEBUG
    org.springframework.messaging: DEBUG
```

## 📈 Performance Optimization

### **Message Broker**
```java
// Sử dụng Redis hoặc RabbitMQ cho production
@Bean
public MessageBrokerRegistry configureMessageBroker(MessageBrokerRegistry config) {
    config.enableStompBrokerRelay("/topic", "/queue")
          .setRelayHost("localhost")
          .setRelayPort(61613);
}
```

### **Connection Pooling**
```java
// Cấu hình connection pool
@Bean
public WebSocketTransportRegistration webSocketTransportRegistration() {
    return new WebSocketTransportRegistration()
            .setSendBufferSizeLimit(512 * 1024)
            .setSendTimeLimit(20 * 1000);
}
```

## 🚀 Next Steps

### **Tính năng có thể thêm:**
1. **Voice Messages** - Tin nhắn voice
2. **File Upload** - Upload file/ảnh
3. **Message Reactions** - Emoji reactions
4. **Message Threading** - Thread từ tin nhắn
5. **Push Notifications** - Thông báo push
6. **Message Search** - Tìm kiếm tin nhắn
7. **Message Encryption** - Mã hóa tin nhắn
8. **Message Scheduling** - Lên lịch gửi tin nhắn

### **Production Deployment:**
1. **Load Balancing** - Sử dụng Redis/RabbitMQ
2. **SSL/TLS** - Secure WebSocket (WSS)
3. **Rate Limiting** - Giới hạn message rate
4. **Monitoring** - Metrics và logging
5. **Scaling** - Horizontal scaling

## 📚 Resources

- [Spring WebSocket Documentation](https://docs.spring.io/spring-framework/docs/current/reference/html/web.html#websocket)
- [STOMP Protocol](https://stomp.github.io/)
- [SockJS Client](https://github.com/sockjs/sockjs-client)
- [WebSocket Best Practices](https://developer.mozilla.org/en-US/docs/Web/API/WebSockets_API/Writing_WebSocket_client_applications)

---

**🎉 Chúc mừng! Bạn đã hoàn thành việc implement WebSocket real-time chat!**

