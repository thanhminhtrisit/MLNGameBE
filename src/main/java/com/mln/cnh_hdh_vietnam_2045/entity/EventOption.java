package com.mln.cnh_hdh_vietnam_2045.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity: Lựa chọn khi xử lý sự kiện
 *
 * Mỗi GameEvent có nhiều EventOption.
 * Người chơi phải chọn 1 option → áp dụng tác động tương ứng.
 * Mỗi option có moralJustification riêng theo quan điểm XHCN.
 *
 * Quan hệ: ManyToOne GameEvent (nhiều option thuộc 1 sự kiện)
 */
@Entity
@Table(name = "event_options")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Sự kiện cha chứa lựa chọn này
     * ManyToOne: nhiều option thuộc 1 GameEvent
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private GameEvent gameEvent;

    /** Nội dung lựa chọn hiển thị cho người chơi */
    @Column(name = "option_text", columnDefinition = "TEXT", nullable = false)
    private String optionText;

    /**
     * Lý giải đạo đức / chính trị theo quan điểm XHCN
     * Hiển thị sau khi người chơi chọn để giáo dục nhận thức
     */
    @Column(name = "moral_justification", columnDefinition = "TEXT")
    private String moralJustification;

    // ==================== TÁC ĐỘNG KHI CHỌN OPTION NÀY ====================

    /** Thay đổi T_urban: +/- */
    @Column(name = "t_urban_effect", nullable = false)
    private int tUrbanEffect;

    /** Thay đổi T_agri: +/- */
    @Column(name = "t_agri_effect", nullable = false)
    private int tAgriEffect;

    /** Thay đổi mức công nghiệp hóa (I): +/- */
    @Column(name = "industrialization_effect", nullable = false)
    private int industrializationEffect;

    /** Thay đổi thiệt hại môi trường: +/- */
    @Column(name = "environmental_damage_effect", nullable = false)
    private int environmentalDamageEffect;

    /** Thay đổi ngân sách: +/- */
    @Column(name = "budget_effect", nullable = false)
    private int budgetEffect;

    /**
     * Tác động trực tiếp lên Stability (nếu có)
     * Hầu hết = 0 (Stability được tính lại theo công thức)
     * Một số event đặc biệt có thể tác động thẳng vào Stability
     */
    @Column(name = "stability_direct_effect", nullable = false)
    private double stabilityDirectEffect;
}
