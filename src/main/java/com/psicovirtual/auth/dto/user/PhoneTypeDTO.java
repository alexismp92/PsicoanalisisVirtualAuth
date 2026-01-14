package com.psicovirtual.auth.dto.user;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhoneTypeDTO {
    @PositiveOrZero
    private Long phoneTypeId;
    @NotEmpty
    private String phoneType;
}
