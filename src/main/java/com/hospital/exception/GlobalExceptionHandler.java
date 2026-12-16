package com.hospital.exception;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(java.util.NoSuchElementException.class)
    public String notFound(Exception e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/404";
    }

    @ExceptionHandler(Exception.class)
    public String error(Exception e, Model model) {
        log.error("Erreur non gérée", e);
        model.addAttribute("message", "Une erreur est survenue. Vérifiez les données et les relations existantes.");
        return "error/500";
    }
}
