package com.accenture.franchise.web.controller;

import com.accenture.franchise.application.service.BranchService;
import com.accenture.franchise.web.dto.request.CreateBranchRequest;
import com.accenture.franchise.web.dto.request.UpdateNameRequest;
import com.accenture.franchise.web.dto.response.BranchResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @PostMapping("/franchises/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<BranchResponse> addBranch(
            @PathVariable Long franchiseId,
            @Valid @RequestBody CreateBranchRequest request) {
        return branchService.addBranch(franchiseId, request.getName())
                .map(b -> BranchResponse.builder()
                        .id(b.getId())
                        .name(b.getName())
                        .franchiseId(b.getFranchiseId())
                        .build());
    }

    @PatchMapping("/branches/{branchId}/name")
    public Mono<BranchResponse> updateName(
            @PathVariable Long branchId,
            @Valid @RequestBody UpdateNameRequest request) {
        return branchService.updateBranchName(branchId, request.getName())
                .map(b -> BranchResponse.builder()
                        .id(b.getId())
                        .name(b.getName())
                        .franchiseId(b.getFranchiseId())
                        .build());
    }
}
