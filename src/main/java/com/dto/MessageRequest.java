package com.dto;

import com.entity.Message;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageRequest {
    private String content;
    private Long channelId;
    private Long replyToMessageId;
    private Message.MessageType messageType;
    private String attachmentUrl;
    private String attachmentType;
    private Long attachmentSize;
}

