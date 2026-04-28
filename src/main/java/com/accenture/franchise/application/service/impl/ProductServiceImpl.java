package com.accenture.franchise.application.service.impl;

import com.accenture.franchise.application.service.ProductService;
import com.accenture.franchise.domain.exception.BranchNotFoundException;
import com.accenture.franchise.domain.exception.ProductNotFoundException;
import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.model.TopProductDTO;
import com.accenture.franchise.infrastructure.persistence.entity.ProductEntity;
import com.accenture.franchise.infrastructure.persistence.r2dbc.BranchR2dbcRepository;
import com.accenture.franchise.infrastructure.persistence.r2dbc.ProductR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductR2dbcRepository productRepository;
    private final BranchR2dbcRepository branchRepository;

    @Override
    public Mono<Product> addProduct(Long branchId, String name, Integer stock) {
        return branchRepository.existsById(branchId)
                .flatMap(exists -> {
                    if (!exists) return Mono.error(new BranchNotFoundException(branchId));
                    ProductEntity entity = ProductEntity.builder().name(name).stock(stock).branchId(branchId).build();
                    return productRepository.save(entity).map(this::mapToDomain);
                });
    }

    @Override
    public Mono<Void> deleteProduct(Long productId) {
        return productRepository.existsById(productId)
                .flatMap(exists -> {
                    if (!exists) return Mono.error(new ProductNotFoundException(productId));
                    return productRepository.deleteById(productId);
                });
    }

    @Override
    public Mono<Product> updateProductStock(Long productId, Integer stock) {
        return productRepository.updateStockById(productId, stock)
                .flatMap(updatedRows -> {
                    if (updatedRows == 0) return Mono.error(new ProductNotFoundException(productId));
                    return productRepository.findById(productId).map(this::mapToDomain);
                });
    }

    @Override
    public Mono<Product> updateProductName(Long productId, String name) {
        return productRepository.updateNameById(productId, name)
                .flatMap(updatedRows -> {
                    if (updatedRows == 0) return Mono.error(new ProductNotFoundException(productId));
                    return productRepository.findById(productId).map(this::mapToDomain);
                });
    }

    @Override
    public Flux<TopProductDTO> getTopProducts(Long franchiseId) {
        return productRepository.findTopProductsByFranchiseId(franchiseId);
    }

    private Product mapToDomain(ProductEntity entity) {
        return Product.builder()
                .id(entity.getId())
                .name(entity.getName())
                .stock(entity.getStock())
                .branchId(entity.getBranchId())
                .build();
    }
}