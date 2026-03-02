package ru.gorvat.online.shop.api.exception;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(Long id) {
        super("Покупатель с id=" + id + " не найден");
    }
}
