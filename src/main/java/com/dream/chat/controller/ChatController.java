package com.dream.chat.controller;

import com.dream.chat.pojo.dto.ChatMessage;
import com.dream.chat.pojo.dto.MessageResponse;
import com.dream.chat.service.RateLimitService;
import com.dream.chat.service.UserStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

@Controller
public class ChatController {

    @Autowired
    private SimpMessageSendingOperations messagingTemplate;

    @Autowired
    private UserStatusService userStatusService;

    @Autowired
    private RateLimitService rateLimitService;

    @MessageMapping("/chat.sendMessage")
    public void sendPrivateMessage(@Payload ChatMessage chatMessage, Principal principal) {
        String senderId = principal.getName();
        String recipient = chatMessage.getRecipient();
        String messageId = UUID.randomUUID().toString();
        
        // Check rate limit
        if (rateLimitService.isMessageRateLimited(senderId)) {
            MessageResponse response = new MessageResponse(false, "Rate limit exceeded. Try again later.", messageId);
            messagingTemplate.convertAndSendToUser(senderId, "/queue/status", response);
            return;
        }
        
        if (userStatusService.isUserOnline(recipient)) {
            // Send message to recipient
            messagingTemplate.convertAndSendToUser(recipient, "/queue/messages", chatMessage);
            
            // Send success response to sender
            MessageResponse response = new MessageResponse(true, "Message delivered", messageId);
            messagingTemplate.convertAndSendToUser(senderId, "/queue/status", response);
        } else {
            // Send failure response to sender
            MessageResponse response = new MessageResponse(false, "User is offline", messageId);
            messagingTemplate.convertAndSendToUser(senderId, "/queue/status", response);
        }
    }
}
