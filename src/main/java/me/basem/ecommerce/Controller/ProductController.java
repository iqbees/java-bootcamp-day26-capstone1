package me.basem.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import me.basem.ecommerce.Api.ApiResponse;
import me.basem.ecommerce.Model.Product;
import me.basem.ecommerce.Service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/product")
@AllArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/get")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.status(200).body(productService.getAllProducts());
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addProduct(@RequestBody @Valid Product product, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        productService.addProduct(product);
        return ResponseEntity.status(200).body(new ApiResponse("Product added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse> updateProduct(@PathVariable String id, @RequestBody @Valid Product product, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        boolean isUpdated = productService.updateProduct(id, product);

        if (isUpdated) {
            return ResponseEntity.status(200).body(new ApiResponse("Product updated successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Product not found with that ID"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse> deleteProduct(@PathVariable String id) {
        boolean isDeleted = productService.deleteProduct(id);

        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("Product deleted successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Product not found with that ID"));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam(defaultValue = "") String keyword,
                                                        @RequestParam(defaultValue = "0") double minPrice,
                                                        @RequestParam(defaultValue = "1000000") double maxPrice) {
        return ResponseEntity.status(200).body(productService.searchProducts(keyword, minPrice, maxPrice));
    }

    @GetMapping("/best-sellers")
    public ResponseEntity<List<Product>> getBestSellers() {
        return ResponseEntity.status(200).body(productService.getBestSellers());
    }

    @GetMapping("/similar/{productId}")
    public ResponseEntity<?> getSimilarProducts(@PathVariable String productId) {
        List<Product> products = productService.getSimilarProducts(productId);

        if (products == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Product not found"));
        }

        return ResponseEntity.status(200).body(products);
    }
}
