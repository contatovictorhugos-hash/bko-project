package com.backoffice.core.controller;

import com.backoffice.core.domain.User;
import com.backoffice.core.security.UserDetailsImpl;
import com.backoffice.core.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String listUsers(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(required = false) String search,
                            @RequestParam(required = false) String role,
                            @RequestParam(required = false) String position,
                            @RequestParam(required = false) Boolean activeStatus,
                            Model model,
                            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        if (!userDetails.getUser().isCompletedProfile()) {
            return "redirect:/profile/setup";
        }

        boolean isAdmin = userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            activeStatus = true;
        }

        Page<User> usersPage = userService.findAllUsers(search, role, activeStatus, position, PageRequest.of(page, size, org.springframework.data.domain.Sort.by("username").ascending()));
        
        model.addAttribute("usersPage", usersPage);
        model.addAttribute("search", search);
        model.addAttribute("role", role);
        model.addAttribute("position", position);
        model.addAttribute("activeStatus", activeStatus);
        
        return "users-list";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable java.util.UUID id) {
        userService.deleteUser(id);
        return "redirect:/users";
    }

    @PostMapping("/reactivate/{id}")
    public String reactivateUser(@PathVariable java.util.UUID id) {
        userService.reactivateUser(id);
        return "redirect:/users";
    }

    @PostMapping("/create")
    public String createUser(@RequestParam String username, @RequestParam String password, @RequestParam String role, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        if (!password.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$")) {
            redirectAttributes.addFlashAttribute("error", "Senha muito fraca! Siga a política corporativa (8 chars, minúscula, maiúscula, número e especial).");
            return "redirect:/users";
        }
        try {
            userService.createUser(username, password, com.backoffice.core.domain.RoleType.valueOf(role));
            redirectAttributes.addFlashAttribute("success", "Usuário criado com sucesso!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao criar: " + e.getMessage());
        }
        return "redirect:/users";
    }

    @PostMapping("/role/{id}")
    public String toggleRole(@PathVariable java.util.UUID id) {
        userService.toggleUserRole(id);
        return "redirect:/users";
    }

    @PostMapping("/reset-password/{id}")
    public String resetPassword(@PathVariable java.util.UUID id) {
        userService.resetPasswordToCpf(id);
        return "redirect:/users";
    }
}
