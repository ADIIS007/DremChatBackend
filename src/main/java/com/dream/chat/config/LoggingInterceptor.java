package com.dream.chat.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.UUID;

@Component
@Slf4j
public class LoggingInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("requestId", requestId);
        
        log.info("REQUEST: {} {} from IP: {} UserAgent: {}", 
                request.getMethod(), 
                request.getRequestURI(), 
                getClientIP(request),
                request.getHeader("User-Agent"));
        
        request.setAttribute("startTime", System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        long startTime = (Long) request.getAttribute("startTime");
        long duration = System.currentTimeMillis() - startTime;
        
        log.info("RESPONSE: {} {} - Status: {} Duration: {}ms", 
                request.getMethod(), 
                request.getRequestURI(), 
                response.getStatus(),
                duration);
        
        if (ex != null) {
            log.error("REQUEST_ERROR: {} {} - Error: {}", 
                    request.getMethod(), 
                    request.getRequestURI(), 
                    ex.getMessage());
        }
        
        MDC.clear();
    }

    private String getClientIP(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}