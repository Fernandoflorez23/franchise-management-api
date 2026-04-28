package com.accenture.franchise.application.service;

import com.accenture.franchise.domain.exception.FranchiseNotFoundException;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.infrastructure.persistence.entity.FranchiseEntity;
import com.accenture.franchise.infrastructure.persistence.r2dbc.FranchiseR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class FranchiseService {

    private final FranchiseR2dbcRepository franchiseRepository;

    public Flux<Franchise> getAllFranchises() {
        return franchiseRepository.findAll()
                .map(this::mapToDomain);
    }

    public Mono<Franchise> addFranchise(String name) {
        FranchiseEntity entity = FranchiseEntity.builder()
                .name(name)
                .build();
        
        return franchiseRepository.save(entity)
                .map(this::mapToDomain);
    }

    public Mono<Franchise> updateFranchiseName(Long franchiseId, String newName) {
        return franchiseRepository.updateNameById(franchiseId, newName)
                .flatMap(updatedRows -> {
                    if (updatedRows == 0) {
                        return Mono.error(new FranchiseNotFoundException(franchiseId));
                    }
                    return franchiseRepository.findById(franchiseId)
                            .map(this::mapToDomain);
                });
    }

    // Mapper manual para no depender de librerías externas
    private Franchise mapToDomain(FranchiseEntity entity) {
        return Franchise.builder()
                .id(entity.getId())
                .name(entity.getName())
                .build();
    }
}