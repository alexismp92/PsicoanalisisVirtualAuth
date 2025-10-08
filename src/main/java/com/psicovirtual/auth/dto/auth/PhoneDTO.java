package com.psicovirtual.auth.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PhoneDTO {
    @PositiveOrZero
    private Long phoneId;
    @NotBlank
    @Size(min = 10, max = 10, message = "phone number should be 10 characters")
    private String phoneNumber;
    @NotNull
    private CountryDTO phoneCountry;
}
