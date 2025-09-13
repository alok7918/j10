package com.example.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Table(name = "products")
public class Product {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String productIdType;
    private String productId;
    private String title;
    private String brand;
    private String manufacturer;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String compliance;
    private String currency;

    @Column(name = "item_condition") // avoid reserved "condition"
    private String condition;

    private String packageDimensions;
    private String weight;

    private String sku;
    private BigDecimal price;
    private BigDecimal salePrice;
    private Integer stock;

    private Long categoryId;
    private Long subcategoryId;

    private String modelNumber;
    private String manufacturerPartNumber;
    private Integer packageQuantity;

    // ---- Relations (parent side; safe for Jackson with Managed/Back) ----
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ProductBullet> bullets = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ProductKeyword> genericKeywords = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ProductSearchTerm> searchTerms = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ProductAttribute> attributes = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ProductVariant> variants = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ProductImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ProductDetail> moreDetails = new ArrayList<>();
}
