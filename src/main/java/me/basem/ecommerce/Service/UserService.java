package me.basem.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import me.basem.ecommerce.Model.Merchant;
import me.basem.ecommerce.Model.MerchantStock;
import me.basem.ecommerce.Model.Product;
import me.basem.ecommerce.Model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final ProductService productService;
    private final MerchantService merchantService;
    private final MerchantStockService merchantStockService;
    private final List<User> users = new ArrayList<>();

    public List<User> getAllUsers() {
        return users;
    }

    public void addUser(User user) {
        users.add(user);
    }

    public boolean updateUser(String id, User user) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(id)) {
                users.set(i, user);
                return true;
            }
        }
        return false;
    }

    public boolean deleteUser(String id) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(id)) {
                users.remove(i);
                return true;
            }
        }
        return false;
    }

    public User getUserById(String id) {
        for (User user : users) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    public int buyProduct(String userId, String productId, String merchantId) {
        User user = getUserById(userId);

        if (user == null) {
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

        if (merchantStock == null || merchantStock.getStock() <= 0) {
            return -4;
        }

        merchantStock.setStock(merchantStock.getStock() - 1);

        if (user.getBalance() < product.getPrice()) {
            return -5;
        }

        user.setBalance(user.getBalance() - product.getPrice());

        return 1;
    }
}