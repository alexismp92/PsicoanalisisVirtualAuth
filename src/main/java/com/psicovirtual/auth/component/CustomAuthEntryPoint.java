package com.psicovirtual.auth.component;

import com.psicovirtual.auth.dto.error.ErrorMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

import static com.psicovirtual.auth.utils.ConversionUtils.parseObjectToJson;

@Component
@Slf4j
public class CustomAuthEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        log.error("Error during authentication: " +  authException.getMessage());

        var authentication = SecurityContextHolder.getContext().getAuthentication();

        HttpStatus httpStatus;

        if (authentication != null && authentication.isAuthenticated()) {
            var authorities = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();
            log.error("Access denied for user: {} with roles: {}", authentication.getName(), authorities);
            httpStatus = HttpStatus.FORBIDDEN;
        } else {
            log.error("Unauthorized access attempt: no authenticated user found");
            httpStatus = HttpStatus.UNAUTHORIZED;
        }

        response.setStatus(httpStatus.value());
        response.setContentType(MediaType.APPLICATION_JSON.toString());

        var errorMessage = ErrorMessage.builder().httpCode(httpStatus).message(authException.getMessage()).time(LocalDateTime.now()).build();
        String json = parseObjectToJson(errorMessage);
        response.getWriter().write(json);
    }

}
