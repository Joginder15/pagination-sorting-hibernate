package com.jk.poc5_using_hibernate.repository;


import com.jk.poc5_using_hibernate.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long>, ProductCustomRepository {
}
