package com.example.dto;

import java.util.List;

public class ProductResponse {
    public Long id;
    public String productIdType;
    public String productId;
    public String title;
    public String brand;
    public String manufacturer;
    public String description;

    public List<ImageDTO> images;
    public List<AttributeDTO> attributes;
    public List<VariantDTO> variants;

    public static class ImageDTO {
        public Long id;
        public String url;
        public Boolean isPrimary;
        public String linkedAttribute;
    }

    public static class AttributeDTO {
        public Long id;
        public String name;
        public List<String> values;
    }

    public static class VariantDTO {
        public Long id;
        public Double price;
        public Integer stock;
        public String sku;
        public List<VariantAttributeDTO> attributes;
        public String imageUrl;
    }

    public static class VariantAttributeDTO {
        public String name;
        public String value;
    }
}
