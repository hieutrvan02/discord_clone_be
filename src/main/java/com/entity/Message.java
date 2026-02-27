package com.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "message")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // Người gửi
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    // Channel mà message thuộc về
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "channel_id", nullable = false)
    private Channel channel;

    // Thời gian tạo message
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Thời gian cập nhật message (để edit message)
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Thời gian xóa message (soft delete)
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // Loại message: TEXT, IMAGE, FILE, SYSTEM, etc.
    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", nullable = false)
    @Builder.Default
    private MessageType messageType = MessageType.TEXT;

    // Message được edit hay không
    @Column(name = "is_edited")
    @Builder.Default
    private Boolean isEdited = false;

    // Message được pin hay không
    @Column(name = "is_pinned")
    @Builder.Default
    private Boolean isPinned = false;

    // Reply to message nào (để tạo thread)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reply_to_message_id")
    private Message replyToMessage;

    // File attachment (nếu có)
    @Column(name = "attachment_url")
    private String attachmentUrl;

    @Column(name = "attachment_type")
    private String attachmentType;

    @Column(name = "attachment_size")
    private Long attachmentSize;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (isEdited == null) {
            isEdited = true;
        }
    }

    // Enum cho loại message
    public enum MessageType {
        TEXT,           // Tin nhắn text thông thường
        IMAGE,          // Tin nhắn có hình ảnh
        FILE,           // Tin nhắn có file đính kèm
        SYSTEM,         // Tin nhắn hệ thống (user join/leave)
        EMBED,          // Tin nhắn embed (rich content)
        VOICE_MESSAGE,  // Tin nhắn voice
        STICKER         // Tin nhắn sticker
    }
}