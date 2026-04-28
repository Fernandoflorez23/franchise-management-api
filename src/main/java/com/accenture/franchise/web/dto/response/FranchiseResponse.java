package com.accenture.franchise.web.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FranchiseResponse {
    private Long id;
    private String name;
}
