package com.psicovirtual.auth.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.psicovirtual.auth.utils.enums.LanguageEnum;
import com.psicovirtual.auth.utils.enums.RoleEnum;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Set;

@Data
@Builder
public class UserRegistrationDTO {
    @PositiveOrZero
    private long userId;
    @NotBlank
    @Size(min = 5, max = 100, message = "username should be between 5 - 100 characters")
    private String username;
    @NotBlank
    @Size(min = 5, max = 100, message = "password should be between 5 - 100 characters")
    private String password;
    @NotBlank
    @JsonProperty("email")
    @Email(message = "email does not have correct format")
    private String email;
    private RoleEnum role;
    private LanguageEnum language;
    @NotBlank
    @Size(min = 2, max = 50, message = "name should be between 2 - 50 characters")
    private String name;
    private String middleName;
    @NotBlank
    @Size(min = 2, max = 50, message = "lastname should be between 2 - 50 characters")
    private String lastname;
    private String secondLastname;
    @DateTimeFormat(pattern = "DD-MM-YYYY")
    private LocalDate dob;
    private String country;
    private Set<PhoneRegDTO> phones;
    private Set<String> documents;
    private Set<EducationRegDTO> educations;
}
