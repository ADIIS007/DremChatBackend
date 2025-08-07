package com.dream.chat.pojo.dto;

import com.dream.chat.pojo.enums.IdentifierType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OtpVerifyRequest {
    @Email
    @NotBlank
    private String userIdentifier;

    @NotBlank
    private IdentifierType identifierType;

    @NotBlank
    @Size(min=6,max=6)
    private int otp;
}
