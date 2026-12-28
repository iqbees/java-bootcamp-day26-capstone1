package me.basem.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import me.basem.ecommerce.Model.Merchant;
import me.basem.ecommerce.Model.MerchantStock;
import me.basem.ecommerce.Model.Product;
import me.basem.ecommerce.Model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final ProductService productService;
    private final MerchantService merchantService;
    private final MerchantStockService merchantStockService;
    private final CategoryService categoryService;
    private final List<User> users = new ArrayList<>();
    private final Map<String, Map<String, Integer>> carts = new HashMap<>(); // user ID -> (stock ID -> quantity)
    private final Map<String, Map<String, List<Double>>> purchases = new HashMap<>(); // user ID -> (stock ID -> price paid per unit)

    public List<User> getAllUsers() {
        return users;
    }

    public void addUser(User user) {
        users.add(user);
        carts.putIfAbsent(user.getId(), new HashMap<>());
        purchases.putIfAbsent(user.getId(), new HashMap<>());
    }

    public boolean updateUser(String id, User user) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(id)) {
                users.set(i, user);
                // Keep the saved data even if the ID was changed
                carts.put(user.getId(), carts.remove(id));
                purchases.put(user.getId(), purchases.remove(id));
                return true;
            }
        }
        return false;
    }

    public boolean deleteUser(String id) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(id)) {
                users.remove(i);
                carts.remove(id);
                purchases.remove(id);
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

        if (user.getBalance() < productService.getDiscountedPrice(product)) {
            return -5;
        }

        completePurchase(user, product, merchantStock, 1);

        return 1;
    }

    // Stock and balance must be checked before calling this
    private void completePurchase(User user, Product product, MerchantStock merchantStock, int quantity) {
        double price = productService.getDiscountedPrice(product);
        Map<String, List<Double>> userPurchases = purchases.get(user.getId());

        userPurchases.putIfAbsent(merchantStock.getId(), new ArrayList<>());

        for (int i = 0; i < quantity; i++) {
            userPurchases.get(merchantStock.getId()).add(price);
        }

        merchantStock.setStock(merchantStock.getStock() - quantity);
        user.setBalance(user.getBalance() - price * quantity);
        productService.addUnitsSold(product.getId(), quantity);
    }

    public int applyDiscount(String adminId, String categoryId, int percent) {
        if (percent < 0 || percent > 90) {
            return -1;
        }

        User user = getUserById(adminId);

        if (user == null) {
            return -2;
        }

        if (!user.getRole().equals("Admin")) {
            return -3;
        }

        if (categoryService.getCategoryById(categoryId) == null) {
            return -4;
        }

        productService.applyDiscount(categoryId, percent);

        return 1;
    }

    public int setCartItem(String userId, String productId, String merchantId, int quantity) {
        if (quantity < 0) {
            return -1;
        }

        if (getUserById(userId) == null) {
            return -2;
        }

        MerchantStock merchantStock = merchantStockService.getMerchantStock(productId, merchantId);

        if (merchantStock == null) {
            return -3;
        }

        if (merchantStock.getStock() < quantity) {
            return -4;
        }

        if (quantity == 0) {
            carts.get(userId).remove(merchantStock.getId());
        } else {
            carts.get(userId).put(merchantStock.getId(), quantity);
        }

        return 1;
    }

    public int checkout(String userId) {
        User user = getUserById(userId);

        if (user == null) {
            return -1;
        }

        Map<String, Integer> cart = carts.get(userId);

        if (cart.isEmpty()) {
            return -2;
        }

        // First check everything, so the cart is bought completely or not at all
        double total = 0;

        for (String stockId : cart.keySet()) {
            MerchantStock merchantStock = merchantStockService.getMerchantStockById(stockId);

            // The product, merchant or stock was deleted after it was added to the cart
            if (merchantStock == null
                    || productService.getProductById(merchantStock.getProductId()) == null
                    || merchantService.getMerchantById(merchantStock.getMerchantId()) == null) {
                cart.remove(stockId);
                return -3;
            }

            if (merchantStock.getStock() < cart.get(stockId)) {
                return -4;
            }

            Product product = productService.getProductById(merchantStock.getProductId());
            total += productService.getDiscountedPrice(product) * cart.get(stockId);
        }

        if (user.getBalance() < total) {
            return -5;
        }

        // Then buy everything
        for (String stockId : cart.keySet()) {
            MerchantStock merchantStock = merchantStockService.getMerchantStockById(stockId);
            Product product = productService.getProductById(merchantStock.getProductId());
            completePurchase(user, product, merchantStock, cart.get(stockId));
        }

        cart.clear();

        return 1;
    }

    public int rateProduct(String userId, String productId, int stars) {
        if (stars < 1 || stars > 5) {
            return -1;
        }

        if (getUserById(userId) == null) {
            return -2;
        }

        if (productService.getProductById(productId) == null) {
            return -3;
        }

        // Look for this product in the user's purchases
        for (String stockId : purchases.get(userId).keySet()) {
            MerchantStock merchantStock = merchantStockService.getMerchantStockById(stockId);

            if (merchantStock != null && merchantStock.getProductId().equals(productId)) {
                productService.addRating(productId, userId, stars);
                return 1;
            }
        }

        return -4;
    }

    public int returnProduct(String userId, String productId, String merchantId) {
        User user = getUserById(userId);

        if (user == null) {
            return -1;
        }

        if (productService.getProductById(productId) == null) {
            return -2;
        }

        MerchantStock merchantStock = merchantStockService.getMerchantStock(productId, merchantId);

        if (merchantStock == null || !purchases.get(userId).containsKey(merchantStock.getId())) {
            return -3;
        }

        // Refund the last unit bought, at the price the user paid for it
        List<Double> pricesPaid = purchases.get(userId).get(merchantStock.getId());
        double refund = pricesPaid.remove(pricesPaid.size() - 1);

        if (pricesPaid.isEmpty()) {
            purchases.get(userId).remove(merchantStock.getId());
        }

        user.setBalance(user.getBalance() + refund);
        merchantStock.setStock(merchantStock.getStock() + 1);
        productService.addUnitsSold(productId, -1);

        return 1;
    }

    public double getCartTotal(String userId) {
        double total = 0;

        for (String stockId : carts.get(userId).keySet()) {
            MerchantStock merchantStock = merchantStockService.getMerchantStockById(stockId);

            if (merchantStock != null && productService.getProductById(merchantStock.getProductId()) != null) {
                Product product = productService.getProductById(merchantStock.getProductId());
                total += productService.getDiscountedPrice(product) * carts.get(userId).get(stockId);
            }
        }
        return total;
    }
}
