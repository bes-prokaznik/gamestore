package ru.gamestore.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.gamestore.service.PasswordResetService;

@Controller
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    @GetMapping("/forgot-password")
    public String forgotForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotSubmit(@RequestParam String email, RedirectAttributes ra) {
        passwordResetService.createResetLink(email);
        // Одна и та же страница при любом email — чтобы нельзя было узнать, зарегистрирован ли адрес
        ra.addFlashAttribute("message",
                "Если такой email зарегистрирован, ссылка для сброса пароля отправлена.");
        return "redirect:/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetSubmit(@RequestParam String token,
                              @RequestParam String password,
                              RedirectAttributes ra) {
        if (password == null || password.length() < 6) {
            ra.addFlashAttribute("error", "Пароль должен содержать минимум 6 символов.");
            return "redirect:/reset-password?token=" + token;
        }
        boolean ok = passwordResetService.resetPassword(token, password);
        if (ok) {
            ra.addFlashAttribute("message", "Пароль изменён. Войдите с новым паролем.");
            return "redirect:/login";
        }
        ra.addFlashAttribute("error",
                "Ссылка недействительна или устарела. Запросите сброс пароля заново.");
        return "redirect:/forgot-password";
    }
}
