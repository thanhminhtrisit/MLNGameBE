package com.mln.cnh_hdh_vietnam_2045.dto;

import com.mln.cnh_hdh_vietnam_2045.entity.GameSession;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.EndingType;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.GameStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO Response: Toàn bộ trạng thái game hiện tại
 * Trả về sau mỗi hành động (chọn policy, xử lý event) hoặc khi GET state
 *
 * ==================== CÔNG THỨC CỐT LÕI ====================
 *   T       = T_urban, T_agri (mức chuyển đổi)
 *   P       = Population (dân số, dùng tính ngân sách)
 *   E       = Equality = 100 - (Gap × gapFactor) - environmentalDamage
 *   I       = Industrialization (công nghiệp hóa tổng quốc)
 *   Gap     = |T_urban - T_agri|
 *   S       = Stability = (E × 0.7) - (Gap × 0.3)
 *   Budget  = Ngân sách hiện tại
 *   Labor   = Lực lượng lao động
 * ===========================================================
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GameStateDTO {

    /** ID phiên game */
    private Long sessionId;

    /** Tên người chơi */
    private String playerName;

    /** ID avatar người chơi ("ntd", "tts", "vvk", "ldc", "nvl", "ntb") */
    private String avatarId;

    /** Round hiện tại (1 - 15) */
    private int currentRound;

    /** Tổng số round tối đa */
    private int maxRounds;

    // ==================== CHỈ SỐ T - CHUYỂN ĐỔI ====================

    /**
     * T_urban: Mức độ đô thị hóa / công nghiệp hóa đô thị (0-100)
     * Tăng khi chọn chính sách đô thị, giảm khi thiếu đầu tư
     */
    private int tUrban;

    /**
     * T_agri: Mức độ hiện đại hóa nông nghiệp (0-100)
     * Tăng khi chọn chính sách nông nghiệp
     */
    private int tAgri;

    // ==================== CHỈ SỐ P - DÂN SỐ ====================

    /**
     * P: Tổng dân số (triệu người)
     * Dùng tính ngân sách mỗi round: Budget += P × 10 (hoặc × 15)
     */
    private double population;

    // ==================== CHỈ SỐ E - BÌNH ĐẲNG ====================

    /**
     * E: Equality = 100 - (Gap × gapFactor) - environmentalDamage
     * Phản ánh mức độ bình đẳng xã hội
     * Nếu E < 40 → SOCIAL_INSTABILITY (Ending 3)
     */
    private double equality;

    // ==================== CHỈ SỐ I - CÔNG NGHIỆP HÓA ====================

    /**
     * I: Mức độ công nghiệp hóa tổng quốc (0-100)
     * Tổng hợp từ các vùng
     * Nếu I < 20 → ECONOMIC_CRISIS (Ending 2)
     */
    private int industrialization;

    // ==================== GAP - CHÊNH LỆCH ====================

    /**
     * Gap = |T_urban - T_agri|
     * Phản ánh mất cân bằng giữa CNH đô thị và HĐH nông thôn
     * Gap lớn → Equality giảm → Stability giảm
     */
    private int gap;

    /** Hệ số tác động của Gap lên Equality */
    private double gapFactor;

    // ==================== CHỈ SỐ S - ỔN ĐỊNH ====================

    /**
     * S: Stability = (E × 0.7) - (Gap × 0.3)
     * Chỉ số ổn định xã hội tổng hợp
     * Nếu S < -20 → STABILITY_COLLAPSE (Ending 4) - Game Over ngay!
     */
    private double stability;

    // ==================== NGÂN SÁCH ====================

    /**
     * Budget: Ngân sách quốc gia hiện tại
     * Tăng mỗi round: Budget += population × 10 (hoặc × 15 tùy config)
     * Giảm khi chọn chính sách có cost
     */
    private int budget;

    /**
     * Ngân sách sẽ nhận vào đầu round tiếp theo
     * budgetIncome = population × 10 (hoặc × 15)
     */
    private int budgetIncome;

    // ==================== LAO ĐỘNG ====================

    /**
     * Labor: Lực lượng lao động (triệu người)
     * Tính từ dân số trong độ tuổi lao động
     * Ảnh hưởng đến tốc độ tăng I và T
     */
    private int labor;

    // ==================== MÔI TRƯỜNG ====================

    /** Thiệt hại môi trường tích lũy (0-100) */
    private int environmentalDamage;

    // ==================== TRẠNG THÁI GAME ====================

    /** Trạng thái game: IN_PROGRESS / GAME_OVER */
    private GameStatus status;

    /**
     * Kết cục game (null khi đang chơi)
     * Được set khi status = GAME_OVER
     */
    private EndingType endingType;

    /**
     * Sự kiện đang chờ xử lý (nếu có)
     * Người chơi phải chọn EventOption trước khi tiếp tục
     */
    private EventDTO pendingEvent;

    /**
     * Danh sách trạng thái 8 vùng lãnh thổ
     * Hiển thị bản đồ vùng cho frontend
     */
    private List<RegionDTO> regions;

    // ==================== STATIC FACTORY ====================

    /**
     * Tạo GameStateDTO từ GameSession entity
     * Regions và pendingEvent phải set thêm sau
     */
    public static GameStateDTO fromEntity(GameSession session) {
        return GameStateDTO.builder()
                .sessionId(session.getId())
                .playerName(session.getUser().getUsername())
                .avatarId(session.getAvatarId())
                .currentRound(session.getCurrentRound())
                .maxRounds(15)
                .tUrban(session.getTUrban())
                .tAgri(session.getTAgri())
                .equality(session.getEquality())
                .industrialization(session.getIndustrialization())
                .gap(session.getGap())
                .gapFactor(session.getGapFactor())
                .stability(session.getStability())
                .budget(session.getBudget())
                .environmentalDamage(session.getEnvironmentalDamage())
                .status(session.getStatus())
                .endingType(session.getEndingType())
                .build();
    }
}
