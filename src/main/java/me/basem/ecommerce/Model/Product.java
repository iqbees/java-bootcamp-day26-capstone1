package me.basem.ecommerce.Model;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Product {

    @NotEmpty(message = "ID should be not empty")
    private String id;

    @NotEmpty(message = "Name should be not empty")
    @Size(min = 4, message = "Name should be more than 3 characters long")
    private String name;

    @NotNull(message = "Price should be not null")
    @Positive
    private Double price;

    @NotEmpty(message = "Category ID should be not empty")
    private String categoryId;
}