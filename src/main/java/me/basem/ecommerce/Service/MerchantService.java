package me.basem.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import me.basem.ecommerce.Model.Merchant;
import me.basem.ecommerce.Model.MerchantStock;
import me.basem.ecommerce.Model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final ProductService productService;
    private final MerchantService merchantService;
    private final MerchantStockService merchantStockService;
    private final List<Merchant> merchants = new ArrayList<>();

    public List<Merchant> getAllMerchants() {
        return merchants;
    }

    public void addMerchant(Merchant merchant) {
        merchants.add(merchant);
    }

    public boolean updateMerchant(String id, Merchant merchant) {
        for (int i = 0; i < merchants.size(); i++) {
            if (merchants.get(i).getId().equals(id)) {
                merchants.set(i, merchant);
                return true;
            }
        }
        return false;
    }

    public boolean deleteMerchant(String id) {
        for (int i = 0; i < merchants.size(); i++) {
            if (merchants.get(i).getId().equals(id)) {
                merchants.remove(i);
                return true;
            }
        }
        return false;
    }

    public Merchant getMerchantById(String id) {
        for (Merchant merchant : merchants) {
            if (merchant.getId().equals(id)) {
                return merchant;
            }
        }
        return null;
    }

    public int restockProduct(String productId, String merchantId, int amount) {
        if (amount <= 0) {
            return -1;
        }

        Product product = productService.getProductById(productId);

        if (product == null) {
            return -2;
        }

        Merchant merchant = merchantService.getMerchantById(merchantId);

        if (merchant == null) {
            return -3;
        }

        MerchantStock merchantStock = merchantStockService.getMerchantStock(productId, merchantId);

        if (merchantStock == null) {
            return -4;
        }

        merchantStock.setStock(merchantStock.getStock() + amount);

        return 1;
    }
}