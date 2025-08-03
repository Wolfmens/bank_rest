package com.example.bankcards.exception;

import com.example.bankcards.dto.ExceptionMessage;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class BaseExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ExceptionMessage<?> handleAuthenticationException(AuthenticationException e) {
        return new ExceptionMessage<>(e.getLocalizedMessage(), null);
    }

    @ExceptionHandler(EncododeCardNumberException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionMessage<?> handleEncododeCardNumberException(EncododeCardNumberException e) {
        return new ExceptionMessage<>(e.getLocalizedMessage(), null);
    }

    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ExceptionMessage<?> handleEncododeCardNumberException(ForbiddenException e) {
        return new ExceptionMessage<>(e.getLocalizedMessage(), null);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionMessage<?> handleEncododeCardNumberException(UsernameNotFoundException e) {
        return new ExceptionMessage<>(e.getLocalizedMessage(),null);
    }

    @ExceptionHandler(EntityExistException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionMessage<?> handleEncododeCardNumberException(EntityExistException e) {
        return new ExceptionMessage<>(e.getLocalizedMessage(),e.getObj());
    }






}
