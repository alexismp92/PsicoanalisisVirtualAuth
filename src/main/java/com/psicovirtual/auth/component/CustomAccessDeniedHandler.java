package com.psicovirtual.auth.component;

import com.psicovirtual.auth.dto.error.ErrorMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

import static com.psicovirtual.auth.utils.ConversionUtils.parseObjectToJson;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Component
@Slf4j
public class CustomAccessDeniedHandler implements AccessDeniedHandler {


    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException {
        log.error("Error during authorization: " +  accessDeniedException.getMessage());
        response.setStatus(UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON.toString());
        var errorMessage = ErrorMessage.builder().httpCode(HttpStatus.UNAUTHORIZED).message(accessDeniedException.getMessage()).time(LocalDateTime.now()).build();
        String json = parseObjectToJson(errorMessage);
        response.getWriter().write(json);
    }

}
