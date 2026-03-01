package ru.gorvat.online.shop.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.gorvat.online.shop.api.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
