package com.re.exercise_05.service;

import com.re.exercise_05.exception.ProductNotFoundException;
import com.re.exercise_05.model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private final List<Product> products = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong(1);

    public List<Product> getAll() {
        return products;
    }

    public Product getById(Long id) {
        return products.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException("Product with ID " + id + " not found"));
    }

    public Product addProduct(Product product) {
        product.setId(counter.getAndIncrement());
        products.add(product);
        return product;
    }

    public void deleteProduct(Long id) {
        Product product = getById(id);
        products.remove(product);
    }
}
