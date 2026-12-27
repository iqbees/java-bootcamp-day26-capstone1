package me.basem.ecommerce.Model;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Category {

    @NotEmpty(message = "ID should be not empty")
    private String id;

    @NotEmpty(message = "Name should be not empty")
    @Size(min = 4, message = "Name should be more than 3 characters long")
    private String name;
}