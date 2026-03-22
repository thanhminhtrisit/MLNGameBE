package com.mln.cnh_hdh_vietnam_2045.entity;

import com.mln.cnh_hdh_vietnam_2045.entity.enums.PolicyCategory;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entity: Chính sách - lựa chọn của người chơi mỗi round
 *
 * Người chơi chọn 1 chính sách mỗi round.
 * Chính sách có chi phí ngân sách và tác động lên các chỉ số game.
 * moralJustification: lý luận XHCN giải thích tại sao chính sách này đúng đắn.
 */
@Entity
@Table(name = "policies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên chính sách */
    @Column(nullable = false, length = 200)
    private String name;

    /** Mô tả chi tiết nội dung chính sách */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Lý giải đạo đức / chính trị theo quan điểm XHCN - MLN
     * Ví dụ: "Phù hợp quy luật LLSX phát triển trước, QHSX phải thích ứng theo"
     */
    @Column(name = "moral_justification", columnDefinition = "TEXT")
    private String moralJustification;

    /** Phân loại chính sách theo lĩnh vực */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PolicyCategory category;

    /**
     * Chi phí ngân sách để thực hiện chính sách
     * Người chơi phải có đủ budget mới chọn được
     */
    @Column(name = "cost", nullable = false)
    private int cost;

    // ==================== TÁC ĐỘNG LÊN CHỈ SỐ GAME ====================

    /** Thay đổi T_urban (đô thị hóa): +/- */
    @Column(name = "t_urban_effect", nullable = false)
    private int tUrbanEffect;

    /** Thay đổi T_agri (HĐH nông nghiệp): +/- */
    @Column(name = "t_agri_effect", nullable = false)
    private int tAgriEffect;

    /** Thay đổi mức công nghiệp hóa (I): +/- */
    @Column(name = "industrialization_effect", nullable = false)
    private int industrializationEffect;

    /**
     * Thay đổi thiệt hại môi trường: +/-
     * Chính sách CN nặng: +, Chính sách xanh: -
     */
    @Column(name = "environmental_damage_effect", nullable = false)
    private int environmentalDamageEffect;

    /**
     * Thay đổi ngân sách (ngoài chi phí): +/-
     * Ví dụ: "Cải cách thuế" có thể tăng ngân sách thêm
     */
    @Column(name = "budget_effect", nullable = false)
    private int budgetEffect;
}
