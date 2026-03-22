package com.mln.cnh_hdh_vietnam_2045.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO: Dữ liệu biểu đồ radar (spider chart) cho màn hình kết cục
 * Sub-DTO dùng trong EndingDTO
 *
 * Frontend vẽ biểu đồ radar 6 trục để tổng kết thành tích người chơi.
 * Tất cả giá trị đã được chuẩn hóa về thang 0-100.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RadarDataDTO {

    /**
     * Trục 1: Mức công nghiệp hóa cuối game (I)
     * Phản ánh thành tựu CNH
     */
    private int industrialization;

    /**
     * Trục 2: Chỉ số Bình đẳng cuối game (E)
     * Phản ánh công bằng xã hội
     */
    private int equality;

    /**
     * Trục 3: Mức đô thị hóa (T_urban)
     * Phản ánh mức độ đô thị hóa đạt được
     */
    private int tUrban;

    /**
     * Trục 4: Mức HĐH nông nghiệp (T_agri)
     * Phản ánh phát triển nông thôn
     */
    private int tAgri;

    /**
     * Trục 5: Điểm môi trường = 100 - environmentalDamage
     * Cao = bảo vệ môi trường tốt, Thấp = hủy hoại môi trường
     */
    private int environmentalScore;

    /**
     * Trục 6: Chỉ số Ổn định (S) đã chuẩn hóa về 0-100
     * Công thức chuẩn hóa: stabilityNormalized = clamp((S + 20) / 120 × 100, 0, 100)
     * (S dao động từ -20 đến 100)
     */
    private int stabilityNormalized;
}
