package com.re.exercise_05.service;

import com.re.exercise_05.exception.ProductNotFoundException;
import com.re.exercise_05.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService();
    }

    @Test
    void getAll_hasData_returnsNonEmptyList() {
        productService.addProduct(new Product(null, "Test Product", 100.0, 10));
        List<Product> products = productService.getAll();
        assertFalse(products.isEmpty());
        assertEquals(1, products.size());
    }

    @Test
    void getById_found_returnsCorrectProduct() {
        Product addedProduct = productService.addProduct(new Product(null, "Test Product", 100.0, 10));
        Product foundProduct = productService.getById(addedProduct.getId());
        assertNotNull(foundProduct);
        assertEquals(addedProduct.getId(), foundProduct.getId());
    }

    @Test
    void getById_notFound_throwsException() {
        assertThrows(ProductNotFoundException.class, () -> {
            productService.getById(999L);
        });
    }

    @Test
    void addProduct_success_idAssignedAutomatically() {
        Product product = new Product(null, "New Product", 50.0, 5);
        Product savedProduct = productService.addProduct(product);
        assertNotNull(savedProduct.getId());
        assertEquals("New Product", savedProduct.getName());
    }

    @Test
    void deleteProduct_success_sizeDecreasesByOne() {
        Product p1 = productService.addProduct(new Product(null, "P1", 10.0, 1));
        Product p2 = productService.addProduct(new Product(null, "P2", 20.0, 2));

        assertEquals(2, productService.getAll().size());

        productService.deleteProduct(p1.getId());

        assertEquals(1, productService.getAll().size());
        assertThrows(ProductNotFoundException.class, () -> productService.getById(p1.getId()));
    }
}
