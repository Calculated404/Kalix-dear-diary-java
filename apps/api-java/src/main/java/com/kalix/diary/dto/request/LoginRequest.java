package com.kalix.diary.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequest {
    @Email
    private String email;

    private String password;

    @Size(min = 6, max = 6)
    private String loginCode;
}
