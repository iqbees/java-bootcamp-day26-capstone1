package me.basem.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import me.basem.ecommerce.Api.ApiResponse;
import me.basem.ecommerce.Model.MerchantStock;
import me.basem.ecommerce.Service.MerchantStockService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/merchant-stock")
@AllArgsConstructor
public class MerchantStockController {

    private final MerchantStockService merchantStockService;

    @GetMapping("/get")
    public ResponseEntity<List<MerchantStock>> getAllMerchantStocks() {
        return ResponseEntity.status(200).body(merchantStockService.getAllMerchantStocks());
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addMerchantStock(@RequestBody @Valid MerchantStock merchantStock, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        boolean isAdded = merchantStockService.addMerchantStock(merchantStock);

        if (isAdded) {
            return ResponseEntity.status(200).body(new ApiResponse("Merchant stock added successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Stock should be more than 10 at the start"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse> updateMerchantStock(@PathVariable String id, @RequestBody @Valid MerchantStock merchantStock, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        boolean isUpdated = merchantStockService.updateMerchantStock(id, merchantStock);

        if (isUpdated) {
            return ResponseEntity.status(200).body(new ApiResponse("Merchant stock updated successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Merchant stock not found with that ID"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse> deleteMerchantStock(@PathVariable String id) {
        boolean isDeleted = merchantStockService.deleteMerchantStock(id);

        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("Merchant stock deleted successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Merchant stock not found with that ID"));
    }
}