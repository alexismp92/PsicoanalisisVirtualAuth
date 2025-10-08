package com.psicovirtual.auth.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CountryDTO {
    @PositiveOrZero
    private long countryId;
    @NotBlank
    private String countryName;
    @NotBlank
    @Size(min = 2, max = 2, message = "iso2 should be 2 characters")
    private String iso2;
    private String iso3;
    @NotBlank
    @Size(min = 1, max = 3, message = "numeric code should be between 1 - 3 characters")
    private String numericCode;
    @NotBlank
    @Size(min = 1, max = 10, message = "phone code should be between 1 - 10 characters")
    private String phoneCode;
    private String currency;
    private String emoji;
}
