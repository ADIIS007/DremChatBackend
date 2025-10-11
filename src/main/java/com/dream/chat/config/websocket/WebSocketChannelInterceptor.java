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
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketChannelInterceptor implements ChannelInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketChannelInterceptor.class);
    private final Map<String, String> sessionUserMap = new ConcurrentHashMap<>();

    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private com.dream.chat.service.UserStatusService userStatusService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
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
                        
                        accessor.setSessionAttributes(Map.of(
                                "email", email,
                                "phoneNumber", phoneNumber,
                                "userId", userId
                        ));
                        
                        sessionUserMap.put(accessor.getSessionId(), userId);
                        userStatusService.setUserOnline(userId);
                        logger.info("WebSocket authenticated for user: {}", userId);
                        return message;
                    }
                } catch (Exception e) {
                    logger.warn("JWT validation failed: {}", e.getMessage());
                }
            }
            
            logger.warn("WebSocket connection rejected: Invalid or missing authentication");
            throw new IllegalArgumentException("Authentication required");
        } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            String userId = sessionUserMap.get(accessor.getSessionId());
            String destination = accessor.getDestination();
            logger.info("SUBSCRIPTION: userId={} destination={} sessionId={}", 
                    userId != null ? userId : "unknown", destination, accessor.getSessionId());
        } else if (StompCommand.DISCONNECT.equals(accessor.getCommand())) {
            String token = accessor.getFirstNativeHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                try {
                    if (jwtService.isTokenValid(token)) {
                        String userId = sessionUserMap.remove(accessor.getSessionId());
                        if (userId != null) {
                            userStatusService.setUserOffline(userId);
                            logger.info("User Disconnected: {}", userId);
                        }
                    }
                } catch (Exception e) {
                    logger.warn("Invalid token during disconnect: {}", e.getMessage());
                }
            }
            logger.debug("Removed session: {}", accessor.getSessionId());
        } else {
            // Always ensure user is set for all non-CONNECT/DISCONNECT commands
            String userId = sessionUserMap.get(accessor.getSessionId());
            if (userId != null) {
                StompPrincipal principal = new StompPrincipal(userId);
                accessor.setUser(principal);
                
                // Set session attributes for the controller to access
                if (accessor.getSessionAttributes() == null || !accessor.getSessionAttributes().containsKey("userId")) {
                    accessor.getSessionAttributes().put("userId", userId);
                }
                
                logger.debug("Set user for {}: {}", accessor.getCommand(), userId);
            } else {
                logger.warn("No user found for session: {} command: {}", accessor.getSessionId(), accessor.getCommand());
            }
        }
        return message;
    }
}
