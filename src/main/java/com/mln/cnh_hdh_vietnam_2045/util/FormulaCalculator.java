package com.mln.cnh_hdh_vietnam_2045.util;

import com.mln.cnh_hdh_vietnam_2045.entity.GameSession;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.EndingType;
import org.springframework.stereotype.Component;

/**
 * ============================================================
 *  FormulaCalculator — Toàn bộ công thức tính toán của game
 *  CNH-HĐH Việt Nam 2045
 * ============================================================
 *
 *  CÔNG THỨC CỐT LÕI:
 *
 *    Gap  = |T_urban - T_agri|
 *    E    = 100 - (Gap × Gap_Factor) - Environmental_Damage
 *    S    = (E × 0.7) - (Gap × 0.3)
 *    P    = (T × w1) + (I × w2) - (Social_Unrest × w3)
 *    B+   = P × Budget_Multiplier  (cộng vào ngân sách mỗi round)
 *
 *  ĐIỀU KIỆN GAME OVER:
 *    S < -20  →  Ending 4 (Sụp đổ hệ thống) — kiểm tra sau mỗi hành động
 * ============================================================
 */
@Component
public class FormulaCalculator {

    // ============================================================
    //  HẰNG SỐ MẶC ĐỊNH
    // ============================================================

    /** Gap_Factor mặc định: hệ số khuếch đại tác động của Gap lên Equality */
    public static final double DEFAULT_GAP_FACTOR = 0.5;

    /** Trọng số Tech Level (T) trong công thức Productivity */
    public static final double W1_TECH_LEVEL  = 0.4;

    /** Trọng số Innovation (I) trong công thức Productivity */
    public static final double W2_INNOVATION  = 0.4;

    /** Trọng số Social Unrest trong công thức Productivity (giảm P) */
    public static final double W3_SOCIAL_UNREST = 0.2;

    /** Budget Multiplier mặc định: B+ = P × 10 */
    public static final int BUDGET_MULTIPLIER_DEFAULT = 10;

    /** Budget Multiplier tăng cường: B+ = P × 15 (khi có chính sách đặc biệt) */
    public static final int BUDGET_MULTIPLIER_BOOSTED = 15;

    /** Ngưỡng Stability gây Game Over ngay (Ending 4) */
    public static final double STABILITY_GAME_OVER_THRESHOLD = -20.0;

    /** Giá trị max của một chỉ số (0-100 scale) */
    public static final int STAT_MAX = 100;

    // ============================================================
    //  1. calculateGap
    // ============================================================

    /**
     * Tính khoảng cách công nghệ giữa đô thị và nông thôn.
     *
     * Công thức:
     *   Gap = |T_urban - T_agri|
     *
     * Ý nghĩa:
     *   - Gap càng lớn → bất bình đẳng vùng miền càng cao
     *   - Gap > 50  → kích hoạt Random Event "Ly hương ồ ạt"
     *   - Gap ≥ 50 + E < 40 + T_urban ≥ 70 → Ending 2 (Đứt gãy)
     *   - Gap ≤ 25 là điều kiện cần để đạt Ending 1 (Thành công)
     *
     * @param tUrban  mức công nghệ / đô thị hóa (0–100)
     * @param tAgri   mức công nghệ / hiện đại hóa nông nghiệp (0–100)
     * @return Gap ≥ 0
     */
    public int calculateGap(int tUrban, int tAgri) {
        return Math.abs(tUrban - tAgri);
    }

    // ============================================================
    //  2. calculateEquality
    // ============================================================

    /**
     * Tính chỉ số Bình đẳng xã hội (E – Equality).
     *
     * Công thức:
     *   E = 100 - (Gap × Gap_Factor) - Environmental_Damage
     *
     * Ý nghĩa từng thành phần:
     *   - 100            : điểm bình đẳng lý tưởng (xã hội hoàn toàn công bằng)
     *   - Gap × Gap_Factor : mỗi đơn vị Gap làm giảm E đi Gap_Factor điểm
     *                        (mặc định 0.5 → Gap=40 làm E giảm 20 điểm)
     *   - Environmental_Damage : thiệt hại môi trường tích lũy kéo giảm E
     *                            (người nghèo chịu ô nhiễm nhiều nhất)
     *
     * Ngưỡng cảnh báo:
     *   E < 40  → nhiều Random Event kích hoạt (Đình công, Tẩy chay, Deepfake…)
     *   E < 30  → kích hoạt "Đình công"
     *   E ≤ 10  → kích hoạt "Bạo động giai cấp"
     *
     * @param gap               kết quả từ calculateGap()
     * @param gapFactor         hệ số khuếch đại (mặc định 0.5)
     * @param environmentalDmg  thiệt hại môi trường tích lũy (0–100)
     * @return Equality E (có thể âm nếu Gap rất lớn hoặc môi trường quá tệ)
     */
    public double calculateEquality(int gap, double gapFactor, int environmentalDmg) {
        return 100.0 - (gap * gapFactor) - environmentalDmg;
    }

    // ============================================================
    //  3. calculateStability
    // ============================================================

    /**
     * Tính chỉ số Ổn định xã hội (S – Stability).
     *
     * Công thức:
     *   S = (E × 0.7) - (Gap × 0.3)
     *
     * Ý nghĩa từng thành phần:
     *   - E × 0.7   : bình đẳng xã hội đóng góp 70% vào ổn định
     *                 (nền tảng kinh tế công bằng tạo ra ổn định lâu dài)
     *   - Gap × 0.3 : chênh lệch đô thị–nông thôn kéo giảm ổn định 30%
     *                 (bất bình đẳng vùng miền tạo ra mâu thuẫn xã hội)
     *
     * Ngưỡng quan trọng:
     *   S < -20  →  ENDING 4: Sụp đổ hệ thống — Game Over NGAY LẬP TỨC
     *               (phải kiểm tra sau mỗi hành động, ưu tiên cao nhất)
     *   S < 20   →  Random Event "Thất nghiệp 4.0", tình hình bất ổn
     *
     * @param equality  E từ calculateEquality()
     * @param gap       Gap từ calculateGap()
     * @return Stability S (thường dao động từ -60 đến 100)
     */
    public double calculateStability(double equality, int gap) {
        return (equality * 0.7) - (gap * 0.3);
    }

    // ============================================================
    //  4. calculateProductivity
    // ============================================================

    /**
     * Tính chỉ số Năng suất tổng hợp (P – Productivity).
     *
     * Công thức:
     *   P = (T × w1) + (I × w2) - (Social_Unrest × w3)
     *
     *   Trong đó:
     *     T  = Tech Level = (T_urban + T_agri) / 2  (trình độ công nghệ trung bình)
     *     I  = Innovation                            (mức tự chủ công nghệ, 0–100)
     *     Social_Unrest = max(0, 100 - E)            (bất ổn xã hội, nghịch đảo E)
     *     w1 = 0.4, w2 = 0.4, w3 = 0.2              (trọng số mặc định)
     *
     * Ý nghĩa từng thành phần:
     *   - T × w1    : công nghệ cao → năng suất cao, đóng góp 40%
     *   - I × w2    : tự chủ công nghệ → giảm chi phí bản quyền, đóng góp 40%
     *   - SU × w3   : bất ổn xã hội → đình công, tắc nghẽn sản xuất, kéo giảm 20%
     *
     * Ngưỡng quan trọng:
     *   P ≥ 70 AND I < 30  →  ENDING 3: Bẫy lệ thuộc
     *                          (năng suất cao nhưng hoàn toàn phụ thuộc công nghệ ngoại)
     *   P > 60 & E < 50    →  Random Event "Ô nhiễm nguồn nước"
     *   P > 70             →  Random Event "Rác thải điện tử"
     *
     * @param techLevel    T = (T_urban + T_agri) / 2.0
     * @param innovation   I = mức tự chủ công nghệ (0–100)
     * @param socialUnrest Social_Unrest = max(0, 100 - E)
     * @return Productivity P
     */
    public double calculateProductivity(double techLevel, int innovation, int socialUnrest) {
        return (techLevel    * W1_TECH_LEVEL)
             + (innovation   * W2_INNOVATION)
             - (socialUnrest * W3_SOCIAL_UNREST);
    }

    // ============================================================
    //  5. calculateBudgetPlus
    // ============================================================

    /**
     * Tính ngân sách thu được mỗi round (Budget+).
     *
     * Công thức:
     *   Budget+ = P × Budget_Multiplier
     *
     *   Budget_Multiplier mặc định = 10
     *   Budget_Multiplier tăng cường = 15  (khi có chính sách ưu đãi thuế)
     *
     * Ý nghĩa:
     *   - Năng suất P càng cao → thu ngân sách càng lớn
     *   - Đây là nguồn tài chính chính để thực hiện các chính sách tiếp theo
     *   - Nếu P âm (xã hội quá bất ổn) → ngân sách có thể không tăng
     *
     * Ví dụ (từ game simulation):
     *   P = 22, Multiplier = 10  →  Budget+ = 220
     *   P = 45, Multiplier = 10  →  Budget+ = 450
     *
     * @param productivity      P từ calculateProductivity()
     * @param budgetMultiplier  hệ số nhân (dùng BUDGET_MULTIPLIER_DEFAULT hoặc BOOSTED)
     * @return số ngân sách cộng thêm vào đầu round tiếp theo (≥ 0)
     */
    public int calculateBudgetPlus(double productivity, int budgetMultiplier) {
        // Budget+ không được âm — nếu P âm thì không tăng ngân sách
        double result = productivity * budgetMultiplier;
        return (int) Math.max(0, Math.round(result));
    }

    // ============================================================
    //  HELPER: Tech Level T
    // ============================================================

    /**
     * Tính Tech Level tổng hợp (T) — dùng làm đầu vào cho calculateProductivity.
     *
     * Công thức:
     *   T = (T_urban + T_agri) / 2
     *
     * Ý nghĩa:
     *   - T phản ánh trình độ công nghệ trung bình của toàn quốc
     *   - T_urban cao nhưng T_agri thấp → T trung bình, Gap lớn
     *   - Cần nâng cả hai mới tăng được T bền vững
     *
     * @param tUrban  mức công nghệ đô thị (0–100)
     * @param tAgri   mức công nghệ nông nghiệp (0–100)
     * @return Tech Level T
     */
    public double calculateTechLevel(int tUrban, int tAgri) {
        return (tUrban + tAgri) / 2.0;
    }

    // ============================================================
    //  HELPER: Social Unrest
    // ============================================================

    /**
     * Tính mức Bất ổn xã hội (Social_Unrest) — dùng trong calculateProductivity.
     *
     * Công thức:
     *   Social_Unrest = max(0, 100 - E)
     *
     * Ý nghĩa:
     *   - Nghịch đảo của Equality: E cao → SU thấp → P cao
     *   - E = 100 → SU = 0   (xã hội hoàn toàn bình đẳng, không có bất ổn)
     *   - E = 40  → SU = 60  (bất ổn cao, kéo giảm P đáng kể)
     *   - E = 0   → SU = 100 (xã hội hỗn loạn hoàn toàn)
     *
     * @param equality  E từ calculateEquality()
     * @return Social_Unrest ∈ [0, 100]
     */
    public int calculateSocialUnrest(double equality) {
        return (int) Math.max(0, 100.0 - equality);
    }

    // ============================================================
    //  HELPER: Clamp
    // ============================================================

    /**
     * Giới hạn giá trị int trong khoảng [0, 100].
     * Dùng cho T_urban, T_agri, Innovation, Environmental_Damage.
     */
    public int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }

    /**
     * Kiểm tra Stability có gây Game Over không.
     *
     * @param stability  S từ calculateStability()
     * @return true nếu S < -20 → Ending 4, Game Over ngay
     */
    public boolean isGameOver(double stability) {
        return stability < STABILITY_GAME_OVER_THRESHOLD;
    }

    // ============================================================
    //  clampStat — alias của clamp (dùng cho int value 0-100)
    // ============================================================

    /**
     * Alias của clamp(int) — giới hạn giá trị trong [0, 100].
     * Dùng trong GameServiceImpl khi áp dụng hiệu ứng policy / event option.
     */
    public int clampStat(int value) {
        return clamp(value);
    }

    // ============================================================
    //  calculateBudgetIncome — tính thu ngân sách theo dân số
    // ============================================================

    /**
     * Tính thu ngân sách mỗi round dựa trên tổng dân số.
     *
     * Công thức:
     *   BudgetIncome = population × multiplier
     *
     * Ví dụ:
     *   population = 96.9 triệu, multiplier = 10  →  income = 969
     *
     * @param population     tổng dân số (triệu người)
     * @param multiplier     hệ số nhân (BUDGET_MULTIPLIER_DEFAULT = 10)
     * @return thu ngân sách ≥ 0
     */
    public int calculateBudgetIncome(double population, int multiplier) {
        return (int) Math.max(0, Math.round(population * multiplier));
    }

    // ============================================================
    //  recalculateAll — tính lại toàn bộ chỉ số phụ thuộc công thức
    // ============================================================

    /**
     * Tính lại toàn bộ chỉ số game theo đúng thứ tự phụ thuộc:
     *   Gap  → Equality → SocialUnrest → Stability → TechLevel → Productivity
     *
     * Phải gọi sau mỗi hành động thay đổi T_urban / T_agri / environmentalDamage.
     *
     * @param session  GameSession cần cập nhật (thay đổi in-place)
     */
    public void recalculateAll(GameSession session) {
        int gap           = calculateGap(session.getTUrban(), session.getTAgri());
        double equality   = calculateEquality(gap, session.getGapFactor(), session.getEnvironmentalDamage());
        int socialUnrest  = calculateSocialUnrest(equality);
        double stability  = calculateStability(equality, gap);
        double techLevel  = calculateTechLevel(session.getTUrban(), session.getTAgri());
        double productivity = calculateProductivity(techLevel, session.getIndustrialization(), socialUnrest);

        session.setGap(gap);
        session.setEquality(equality);
        session.setSocialUnrest(socialUnrest);
        session.setStability(stability);
        session.setTechLevel(techLevel);
        session.setProductivity(productivity);
    }

    // ============================================================
    //  checkEnding — kiểm tra 4 điều kiện kết thúc (ưu tiên cao → thấp)
    // ============================================================

    /**
     * Kiểm tra 4 điều kiện kết thúc game theo thứ tự ưu tiên:
     *
     *   Ưu tiên 1 (cao nhất): S < -20  →  STABILITY_COLLAPSE (Game Over ngay)
     *   Ưu tiên 2: P ≥ 70 AND I < 30   →  DEPENDENCY_TRAP
     *   Ưu tiên 3: T_urban ≥ 70 AND Gap ≥ 50 AND E < 40  →  UNEVEN_DEVELOPMENT
     *   Ưu tiên 4: T_urban ≥ 80 AND I ≥ 60 AND E ≥ 65 AND Gap ≤ 25  →  PROSPERITY
     *
     * @param session  GameSession hiện tại (sau khi recalculateAll)
     * @return EndingType nếu game kết thúc, null nếu tiếp tục
     */
    public EndingType checkEnding(GameSession session) {
        // Ưu tiên 1: S < -20 → Ending 4: Sụp đổ hệ thống
        if (isGameOver(session.getStability())) {
            return EndingType.STABILITY_COLLAPSE;
        }
        // Ưu tiên 2: P ≥ 70 AND I < 30 → Ending 3: Bẫy lệ thuộc
        if (session.getProductivity() >= 70 && session.getIndustrialization() < 30) {
            return EndingType.DEPENDENCY_TRAP;
        }
        // Ưu tiên 3: T_urban ≥ 70 AND Gap ≥ 50 AND E < 40 → Ending 2: Phát triển không đồng đều
        if (session.getTUrban() >= 70 && session.getGap() >= 50 && session.getEquality() < 40) {
            return EndingType.UNEVEN_DEVELOPMENT;
        }
        // Ưu tiên 4: T_urban ≥ 80 AND I ≥ 60 AND E ≥ 65 AND Gap ≤ 25 → Ending 1: Thịnh vượng
        if (session.getTUrban() >= 80 && session.getIndustrialization() >= 60
                && session.getEquality() >= 65 && session.getGap() <= 25) {
            return EndingType.PROSPERITY;
        }
        return null; // Game tiếp tục
    }

    // ============================================================
    //  evaluateTriggerCondition — đánh giá điều kiện kích hoạt Random Event
    // ============================================================

    /**
     * Đánh giá điều kiện trigger của Random Event dựa trên mã trigger_condition.
     *
     * Mã trigger (khớp với cột trigger_condition trong game_events):
     *   BAY_BAN_QUYEN  I < 25          → Bẫy bản quyền
     *   LY_HUONG       Gap > 50        → Ly hương ồ ạt
     *   DINH_CONG      E < 30          → Đình công toàn quốc
     *   BAO_DONG       E ≤ 10          → Bạo động giai cấp
     *   TAY_CHAI       E < 40          → Tẩy chay quốc tế
     *   TN_40          T_urban > 60    → Thất nghiệp 4.0 (đô thị hóa nhanh)
     *   O_NHIEM        P > 60 & E < 50 → Ô nhiễm nguồn nước
     *   CHAY_MAU       E < 40 & I > 40 → Chảy máu chất xám
     *   RAC_THAI       P > 70          → Rác thải điện tử
     *   DEEPFAKE       E < 40 & T_urban > 60 → Deepfake & Tin giả
     *   STARTUP        ~20% ngẫu nhiên → Bùng nổ Startup
     *   GIA_CONG       I < 30          → Gia công giá rẻ
     *
     * @param condition  mã trigger từ GameEvent.triggerCondition
     * @param session    GameSession hiện tại
     * @return true nếu điều kiện thỏa mãn → kích hoạt event
     */
    public boolean evaluateTriggerCondition(String condition, GameSession session) {
        if (condition == null || condition.isBlank()) return false;
        return switch (condition) {
            case "BAY_BAN_QUYEN" -> session.getIndustrialization() < 25;
            case "LY_HUONG"      -> session.getGap() > 50;
            case "DINH_CONG"     -> session.getEquality() < 30;
            case "BAO_DONG"      -> session.getEquality() <= 10;
            case "TAY_CHAI"      -> session.getEquality() < 40;
            case "TN_40"         -> session.getTUrban() > 60;
            case "O_NHIEM"       -> session.getProductivity() > 60 && session.getEquality() < 50;
            case "CHAY_MAU"      -> session.getEquality() < 40 && session.getIndustrialization() > 40;
            case "RAC_THAI"      -> session.getProductivity() > 70;
            case "DEEPFAKE"      -> session.getEquality() < 40 && session.getTUrban() > 60;
            case "STARTUP"       -> Math.random() < 0.20;
            case "GIA_CONG"      -> session.getIndustrialization() < 30;
            default              -> false;
        };
    }

    // ============================================================
    //  calculateFinalScore — tính điểm tổng kết khi kết thúc game
    // ============================================================

    /**
     * Tính điểm tổng kết (0-100) để xếp hạng thành tích người chơi.
     *
     * Công thức:
     *   finalScore = I×0.30 + E×0.30 + S_norm×0.20 + EnvScore×0.20
     *
     * Trong đó:
     *   EnvScore = 100 - environmentalDamage  (môi trường sạch = điểm cao)
     *   S_norm   = normalizeStability(stability)  (chuẩn hóa S về 0-100)
     *
     * @param industrialization  I cuối game (0-100)
     * @param equality           E cuối game
     * @param stability          S cuối game
     * @param environmentalDamage thiệt hại môi trường cuối game (0-100)
     * @return điểm tổng kết ∈ [0, 100]
     */
    public int calculateFinalScore(int industrialization, double equality,
                                   double stability, int environmentalDamage) {
        int envScore = Math.max(0, STAT_MAX - environmentalDamage);
        int stabilityNorm = normalizeStability(stability);
        double score = (industrialization * 0.30)
                     + (equality         * 0.30)
                     + (stabilityNorm    * 0.20)
                     + (envScore         * 0.20);
        return (int) Math.round(Math.min(100, Math.max(0, score)));
    }

    // ============================================================
    //  normalizeStability — chuẩn hóa S về thang 0-100
    // ============================================================

    /**
     * Chuẩn hóa Stability (S) về thang điểm 0-100 để hiển thị trên radar chart.
     *
     * Stability dao động từ khoảng -60 đến 100.
     * Công thức chuẩn hóa: S_norm = (S + 60) / 1.6
     *
     * @param stability  S từ calculateStability()
     * @return S_norm ∈ [0, 100]
     */
    public int normalizeStability(double stability) {
        double normalized = (stability + 60.0) / 1.6;
        return (int) Math.round(Math.min(100, Math.max(0, normalized)));
    }

    // ============================================================
    //  getAchievementRank — xếp hạng theo finalScore
    // ============================================================

    /**
     * Trả về tên hạng thành tích dựa trên điểm tổng kết.
     *
     * Thang điểm:
     *   ≥ 85  → Lãnh tụ Tài ba
     *   ≥ 70  → Nhà lãnh đạo Xuất sắc
     *   ≥ 55  → Lãnh đạo Có năng lực
     *   ≥ 40  → Trung bình
     *   ≥ 25  → Yếu kém
     *   < 25  → Thảm họa Quốc gia
     *
     * @param finalScore  điểm từ calculateFinalScore() ∈ [0, 100]
     * @return chuỗi mô tả hạng thành tích
     */
    public String getAchievementRank(int finalScore) {
        if (finalScore >= 85) return "Lãnh tụ Tài ba — Việt Nam hóa rồng!";
        if (finalScore >= 70) return "Nhà lãnh đạo Xuất sắc — CNH-HĐH thành công";
        if (finalScore >= 55) return "Lãnh đạo Có năng lực — Cần cải thiện một số mặt";
        if (finalScore >= 40) return "Trung bình — Nhiều sai lầm chiến lược";
        if (finalScore >= 25) return "Yếu kém — Đất nước bị tổn hại nghiêm trọng";
        return "Thảm họa Quốc gia — Bắt đầu lại từ đầu!";
    }
}
