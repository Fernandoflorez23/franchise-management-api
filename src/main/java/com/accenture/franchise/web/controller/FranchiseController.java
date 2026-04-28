package com.accenture.franchise.web.controller;

import com.accenture.franchise.application.service.FranchiseService;
import com.accenture.franchise.web.dto.request.CreateFranchiseRequest;
import com.accenture.franchise.web.dto.request.UpdateNameRequest;
import com.accenture.franchise.web.dto.response.FranchiseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor // <-- ¡ESTA ES LA LÍNEA QUE FALTA PARA ARREGLAR EL ERROR!
@Tag(name = "Franquicias", description = "Endpoints para gestión de franquicias")
public class FranchiseController {

    private final FranchiseService franchiseService;

    // STEP 4: GET all franchises endpoint
    @GetMapping
    @Operation(summary = "Obtener todas las franquicias", description = "Retorna una lista de todas las franquicias")
    public Flux<FranchiseResponse> getAllFranchises() {
        return franchiseService.getAllFranchises()
                .map(f -> FranchiseResponse.builder()
                        .id(f.getId())
                        .name(f.getName())
                        .build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> addFranchise(@Valid @RequestBody CreateFranchiseRequest request) {
        return franchiseService.addFranchise(request.getName())
                .map(f -> FranchiseResponse.builder()
                        .id(f.getId())
                        .name(f.getName())
                        .build());
    }

    @PatchMapping("/{franchiseId}/name")
    public Mono<FranchiseResponse> updateName(
            @PathVariable Long franchiseId,
            @Valid @RequestBody UpdateNameRequest request) {
        return franchiseService.updateFranchiseName(franchiseId, request.getName())
                .map(f -> FranchiseResponse.builder()
                        .id(f.getId())
                        .name(f.getName())
                        .build());
    }
}
