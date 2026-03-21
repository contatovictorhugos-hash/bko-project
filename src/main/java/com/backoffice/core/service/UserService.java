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

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<User> findAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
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
        user.setName(dto.getName());
        user.setCpf(dto.getCpf());
        user.setRg(dto.getRg());
        user.setPhone(dto.getPhone());
        user.setPosition(dto.getPosition());
        user.setSalary(dto.getSalary());
        user.setEmail(dto.getEmail());
        
        if (dto.getNewPassword() != null && !dto.getNewPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        }
        
        user.setCompletedProfile(true);
        userRepository.save(user);
    }

    @Transactional
    public void updateUserAsAdmin(java.util.UUID id, UserProfileUpdateDto dto) {
        User user = findById(id);
        user.setName(dto.getName());
        user.setCpf(dto.getCpf());
        user.setRg(dto.getRg());
        user.setPhone(dto.getPhone());
        user.setPosition(dto.getPosition());
        user.setSalary(dto.getSalary());
        user.setEmail(dto.getEmail());
        userRepository.save(user);
    }

    @Transactional
    public void deleteUser(java.util.UUID id) {
        User user = findById(id);
        if ("admin".equals(user.getUsername())) {
            throw new RuntimeException("The root admin user cannot be deleted.");
        }
        userRepository.deleteById(id);
    }

    @Transactional
    public void createUser(String username, String rawPassword, com.backoffice.core.domain.RoleType role) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        User newUser = new User(username, passwordEncoder.encode(rawPassword), role);
        userRepository.save(newUser);
    }

    @Transactional
    public void resetPasswordToCpf(java.util.UUID id) {
        User user = findById(id);
        if (user.getCpf() == null || user.getCpf().isBlank()) {
            throw new RuntimeException("Cannot reset password: user has no CPF.");
        }
        String pureCpf = user.getCpf().replaceAll("\\D", "");
        user.setPassword(passwordEncoder.encode(pureCpf));
        userRepository.save(user);
    }
    
    @Transactional
    public void toggleUserRole(java.util.UUID id) {
        User user = findById(id);
        if ("admin".equals(user.getUsername())) {
            throw new RuntimeException("The root admin user's role cannot be changed.");
        }
        if (user.getRole() == com.backoffice.core.domain.RoleType.ROLE_USER) {
            user.setRole(com.backoffice.core.domain.RoleType.ROLE_ADMIN);
        } else {
            user.setRole(com.backoffice.core.domain.RoleType.ROLE_USER);
        }
        userRepository.save(user);
    }
}
