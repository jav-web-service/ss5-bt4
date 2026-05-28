
package com.bt3.controller;
import com.bt3.entity.Product;

import com.bt3.reponsitory.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateFull(@PathVariable Long id,
                                              @Valid @RequestBody Product product) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        if (product.getName() == null || product.getName().isBlank() || product.getPrice() <= 0) {
            return ResponseEntity.badRequest().build();
        }
        product.setId(id); // giữ nguyên id
        Product updated = repository.save(product);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Product> updatePartial(@PathVariable Long id,
                                                 @RequestBody Map<String, Object> updates) {
        Optional<Product> optional = repository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Product product = optional.get();

        if (updates.containsKey("name")) {
            String name = (String) updates.get("name");
            if (name == null || name.isBlank()) {
                return ResponseEntity.badRequest().build();
            }
            product.setName(name);
        }
        if (updates.containsKey("price")) {
            Double price = Double.valueOf(updates.get("price").toString());
            if (price <= 0) {
                return ResponseEntity.badRequest().build();
            }
            product.setPrice(price);
        }

        Product updated = repository.save(product);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
