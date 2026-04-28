package com.accenture.franchise.application.service;

import com.accenture.franchise.domain.model.Product;
import reactor.core.publisher.Mono;

public interface ProductService {
    Mono<Product> addProduct(Long branchId, String name, Integer stock);
    Mono<Void> deleteProduct(Long productId);
    Mono<Product> updateProductStock(Long productId, Integer stock);
    Mono<Product> updateProductName(Long productId, String name);
    reactor.core.publisher.Flux<com.accenture.franchise.domain.model.TopProductDTO> getTopProducts(Long franchiseId);
}