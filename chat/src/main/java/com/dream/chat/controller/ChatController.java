package com.dream.chat.controller;

import com.dream.chat.pojo.dto.ChatMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {

    @Autowired
    private SimpMessageSendingOperations messagingTemplate;

    @MessageMapping("/chat.sendMessage")
    public void sendPrivateMessage(@Payload ChatMessage chatMessage) {
        String recipient = chatMessage.getRecipient();
        messagingTemplate.convertAndSendToUser(recipient, "/queue/messages", chatMessage);
    }
}
