package com.example.dto;

import java.util.List;

public class VariantDTO {
    public String id;            // UI id like "v_0_..."
    public String name;          // "color: red | size: xl"
    public String sku;
    public String price;         // string -> BigDecimal
    public Integer stock;
    public List<String> attributes; // ["color: red", "size: xl"]
}
