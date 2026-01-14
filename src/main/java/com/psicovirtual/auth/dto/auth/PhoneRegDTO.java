package com.psicovirtual.auth.dto.auth;

import com.psicovirtual.auth.dto.user.CountryDTO;
import com.psicovirtual.auth.dto.user.PhoneTypeDTO;
import com.psicovirtual.auth.utils.enums.PhoneTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PhoneRegDTO {
    @PositiveOrZero
    private long phoneId;
    @NotBlank
    private PhoneTypeEnum phoneType;
    @NotBlank
    @Size(min = 10, max = 10, message = "phone number should be 10 characters")
    private String country;
    @NotBlank
    @Size(min = 10, max = 10, message = "phone number should be 10 characters")
    private String phoneNumber;
}
