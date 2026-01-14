package com.psicovirtual.auth.controller;

import com.psicovirtual.auth.exception.UserException;
import com.psicovirtual.auth.dto.error.ErrorMessage;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

import static com.psicovirtual.auth.utils.Constants.FORBIDDEN_MSG;
import static com.psicovirtual.auth.utils.Constants.INVALID_LOGIN_MSG;

@RestControllerAdvice
@Slf4j
public class ControllerAdvice {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorMessage> generateErrorMessage(Exception ex){

        ErrorMessage error;
        HttpStatus httpStatus;
        log.error("Exception captured: " + ex.getLocalizedMessage());

        if(ex instanceof HttpMessageNotReadableException || ex instanceof UserException ||  ex instanceof MethodArgumentNotValidException){
            error = ErrorMessage.builder().httpCode(HttpStatus.BAD_REQUEST).message(ex.getMessage()).time(LocalDateTime.now()).build();
            httpStatus = HttpStatus.BAD_REQUEST;
        }else if(ex instanceof JwtException || ex instanceof BadCredentialsException){
            error = ErrorMessage.builder().httpCode(HttpStatus.UNAUTHORIZED).message(INVALID_LOGIN_MSG).time(LocalDateTime.now()).build();
            httpStatus = HttpStatus.UNAUTHORIZED;
        }else if (ex instanceof BadCredentialsException || ex instanceof UsernameNotFoundException || ex instanceof AuthorizationDeniedException){
            error = ErrorMessage.builder().httpCode(HttpStatus.FORBIDDEN).message(FORBIDDEN_MSG).time(LocalDateTime.now()).build();
            httpStatus = HttpStatus.FORBIDDEN;
        }else{
            error = ErrorMessage.builder().httpCode(HttpStatus.INTERNAL_SERVER_ERROR).message(ex.getMessage()).time(LocalDateTime.now()).build();
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return new ResponseEntity<>(error, httpStatus);
    }
}
