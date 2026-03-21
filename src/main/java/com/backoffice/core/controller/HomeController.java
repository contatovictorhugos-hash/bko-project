package com.backoffice.core.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Redireciona a raiz "/" para a tela de usuários, o que engatilha as regras de segurança do Spring Security
    // para mandar o visitante não autenticado para "/login" automaticamente se necessário.
    @GetMapping("/")
    public String redirectToHome() {
        return "redirect:/users";
    }

    @GetMapping("/logout-success")
    public String logoutSuccess() {
        return "logout-success";
    }
}
