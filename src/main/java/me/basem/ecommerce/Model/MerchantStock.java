package me.basem.ecommerce.Model;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MerchantStock {

    @NotEmpty(message = "ID should be not empty")
    private String id;

    @NotEmpty(message = "Product ID should be not empty")
    private String productId;

    @NotEmpty(message = "Merchant ID should be not empty")
    private String merchantId;

    @NotEmpty(message = "Stock should be not empty")
    private Integer stock;
}