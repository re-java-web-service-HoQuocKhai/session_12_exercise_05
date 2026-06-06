package com.re.exercise_05.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.re.exercise_05.exception.ProductNotFoundException;
import com.re.exercise_05.model.Product;
import com.re.exercise_05.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAll_returnsHttp200AndJsonArray() throws Exception {
        Product p1 = new Product(1L, "P1", 10.0, 5);
        Product p2 = new Product(2L, "P2", 20.0, 10);
        when(productService.getAll()).thenReturn(Arrays.asList(p1, p2));

        mockMvc.perform(get("/api/products")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("P1")));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(productService.getById(999L)).thenThrow(new ProductNotFoundException("Not found"));

        mockMvc.perform(get("/api/products/999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", notNullValue()));
    }

    @Test
    void addProduct_returns201AndBodyContainsId() throws Exception {
        Product inputProduct = new Product(null, "New Product", 15.0, 3);
        Product savedProduct = new Product(1L, "New Product", 15.0, 3);

        when(productService.addProduct(any(Product.class))).thenReturn(savedProduct);

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputProduct))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("New Product")));
    }

    @Test
    void deleteProduct_returns204NoContent() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());

        verify(productService, times(1)).deleteProduct(1L);
    }
}
