package com.backoffice.core.service;

import com.backoffice.core.domain.User;
import com.backoffice.core.dto.UserProfileUpdateDto;
import com.backoffice.core.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuditService auditService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    public Page<User> findAllUsers(String search, String role, Boolean active, String position, Pageable pageable) {
        if (search != null && search.isBlank()) search = null;
        if (role != null && role.isBlank()) role = null;
        if (position != null && position.isBlank()) position = null;
        return userRepository.searchUsers(search, role, active, position, pageable);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    public User findById(java.util.UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }

    @Transactional
    public void updateProfile(String username, UserProfileUpdateDto dto) {
        User user = findByUsername(username);
        if(!user.isActive()) throw new RuntimeException("Conta desativada: operação bloqueada.");
        
        user.setName(dto.getName());
        user.setCpf(dto.getCpf());
        user.setRg(dto.getRg());
        user.setPhone(dto.getPhone());
        user.setPosition(dto.getPosition());
        user.setSalary(dto.getSalary());
        user.setEmail(dto.getEmail());
        
        if (dto.getNewPassword() != null && !dto.getNewPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
            auditService.logAction("PASSWORD_UPDATED", username, "User updated their own password");
        }
        
        user.setCompletedProfile(true);
        userRepository.save(user);
        auditService.logAction("PROFILE_UPDATED", username, "User updated their own profile details");
    }

    @Transactional
    public void updateUserAsAdmin(java.util.UUID id, UserProfileUpdateDto dto) {
        User user = findById(id);
        if(!user.isActive()) throw new RuntimeException("Ação Negada: O usuário está desativado.");
        
        user.setName(dto.getName());
        user.setCpf(dto.getCpf());
        user.setRg(dto.getRg());
        user.setPhone(dto.getPhone());
        user.setPosition(dto.getPosition());
        user.setSalary(dto.getSalary());
        user.setEmail(dto.getEmail());
        userRepository.save(user);
        auditService.logAction("PROFILE_UPDATED_BY_ADMIN", user.getUsername(), "Admin forced profile update for user " + id);
    }

    @Transactional
    public void deleteUser(java.util.UUID id) {
        User user = findById(id);
        if ("admin".equals(user.getUsername())) {
            throw new RuntimeException("The root admin user cannot be deactivated.");
        }
        user.setActive(false);
        userRepository.save(user);
        auditService.logAction("USER_DEACTIVATED", user.getUsername(), "User access revoked and account suspended.");
    }

    @Transactional
    public void reactivateUser(java.util.UUID id) {
        User user = findById(id);
        user.setActive(true);
        userRepository.save(user);
        auditService.logAction("USER_REACTIVATED", user.getUsername(), "User account successfully recovered and enabled.");
    }

    @Transactional
    public void createUser(String username, String rawPassword, com.backoffice.core.domain.RoleType role) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        User newUser = new User(username, passwordEncoder.encode(rawPassword), role);
        userRepository.save(newUser);
        auditService.logAction("USER_CREATED", username, "New user created with role " + role);
    }

    @Transactional
    public void resetPasswordToCpf(java.util.UUID id) {
        User user = findById(id);
        if(!user.isActive()) throw new RuntimeException("Ação Negada: O usuário está desativado.");
        if (user.getCpf() == null || user.getCpf().isBlank()) {
            throw new RuntimeException("Cannot reset password: user has no CPF.");
        }
        String pureCpf = user.getCpf().replaceAll("\\D", "");
        user.setPassword(passwordEncoder.encode(pureCpf));
        userRepository.save(user);
        auditService.logAction("PASSWORD_RESET_TO_CPF", user.getUsername(), "User password forcefully reset to their CPF by Admin");
    }
    
    @Transactional
    public void toggleUserRole(java.util.UUID id) {
        User user = findById(id);
        if(!user.isActive()) throw new RuntimeException("Ação Negada: O usuário está desativado.");
        if ("admin".equals(user.getUsername())) {
            throw new RuntimeException("The root admin user's role cannot be changed.");
        }
        
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        String currentUser = auth != null ? auth.getName() : "anonymousUser";

        if (user.getRole() == com.backoffice.core.domain.RoleType.ROLE_ADMIN && !"admin".equals(currentUser)) {
            throw new RuntimeException("Operação Restrita: Apenas o root 'admin' tem permissão para rebaixar outros administradores.");
        }

        if (user.getRole() == com.backoffice.core.domain.RoleType.ROLE_USER) {
            user.setRole(com.backoffice.core.domain.RoleType.ROLE_ADMIN);
            auditService.logAction("ROLE_PROMOTED", user.getUsername(), "User promoted to ADMIN");
        } else {
            user.setRole(com.backoffice.core.domain.RoleType.ROLE_USER);
            auditService.logAction("ROLE_DEMOTED", user.getUsername(), "User demoted to standard USER");
        }
        userRepository.save(user);
    }
}
