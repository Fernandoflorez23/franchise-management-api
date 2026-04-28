package com.accenture.franchise.application.service.impl;

import com.accenture.franchise.application.service.BranchService;
import com.accenture.franchise.domain.exception.FranchiseNotFoundException;
import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.infrastructure.persistence.entity.BranchEntity;
import com.accenture.franchise.infrastructure.persistence.r2dbc.BranchR2dbcRepository;
import com.accenture.franchise.infrastructure.persistence.r2dbc.FranchiseR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {

    private final BranchR2dbcRepository branchRepository;
    private final FranchiseR2dbcRepository franchiseRepository;

    @Override
    public Mono<Branch> addBranch(Long franchiseId, String name) {
        // Primero validamos si la franquicia existe
        return franchiseRepository.existsById(franchiseId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new FranchiseNotFoundException(franchiseId));
                    }
                    // Si existe, creamos la entidad
                    BranchEntity entity = BranchEntity.builder()
                            .name(name)
                            .franchiseId(franchiseId)
                            .build();

                    return branchRepository.save(entity)
                            .map(saved -> Branch.builder()
                                    .id(saved.getId())
                                    .name(saved.getName())
                                    .franchiseId(saved.getFranchiseId())
                                    .build());
                });
    }

    @Override
    public Mono<Branch> updateBranchName(Long branchId, String name) {
        return branchRepository.updateNameById(branchId, name)
                .flatMap(updatedRows -> {
                    if (updatedRows == 0) {
                        return Mono.error(new RuntimeException("Branch not found"));
                    }
                    // Buscamos la entidad actualizada para retornar el objeto completo
                    return branchRepository.findById(branchId)
                            .map(b -> Branch.builder()
                                    .id(b.getId())
                                    .name(b.getName())
                                    .franchiseId(b.getFranchiseId())
                                    .build());
                });
    }
}