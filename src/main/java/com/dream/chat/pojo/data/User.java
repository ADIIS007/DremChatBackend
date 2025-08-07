package com.dream.chat.pojo.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {
    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    @Indexed(unique = true)
    private String phoneNumber;
    private boolean verified;
    private boolean premium;
    private boolean sendEmailNotification;
    private boolean sendSmsNotification;
    private boolean storeMessages;

    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
}
