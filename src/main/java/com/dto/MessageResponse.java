package com.dto;

import com.entity.Message;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponse {
    private Long id;
    private String content;
    private Long channelId;
    private String channelName;
    private Long senderId;
    private String senderName;
    private String senderEmail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Message.MessageType messageType;
    private Boolean isEdited;
    private Boolean isPinned;
    private Long replyToMessageId;
    private String attachmentUrl;
    private String attachmentType;
    private Long attachmentSize;
    
    // Thông tin reply message (nếu có)
    private MessageResponse replyToMessage;
}

