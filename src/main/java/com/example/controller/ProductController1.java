package com.example.controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.dto.*;
import com.example.model.*;
import com.example.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/product-details")
@CrossOrigin
public class ProductController1 {

    @Autowired private ProductRepository productRepo;
    @Autowired private ProductBulletRepository bulletRepo;
    @Autowired private ProductKeywordRepository keywordRepo;
    @Autowired private ProductSearchTermRepository searchRepo;
    @Autowired private ProductAttributeRepository attrRepo;
    @Autowired private AttributeValueRepository attrValRepo;
    @Autowired private ProductVariantRepository variantRepo;
    @Autowired private VariantAttributeRepository varAttrRepo;
    @Autowired private ProductImageRepository imageRepo;
    @Autowired private ProductDetailRepository detailRepo;
    @Autowired private AttributeRepository attributeRepository;
    @Autowired private Cloudinary cloudinary;
    @Autowired private ObjectMapper objectMapper;

    @PostMapping(consumes = {"multipart/form-data"})
    @Transactional
    public ResponseEntity<Map<String, Object>> saveProduct(
            @RequestPart("product") String productJson,
            @RequestPart(value = "images", required = false) List<MultipartFile> files
    ) throws Exception {

        // 1) Parse incoming JSON to DTO
        ProductDTO dto = objectMapper.readValue(productJson, ProductDTO.class);

        // 2) Create & save parent first
        Product p = new Product();
        p.setProductIdType(dto.productIdType);
        p.setProductId(dto.productId);
        p.setTitle(dto.title);
        p.setBrand(dto.brand);
        p.setManufacturer(dto.manufacturer);
        p.setDescription(dto.description);
        p.setCompliance(dto.compliance);
        p.setCurrency(nz(dto.currency, "USD"));
        p.setCondition(nz(dto.condition, "New"));
        p.setPackageDimensions(dto.packageDimensions);
        p.setWeight(dto.weight);

        p.setSku(dto.sku);
        p.setPrice(parseBig(dto.price));
        p.setSalePrice(parseBig(dto.salePrice));
        p.setStock(parseInt(dto.stock));

        p.setCategoryId(parseLong(dto.category));
        p.setSubcategoryId(parseLong(dto.subcategory));

        p.setModelNumber(dto.modelNumber);
        p.setManufacturerPartNumber(dto.manufacturerPartNumber);
        p.setPackageQuantity(dto.packageQuantity);

        p = productRepo.save(p); // get ID for FKs

        // 3) Bullets
        if (dto.bullets != null) {
            for (int i = 0; i < dto.bullets.size(); i++) {
                String text = dto.bullets.get(i);
                if (isBlank(text)) continue;
                ProductBullet b = new ProductBullet();
                b.setProduct(p);
                b.setText(text.trim());
                b.setSortOrder(i);
                bulletRepo.save(b);
            }
        }

        // 4) Keywords
        if (dto.genericKeywords != null) {
            for (String kw : dto.genericKeywords) {
                if (isBlank(kw)) continue;
                ProductKeyword pk = new ProductKeyword();
                pk.setProduct(p);
                pk.setKeyword(kw.trim());
                keywordRepo.save(pk);
            }
        }

        // 5) Search terms
        if (dto.searchTerms != null) {
            for (String st : dto.searchTerms) {
                if (isBlank(st)) continue;
                ProductSearchTerm pst = new ProductSearchTerm();
                pst.setProduct(p);
                pst.setTerm(st.trim());
                searchRepo.save(pst);
            }
        }
     // 6) Attributes + values
        if (dto.attributes != null) {
            for (AttributeDTO a : dto.attributes) {
                if (a == null || isBlank(a.name)) continue;

                // 1. Find or create global Attribute
                Attribute globalAttr = attributeRepository.findByName(a.name.trim())
                        .orElseGet(() -> {
                            Attribute newAttr = new Attribute();
                            newAttr.setName(a.name.trim());
                            return attributeRepository.save(newAttr);
                        });

                // 2. Save values to global Attribute (if any provided)
                if (a.values != null) {
                    for (String v : a.values) {
                        if (isBlank(v)) continue;
                        boolean exists = globalAttr.getValues().stream()
                                .anyMatch(val -> val.getValue().equalsIgnoreCase(v.trim()));
                        if (!exists) {
                            AttributeValue av = new AttributeValue();
                            av.setValue(v.trim());
                            av.setAttribute(globalAttr);
                            attrValRepo.save(av);
                        }
                    }
                }

                // 3. Link this product to the global attribute
                ProductAttribute pa = new ProductAttribute();
                pa.setProduct(p);
                pa.setAttribute(globalAttr);

              
                attrRepo.save(pa);
            }
        }


        // 7) Variants + their "name: value" pairs
        if (dto.variants != null) {
            for (VariantDTO v : dto.variants) {
                ProductVariant pv = new ProductVariant();
                pv.setProduct(p);
                pv.setExternalVariantId(v.id);
                pv.setName(v.name);
                pv.setSku(nz(v.sku, ""));
                pv.setPrice(parseBig(v.price));
                pv.setStock(v.stock == null ? 0 : v.stock);
                pv = variantRepo.save(pv);

                if (v.attributes != null) {
                    for (String pair : v.attributes) {
                        if (isBlank(pair)) continue;
                        String[] parts = pair.split(":", 2);
                        String an = parts[0].trim();
                        String av = parts.length > 1 ? parts[1].trim() : "";
                        if (isBlank(an)) continue;

                        VariantAttribute va = new VariantAttribute();
                        va.setVariant(pv);
                        va.setName(an);
                        va.setValue(av);
                        varAttrRepo.save(va);
                    }
                }
            }
        }

        // 8) More details map -> rows
        if (dto.moreDetails != null) {
            for (Map.Entry<String, String> e : dto.moreDetails.entrySet()) {
                if (e.getKey() == null || e.getKey().isBlank()) continue;
                ProductDetail d = new ProductDetail();
                d.setProduct(p);
                d.setKeyName(e.getKey().trim());
                d.setValue(e.getValue());
                detailRepo.save(d);
            }
        }

        // 9) Images: upload to Cloudinary, align with metadata index
//        if (dto.images != null) {
//            for (int i = 0; i < dto.images.size(); i++) {
//                ImageMetaDTO meta = dto.images.get(i);
//
//                ProductImage img = new ProductImage();
//                img.setProduct(p);
//                img.setIsPrimary(Boolean.TRUE.equals(meta.isPrimary));
//                img.setSortOrder(meta.order == null ? i : meta.order);
//
//                // match the file by index if present
//                MultipartFile file = (files != null && i < files.size()) ? files.get(i) : null;
//                if (file != null && !file.isEmpty()) {
//                    Map<?, ?> upload = cloudinary.uploader().upload(
//                            file.getBytes(),
//                            ObjectUtils.asMap("folder", "ecommerce/products")
//                    );
//                    img.setUrl((String) upload.get("secure_url"));
//                } else {
//                    img.setUrl(null); // no file for this slot
//                }
//
//                imageRepo.save(img);
//            }
//        }
        
        
        
        
        
        // 9) Images: upload to Cloudinary, align with metadata index
        if (dto.images != null) {
            for (int i = 0; i < dto.images.size(); i++) {
                ImageMetaDTO meta = dto.images.get(i);

                ProductImage img = new ProductImage();
                img.setProduct(p);
                img.setIsPrimary(Boolean.TRUE.equals(meta.isPrimary));
                img.setSortOrder(meta.order == null ? i : meta.order);

                // --- NEW: linked attribute ---
                img.setLinkedAttribute(meta.linkedAttribute); // store color or attribute

                // match the file by index if present
                MultipartFile file = (files != null && i < files.size()) ? files.get(i) : null;
                if (file != null && !file.isEmpty()) {
                    Map<?, ?> upload = cloudinary.uploader().upload(
                            file.getBytes(),
                            ObjectUtils.asMap("folder", "ecommerce/products")
                    );
                    img.setUrl((String) upload.get("secure_url"));
                } else {
                    img.setUrl(null); // no file for this slot
                }

                imageRepo.save(img);
            }
        }


        return ResponseEntity.ok(Map.of("productId", p.getId()));
    }

//  bulk upload 
    
  @PostMapping("/bulk-upload")
  @Transactional
  public ResponseEntity<?> bulkUpload(@RequestParam("file") MultipartFile file) {
      try {
          BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()));
          String headerLine = br.readLine(); // skip header row

          Map<String, Product> productMap = new HashMap<>();

          String line;
          while ((line = br.readLine()) != null) {
              String[] cols = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1); // CSV-safe split

              String productId = cols[1].trim();
              Product product = productMap.get(productId);

              if (product == null) {
                  // --- Create new Product ---
                  product = new Product();
                  product.setProductIdType(cols[0].trim());
                  product.setProductId(productId);
                  product.setTitle(cols[2].trim());
                  product.setBrand(cols[3].trim());
                  product.setManufacturer(cols[4].trim());
                  product.setModelNumber(cols[5].trim());
                  product.setCategoryId(parseLong(cols[6]));
                  product.setSubcategoryId(parseLong(cols[7]));
                  product.setDescription(cols[8].trim());
                  product.setCondition(cols[9].trim());
                  product.setCurrency(cols[10].trim());
                  product.setPrice(parseBig(cols[11]));
                  product.setSalePrice(parseBig(cols[12]));
                  product.setSku(cols[13].trim());
                  product.setStock(parseInt(cols[14]));
                  product.setPackageQuantity(parseInt(cols[15]));
                  product.setPackageDimensions(cols[16].trim());
                  product.setWeight(cols[17].trim());
                  product.setCompliance(cols[18].trim());

                  product = productRepo.save(product);

                  // --- Bullets ---
                  for (String b : cols[19].split("\\|")) {
                      if (isBlank(b)) continue;
                      ProductBullet bullet = new ProductBullet();
                      bullet.setProduct(product);
                      bullet.setText(b.trim());
                      bulletRepo.save(bullet);
                  }

                  // --- Search terms ---
                  for (String st : cols[20].split("\\|")) {
                      if (isBlank(st)) continue;
                      ProductSearchTerm search = new ProductSearchTerm();
                      search.setProduct(product);
                      search.setTerm(st.trim());
                      searchRepo.save(search);
                  }

                  // --- Keywords ---
                  for (String kw : cols[21].split("\\|")) {
                      if (isBlank(kw)) continue;
                      ProductKeyword keyword = new ProductKeyword();
                      keyword.setProduct(product);
                      keyword.setKeyword(kw.trim());
                      keywordRepo.save(keyword);
                  }

                  // --- Images (URLs from CSV only) ---
               // --- Images (URLs from CSV only) ---
                  int imgOrder = 0;
                  String[] urls = cols[22].split("\\|");
                  String[] colors = cols[23].split("\\|"); // attribute_color column (e.g., red|blue|green)

                  for (int i = 0; i < urls.length; i++) {
                      String url = urls[i].trim();
                      if (isBlank(url)) continue;

                      ProductImage img = new ProductImage();
                      img.setProduct(product);
                      img.setUrl(url);
                      img.setSortOrder(i);
                      img.setIsPrimary(i == 0);

                      // --- NEW: linked attribute from color ---
                      if (i < colors.length) {
                          img.setLinkedAttribute(colors[i].trim());
                      }

                      imageRepo.save(img);
                  }


                  // --- Attributes (color, size fixed) ---
                  Attribute colorAttr = attributeRepository.findByName("color")
                          .orElseGet(() -> {
                              Attribute newAttr = new Attribute();
                              newAttr.setName("color");
                              return attributeRepository.save(newAttr);
                          });
                  Attribute sizeAttr = attributeRepository.findByName("size")
                          .orElseGet(() -> {
                              Attribute newAttr = new Attribute();
                              newAttr.setName("size");
                              return attributeRepository.save(newAttr);
                          });

                  ProductAttribute paColor = new ProductAttribute();
                  paColor.setProduct(product);
                  paColor.setAttribute(colorAttr);
                  attrRepo.save(paColor);

                  ProductAttribute paSize = new ProductAttribute();
                  paSize.setProduct(product);
                  paSize.setAttribute(sizeAttr);
                  attrRepo.save(paSize);

                  productMap.put(productId, product);
              }

              // --- Variant ---
              String color = cols[23].trim();
              String size = cols[24].trim();

              ProductVariant variant = new ProductVariant();
              variant.setProduct(product);
              variant.setExternalVariantId(UUID.randomUUID().toString());
              variant.setName("color: " + color + " | size: " + size);
              variant.setSku(cols[26].trim());
              variant.setPrice(parseBig(cols[25]));
              variant.setStock(parseInt(cols[27]));
              variant = variantRepo.save(variant);

              // Variant attributes
              VariantAttribute va1 = new VariantAttribute();
              va1.setVariant(variant);
              va1.setName("color");
              va1.setValue(color);
              varAttrRepo.save(va1);

              VariantAttribute va2 = new VariantAttribute();
              va2.setVariant(variant);
              va2.setName("size");
              va2.setValue(size);
              varAttrRepo.save(va2);
          }

          return ResponseEntity.ok(Map.of("message", "Bulk upload successful", "count", productMap.size()));
      } catch (Exception e) {
          e.printStackTrace();
          return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
      }
  }

        

    
    
    
    
        
        
        
    // ---- helpers ----
    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private static String nz(String s, String def) { return isBlank(s) ? def : s; }
    private static BigDecimal parseBig(String s) {
        try { return isBlank(s) ? null : new BigDecimal(s.trim()); }
        catch (Exception e) { return null; }
    }
    private static Integer parseInt(String s) {
        try { return isBlank(s) ? null : Integer.valueOf(s.trim()); }
        catch (Exception e) { return null; }
    }
    private static Long parseLong(String s) {
        try { return isBlank(s) ? null : Long.valueOf(s.trim()); }
        catch (Exception e) { return null; }
    }
}
