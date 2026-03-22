package com.mln.cnh_hdh_vietnam_2045.entity;

import com.mln.cnh_hdh_vietnam_2045.entity.enums.ActionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entity: Nhật ký hành động trong phiên game
 *
 * Ghi lại mỗi lần người chơi:
 * 1. Chọn một Policy (POLICY_CHOICE)
 * 2. Chọn một EventOption để phản ứng với sự kiện (EVENT_OPTION_CHOICE)
 *
 * Lưu snapshot trạng thái SAU KHI áp dụng hành động để:
 * - Hiển thị lịch sử chơi
 * - Phân tích quá trình ra quyết định của người chơi
 * - Debug logic game
 *
 * Quan hệ: ManyToOne GameSession (nhiều log thuộc 1 phiên)
 */
@Entity
@Table(name = "action_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Phiên game chứa hành động này
     * ManyToOne: nhiều ActionLog thuộc 1 GameSession
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private GameSession gameSession;

    /** Round xảy ra hành động */
    @Column(name = "round_number", nullable = false)
    private int roundNumber;

    /** Loại hành động: chọn policy hay chọn event option */
    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private ActionType actionType;

    /**
     * Chính sách đã chọn (null nếu là EVENT_OPTION_CHOICE)
     * ManyToOne: không xóa Policy khi xóa log
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Policy policy;

    /**
     * Lựa chọn sự kiện đã chọn (null nếu là POLICY_CHOICE)
     * ManyToOne: không xóa EventOption khi xóa log
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_option_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EventOption eventOption;

    // ==================== SNAPSHOT TRẠNG THÁI SAU HÀNH ĐỘNG ====================

    /** Ngân sách sau hành động */
    @Column(name = "budget_after", nullable = false)
    private int budgetAfter;

    /** T_urban sau hành động */
    @Column(name = "t_urban_after", nullable = false)
    private int tUrbanAfter;

    /** T_agri sau hành động */
    @Column(name = "t_agri_after", nullable = false)
    private int tAgriAfter;

    /** Mức công nghiệp hóa (I) sau hành động */
    @Column(name = "industrialization_after", nullable = false)
    private int industrializationAfter;

    /** Thiệt hại môi trường sau hành động */
    @Column(name = "environmental_damage_after", nullable = false)
    private int environmentalDamageAfter;

    /** Gap = |T_urban - T_agri| sau hành động */
    @Column(name = "gap_after", nullable = false)
    private int gapAfter;

    /** Equality = 100 - (Gap × gapFactor) - environmentalDamage sau hành động */
    @Column(name = "equality_after", nullable = false)
    private double equalityAfter;

    /** Stability = (equality × 0.7) - (gap × 0.3) sau hành động */
    @Column(name = "stability_after", nullable = false)
    private double stabilityAfter;

    /** Thời điểm ghi log */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
