package com.psicovirtual.auth.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdPwdRequest {
    @NotBlank
    private String token;
    @NotBlank
    @Size(min = 5, max = 100, message = "password should be between 5 - 100 characters")
    private String newPassword;
    @NotBlank
    @Size(min = 5, max = 100, message = "password should be between 5 - 100 characters")
    private String confirmedPassword;
}
