package ru.gamestore.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Единый перехватчик бизнес-ошибок: вместо «белой» страницы ошибки —
 * возврат на страницу, откуда пришёл запрос, с плашкой-сообщением.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleBusinessError(IllegalArgumentException e,
                                      HttpServletRequest request,
                                      RedirectAttributes ra) {
        log.warn("Бизнес-ошибка на {}: {}", request.getRequestURI(), e.getMessage());
        ra.addFlashAttribute("error", e.getMessage());
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/cart");
    }
}
