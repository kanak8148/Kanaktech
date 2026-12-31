package com.ecom.controller;

import com.ecom.dto.ProductDto.ProductResponse;
import com.ecom.dto.ProductDto.ProductUpdateRequest;
import com.ecom.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // GET /api/products?name=shirt  (public)
    @GetMapping
    public List<ProductResponse> list(@RequestParam(required = false) String name) {
        return productService.list(name);
    }

    // GET /api/products/5  (public)
    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Long id) {
        return productService.get(id);
    }

    // PUT /api/products/5  (sirf ADMIN, SecurityConfig mein check hota hai)
    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductUpdateRequest req) {
        return productService.update(id, req);
    }
}
