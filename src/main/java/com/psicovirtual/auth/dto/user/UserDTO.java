package com.psicovirtual.auth.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.psicovirtual.auth.entities.Language;
import com.psicovirtual.auth.entities.UserStatus;
import com.psicovirtual.auth.utils.enums.LanguageEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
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
    private Set<RoleDTO> roles;
    private UserStatusDTO status;
    private LanguageDTO language;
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
    @DateTimeFormat(pattern = "DD-MM-YYYY HH:MM:SS")
    private LocalDateTime registrationDate;
    @DateTimeFormat(pattern = "DD-MM-YYYY HH:MM:SS")
    private LocalDateTime updatedDate;
    private CountryDTO country;
    private Set<PhoneDTO> phones;
    private Set<DocumentDTO> documents;
    private Set<EducationDTO> educations;
}
