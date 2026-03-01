package ru.gorvat.online.shop.api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.gorvat.online.shop.api.dto.CreateProductDto;
import ru.gorvat.online.shop.api.dto.UpdateProductDto;
import ru.gorvat.online.shop.api.exception.ProductNotFoundException;
import ru.gorvat.online.shop.api.model.Product;
import ru.gorvat.online.shop.api.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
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
    @DisplayName("findAll — возвращает список продуктов")
    void findAll_ReturnsProductList() {
        when(productRepository.findAll()).thenReturn(List.of(product));

        List<Product> result = productService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Ноутбук");
    }

    @Test
    @DisplayName("findById — продукт найден")
    void findById_Found_ReturnsProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Product result = productService.findById(1L);

        assertThat(result.getProductId()).isEqualTo(1L);
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("50000.00"));
    }

    @Test
    @DisplayName("findById — не найден → ProductNotFoundException")
    void findById_NotFound_ThrowsException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("create — создаёт продукт с правильными полями")
    void create_ValidDto_ReturnsProduct() {
        CreateProductDto dto = new CreateProductDto("Ноутбук", "Мощный", new BigDecimal("50000.00"), 10);

        when(productRepository.save(ArgumentMatchers.any(Product.class))).thenReturn(product);

        Product result = productService.create(dto);

        assertThat(result.getName()).isEqualTo("Ноутбук");
        verify(productRepository).save(ArgumentMatchers.any(Product.class));
    }

    @Test
    @DisplayName("update — обновляет только переданные поля")
    void update_ValidDto_UpdatesFields() {
        UpdateProductDto dto = new UpdateProductDto("Новое название", null, null, null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(ArgumentMatchers.any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = productService.update(1L, dto);

        assertThat(result.getName()).isEqualTo("Новое название");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("50000.00"));
    }

    @Test
    @DisplayName("delete — удаляет продукт")
    void delete_ProductExists_Deletes() {
        when(productRepository.existsById(1L)).thenReturn(true);

        productService.delete(1L);

        verify(productRepository).deleteById(1L);
    }

    @Test
    @DisplayName("delete — не найден → ProductNotFoundException")
    void delete_NotFound_ThrowsException() {
        when(productRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> productService.delete(99L))
                .isInstanceOf(ProductNotFoundException.class);

        verify(productRepository, never()).deleteById(1L);
    }
}