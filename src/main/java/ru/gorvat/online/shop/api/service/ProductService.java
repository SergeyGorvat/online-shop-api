package ru.gorvat.online.shop.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gorvat.online.shop.api.dto.CreateProductDto;
import ru.gorvat.online.shop.api.dto.UpdateProductDto;
import ru.gorvat.online.shop.api.exception.ProductNotFoundException;
import ru.gorvat.online.shop.api.model.Product;
import ru.gorvat.online.shop.api.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    private final ObjectMapper objectMapper;

    public List<Product> findAll() {
        List<Product> products = productRepository.findAll();
        logAsJson("Возвращаем список продуктов", products);
        return products;
    }

    public Product findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        logAsJson("Возвращаем продукт", product);
        return product;
    }

    @Transactional
    public Product create(CreateProductDto dto) {
        logAsJson("Создание продукта, входящие данные", dto);

        Product product = Product.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .quantityInStock(dto.getQuantityInStock())
                .build();

        Product saved = productRepository.save(product);
        logAsJson("Продукт создан", saved);
        return saved;
    }

    @Transactional
    public Product update(Long id, UpdateProductDto dto) {
        logAsJson("Обновление продукта id=" + id + ", входящие данные", dto);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        Optional.ofNullable(dto.getName()).ifPresent(product::setName);
        Optional.ofNullable(dto.getDescription()).ifPresent(product::setDescription);
        Optional.ofNullable(dto.getPrice()).ifPresent(product::setPrice);
        Optional.ofNullable(dto.getQuantityInStock()).ifPresent(product::setQuantityInStock);

        Product updated = productRepository.save(product);
        logAsJson("Продукт обновлён", updated);
        return updated;
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
        log.info("Продукт с id={} удалён", id);
    }

    private void logAsJson(String message, Object object) {
        try {
            log.info("{}: {}", message, objectMapper.writeValueAsString(object));
        } catch (JsonProcessingException e) {
            log.warn("Не удалось сериализовать объект в JSON: {}", e.getMessage());
        }
    }
}
