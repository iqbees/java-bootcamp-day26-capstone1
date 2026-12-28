package me.basem.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import me.basem.ecommerce.Api.ApiResponse;
import me.basem.ecommerce.Model.User;
import me.basem.ecommerce.Service.ProductService;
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
    private final ProductService productService;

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

    @PutMapping("/apply-discount/{adminId}/{categoryId}/{percent}")
    public ResponseEntity<ApiResponse> applyDiscount(@PathVariable String adminId, @PathVariable String categoryId, @PathVariable int percent) {
        int status = userService.applyDiscount(adminId, categoryId, percent);

        if (status == -1) {
            return ResponseEntity.status(400).body(new ApiResponse("Percent must be between 0 and 90"));
        }

        if (status == -2) {
            return ResponseEntity.status(400).body(new ApiResponse("User not found"));
        }

        if (status == -3) {
            return ResponseEntity.status(400).body(new ApiResponse("Only admins can apply discounts"));
        }

        if (status == -4) {
            return ResponseEntity.status(400).body(new ApiResponse("Category not found"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Discount applied successfully"));
    }

    @PutMapping("/cart/{userId}/{productId}/{merchantId}/{quantity}")
    public ResponseEntity<ApiResponse> setCartItem(@PathVariable String userId, @PathVariable String productId, @PathVariable String merchantId, @PathVariable int quantity) {
        int status = userService.setCartItem(userId, productId, merchantId, quantity);

        if (status == -1) {
            return ResponseEntity.status(400).body(new ApiResponse("Quantity must be zero or more"));
        }

        if (status == -2) {
            return ResponseEntity.status(400).body(new ApiResponse("User not found"));
        }

        if (status == -3) {
            return ResponseEntity.status(400).body(new ApiResponse("Merchant does not sell this product"));
        }

        if (status == -4) {
            return ResponseEntity.status(400).body(new ApiResponse("Not enough stock"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Cart updated successfully, total: " + userService.getCartTotal(userId)));
    }

    @PostMapping("/checkout/{userId}")
    public ResponseEntity<ApiResponse> checkout(@PathVariable String userId) {
        int status = userService.checkout(userId);

        if (status == -1) {
            return ResponseEntity.status(400).body(new ApiResponse("User not found"));
        }

        if (status == -2) {
            return ResponseEntity.status(400).body(new ApiResponse("Cart is empty"));
        }

        if (status == -3) {
            return ResponseEntity.status(400).body(new ApiResponse("An unavailable product was removed from your cart, try again"));
        }

        if (status == -4) {
            return ResponseEntity.status(400).body(new ApiResponse("Not enough stock for a product in your cart"));
        }

        if (status == -5) {
            return ResponseEntity.status(400).body(new ApiResponse("Insufficient balance"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Checkout completed successfully, balance: " + userService.getUserById(userId).getBalance()));
    }

    @PostMapping("/rate-product/{userId}/{productId}/{stars}")
    public ResponseEntity<ApiResponse> rateProduct(@PathVariable String userId, @PathVariable String productId, @PathVariable int stars) {
        int status = userService.rateProduct(userId, productId, stars);

        if (status == -1) {
            return ResponseEntity.status(400).body(new ApiResponse("Stars must be between 1 and 5"));
        }

        if (status == -2) {
            return ResponseEntity.status(400).body(new ApiResponse("User not found"));
        }

        if (status == -3) {
            return ResponseEntity.status(400).body(new ApiResponse("Product not found"));
        }

        if (status == -4) {
            return ResponseEntity.status(400).body(new ApiResponse("Only customers who bought this product can rate it"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Product rated successfully, average: " + productService.getAverageRating(productId)));
    }

    @PutMapping("/return-product/{userId}/{productId}/{merchantId}")
    public ResponseEntity<ApiResponse> returnProduct(@PathVariable String userId, @PathVariable String productId, @PathVariable String merchantId) {
        int status = userService.returnProduct(userId, productId, merchantId);

        if (status == -1) {
            return ResponseEntity.status(400).body(new ApiResponse("User not found"));
        }

        if (status == -2) {
            return ResponseEntity.status(400).body(new ApiResponse("Product not found"));
        }

        if (status == -3) {
            return ResponseEntity.status(400).body(new ApiResponse("No purchase found to return"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Product returned successfully, balance: " + userService.getUserById(userId).getBalance()));
    }
}
