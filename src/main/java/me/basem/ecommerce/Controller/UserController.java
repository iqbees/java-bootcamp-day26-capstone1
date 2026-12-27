package me.basem.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import me.basem.ecommerce.Api.ApiResponse;
import me.basem.ecommerce.Model.User;
import me.basem.ecommerce.Service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user")
@AllArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/get")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.status(200).body(userService.getAllUsers());
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addUser(@RequestBody @Valid User user, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        userService.addUser(user);
        return ResponseEntity.status(200).body(new ApiResponse("User added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse> updateUser(@PathVariable String id, @RequestBody @Valid User user, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        boolean isUpdated = userService.updateUser(id, user);

        if (isUpdated) {
            return ResponseEntity.status(200).body(new ApiResponse("User updated successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("User not found with that ID"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable String id) {
        boolean isDeleted = userService.deleteUser(id);

        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("User deleted successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("User not found with that ID"));
    }

    @PostMapping("/buy-product/{userId}/{productId}/{merchantId}")
    public ResponseEntity<ApiResponse> buyProduct(@PathVariable String userId, @PathVariable String productId, @PathVariable String merchantId) {
        int status = userService.buyProduct(userId, productId, merchantId);

        if (status == -1) {
            return ResponseEntity.status(400).body(new ApiResponse("User not found"));
        }

        if (status == -2) {
            return ResponseEntity.status(400).body(new ApiResponse("Product not found"));
        }

        if (status == -3) {
            return ResponseEntity.status(400).body(new ApiResponse("Merchant not found"));
        }

        if (status == -4) {
            return ResponseEntity.status(400).body(new ApiResponse("Out of stock"));
        }

        if (status == -5) {
            return ResponseEntity.status(400).body(new ApiResponse("Insufficient balance"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Product bought successfully"));
    }
}