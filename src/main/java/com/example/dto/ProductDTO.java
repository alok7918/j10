package com.example.dto;

import java.util.List;
import java.util.Map;

public class ProductDTO {
    public String productIdType;
    public String productId;
    public String title;
    public String brand;
    public String manufacturer;
    public String description;
    public String compliance;

    public String currency;           // default "USD" (handled in controller)
    public String condition;          // default "New" (handled in controller)
    public String packageDimensions;
    public String weight;

    public String sku;
    public String price;              // may arrive as string
    public String salePrice;          // may arrive as string
    public String stock;              // may arrive as string (int)

    public String category;           // "2"
    public String subcategory;        // "3"
    public String modelNumber;
    public String manufacturerPartNumber;
    public Integer packageQuantity;

    public List<String> bullets;
    public List<String> genericKeywords;
    public List<String> searchTerms;

    public List<AttributeDTO> attributes;   // [{attributeId?, name, values:[]}]
    public List<VariantDTO> variants;       // [{id?, name, sku, price, stock, attributes:["Color: Red"]}]
    public List<ImageMetaDTO> images;       // [{isPrimary, order}]

    public Map<String,String> moreDetails;  // { key: value }
}
