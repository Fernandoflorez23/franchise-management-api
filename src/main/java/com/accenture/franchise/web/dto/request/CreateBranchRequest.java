package com.accenture.franchise.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateBranchRequest {

    @NotBlank(message = "El nombre de la sucursal no puede estar vacío")
    private String name;

}