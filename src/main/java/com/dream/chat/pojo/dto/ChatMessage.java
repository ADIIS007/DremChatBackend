package com.dream.chat.pojo.dto;

import com.dream.chat.pojo.enums.MessageType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessage {
    private String sender;
    private String recipient;
    private String content;
    private String timestamp;
    private String messageId;
    private String parentMessageId;
    private MessageType messageType;
}
