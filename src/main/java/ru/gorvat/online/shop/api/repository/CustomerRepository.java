package ru.gorvat.online.shop.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.gorvat.online.shop.api.model.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
