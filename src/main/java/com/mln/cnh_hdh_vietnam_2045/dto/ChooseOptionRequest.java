package com.mln.cnh_hdh_vietnam_2045.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO Request: Chọn EventOption phản ứng với sự kiện
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChooseOptionRequest {

    @NotNull(message = "eventOptionId không được để trống")
    @Positive(message = "eventOptionId phải là số dương")
    private Long eventOptionId;
}
