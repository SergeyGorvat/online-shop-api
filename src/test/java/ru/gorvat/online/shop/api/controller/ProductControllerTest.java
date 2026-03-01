package ru.gorvat.online.shop.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.gorvat.online.shop.api.exception.ProductNotFoundException;
import ru.gorvat.online.shop.api.model.Product;
import ru.gorvat.online.shop.api.service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .productId(1L)
                .name("Ноутбук")
                .description("Мощный ноутбук")
                .price(new BigDecimal("50000.00"))
                .quantityInStock(10)
                .build();
    }

    @Test
    @DisplayName("GET /api/products — возвращает список")
    void getAllProducts_ReturnsList() throws Exception {
        when(productService.findAll()).thenReturn(List.of(product));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Ноутбук"))
                .andExpect(jsonPath("$[0].price").value(50000.00));
    }

    @Test
    @DisplayName("GET /api/products/{id} — найден → 200")
    void getProductById_Found_Returns200() throws Exception {
        when(productService.findById(1L)).thenReturn(product);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.name").value("Ноутбук"));
    }

    @Test
    @DisplayName("GET /api/products/{id} — не найден → 404")
    void getProductById_NotFound_Returns404() throws Exception {
        when(productService.findById(99L)).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    @Test
    @DisplayName("POST /api/products — успешное создание → 201")
    void createProduct_ValidDto_Returns201() throws Exception {
        when(productService.create(any())).thenReturn(product);

        String body = objectMapper.writeValueAsString(
                Map.of("name", "Ноутбук", "price", 50000.00, "quantityInStock", 10));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Ноутбук"));
    }

    @Test
    @DisplayName("POST /api/products — пустое название → 400")
    void createProduct_BlankName_Returns400() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("name", "", "price", 50000.00, "quantityInStock", 10));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    @DisplayName("DELETE /api/products/{id} — успешное удаление → 204")
    void deleteProduct_Exists_Returns204() throws Exception {
        doNothing().when(productService).delete(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());
    }
}