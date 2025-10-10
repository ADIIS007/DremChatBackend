package com.dream.chat.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String email;
    private String phoneNumber;
    private String Id;
    private boolean verified;
    
    public String getUserId() {
        return Id;
    }
}
