package com.testable.app.repository;

import com.testable.app.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    Optional<Product> findBySkuIgnoreCase(String sku);

    List<Product> findAllByActiveTrueOrderBySkuAsc();
}
