package me.basem.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import me.basem.ecommerce.Api.ApiResponse;
import me.basem.ecommerce.Model.Merchant;
import me.basem.ecommerce.Service.MerchantService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/merchant")
@AllArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;

    @GetMapping("/get")
    public ResponseEntity<List<Merchant>> getAllMerchants() {
        return ResponseEntity.status(200).body(merchantService.getAllMerchants());
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addMerchant(@RequestBody @Valid Merchant merchant, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        merchantService.addMerchant(merchant);
        return ResponseEntity.status(200).body(new ApiResponse("Merchant added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse> updateMerchant(@PathVariable String id, @RequestBody @Valid Merchant merchant, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        boolean isUpdated = merchantService.updateMerchant(id, merchant);

        if (isUpdated) {
            return ResponseEntity.status(200).body(new ApiResponse("Merchant updated successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Merchant not found with that ID"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse> deleteMerchant(@PathVariable String id) {
        boolean isDeleted = merchantService.deleteMerchant(id);

        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("Merchant deleted successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Merchant not found with that ID"));
    }

    @PostMapping("restock-product/{productId}/{merchantId}/{amount}")
    public ResponseEntity<ApiResponse> restockProduct(@PathVariable String productId, @PathVariable String merchantId, @PathVariable int amount) {
        int status = merchantService.restockProduct(productId, merchantId, amount);

        if (status == -1) {
            return ResponseEntity.status(400).body(new ApiResponse("Amount must be a positive number"));
        }

        if (status == -2) {
            return ResponseEntity.status(400).body(new ApiResponse("Product not found"));
        }

        if (status == -3) {
            return ResponseEntity.status(400).body(new ApiResponse("Merchant not found"));
        }

        if (status == -4) {
            return ResponseEntity.status(400).body(new ApiResponse("Merchant does not sell this product"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Product restocked successfully"));
    }
}