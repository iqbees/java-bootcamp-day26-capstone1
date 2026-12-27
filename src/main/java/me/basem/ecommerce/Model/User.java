package me.basem.ecommerce.Model;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class User {

    @NotEmpty(message = "ID should be not empty")
    private String id;

    @NotEmpty(message = "Username should be not empty")
    private String username;

    @NotEmpty(message = "Password should be not empty")
    @Size(min = 7, message = "Password should be more than 6 characters long")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "Password must consists of characters and digits only")
    private String password;

    @NotEmpty(message = "Email should be not empty")
    @Email
    private String email;

    @NotEmpty(message = "Role should be not empty")
    @Pattern(regexp = "^(Customer|Admin)$", message = "Role must be either 'Customer' or 'Admin'")
    private String role;

    @NotNull(message = "Balance should be not null")
    @Positive
    private Double balance;
}