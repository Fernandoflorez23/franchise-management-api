package com.accenture.franchise.application.service;

import com.accenture.franchise.domain.exception.FranchiseNotFoundException;
import com.accenture.franchise.infrastructure.persistence.entity.FranchiseEntity;
import com.accenture.franchise.infrastructure.persistence.r2dbc.FranchiseR2dbcRepository;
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
@DisplayName("FranchiseService unit tests")
class FranchiseServiceTest {

    @Mock private FranchiseR2dbcRepository franchiseRepository;
    @InjectMocks private FranchiseService franchiseService;
    
    private FranchiseEntity franchiseEntity;

    @BeforeEach
    void setUp() {
        franchiseEntity = FranchiseEntity.builder().id(1L).name("McDonalds").build();
    }

    @Test
    @DisplayName("getAllFranchises - success")
    void getAllFranchises_success() {
        when(franchiseRepository.findAll()).thenReturn(Flux.just(franchiseEntity));

        StepVerifier.create(franchiseService.getAllFranchises())
                .expectNextMatches(f -> f.getId().equals(1L) && f.getName().equals("McDonalds"))
                .verifyComplete();
    }

    @Test
    @DisplayName("addFranchise - success")
    void addFranchise_success() {
        when(franchiseRepository.save(any(FranchiseEntity.class))).thenReturn(Mono.just(franchiseEntity));

        StepVerifier.create(franchiseService.addFranchise("McDonalds"))
                .expectNextMatches(f -> f.getId().equals(1L))
                .verifyComplete();
    }

    @Test
    @DisplayName("updateFranchiseName - success")
    void updateFranchiseName_success() {
        when(franchiseRepository.updateNameById(1L, "Burger King")).thenReturn(Mono.just(1));
        
        FranchiseEntity updatedEntity = FranchiseEntity.builder().id(1L).name("Burger King").build();
        when(franchiseRepository.findById(1L)).thenReturn(Mono.just(updatedEntity));

        StepVerifier.create(franchiseService.updateFranchiseName(1L, "Burger King"))
                .expectNextMatches(f -> f.getName().equals("Burger King"))
                .verifyComplete();
    }
}