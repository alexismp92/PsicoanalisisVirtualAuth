package com.psicovirtual.auth.dto.auth;

import com.psicovirtual.auth.dto.user.DegreeDTO;
import com.psicovirtual.auth.utils.enums.DegreeEnum;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EducationRegDTO {
    @PositiveOrZero
    private Long educationId;
    @Size(max = 100, message = "Field of study must not exceed 100 characters")
    private String fieldOfStudy;
    private DegreeEnum degree;
}
