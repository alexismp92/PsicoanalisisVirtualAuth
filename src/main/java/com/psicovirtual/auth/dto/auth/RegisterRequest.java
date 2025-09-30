package com.psicovirtual.auth.dto.auth;

import com.psicovirtual.auth.utils.enums.RoleEnum;
import com.psicovirtual.auth.utils.enums.LanguageEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RegisterRequest {
    @NotBlank
    @Size(min = 5, max = 100, message = "username should be between 5 - 100 characters")
    private String username;
    @NotBlank
    @Size(min = 5, max = 100, message = "password should be between 5 - 100 characters")
    private String password;
    @NotBlank
    @Email(message = "email does not have correct format")
    private String email;
    private RoleEnum role;
    private LanguageEnum language;
}
