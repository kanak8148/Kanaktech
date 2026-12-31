package com.ecom.service;

import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.ecom.dto.ProductDto.ProductResponse;
import com.ecom.dto.ProductDto.ProductUpdateRequest;
import com.ecom.entity.Product;
import com.ecom.exception.ApiException;
import com.ecom.repository.ProductRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list(String name) {
        List<Product> products = (name == null || name.isBlank())
                ? productRepository.findAll(Sort.by("id"))
                : productRepository.findByNameContainingIgnoreCaseOrderByIdAsc(name.trim());
        return products.stream().map(ProductService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public ProductResponse update(Long id, ProductUpdateRequest req) {
        Product product = find(id);
        product.setName(req.name().trim());
        product.setPrice(req.price());
        product.setDiscountPercent(req.discountPercent());
        product.setQuantity(req.quantity());
        return toResponse(productRepository.save(product));
    }

    /** Cart aur checkout service bhi isi ko use karte hain. */
    @Transactional(readOnly = true)
    public Product find(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ApiException(NOT_FOUND, "Product not found"));
    }

    public static ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getDiscountPercent(),
                p.calculateFinalPrice(),
                p.getRating(),
                p.getQuantity(),
                p.getCategory(),
                p.getImage());
    }
}
