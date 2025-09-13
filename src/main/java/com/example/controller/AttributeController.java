package com.example.controller;

import com.example.model.Attribute;
import com.example.model.AttributeValue;
import com.example.repository.AttributeRepository;
import com.example.repository.AttributeValueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/attributes")
@CrossOrigin(origins = "http://localhost:5173") // adjust if React runs elsewhere
public class AttributeController {

    @Autowired
    private AttributeRepository attributeRepo;

    @Autowired
    private AttributeValueRepository valueRepo;

    // Save multiple attributes with values
    @PostMapping
    public Map<String, String> saveAttributes(@RequestBody List<Map<String, Object>> attributes) {
        for (Map<String, Object> attrData : attributes) {
            String attrName = (String) attrData.get("name");
            List<String> values = (List<String>) attrData.get("values");

            Attribute attribute = new Attribute(attrName);

            List<AttributeValue> attrValues = new ArrayList<>();
            for (String val : values) {
                AttributeValue av = new AttributeValue(val, attribute);
                attrValues.add(av);
            }
            attribute.setValues(attrValues);

            attributeRepo.save(attribute);
        }
        return Collections.singletonMap("message", "Attributes saved successfully");
    }

    // Get all attributes with their values
    @GetMapping
    public List<Attribute> getAllAttributes() {
        return attributeRepo.findAll();
    }

    // Get values of a specific attribute
    @GetMapping("/{id}/values")
    public List<AttributeValue> getValues(@PathVariable Long id) {
        Attribute attribute = attributeRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Attribute not found with id " + id));
        return attribute.getValues();
    }
}
