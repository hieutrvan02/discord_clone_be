package com.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage {
    private String type; // MESSAGE_SENT, MESSAGE_UPDATED, MESSAGE_DELETED, USER_TYPING, USER_STOPPED_TYPING
    private MessageResponse message;
    private Long channelId;
    private Long userId;
    private String userName;
    private String content;
    private Long timestamp;
}

