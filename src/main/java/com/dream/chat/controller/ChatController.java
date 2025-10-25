package com.dream.chat.controller;

import com.dream.chat.pojo.dto.ChatMessage;
import com.dream.chat.pojo.dto.MessageResponse;
import com.dream.chat.pojo.enums.MessageType;
import com.dream.chat.service.RateLimitService;
import com.dream.chat.service.UserStatusService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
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
    public void sendPrivateMessage(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        log.info("Received message: {}", chatMessage);
        String senderId = (String) headerAccessor.getSessionAttributes().get("userId");
        if (senderId == null) {
            log.warn("MESSAGE_REJECTED: No authenticated user in session");
            return;
        }
        String recipientId = chatMessage.getRecipient();
        String messageId = UUID.randomUUID().toString();
        
        MDC.put("userId", senderId);
        log.debug("MESSAGE_ATTEMPT: from={} to={} type={} length={}", 
                senderId, recipientId, chatMessage.getMessageType(), 
                chatMessage.getContent() != null ? chatMessage.getContent().length() : 0);
        
        // Check rate limit
        if (rateLimitService.isMessageRateLimited(senderId)) {
            log.warn("MESSAGE_RATE_LIMITED: userId={}", senderId);
            MessageResponse response = new MessageResponse(false, "Rate limit exceeded. Try again later.", messageId);
            messagingTemplate.convertAndSendToUser(senderId, "/queue/status", response);
            return;
        }
        
        chatMessage.setSender(senderId);

//        if (userStatusService.isUserOnline(recipientId)) {
//            log.debug("Sending message to user: {} at destination: /topic/user/{}", recipientId, recipientId);
//            messagingTemplate.convertAndSend("/topic/user/" + recipientId, chatMessage);
//            log.info("MESSAGE_DELIVERED: from={} to={} messageId={}", senderId, recipientId, messageId);
//
//            MessageResponse response = new MessageResponse(true, "Message delivered", messageId);
//            messagingTemplate.convertAndSend("/topic/user/" + senderId + "/status", response);
//        }

        if(chatMessage.getMessageType() == MessageType.CHAT) {
            if (userStatusService.isUserOnline(recipientId)) {
                log.debug("Sending message to user: {} at destination: /queue/messages", recipientId);
                messagingTemplate.convertAndSendToUser(recipientId, "/queue/messages", chatMessage);
                log.info("MESSAGE_DELIVERED: from={} to={} messageId={}", senderId, recipientId, messageId);

                MessageResponse response = new MessageResponse(true, "Message delivered", messageId);
                messagingTemplate.convertAndSendToUser(senderId, "/queue/status", response);
            } else {
                log.info("MESSAGE_FAILED_OFFLINE: from={} to={} messageId={}", senderId, recipientId, messageId);
                MessageResponse response = new MessageResponse(false, "User is offline", messageId);
                messagingTemplate.convertAndSendToUser(senderId, "/queue/status", response);
            }
        } else if(chatMessage.getMessageType() == MessageType.ACKNOWLEDGEMENT) {
            if (userStatusService.isUserOnline(recipientId)) {
                messagingTemplate.convertAndSendToUser(recipientId, "/queue/acknowledgements", chatMessage);
                log.info("ACKNOWLEDGEMENT_SENT: from={} to={}", senderId, recipientId);
            }
        } else {
            log.warn("MESSAGE_REJECTED: Invalid message type: {}", chatMessage.getMessageType());
            MessageResponse response = new MessageResponse(false, "Invalid message type", messageId);
            messagingTemplate.convertAndSendToUser(senderId, "/queue/status", response);
        }
    }
}