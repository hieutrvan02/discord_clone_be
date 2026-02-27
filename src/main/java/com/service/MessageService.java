package com.service;

import com.dto.MessageRequest;
import com.dto.MessageResponse;
import com.entity.Channel;
import com.entity.Message;
import com.entity.User;
import com.repository.ChannelRepository;
import com.repository.MessageRepository;
import com.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Gửi message mới và broadcast qua WebSocket
     */
    public MessageResponse sendMessage(MessageRequest request, String userEmail) {
        // Tìm user và channel
        User sender = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));
        
        Channel channel = channelRepository.findById(request.getChannelId())
                .orElseThrow(() -> new RuntimeException("Channel not found: " + request.getChannelId()));

        // Tạo message
        Message message = Message.builder()
                .content(request.getContent())
                .sender(sender)
                .channel(channel)
                .messageType(request.getMessageType() != null ? request.getMessageType() : Message.MessageType.TEXT)
                .replyToMessage(request.getReplyToMessageId() != null ? 
                    messageRepository.findById(request.getReplyToMessageId()).orElse(null) : null)
                .attachmentUrl(request.getAttachmentUrl())
                .attachmentType(request.getAttachmentType())
                .attachmentSize(request.getAttachmentSize())
                .build();

        // Lưu message
        Message savedMessage = messageRepository.save(message);

        // Convert to response
        MessageResponse response = convertToResponse(savedMessage);

        // Broadcast message qua WebSocket
        broadcastMessage(response, "MESSAGE_SENT");

        return response;
    }

    /**
     * Lấy messages của channel với pagination
     */
    @Transactional(readOnly = true)
    public Page<MessageResponse> getChannelMessages(Long channelId, int page, int size) {
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new RuntimeException("Channel not found: " + channelId));

        Pageable pageable = PageRequest.of(page, size);
        Page<Message> messages = messageRepository.findByChannelOrderByCreatedAtDesc(channel, pageable);

        return messages.map(this::convertToResponse);
    }

    /**
     * Lấy messages gần đây của channel
     */
    @Transactional(readOnly = true)
    public List<MessageResponse> getRecentMessages(Long channelId, int limit) {
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new RuntimeException("Channel not found: " + channelId));

        Pageable pageable = PageRequest.of(0, limit);
        List<Message> messages = messageRepository.findRecentMessagesByChannel(channel, pageable);

        return messages.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Cập nhật message
     */
    public MessageResponse updateMessage(Long messageId, String newContent, String userEmail) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found: " + messageId));

        // Kiểm tra quyền (chỉ sender mới được edit)
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));

        if (!message.getSender().getId().equals(user.getId())) {
            throw new RuntimeException("You can only edit your own messages");
        }

        // Cập nhật content
        message.setContent(newContent);
        message.setIsEdited(true);
        Message updatedMessage = messageRepository.save(message);

        MessageResponse response = convertToResponse(updatedMessage);

        // Broadcast update qua WebSocket
        broadcastMessage(response, "MESSAGE_UPDATED");

        return response;
    }

    /**
     * Xóa message (soft delete)
     */
    public void deleteMessage(Long messageId, String userEmail) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found: " + messageId));

        // Kiểm tra quyền (chỉ sender mới được xóa)
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));

        if (!message.getSender().getId().equals(user.getId())) {
            throw new RuntimeException("You can only delete your own messages");
        }

        // Soft delete
        message.setDeletedAt(LocalDateTime.now());
        messageRepository.save(message);

        // Broadcast deletion qua WebSocket
        MessageResponse response = convertToResponse(message);
        broadcastMessage(response, "MESSAGE_DELETED");
    }

    /**
     * Pin/Unpin message
     */
    public MessageResponse togglePinMessage(Long messageId, String userEmail) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found: " + messageId));

        // Kiểm tra quyền (chỉ admin/owner mới được pin)
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));

        // TODO: Implement permission check for pinning messages

        // Toggle pin status
        message.setIsPinned(!message.getIsPinned());
        Message updatedMessage = messageRepository.save(message);

        MessageResponse response = convertToResponse(updatedMessage);

        // Broadcast pin status change qua WebSocket
        broadcastMessage(response, message.getIsPinned() ? "MESSAGE_PINNED" : "MESSAGE_UNPINNED");

        return response;
    }

    /**
     * Tìm kiếm messages trong channel
     */
    @Transactional(readOnly = true)
    public List<MessageResponse> searchMessages(Long channelId, String keyword) {
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new RuntimeException("Channel not found: " + channelId));

        List<Message> messages = messageRepository.searchMessagesInChannel(channel, keyword);

        return messages.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Broadcast message qua WebSocket
     */
    private void broadcastMessage(MessageResponse message, String type) {
        // Gửi đến tất cả subscribers của channel
        String destination = "/topic/channel/" + message.getChannelId();
        
        messagingTemplate.convertAndSend(destination, message);
        
        // Log for debugging
        System.out.println("Broadcasting message to " + destination + ": " + message.getContent());
    }

    /**
     * Convert Message entity to MessageResponse DTO
     */
    private MessageResponse convertToResponse(Message message) {
        MessageResponse.MessageResponseBuilder builder = MessageResponse.builder()
                .id(message.getId())
                .content(message.getContent())
                .channelId(message.getChannel().getId())
                .channelName(message.getChannel().getName())
                .senderId(message.getSender().getId() != null ? message.getSender().getId().longValue() : null)
                .senderName(message.getSender().getDisplayName() != null
                        ? message.getSender().getDisplayName()
                        : message.getSender().getEmail())
                .senderEmail(message.getSender().getEmail())
                .createdAt(message.getCreatedAt())
                .updatedAt(message.getUpdatedAt())
                .messageType(message.getMessageType())
                .isEdited(message.getIsEdited())
                .isPinned(message.getIsPinned())
                .attachmentUrl(message.getAttachmentUrl())
                .attachmentType(message.getAttachmentType())
                .attachmentSize(message.getAttachmentSize());

        // Set reply message if exists
        if (message.getReplyToMessage() != null) {
            builder.replyToMessage(convertToResponse(message.getReplyToMessage()));
        }

        return builder.build();
    }
}

