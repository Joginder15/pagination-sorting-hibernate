package com.jk.poc5_using_hibernate.service;

import com.jk.poc5_using_hibernate.dto.ProductProjection;
import com.jk.poc5_using_hibernate.entity.Product;
import com.jk.poc5_using_hibernate.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<Product> filterProducts(String category, Double minPrice, Double maxPrice,
                                        LocalDateTime start, LocalDateTime end,
                                        int page, int size, String sortBy, String order){
        Sort sort = order.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() :
                Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return productRepository.filterProducts(category, minPrice, maxPrice, start, end, pageable);
    }

    public Page<ProductProjection> getNameAndPrice(int page, int size){
        PageRequest pageable = PageRequest.of(page, size);
        return productRepository.getNameAndPrice(pageable);
    }
}
