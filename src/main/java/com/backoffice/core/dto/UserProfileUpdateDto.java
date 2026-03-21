package com.backoffice.core.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserProfileUpdateDto {
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotBlank(message = "CPF is required")
    @Pattern(regexp = "^\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}$", message = "Formato de CPF inválido. Use XXX.XXX.XXX-XX")
    private String cpf;

    @NotBlank(message = "RG is required")
    @Size(min = 12, max = 12, message = "RG must be exactly in the format 00.000.000-0")
    private String rg;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^\\(\\d{2}\\)\\s9?\\d{4}-\\d{4}$", message = "Formato de telefone inválido. Use (XX) 9XXXX-XXXX")
    private String phone;
    
    @NotBlank(message = "Position is required")
    private String position;
    
    @NotBlank(message = "Salary is required")
    @Pattern(regexp = "^R\\$\\s([1-9]\\d{0,2}(\\.\\d{3})*|0),\\d{2}$", message = "Formato de salário inválido. Use R$ X.XXX,XX")
    private String salary;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    // Used only during first-time setup or password change
    @Pattern(regexp = "^$|^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$", message = "A senha deve ter no mínimo 8 caracteres, com ao menos uma maiúscula, uma minúscula, um número e um caractere especial.")
    private String newPassword;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getRg() { return rg; }
    public void setRg(String rg) { this.rg = rg; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    
    public String getSalary() { return salary; }
    public void setSalary(String salary) { this.salary = salary; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
