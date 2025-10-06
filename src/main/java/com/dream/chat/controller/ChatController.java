package com.dream.chat.controller;

import com.dream.chat.pojo.dto.ChatMessage;
import com.dream.chat.pojo.dto.MessageResponse;
import com.dream.chat.service.RateLimitService;
import com.dream.chat.service.UserStatusService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

@Controller
@Slf4j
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
        
        MDC.put("userId", senderId);
        log.debug("MESSAGE_ATTEMPT: from={} to={} type={} length={}", 
                senderId, recipient, chatMessage.getMessageType(), 
                chatMessage.getContent() != null ? chatMessage.getContent().length() : 0);
        
        // Check rate limit
        if (rateLimitService.isMessageRateLimited(senderId)) {
            log.warn("MESSAGE_RATE_LIMITED: userId={}", senderId);
            MessageResponse response = new MessageResponse(false, "Rate limit exceeded. Try again later.", messageId);
            messagingTemplate.convertAndSendToUser(senderId, "/queue/status", response);
            return;
        }
        
        if (userStatusService.isUserOnline(recipient)) {
            // Send message to recipient
            messagingTemplate.convertAndSendToUser(recipient, "/queue/messages", chatMessage);
            log.info("MESSAGE_DELIVERED: from={} to={} messageId={}", senderId, recipient, messageId);
            
            // Send success response to sender
            MessageResponse response = new MessageResponse(true, "Message delivered", messageId);
            messagingTemplate.convertAndSendToUser(senderId, "/queue/status", response);
        } else {
            log.info("MESSAGE_FAILED_OFFLINE: from={} to={} messageId={}", senderId, recipient, messageId);
            // Send failure response to sender
            MessageResponse response = new MessageResponse(false, "User is offline", messageId);
            messagingTemplate.convertAndSendToUser(senderId, "/queue/status", response);
        }
    }
}
