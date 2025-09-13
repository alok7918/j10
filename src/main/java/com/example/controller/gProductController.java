package com.example.controller;

import com.example.dto.ProductResponse;
import com.example.model.AttributeValue;
import com.example.model.Product;
import com.example.model.ProductImage;
import com.example.repository.ProductRepository;
import com.example.repository.ProductImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/products")
@CrossOrigin
public class gProductController {

    @Autowired
    private ProductRepository productRepo;

    @Autowired
    private ProductImageRepository imageRepo;

    @GetMapping("/{id}")
    public ProductResponse getProduct(@PathVariable Long id) {
        Product p = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        ProductResponse dto = new ProductResponse();
        dto.id = p.getId();
        dto.productId = p.getProductId();
        dto.productIdType = p.getProductIdType();
        dto.title = p.getTitle();
        dto.brand = p.getBrand();
        dto.manufacturer = p.getManufacturer();
        dto.description = p.getDescription();

        // Images
        dto.images = p.getImages() != null ? p.getImages().stream().map(img -> {
            ProductResponse.ImageDTO i = new ProductResponse.ImageDTO();
            i.id = img.getId();
            i.url = img.getUrl();
            i.isPrimary = img.getIsPrimary();
            i.linkedAttribute = img.getLinkedAttribute();
            return i;
        }).collect(Collectors.toList()) : null;

        // Attributes
        dto.attributes = p.getAttributes() != null ? p.getAttributes().stream().map(pa -> {
            ProductResponse.AttributeDTO a = new ProductResponse.AttributeDTO();
            a.id = pa.getAttribute().getId();
            a.name = pa.getAttribute().getName();
            a.values = pa.getAttribute().getValues() != null
                    ? pa.getAttribute().getValues().stream()
                        .map(AttributeValue::getValue)
                        .collect(Collectors.toList())
                    : null;
            return a;
        }).collect(Collectors.toList()) : null;

        // Variants
        dto.variants = p.getVariants() != null ? p.getVariants().stream().map(v -> {
            ProductResponse.VariantDTO var = new ProductResponse.VariantDTO();
            var.id = v.getId();
            var.sku = v.getSku();
            var.price = v.getPrice() != null ? v.getPrice().doubleValue() : null;
            var.stock = v.getStock();
            var.imageUrl = null;

            var.attributes = v.getAttributes() != null ? v.getAttributes().stream().map(va -> {
                ProductResponse.VariantAttributeDTO vaDto = new ProductResponse.VariantAttributeDTO();
                vaDto.name = va.getName();
                vaDto.value = va.getValue();
                return vaDto;
            }).collect(Collectors.toList()) : null;

            // Match variant with image by linkedAttribute (color)
            if (var.attributes != null && dto.images != null) {
                for (ProductResponse.VariantAttributeDTO va : var.attributes) {
                    for (ProductResponse.ImageDTO img : dto.images) {
                        if (va.name.equalsIgnoreCase("color") &&
                                va.value.equalsIgnoreCase(img.linkedAttribute)) {
                            var.imageUrl = img.url;
                            break;
                        }
                    }
                    if (var.imageUrl != null) break;
                }
            }

            return var;
        }).collect(Collectors.toList()) : null;

        return dto;
    }

    // === NEW: Get images by color ===
    @GetMapping("/admin/{id}/images-by-color")
    public List<Map<String, Object>> getImagesByColor(@PathVariable Long id) {
        List<ProductImage> images = imageRepo.findByProductId(id);

        return images.stream().map(img -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("color", img.getLinkedAttribute() != null ? img.getLinkedAttribute() : "default");
            map.put("imageUrl", img.getUrl());
            return map;
        }).collect(Collectors.toList());
    }
}
