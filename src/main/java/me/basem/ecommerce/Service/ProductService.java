package me.basem.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import me.basem.ecommerce.Model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final List<Product> products = new ArrayList<>();
    private final Map<String, Integer> discounts = new HashMap<>(); // product ID -> percent
    private final Map<String, Integer> unitsSold = new HashMap<>(); // product ID -> units
    private final Map<String, Map<String, Integer>> ratings = new HashMap<>(); // product ID -> (user ID -> stars)

    public List<Product> getAllProducts() {
        return products;
    }

    public void addProduct(Product product) {
        products.add(product);
        discounts.putIfAbsent(product.getId(), 0);
        unitsSold.putIfAbsent(product.getId(), 0);
        ratings.putIfAbsent(product.getId(), new HashMap<>());
    }

    public boolean updateProduct(String id, Product product) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(id)) {
                products.set(i, product);
                // Keep the saved data even if the ID was changed
                discounts.put(product.getId(), discounts.remove(id));
                unitsSold.put(product.getId(), unitsSold.remove(id));
                ratings.put(product.getId(), ratings.remove(id));
                return true;
            }
        }
        return false;
    }

    public boolean deleteProduct(String id) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(id)) {
                products.remove(i);
                discounts.remove(id);
                unitsSold.remove(id);
                ratings.remove(id);
                return true;
            }
        }
        return false;
    }

    public Product getProductById(String id) {
        for (Product product : products) {
            if (product.getId().equals(id)) {
                return product;
            }
        }
        return null;
    }

    public double getDiscountedPrice(Product product) {
        return product.getPrice() * (100 - discounts.get(product.getId())) / 100;
    }

    public void applyDiscount(String categoryId, int percent) {
        for (Product product : products) {
            if (product.getCategoryId().equals(categoryId)) {
                discounts.put(product.getId(), percent);
            }
        }
    }

    public void addUnitsSold(String productId, int quantity) {
        unitsSold.put(productId, unitsSold.get(productId) + quantity);
    }

    public void addRating(String productId, String userId, int stars) {
        ratings.get(productId).put(userId, stars);
    }

    public double getAverageRating(String productId) {
        double sum = 0;

        for (int stars : ratings.get(productId).values()) {
            sum += stars;
        }
        return sum / ratings.get(productId).size();
    }

    public List<Product> searchProducts(String keyword, double minPrice, double maxPrice) {
        List<Product> result = new ArrayList<>();

        for (Product product : products) {
            double price = getDiscountedPrice(product);
            boolean nameMatches = product.getName().toLowerCase().contains(keyword.toLowerCase());

            if (nameMatches && price >= minPrice && price <= maxPrice) {
                result.add(product);
            }
        }

        result.sort(Comparator.comparing(this::getDiscountedPrice));
        return result;
    }

    public List<Product> getBestSellers() {
        List<Product> result = new ArrayList<>();

        for (Product product : products) {
            if (unitsSold.get(product.getId()) > 0) {
                result.add(product);
            }
        }

        result.sort(Comparator.comparing((Product product) -> unitsSold.get(product.getId())).reversed());
        return result;
    }

    public List<Product> getSimilarProducts(String productId) {
        Product target = getProductById(productId);

        if (target == null) {
            return null;
        }

        List<Product> result = new ArrayList<>();

        for (Product product : products) {
            if (product != target && product.getCategoryId().equals(target.getCategoryId())) {
                result.add(product);
            }
        }

        result.sort(Comparator.comparing(product -> Math.abs(product.getPrice() - target.getPrice())));
        return result;
    }
}
