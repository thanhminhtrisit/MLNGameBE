package com.mln.cnh_hdh_vietnam_2045.dto;

import com.mln.cnh_hdh_vietnam_2045.entity.RegionState;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.RegionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO: Trạng thái một vùng lãnh thổ
 * Sub-DTO dùng trong GameStateDTO (list regions)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegionDTO {

    /** Loại vùng địa lý (8 vùng Việt Nam) */
    private RegionType regionType;

    /** Tên vùng tiếng Việt (VD: "Đồng bằng sông Hồng") */
    private String regionName;

    /** Mức đô thị hóa của vùng (T_urban, 0-100) */
    private int tUrban;

    /** Mức HĐH nông nghiệp của vùng (T_agri, 0-100) */
    private int tAgri;

    /** Mức công nghiệp hóa vùng (0-100) */
    private int industrialization;

    /** Dân số vùng (triệu người) */
    private double population;

    /** Thiệt hại môi trường tại vùng (0-100) */
    private int environmentalDamage;

    /** Chuyển đổi từ Entity sang DTO */
    public static RegionDTO fromEntity(RegionState region) {
        return RegionDTO.builder()
                .regionType(region.getRegionType())
                .regionName(region.getRegionName())
                .tUrban(region.getTUrban())
                .tAgri(region.getTAgri())
                .industrialization(region.getIndustrialization())
                .population(region.getPopulation())
                .environmentalDamage(region.getEnvironmentalDamage())
                .build();
    }
}
