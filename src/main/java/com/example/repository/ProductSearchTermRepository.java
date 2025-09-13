package com.example.repository;

import com.example.model.ProductSearchTerm;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductSearchTermRepository extends JpaRepository<ProductSearchTerm, Long> {}
