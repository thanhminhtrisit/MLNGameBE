package com.mln.cnh_hdh_vietnam_2045.entity;

import com.mln.cnh_hdh_vietnam_2045.entity.enums.EndingType;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.GameStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity: Phiên chơi game CNH-HĐH Việt Nam 2045
 *
 * ==================== CÔNG THỨC CỐT LÕI ====================
 *   Gap     = |T_urban - T_agri|
 *   E       = 100 - (Gap × gapFactor) - environmentalDamage
 *   S       = (E × 0.7) - (Gap × 0.3)         → S < -20 = Game Over (Ending 4)
 *   T       = (T_urban + T_agri) / 2           → Tech Level tổng hợp
 *   P       = (T × w1) + (innovation × w2) - (socialUnrest × w3)
 *   Budget  += P × 10 (mỗi round)
 *
 * ==================== 4 ENDING ====================
 *   1. CNH-HĐH Thành công:         T_urban≥80, innovation≥60, E≥65, Gap≤25
 *   2. Phát triển không đồng đều:   T_urban≥70, Gap≥50, E<40
 *   3. Bẫy lệ thuộc:               P≥70, innovation<30
 *   4. Sụp đổ hệ thống:            S < -20 (bất kỳ lúc nào)
 * ===========================================================
 */
@Entity
@Table(name = "game_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GameSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Người chơi sở hữu phiên này */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User user;

    /** ID avatar người chơi đã chọn ("ntd", "tts", "vvk", "ldc", "nvl", "ntb") */
    @Column(name = "avatar_id", nullable = false)
    private String avatarId;

    /** Round hiện tại (1 - 15) */
    @Column(name = "current_round", nullable = false)
    private int currentRound;

    // ==================== NGÂN SÁCH ====================

    /**
     * Ngân sách (Budget)
     * Mỗi round tăng: Budget += P × 10
     * Giảm khi thực hiện chính sách
     */
    @Column(name = "budget", nullable = false)
    private int budget;

    // ==================== CHỈ SỐ CÔNG NGHỆ ====================

    /**
     * T_urban: Mức công nghệ / đô thị hóa (0-100)
     * Tăng khi đầu tư vào hạ tầng số, khu công nghiệp đô thị
     */
    @Column(name = "t_urban", nullable = false)
    private int tUrban;

    /**
     * T_agri: Mức công nghệ nông nghiệp / nông thôn (0-100)
     * Tăng khi đầu tư vào cơ giới hóa, số hóa nông thôn
     */
    @Column(name = "t_agri", nullable = false)
    private int tAgri;

    /**
     * Tech Level tổng hợp: T = (T_urban + T_agri) / 2
     * Dùng trong công thức tính P
     * Được tính lại sau mỗi action
     */
    @Column(name = "tech_level", nullable = false)
    private double techLevel;

    /**
     * Industrialization (I): Chỉ số công nghiệp hóa / tự chủ công nghệ quốc gia (0-100)
     * Tăng khi đầu tư R&D, đào tạo kỹ sư nội địa, chính sách FDI có R&D
     * I < 25  → kích hoạt Random Event "Bẫy bản quyền"
     * I < 30  → kích hoạt Random Event "Cơn sốt gia công giá rẻ"
     * P ≥ 70 AND I < 30  →  Ending 3 (Bẫy lệ thuộc)
     * I ≥ 60  là điều kiện cần để đạt Ending 1 (CNH-HĐH thành công)
     *
     * DB column: "innovation" (giữ tên cũ để tương thích schema)
     */
    @Column(name = "innovation", nullable = false)
    private int industrialization;

    /**
     * Productivity (P): Năng suất tổng hợp
     * P = (techLevel × w1) + (innovation × w2) - (socialUnrest × w3)
     * Budget mỗi round += P × 10
     */
    @Column(name = "productivity", nullable = false)
    private double productivity;

    // ==================== CHỈ SỐ XÃ HỘI ====================

    /**
     * Environmental Damage: Thiệt hại môi trường tích lũy (0-100)
     * Tăng khi dùng chính sách công nghiệp nặng, thiếu quản lý
     * Ảnh hưởng trực tiếp vào công thức E
     */
    @Column(name = "environmental_damage", nullable = false)
    private int environmentalDamage;

    /**
     * Gap = |T_urban - T_agri|
     * Chênh lệch công nghệ đô thị - nông thôn
     * Gap > 50 → kích hoạt "Ly hương ồ ạt"
     */
    @Column(name = "gap", nullable = false)
    private int gap;

    /** Gap Factor: hệ số khuếch đại của Gap lên E (mặc định 0.5) */
    @Column(name = "gap_factor", nullable = false)
    private double gapFactor;

    /**
     * Equality (E) = 100 - (Gap × gapFactor) - environmentalDamage
     * Chỉ số bình đẳng xã hội
     * E < 40 → nhiều random event kích hoạt
     * E ≤ 10 → "Bạo động giai cấp"
     */
    @Column(name = "equality", nullable = false)
    private double equality;

    /**
     * Social Unrest: Bất ổn xã hội = max(0, 100 - E)
     * Dùng trong công thức P
     * Được tính lại sau mỗi lần E thay đổi
     */
    @Column(name = "social_unrest", nullable = false)
    private int socialUnrest;

    /**
     * Stability (S) = (E × 0.7) - (Gap × 0.3)
     * Chỉ số ổn định hệ thống
     * S < -20 → STABILITY_COLLAPSE (Ending 4, Game Over ngay!)
     */
    @Column(name = "stability", nullable = false)
    private double stability;

    // ==================== TRẠNG THÁI GAME ====================

    /** Trạng thái: IN_PROGRESS / GAME_OVER */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameStatus status;

    /**
     * Kết cục (null khi đang chơi):
     * PROSPERITY / UNEVEN_DEVELOPMENT / DEPENDENCY_TRAP / STABILITY_COLLAPSE
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "ending_type")
    private EndingType endingType;

    /**
     * ID của sự kiện đang chờ người chơi chọn option
     * null = không có sự kiện pending
     * Không null = người chơi phải gọi chooseEventOption trước khi processRound
     */
    @Column(name = "pending_event_id")
    private Long pendingEventId;

    // ==================== QUAN HỆ ====================

    /** 4 vùng chiến lược: Urban, Agri, Industry, RD */
    @OneToMany(mappedBy = "gameSession", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<RegionState> regionStates;

    /** Nhật ký toàn bộ hành động trong phiên */
    @OneToMany(mappedBy = "gameSession", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<ActionLog> actionLogs;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
