package com.mln.cnh_hdh_vietnam_2045.dto;

import com.mln.cnh_hdh_vietnam_2045.entity.enums.EndingType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO Response: Màn hình kết cục game
 *
 * Hiển thị khi game kết thúc (status = GAME_OVER).
 * Bao gồm:
 * - Loại kết cục (4 endings)
 * - Tiêu đề và mô tả văn học
 * - Biểu đồ radar tổng kết thành tích
 * - Nhận xét học thuật theo quan điểm MLN
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EndingDTO {

    /**
     * Loại kết cục đạt được:
     * PROSPERITY          - Ending 1: Việt Nam Thịnh Vượng 2045
     * ECONOMIC_CRISIS     - Ending 2: Khủng hoảng Kinh tế (I < 20)
     * SOCIAL_INSTABILITY  - Ending 3: Bất ổn Xã hội (E < 40)
     * STABILITY_COLLAPSE  - Ending 4: Sụp đổ Ổn định (S < -20, Game Over ngay)
     */
    private EndingType endingType;

    /**
     * Tiêu đề kết cục (ngắn gọn, ấn tượng)
     * VD: "Việt Nam Thịnh Vượng 2045!" / "Khủng hoảng Kinh tế Toàn diện"
     */
    private String title;

    /**
     * Mô tả kết cục dạng văn học
     * Kể lại diễn biến dẫn đến kết cục, bối cảnh lịch sử
     */
    private String description;

    /**
     * Round kết thúc game
     * Nếu Game Over sớm (Ending 2/3/4): < 15
     * Nếu hoàn thành (Ending 1): = 15
     */
    private int finalRound;

    /**
     * Dữ liệu biểu đồ radar 6 trục tổng kết thành tích
     * Frontend dùng để vẽ spider chart
     */
    private RadarDataDTO radarData;

    /**
     * Nhận xét học thuật theo quan điểm Mác-Lênin
     * Phân tích quá trình chơi dưới góc độ triết học MLN:
     * - Mâu thuẫn LLSX - QHSX
     * - Quy luật phát triển không đều giữa đô thị và nông thôn
     * - Biện chứng duy vật trong phát triển kinh tế
     * VD: "Sự mất cân bằng giữa T_urban và T_agri thể hiện quy luật..."
     */
    private String academicComment;

    /**
     * Điểm tổng kết (0-100)
     * Dùng để xếp hạng người chơi
     */
    private int finalScore;

    /**
     * Xếp hạng thành tích dựa trên finalScore
     * VD: "Nhà lãnh đạo xuất sắc", "Cần cải thiện", "Thảm họa quốc gia"
     */
    private String achievementRank;
}
