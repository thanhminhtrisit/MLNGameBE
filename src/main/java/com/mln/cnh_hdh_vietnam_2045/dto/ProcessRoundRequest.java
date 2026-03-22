package com.mln.cnh_hdh_vietnam_2045.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO Request: POST /api/play/{sessionId}
 * Body gửi lên khi người chơi chọn Policy trong một round.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcessRoundRequest {

    /**
     * ID của Policy người chơi chọn.
     * Phải khớp với một Policy trong DB có budget đủ chi trả.
     */
    @NotNull(message = "policyId không được để trống")
    @Positive(message = "policyId phải là số dương")
    private Long policyId;
}
