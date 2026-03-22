package com.mln.cnh_hdh_vietnam_2045.entity;

import com.mln.cnh_hdh_vietnam_2045.entity.enums.RegionType;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entity: Trạng thái từng vùng lãnh thổ trong một phiên game
 *
 * Việt Nam được chia thành 8 vùng kinh tế - địa lý.
 * Mỗi vùng có T_urban, T_agri, công nghiệp hóa riêng.
 * Chỉ số tổng quốc trong GameSession = tổng hợp từ tất cả RegionState.
 *
 * Quan hệ: ManyToOne GameSession (nhiều vùng thuộc 1 phiên game)
 */
@Entity
@Table(name = "region_states")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegionState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Phiên game chứa vùng này
     * ManyToOne: nhiều RegionState thuộc 1 GameSession
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private GameSession gameSession;

    /** Loại vùng địa lý (8 vùng của Việt Nam) */
    @Enumerated(EnumType.STRING)
    @Column(name = "region_type", nullable = false)
    private RegionType regionType;

    /** Tên hiển thị của vùng (tiếng Việt) */
    @Column(name = "region_name", nullable = false, length = 100)
    private String regionName;

    // ==================== CHỈ SỐ RIÊNG CỦA VÙNG ====================

    /**
     * Mức đô thị hóa của vùng (T_urban, 0-100)
     * Cao ở Đông Nam Bộ, thấp ở Tây Bắc, Tây Nguyên
     */
    @Column(name = "t_urban", nullable = false)
    private int tUrban;

    /**
     * Mức hiện đại hóa nông nghiệp của vùng (T_agri, 0-100)
     * Cao ở ĐBSCL, ĐBSH - vựa lúa của cả nước
     */
    @Column(name = "t_agri", nullable = false)
    private int tAgri;

    /**
     * Mức công nghiệp hóa của vùng (0-100)
     * Ảnh hưởng đến chỉ số I (Industrialization) tổng quốc
     */
    @Column(name = "industrialization", nullable = false)
    private int industrialization;

    /**
     * Dân số vùng (đơn vị: triệu người)
     * Dùng tính ngân sách: Budget += sum(population) × 10
     */
    @Column(name = "population", nullable = false)
    private double population;

    /**
     * Thiệt hại môi trường tại vùng (0-100)
     * Tổng hợp lên environmentalDamage của GameSession
     */
    @Column(name = "environmental_damage", nullable = false)
    private int environmentalDamage;
}
