package ru.gorvat.online.shop.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gorvat.online.shop.api.dto.CreateOrderDto;
import ru.gorvat.online.shop.api.exception.CustomerNotFoundException;
import ru.gorvat.online.shop.api.exception.OrderNotFoundException;
import ru.gorvat.online.shop.api.exception.ProductNotFoundException;
import ru.gorvat.online.shop.api.model.Customer;
import ru.gorvat.online.shop.api.model.Order;
import ru.gorvat.online.shop.api.model.OrderStatus;
import ru.gorvat.online.shop.api.model.Product;
import ru.gorvat.online.shop.api.repository.CustomerRepository;
import ru.gorvat.online.shop.api.repository.OrderRepository;
import ru.gorvat.online.shop.api.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    public Order findById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        logAsJson("Возвращаем заказ", order);
        return order;
    }

    @Transactional
    public Order create(CreateOrderDto dto) {
        logAsJson("Оформление заказа, входящие данные", dto);

        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(dto.getCustomerId()));

        List<Product> products = dto.getProductIds().stream()
                .map(productId -> productRepository.findById(productId)
                        .orElseThrow(() -> new ProductNotFoundException(productId)))
                .toList();

        BigDecimal totalPrice = products.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .customer(customer)
                .products(products)
                .shippingAddress(dto.getShippingAddress())
                .totalPrice(totalPrice)
                .orderStatus(OrderStatus.NEW)
                .build();

        Order saved = orderRepository.save(order);
        logAsJson("Заказ оформлен", saved);
        return saved;
    }

    private void logAsJson(String message, Object object) {
        try {
            log.info("{}: {}", message, objectMapper.writeValueAsString(object));
        } catch (JsonProcessingException e) {
            log.warn("Не удалось сериализовать объект в JSON: {}", e.getMessage());
        }
    }
}
