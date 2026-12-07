package com.shopcore.productlab.infrastructure.web;

import com.shopcore.common.ApiErrorResponse;
import com.shopcore.common.AppException;
import com.shopcore.common.ErrorCode;
import com.shopcore.productlab.application.ProductService;
import com.shopcore.productlab.domain.Product;
import java.net.URI;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("hexagonal-lab")
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody ProductRequest request) {
        Product product = service.create(request.getName(), request.getPrice());
        return ResponseEntity.created(URI.create("/api/products/" + product.getId())).body(product);
    }

    @GetMapping
    public List<Product> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Product findById(@PathVariable("id") long id) {
        return service.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable("id") long id, @RequestBody ProductRequest request) {
        return service.update(id, request.getName(), request.getPrice())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        if (!service.delete(id)) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(Product.InvalidProduct.class)
    public ResponseEntity<ApiErrorResponse> invalidProduct(Product.InvalidProduct error) {
        return ResponseEntity.badRequest().body(ApiErrorResponse.builder()
                .code(400)
                .message(error.getMessage())
                .build());
    }
}
