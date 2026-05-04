package com.testable.app.api;

import com.testable.app.api.dto.ProductResponse;
import com.testable.app.repository.ProductRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<ProductResponse> listActiveProducts() {
        return productRepository.findAllByActiveTrueOrderBySkuAsc().stream()
                .map(p -> new ProductResponse(
                        p.getId(),
                        p.getSku(),
                        p.getName(),
                        p.getDescription(),
                        p.getPriceCents(),
                        p.getStockQty()))
                .toList();
    }
}
