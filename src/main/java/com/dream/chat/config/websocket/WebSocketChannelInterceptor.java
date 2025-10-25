package com.dream.chat.config.websocket;

import com.dream.chat.service.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketChannelInterceptor implements ChannelInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketChannelInterceptor.class);
    // private final Map<String, String> sessionUserMap = new ConcurrentHashMap<>();

    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private com.dream.chat.service.UserStatusService userStatusService;

    @Override
    public void afterSendCompletion(Message<?> message, MessageChannel channel, boolean sent, Exception ex) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (StompCommand.DISCONNECT.equals(accessor.getCommand()) || ex != null) {
            String userId = (String) accessor.getSessionAttributes().get("userId");
            if (userId != null) {
                userStatusService.setUserOffline(userId);
                logger.info("User cleaned up: {}", userId);
            }
        }
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        logger.debug("Processing command: {}, User: {}, SessionId: {}", 
                accessor.getCommand(), 
                accessor.getUser() != null ? accessor.getUser().getName() : "null",
                accessor.getSessionId());

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String token = accessor.getFirstNativeHeader("Authorization");
            
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                try {
                    if (jwtService.isTokenValid(token)) {
                        String email = jwtService.extractEmail(token);
                        String phoneNumber = jwtService.extractPhoneNumber(token);
                        String userId = jwtService.extractId(token);

                        StompPrincipal principal = new StompPrincipal(userId);
                        accessor.setUser(principal);
                        
                        // Store user info in session attributes
                        accessor.getSessionAttributes().put("userId", userId);
                        accessor.getSessionAttributes().put("email", email);
                        accessor.getSessionAttributes().put("phoneNumber", phoneNumber);
                        accessor.getSessionAttributes().put("principal", principal);
                        
                        // REMOVED: sessionUserMap.put(accessor.getSessionId(), userId);
                        userStatusService.setUserOnline(userId, accessor.getSessionId());
                        logger.info("WebSocket authenticated for user: {} with Principal: {}", userId, principal.getName());
                        return message;
                    }
                } catch (Exception e) {
                    logger.warn("JWT validation failed: {}", e.getMessage());
                }
            }
            
            logger.warn("WebSocket connection rejected: Invalid or missing authentication");
            throw new IllegalArgumentException("Authentication required");
        }
        else if (StompCommand.DISCONNECT.equals(accessor.getCommand())) {

            String token = accessor.getFirstNativeHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                try {
                    String userId = jwtService.extractId(token);
                    userStatusService.setUserOffline(userId);
                    logger.info("User Disconnected: {}", userId);
                } catch (Exception e) {
                    logger.warn("Failed to extract userId during disconnect: {}", e.getMessage());
                }
            }
            logger.debug("Removed session: {}", accessor.getSessionId());
        }
        return message;
    }
}
