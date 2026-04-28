package com.accenture.franchise.web.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TopProductResponse {
    private Long productId;
    private String productName;
    private Integer stock;
    private Long branchId;
    private String branchName;
}
