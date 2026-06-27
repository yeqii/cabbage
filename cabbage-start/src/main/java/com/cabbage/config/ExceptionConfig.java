package com.cabbage.config;

import com.cabbage.service.LoginException;
import com.cabbage.service.request.Result;
import com.cabbage.service.request.ResultCode;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class ExceptionConfig {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return Result.error(ResultCode.PARAM_ERROR, message);
    }

    @ExceptionHandler(LoginException.class)
    public Result handleLoginException(Exception ex) {
        return Result.error(ResultCode.LOGIN, ExceptionUtils.getRootCauseMessage(ex));
    }
}
