package com.dream.chat.pojo.dto;

import com.dream.chat.pojo.enums.IdentifierType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OtpRequest {
    @NotBlank
    private String userIdentifier;

    @NotBlank
    private IdentifierType identifierType;
}
