package com.mln.cnh_hdh_vietnam_2045.dto;

import com.mln.cnh_hdh_vietnam_2045.entity.GameSession;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.EndingType;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.GameStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO Response: Thông tin phiên game dùng cho trang quản trị (Admin)
 *
 * Hiển thị bảng tổng hợp tất cả phiên chơi:
 * - Danh sách người chơi và trạng thái
 * - Chỉ số cuối game để phân tích
 * - Thống kê round, hành động
 *
 * Không bao gồm dữ liệu nhạy cảm (password hash, email...)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminSessionDTO {

    /** ID phiên game */
    private Long sessionId;

    /** ID người chơi */
    private Long userId;

    /** Tên người chơi */
    private String playerName;

    /** Round hiện tại / round kết thúc */
    private int currentRound;

    /** Trạng thái phiên: IN_PROGRESS / GAME_OVER */
    private GameStatus status;

    /**
     * Kết cục (null nếu đang chơi)
     * PROSPERITY / ECONOMIC_CRISIS / SOCIAL_INSTABILITY / STABILITY_COLLAPSE
     */
    private EndingType endingType;

    // ==================== CHỈ SỐ CUỐI GAME ====================

    /** Chỉ số Stability cuối game */
    private double stability;

    /** Chỉ số Equality cuối game */
    private double equality;

    /** Gap = |T_urban - T_agri| cuối game */
    private int gap;

    /** Mức công nghiệp hóa cuối game */
    private int industrialization;

    /** Ngân sách còn lại */
    private int budget;

    /** Thiệt hại môi trường */
    private int environmentalDamage;

    /** T_urban cuối game */
    private int tUrban;

    /** T_agri cuối game */
    private int tAgri;

    // ==================== THỐNG KÊ ====================

    /**
     * Tổng số hành động đã thực hiện (chọn policy + chọn event option)
     * Set thêm sau từ ActionLogRepository.countByGameSessionId()
     */
    private int totalActions;

    /**
     * Điểm tổng kết (0-100), null nếu đang chơi
     * Dùng để xếp hạng
     */
    private Integer finalScore;

    // ==================== THỜI GIAN ====================

    /** Thời điểm bắt đầu phiên */
    private LocalDateTime createdAt;

    /** Thời điểm cập nhật cuối (= thời điểm kết thúc nếu GAME_OVER) */
    private LocalDateTime updatedAt;

    /** Chuyển đổi từ Entity sang DTO (totalActions và finalScore set thêm sau) */
    public static AdminSessionDTO fromEntity(GameSession session) {
        return AdminSessionDTO.builder()
                .sessionId(session.getId())
                .userId(session.getUser().getId())
                .playerName(session.getUser().getUsername())
                .currentRound(session.getCurrentRound())
                .status(session.getStatus())
                .endingType(session.getEndingType())
                .stability(session.getStability())
                .equality(session.getEquality())
                .gap(session.getGap())
                .industrialization(session.getIndustrialization())
                .budget(session.getBudget())
                .environmentalDamage(session.getEnvironmentalDamage())
                .tUrban(session.getTUrban())
                .tAgri(session.getTAgri())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build();
    }
}
