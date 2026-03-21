package com.backoffice.core.controller;

import com.backoffice.core.domain.User;
import com.backoffice.core.dto.UserProfileUpdateDto;
import com.backoffice.core.security.UserDetailsImpl;
import com.backoffice.core.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/setup")
    public String setupProfileForm(@AuthenticationPrincipal UserDetailsImpl userDetails, Model model) {
        if (userDetails.getUser().isCompletedProfile()) {
            return "redirect:/users";
        }
        model.addAttribute("profileDto", new UserProfileUpdateDto());
        return "profile-setup";
    }

    @PostMapping("/setup")
    public String submitSetupProfile(@Valid @ModelAttribute("profileDto") UserProfileUpdateDto profileDto,
                                     BindingResult result,
                                     @AuthenticationPrincipal UserDetailsImpl userDetails) {
        if (profileDto.getNewPassword() == null || profileDto.getNewPassword().isBlank()) {
            result.rejectValue("newPassword", "error.newPassword", "Nova senha é obrigatória.");
        }
        
        if (result.hasErrors()) {
            return "profile-setup";
        }
        
        userService.updateProfile(userDetails.getUsername(), profileDto);
        
        User updatedUser = userService.findByUsername(userDetails.getUsername());
        UserDetailsImpl updatedUserDetails = new UserDetailsImpl(updatedUser);
        Authentication newAuth = new UsernamePasswordAuthenticationToken(updatedUserDetails, updatedUserDetails.getPassword(), updatedUserDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(newAuth);

        return "redirect:/users";
    }

    @GetMapping("/edit")
    public String editOwnProfileForm(@AuthenticationPrincipal UserDetailsImpl userDetails, Model model) {
        if ("admin".equals(userDetails.getUsername())) {
            return "redirect:/users";
        }
        UserProfileUpdateDto dto = new UserProfileUpdateDto();
        User currentUser = userDetails.getUser();
        dto.setName(currentUser.getName());
        dto.setCpf(currentUser.getCpf());
        dto.setRg(currentUser.getRg());
        dto.setPhone(currentUser.getPhone());
        dto.setPosition(currentUser.getPosition());
        dto.setSalary(currentUser.getSalary());
        dto.setEmail(currentUser.getEmail());
        
        model.addAttribute("profileDto", dto);
        return "profile-edit";
    }

    @PostMapping("/edit")
    public String submitEditProfile(@Valid @ModelAttribute("profileDto") UserProfileUpdateDto profileDto,
                                     BindingResult result,
                                     @AuthenticationPrincipal UserDetailsImpl userDetails) {
        if ("admin".equals(userDetails.getUsername())) {
            return "redirect:/users";
        }
        if (result.hasErrors()) {
            return "profile-edit";
        }
        
        userService.updateProfile(userDetails.getUsername(), profileDto);
        
        User updatedUser = userService.findByUsername(userDetails.getUsername());
        UserDetailsImpl updatedUserDetails = new UserDetailsImpl(updatedUser);
        Authentication newAuth = new UsernamePasswordAuthenticationToken(updatedUserDetails, updatedUserDetails.getPassword(), updatedUserDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(newAuth);

        return "redirect:/users";
    }
}
