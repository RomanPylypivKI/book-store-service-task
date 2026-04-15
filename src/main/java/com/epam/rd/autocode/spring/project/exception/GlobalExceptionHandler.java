package com.epam.rd.autocode.spring.project.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(AlreadyExistException.class)
    public String handleAlreadyExistException(AlreadyExistException exception, Model model) {
        log.warn("Duplicate request: {}", exception.getMessage());
        model.addAttribute("errorMessageKey", exception.getMessage());
        return "error/error";
    }

    @ExceptionHandler(NotFoundException.class)
    public String handleNotFoundException(NotFoundException exception, Model model) {
        log.warn("Not found: {}", exception.getMessage());
        model.addAttribute("errorMessageKey", exception.getMessage());
        return "error/error";
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public String handleInsufficientFundsException(InsufficientFundsException exception, Model model) {
        log.warn("Insufficient funds: {}", exception.getMessage());
        model.addAttribute("errorMessageKey", exception.getMessage());
        return "error/error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGlobalException(Exception exception, Model model) {
        log.error("Unexpected error: {}", exception.getMessage(), exception);
        model.addAttribute("rawErrorMessage", exception.getMessage());
        return "error/error";
    }

}
