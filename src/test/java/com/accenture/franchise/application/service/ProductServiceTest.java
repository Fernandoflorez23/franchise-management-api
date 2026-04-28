package com.accenture.franchise.application.service;

import com.accenture.franchise.application.service.impl.ProductServiceImpl;
import com.accenture.franchise.domain.exception.BranchNotFoundException;
import com.accenture.franchise.domain.exception.ProductNotFoundException;
import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.model.TopProductDTO;
import com.accenture.franchise.infrastructure.persistence.entity.ProductEntity;
import com.accenture.franchise.infrastructure.persistence.r2dbc.BranchR2dbcRepository;
import com.accenture.franchise.infrastructure.persistence.r2dbc.ProductR2dbcRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService unit tests")
class ProductServiceTest {

    @Mock private ProductR2dbcRepository productRepository;
    @Mock private BranchR2dbcRepository branchRepository;

    @InjectMocks private ProductServiceImpl productService;

    private ProductEntity productEntity;

    @BeforeEach
    void setUp() {
        productEntity = ProductEntity.builder().id(100L).name("Big Mac").stock(50).branchId(10L).build();
    }

    @Test
    @DisplayName("addProduct - success")
    void addProduct_success() {
        when(branchRepository.existsById(10L)).thenReturn(Mono.just(true));
        when(productRepository.save(any(ProductEntity.class))).thenReturn(Mono.just(productEntity));

        StepVerifier.create(productService.addProduct(10L, "Big Mac", 50))
                .expectNextMatches(p -> p.getId().equals(100L))
                .verifyComplete();
    }

    @Test
    @DisplayName("getTopProducts - success")
    void getTopProducts_success() {
        TopProductDTO topMock = TopProductDTO.builder()
                .productId(100L).productName("Big Mac").stock(50).branchId(10L).branchName("Centro").build();
        
        when(productRepository.findTopProductsByFranchiseId(1L)).thenReturn(Flux.just(topMock));

        StepVerifier.create(productService.getTopProducts(1L))
                .expectNext(topMock)
                .verifyComplete();
    }
}