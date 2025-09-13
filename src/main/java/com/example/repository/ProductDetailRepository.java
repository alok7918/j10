package com.example.repository;

import com.example.model.Product;
import com.example.model.ProductDetail;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductDetailRepository extends JpaRepository<ProductDetail, Long> {

	Optional<Product> findByProduct(Product p);}
