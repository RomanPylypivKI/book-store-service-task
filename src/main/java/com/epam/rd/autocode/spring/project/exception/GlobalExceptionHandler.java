package com.epam.rd.autocode.spring.project.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(AlreadyExistException.class)
    public String handleAlreadyExistException(AlreadyExistException exception, Model model){
        log.warn("Duplicate request: {}", exception.getMessage());
        model.addAttribute("errorMessageKey", exception.getMessage());
        return "error";
    }

    @ExceptionHandler(NotFoundException.class)
    public String handleNotFoundException(NotFoundException exception, Model model){
        log.warn("Not found: {}", exception.getMessage());
        model.addAttribute("errorMessageKey", exception.getMessage());
        return "error";
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public String handleInsufficientFundsException(InsufficientFundsException exception, Model model){
        log.warn("Insufficient Funds: {}", exception.getMessage());
        model.addAttribute("errorMessageKey", exception.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGlobalException(Exception exception, Model model){
        model.addAttribute("rawErrorMessage", exception.getMessage());
        return "error";
    }

}
