package com.psicovirtual.auth.dto.error;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class ErrorMessage {
    private HttpStatus httpCode;
    private String message;
    @JsonFormat(pattern = "dd/MMM/yyyy HH:mm:ss")
    private LocalDateTime time;
}
