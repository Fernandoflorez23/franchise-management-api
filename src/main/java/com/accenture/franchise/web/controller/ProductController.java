package com.accenture.franchise.web.controller;

import com.accenture.franchise.domain.model.TopProductDTO; 
import com.accenture.franchise.application.service.ProductService;
import com.accenture.franchise.web.dto.request.CreateProductRequest;
import com.accenture.franchise.web.dto.request.UpdateNameRequest;
import com.accenture.franchise.web.dto.request.UpdateStockRequest;
import com.accenture.franchise.web.dto.response.ProductResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/branches/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ProductResponse> addProduct(
            @PathVariable Long branchId,
            @Valid @RequestBody CreateProductRequest request) {

        return productService.addProduct(branchId, request.getName(), request.getStock())
                .map(this::mapToResponse);
    }

    @DeleteMapping("/products/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteProduct(@PathVariable Long productId) {
        return productService.deleteProduct(productId);
    }

    @PatchMapping("/products/{productId}/stock")
    public Mono<ProductResponse> updateStock(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateStockRequest request) {

        return productService.updateProductStock(productId, request.getStock())
                .map(this::mapToResponse);
    }

    @PatchMapping("/products/{productId}/name")
    public Mono<ProductResponse> updateName(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateNameRequest request) {

        return productService.updateProductName(productId, request.getName())
                .map(this::mapToResponse);
    }

    private ProductResponse mapToResponse(com.accenture.franchise.domain.model.Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .stock(product.getStock())
                .branchId(product.getBranchId())
                .build();
    }

    @GetMapping("/franchises/{franchiseId}/top-products")
    public Flux<TopProductDTO> getTopProducts(@PathVariable Long franchiseId) {
        return productService.getTopProducts(franchiseId);
    }
}