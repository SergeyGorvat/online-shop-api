package ru.gorvat.online.shop.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderDto {

    @NotNull(message = "Покупатель обязателен")
    private Long customerId;

    @NotEmpty(message = "Заказ должен содержать хотя бы один продукт")
    private List<Long> productIds;

    @NotBlank(message = "Адрес доставки обязателен")
    private String shippingAddress;
}
