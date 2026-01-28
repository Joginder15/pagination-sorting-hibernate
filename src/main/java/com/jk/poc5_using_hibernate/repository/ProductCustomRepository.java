package com.jk.poc5_using_hibernate.repository;

import com.jk.poc5_using_hibernate.dto.ProductProjection;
import com.jk.poc5_using_hibernate.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface ProductCustomRepository {

    Page<Product> filterProducts(
            String category,
            Double minPrice,
            Double maxPrice,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable
    );

    // Projection example
    Page<ProductProjection> getNameAndPrice(Pageable pageable);
}
