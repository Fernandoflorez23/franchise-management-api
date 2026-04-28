package com.accenture.franchise.application.service;

import com.accenture.franchise.application.service.impl.BranchServiceImpl;
import com.accenture.franchise.domain.exception.FranchiseNotFoundException;
import com.accenture.franchise.infrastructure.persistence.entity.BranchEntity;
import com.accenture.franchise.infrastructure.persistence.r2dbc.BranchR2dbcRepository;
import com.accenture.franchise.infrastructure.persistence.r2dbc.FranchiseR2dbcRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("BranchService unit tests")
class BranchServiceTest {

    @Mock private BranchR2dbcRepository branchRepository;
    @Mock private FranchiseR2dbcRepository franchiseRepository;
    
    @InjectMocks private BranchServiceImpl branchService;

    private BranchEntity branchEntity;

    @BeforeEach
    void setUp() {
        branchEntity = BranchEntity.builder().id(10L).name("Centro").franchiseId(1L).build();
    }

    @Test
    @DisplayName("addBranch - success")
    void addBranch_success() {
        when(franchiseRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(branchRepository.save(any(BranchEntity.class))).thenReturn(Mono.just(branchEntity));

        StepVerifier.create(branchService.addBranch(1L, "Centro"))
                .expectNextMatches(b -> b.getId().equals(10L) && b.getName().equals("Centro"))
                .verifyComplete();
    }

    @Test
    @DisplayName("addBranch - franchise not found")
    void addBranch_franchiseNotFound() {
        when(franchiseRepository.existsById(99L)).thenReturn(Mono.just(false));

        StepVerifier.create(branchService.addBranch(99L, "Centro"))
                .expectError(FranchiseNotFoundException.class)
                .verify();
    }
}