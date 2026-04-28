package com.accenture.franchise.application.service;

import com.accenture.franchise.domain.model.Branch;
import reactor.core.publisher.Mono;

public interface BranchService {
    Mono<Branch> addBranch(Long franchiseId, String name);
    Mono<Branch> updateBranchName(Long branchId, String name);
}