package com.epam.rd.autocode.spring.project.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@Slf4j
public class ErrorPageController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object statusCode = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object errorMessage = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);

        if (statusCode != null) {
            int status = Integer.parseInt(statusCode.toString());
            if (status == HttpStatus.NOT_FOUND.value()) {
                log.warn("404 Not Found: {}", request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI));
                model.addAttribute("errorMessageKey", "error.page.notfound");
                model.addAttribute("statusCode", 404);
            } else if (status == HttpStatus.FORBIDDEN.value()) {
                log.warn("403 Forbidden: {}", request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI));
                model.addAttribute("errorMessageKey", "error.page.forbidden");
                model.addAttribute("statusCode", 403);
            } else if (status == HttpStatus.UNAUTHORIZED.value()) {
                model.addAttribute("errorMessageKey", "error.page.unauthorized");
                model.addAttribute("statusCode", 401);
            } else {
                log.error("HTTP Error {}: {}", status, errorMessage);
                model.addAttribute("rawErrorMessage", errorMessage != null ? errorMessage.toString() : "HTTP Error " + status);
                model.addAttribute("statusCode", status);
            }
        } else {
            model.addAttribute("errorMessageKey", "error.global.title");
        }

        return "error/error";
    }

    @GetMapping("/error/403")
    public String forbidden(Model model) {
        model.addAttribute("errorMessageKey", "error.page.forbidden");
        model.addAttribute("statusCode", 403);
        return "error/error";
    }
}
