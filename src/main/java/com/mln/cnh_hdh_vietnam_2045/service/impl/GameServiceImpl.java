package com.mln.cnh_hdh_vietnam_2045.service.impl;

import com.mln.cnh_hdh_vietnam_2045.dto.*;
import com.mln.cnh_hdh_vietnam_2045.entity.*;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.*;
import com.mln.cnh_hdh_vietnam_2045.repository.*;
import com.mln.cnh_hdh_vietnam_2045.service.GameService;
import com.mln.cnh_hdh_vietnam_2045.util.FormulaCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service Implementation: Logic game CNH-HĐH Việt Nam 2045
 *
 * Các method private cốt lõi:
 *   applyPolicy         → áp dụng tác động chính sách lên session
 *   triggerFixedEvent   → kích hoạt sự kiện cố định theo round
 *   triggerRandomEvent  → kiểm tra & kích hoạt sự kiện ngẫu nhiên
 *   calculateStability  → tính lại Gap / Equality / Stability
 *   checkEnding         → kiểm tra 4 điều kiện kết thúc game
 *   processRound        → điều phối toàn bộ flow một round
 */
@Service
@RequiredArgsConstructor
@Transactional
public class GameServiceImpl implements GameService {

    // ==================== REPOSITORIES ====================
    private final UserRepository           userRepository;
    private final GameSessionRepository    sessionRepository;
    private final RegionStateRepository    regionRepository;
    private final PolicyRepository         policyRepository;
    private final GameEventRepository      eventRepository;
    private final EventOptionRepository    optionRepository;
    private final ActionLogRepository      logRepository;

    // ==================== UTILITY ====================
    private final FormulaCalculator        formula;

    // ==================== HẰNG SỐ KHỞI TẠO ====================
    private static final int    INIT_BUDGET           = 100;
    private static final int    INIT_INDUSTRIALIZATION = 30;
    private static final int    INIT_T_URBAN           = 35;
    private static final int    INIT_T_AGRI            = 35;
    private static final double INIT_GAP_FACTOR        = 0.5;
    private static final int    INIT_ENV_DAMAGE        = 0;

    // ==================== PUBLIC: startGame ====================

    /**
     * Bắt đầu phiên game mới:
     * 1. Tạo GameSession với chỉ số ban đầu
     * 2. Tạo 8 RegionState (8 vùng Việt Nam)
     * 3. Tính lại Gap / E / S
     * 4. Trigger Fixed Event round 1 nếu có
     */
    @Override
    public GameStateDTO startGame(StartRequestDTO dto) {
        // Tìm hoặc tạo User từ fullName (cho phép chơi guest)
        User user = userRepository.findByUsername(dto.getFullName())
                .orElseGet(() -> userRepository.save(
                        User.builder().username(dto.getFullName()).build()
                ));

        // Tạo GameSession với giá trị ban đầu
        GameSession session = GameSession.builder()
                .user(user)
                .avatarId(dto.getAvatarId())       // ← Fix: thiếu avatarId
                .currentRound(1)
                .budget(INIT_BUDGET)
                .industrialization(INIT_INDUSTRIALIZATION)
                .tUrban(INIT_T_URBAN)
                .tAgri(INIT_T_AGRI)
                .gapFactor(INIT_GAP_FACTOR)
                .environmentalDamage(INIT_ENV_DAMAGE)
                .gap(0)
                .equality(100.0)
                .socialUnrest(0)
                .stability(70.0)  // Tính lại ngay sau
                .techLevel(0.0)
                .productivity(0.0)
                .status(GameStatus.IN_PROGRESS)
                .endingType(null)
                .build();

        // Tính lại công thức ngay sau khi tạo
        formula.recalculateAll(session);
        session = sessionRepository.save(session);

        // Tạo 8 vùng lãnh thổ Việt Nam
        List<RegionState> regions = buildInitialRegions(session);
        regionRepository.saveAll(regions);

        // Tính tổng dân số và Budget income
        double totalPopulation = regions.stream().mapToDouble(RegionState::getPopulation).sum();
        int budgetIncome = formula.calculateBudgetIncome(totalPopulation, FormulaCalculator.BUDGET_MULTIPLIER_DEFAULT);
        session.setBudget(session.getBudget() + budgetIncome);
        sessionRepository.save(session);

        // Trigger Fixed Event round 1 (nếu có)
        EventDTO pendingEvent = triggerFixedEvent(session.getId(), 1);

        // Build và trả về DTO
        return buildGameStateDTO(session, regions, pendingEvent);
    }

    // ==================== PUBLIC: getGameState ====================

    @Override
    @Transactional(readOnly = true)
    public GameStateDTO getGameState(Long sessionId) {
        GameSession session = getSessionOrThrow(sessionId);
        List<RegionState> regions = regionRepository.findByGameSessionId(sessionId);
        return buildGameStateDTO(session, regions, null);
    }

    // ==================== PUBLIC: processRound ====================

    /**
     * Xử lý một round đầy đủ:
     *   applyPolicy → triggerFixedEvent → triggerRandomEvent
     *   → calculateStability → checkEnding → tăng round
     */
    @Override
    public GameStateDTO processRound(Long sessionId, Long policyId) {
        GameSession session = getSessionOrThrow(sessionId);

        // Kiểm tra game đang chơi
        if (session.getStatus() == GameStatus.GAME_OVER) {
            throw new RuntimeException("Phiên game đã kết thúc, không thể thực hiện thêm hành động.");
        }

        // Lấy Policy và kiểm tra budget
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chính sách ID: " + policyId));

        if (session.getBudget() < policy.getCost()) {
            throw new RuntimeException("Ngân sách không đủ. Cần: " + policy.getCost()
                    + ", Hiện có: " + session.getBudget());
        }

        int currentRound = session.getCurrentRound();

        // Bước 1: Áp dụng chính sách
        applyPolicy(session, policy);

        // Bước 2: Tính lại Gap / Equality / Stability
        calculateStability(session);

        // Bước 3: Kiểm tra Fixed Event của round này
        EventDTO pendingEvent = triggerFixedEvent(sessionId, currentRound);

        // Bước 4: Kiểm tra Random Event (chỉ khi không có Fixed Event)
        if (pendingEvent == null) {
            pendingEvent = triggerRandomEvent(session);
        }

        // Bước 5: Kiểm tra điều kiện kết thúc
        EndingType ending = checkEnding(session);

        if (ending != null) {
            // Game kết thúc
            session.setStatus(GameStatus.GAME_OVER);
            session.setEndingType(ending);
        } else {
            // Tăng round và regenerate budget
            session.setCurrentRound(currentRound + 1);
            List<RegionState> regions = regionRepository.findByGameSessionId(sessionId);
            double totalPopulation = regions.stream().mapToDouble(RegionState::getPopulation).sum();
            int income = formula.calculateBudgetIncome(totalPopulation, FormulaCalculator.BUDGET_MULTIPLIER_DEFAULT);
            session.setBudget(session.getBudget() + income);
        }

        // Bước 6: Lưu ActionLog
        saveActionLog(session, currentRound, ActionType.POLICY_CHOICE, policy, null);

        // Bước 7: Lưu session
        sessionRepository.save(session);

        // Build response
        List<RegionState> regions = regionRepository.findByGameSessionId(sessionId);
        return buildGameStateDTO(session, regions, pendingEvent);
    }

    // ==================== PUBLIC: chooseEventOption ====================

    /**
     * Xử lý khi người chơi chọn EventOption để phản ứng với sự kiện
     */
    @Override
    public GameStateDTO chooseEventOption(Long sessionId, Long eventOptionId) {
        GameSession session = getSessionOrThrow(sessionId);

        if (session.getStatus() == GameStatus.GAME_OVER) {
            throw new RuntimeException("Phiên game đã kết thúc.");
        }

        // Lấy EventOption
        EventOption option = optionRepository.findById(eventOptionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lựa chọn ID: " + eventOptionId));

        // Áp dụng tác động của EventOption lên session
        applyEventOption(session, option);

        // Tính lại công thức
        calculateStability(session);

        // Kiểm tra ending sau khi áp dụng event
        EndingType ending = checkEnding(session);
        if (ending != null) {
            session.setStatus(GameStatus.GAME_OVER);
            session.setEndingType(ending);
        }

        // Lưu ActionLog (EVENT_OPTION_CHOICE)
        saveActionLog(session, session.getCurrentRound(), ActionType.EVENT_OPTION_CHOICE, null, option);

        sessionRepository.save(session);

        List<RegionState> regions = regionRepository.findByGameSessionId(sessionId);
        return buildGameStateDTO(session, regions, null);
    }

    // ==================== PUBLIC: getEnding ====================

    @Override
    @Transactional(readOnly = true)
    public EndingDTO getEnding(Long sessionId) {
        GameSession session = getSessionOrThrow(sessionId);

        if (session.getStatus() != GameStatus.GAME_OVER) {
            throw new RuntimeException("Game chưa kết thúc.");
        }

        EndingType endingType = session.getEndingType();

        // Tính điểm tổng kết
        int finalScore = formula.calculateFinalScore(
                session.getIndustrialization(),
                session.getEquality(),
                session.getStability(),
                session.getEnvironmentalDamage()
        );

        // Chuẩn hóa Stability cho radar
        int stabilityNorm = formula.normalizeStability(session.getStability());
        int envScore = FormulaCalculator.STAT_MAX - session.getEnvironmentalDamage();

        RadarDataDTO radarData = RadarDataDTO.builder()
                .industrialization(session.getIndustrialization())
                .equality((int) Math.round(session.getEquality()))
                .tUrban(session.getTUrban())
                .tAgri(session.getTAgri())
                .environmentalScore(formula.clampStat(envScore))
                .stabilityNormalized(stabilityNorm)
                .build();

        return EndingDTO.builder()
                .endingType(endingType)
                .title(getEndingTitle(endingType))
                .description(getEndingDescription(endingType))
                .finalRound(session.getCurrentRound())
                .radarData(radarData)
                .academicComment(getAcademicComment(endingType, session))
                .finalScore(finalScore)
                .achievementRank(formula.getAchievementRank(finalScore))
                .build();
    }

    // ==================== PRIVATE: applyPolicy ====================

    /**
     * Áp dụng tác động của Policy lên GameSession
     *
     * Các chỉ số bị ảnh hưởng:
     *   - budget:              trừ cost, cộng budgetEffect
     *   - tUrban:              cộng tUrbanEffect (clamp 0-100)
     *   - tAgri:               cộng tAgriEffect (clamp 0-100)
     *   - industrialization:   cộng industrializationEffect (clamp 0-100)
     *   - environmentalDamage: cộng environmentalDamageEffect (clamp 0-100)
     *
     * Gap / Equality / Stability được tính lại trong calculateStability()
     */
    private void applyPolicy(GameSession session, Policy policy) {
        // Trừ chi phí ngân sách và cộng bonus ngân sách
        session.setBudget(session.getBudget() - policy.getCost() + policy.getBudgetEffect());

        // Áp dụng tác động T_urban, T_agri, I, env (clamp về 0-100)
        session.setTUrban(formula.clampStat(session.getTUrban() + policy.getTUrbanEffect()));
        session.setTAgri(formula.clampStat(session.getTAgri() + policy.getTAgriEffect()));
        session.setIndustrialization(
                formula.clampStat(session.getIndustrialization() + policy.getIndustrializationEffect()));
        session.setEnvironmentalDamage(
                formula.clampStat(session.getEnvironmentalDamage() + policy.getEnvironmentalDamageEffect()));
    }

    // ==================== PRIVATE: applyEventOption ====================

    /**
     * Áp dụng tác động của EventOption lên GameSession
     * Tương tự applyPolicy nhưng cộng thêm stabilityDirectEffect
     */
    private void applyEventOption(GameSession session, EventOption option) {
        session.setBudget(session.getBudget() + option.getBudgetEffect());
        session.setTUrban(formula.clampStat(session.getTUrban() + option.getTUrbanEffect()));
        session.setTAgri(formula.clampStat(session.getTAgri() + option.getTAgriEffect()));
        session.setIndustrialization(
                formula.clampStat(session.getIndustrialization() + option.getIndustrializationEffect()));
        session.setEnvironmentalDamage(
                formula.clampStat(session.getEnvironmentalDamage() + option.getEnvironmentalDamageEffect()));

        // Tác động trực tiếp lên Stability (nếu có - event đặc biệt)
        if (option.getStabilityDirectEffect() != 0) {
            session.setStability(session.getStability() + option.getStabilityDirectEffect());
        }
    }

    // ==================== PRIVATE: calculateStability ====================

    /**
     * Tính lại toàn bộ chỉ số phụ thuộc công thức:
     *   Gap      = |T_urban - T_agri|
     *   Equality = 100 - (Gap × gapFactor) - environmentalDamage
     *   Stability= (Equality × 0.7) - (Gap × 0.3)
     *
     * Gọi FormulaCalculator.recalculateAll() để đảm bảo nhất quán
     */
    private void calculateStability(GameSession session) {
        formula.recalculateAll(session);
    }

    // ==================== PRIVATE: triggerFixedEvent ====================

    /**
     * Kích hoạt Fixed Event nếu round hiện tại có sự kiện cố định
     * Fixed Events ở round: 1, 2, 5, 8, 12, 15
     *
     * @return EventDTO nếu có event, null nếu không
     */
    private EventDTO triggerFixedEvent(Long sessionId, int round) {
        Optional<GameEvent> eventOpt = eventRepository.findByTypeAndFixedRound(EventType.FIXED, round);

        if (eventOpt.isEmpty()) return null;

        GameEvent event = eventOpt.get();
        return buildEventDTO(event);
    }

    // ==================== PRIVATE: triggerRandomEvent ====================

    /**
     * Kiểm tra và kích hoạt Random Event theo điều kiện game hiện tại
     *
     * Điều kiện trigger lấy từ GameEvent.triggerCondition:
     *   "GAP>50"        → khi Gap > 50
     *   "I<20"          → khi Industrialization < 20
     *   "E<40"          → khi Equality < 40
     *   "STABILITY<20"  → khi Stability < 20
     *   "BUDGET>60"     → khi Budget > 60
     *
     * Trả về event đầu tiên thỏa điều kiện (1 event/round tối đa)
     *
     * @return EventDTO nếu có event kích hoạt, null nếu không
     */
    private EventDTO triggerRandomEvent(GameSession session) {
        List<GameEvent> randomEvents = eventRepository.findByType(EventType.RANDOM);

        for (GameEvent event : randomEvents) {
            if (formula.evaluateTriggerCondition(event.getTriggerCondition(), session)) {
                return buildEventDTO(event);
            }
        }

        return null;
    }

    // ==================== PRIVATE: checkEnding ====================

    /**
     * Kiểm tra 4 điều kiện kết thúc game theo thứ tự ưu tiên:
     *   1. S < -20    → STABILITY_COLLAPSE (Game Over ngay)
     *   2. I < 20     → ECONOMIC_CRISIS
     *   3. E < 40     → SOCIAL_INSTABILITY
     *   4. Round = 15 → PROSPERITY (thắng)
     *
     * Delegate hoàn toàn cho FormulaCalculator.checkEnding()
     *
     * @return EndingType nếu kết thúc, null nếu tiếp tục
     */
    private EndingType checkEnding(GameSession session) {
        return formula.checkEnding(session);
    }

    // ==================== PRIVATE: HELPER METHODS ====================

    /** Lấy GameSession từ DB, ném lỗi nếu không tồn tại */
    private GameSession getSessionOrThrow(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên game ID: " + sessionId));
    }

    /** Lưu nhật ký hành động vào ActionLog */
    private void saveActionLog(GameSession session, int round,
                               ActionType actionType, Policy policy, EventOption option) {
        ActionLog log = ActionLog.builder()
                .gameSession(session)
                .roundNumber(round)
                .actionType(actionType)
                .policy(policy)
                .eventOption(option)
                .budgetAfter(session.getBudget())
                .tUrbanAfter(session.getTUrban())
                .tAgriAfter(session.getTAgri())
                .industrializationAfter(session.getIndustrialization())
                .environmentalDamageAfter(session.getEnvironmentalDamage())
                .gapAfter(session.getGap())
                .equalityAfter(session.getEquality())
                .stabilityAfter(session.getStability())
                .build();
        logRepository.save(log);
    }

    /** Build GameStateDTO từ session và regions */
    private GameStateDTO buildGameStateDTO(GameSession session,
                                           List<RegionState> regions,
                                           EventDTO pendingEvent) {
        // Tính tổng dân số từ các vùng
        double totalPop = regions.stream().mapToDouble(RegionState::getPopulation).sum();
        int income = formula.calculateBudgetIncome(totalPop, FormulaCalculator.BUDGET_MULTIPLIER_DEFAULT);

        // Tính Labor (60% dân số trong độ tuổi lao động)
        int labor = (int) Math.round(totalPop * 0.6);

        List<RegionDTO> regionDTOs = regions.stream()
                .map(RegionDTO::fromEntity)
                .toList();

        GameStateDTO dto = GameStateDTO.fromEntity(session);
        dto.setPopulation(totalPop);
        dto.setBudgetIncome(income);
        dto.setLabor(labor);
        dto.setRegions(regionDTOs);
        dto.setPendingEvent(pendingEvent);

        return dto;
    }

    /** Build EventDTO từ GameEvent entity */
    private EventDTO buildEventDTO(GameEvent event) {
        List<EventOption> options = optionRepository.findByGameEventId(event.getId());
        List<EventOptionDTO> optionDTOs = options.stream()
                .map(EventOptionDTO::fromEntity)
                .toList();
        return EventDTO.fromEntity(event, optionDTOs);
    }

    /**
     * Khởi tạo 8 RegionState với chỉ số dân số và kinh tế theo thực tế Việt Nam
     * Số liệu tham khảo: Tổng điều tra dân số 2019, Bộ Kế hoạch & Đầu tư 2024
     */
    private List<RegionState> buildInitialRegions(GameSession session) {
        return List.of(
                buildRegion(session, RegionType.RED_RIVER_DELTA, "Đồng bằng sông Hồng",
                        55, 40, 45, 22.5),
                buildRegion(session, RegionType.NORTHEAST, "Đông Bắc Bộ",
                        25, 30, 20, 8.2),
                buildRegion(session, RegionType.NORTHWEST, "Tây Bắc Bộ",
                        15, 25, 15, 4.1),
                buildRegion(session, RegionType.NORTH_CENTRAL, "Bắc Trung Bộ",
                        25, 35, 20, 10.1),
                buildRegion(session, RegionType.SOUTH_CENTRAL, "Nam Trung Bộ",
                        35, 35, 30, 9.2),
                buildRegion(session, RegionType.CENTRAL_HIGHLANDS, "Tây Nguyên",
                        20, 30, 20, 5.8),
                buildRegion(session, RegionType.SOUTHEAST, "Đông Nam Bộ",
                        65, 30, 60, 18.5),
                buildRegion(session, RegionType.MEKONG_DELTA, "Đồng bằng sông Cửu Long",
                        30, 50, 25, 17.5)
        );
    }

    /** Tạo một RegionState */
    private RegionState buildRegion(GameSession session, RegionType type, String name,
                                    int tUrban, int tAgri, int industrialization, double population) {
        return RegionState.builder()
                .gameSession(session)
                .regionType(type)
                .regionName(name)
                .tUrban(tUrban)
                .tAgri(tAgri)
                .industrialization(industrialization)
                .population(population)
                .environmentalDamage(0)
                .build();
    }

    // ==================== PRIVATE: NỘI DUNG KẾT CỤC ====================

    private String getEndingTitle(EndingType type) {
        return switch (type) {
            case PROSPERITY ->
                    "Việt Nam Thịnh Vượng 2045 — Mục tiêu CNH-HĐH Thành Công!";
            case UNEVEN_DEVELOPMENT ->
                    "Phát Triển Không Đồng Đều — Đứt Gãy Đô Thị & Nông Thôn";
            case DEPENDENCY_TRAP ->
                    "Bẫy Lệ Thuộc Công Nghệ — Năng Suất Cao Nhưng Mất Tự Chủ";
            case STABILITY_COLLAPSE ->
                    "Sụp Đổ Hệ Thống — Game Over! Xã Hội Mất Kiểm Soát";
        };
    }

    private String getEndingDescription(EndingType type) {
        return switch (type) {
            case PROSPERITY ->
                    "Sau nhiều năm kiên trì lãnh đạo, Việt Nam đã hoàn thành mục tiêu CNH-HĐH đề ra " +
                    "tại Đại hội Đảng lần thứ XIII. Đất nước trở thành quốc gia phát triển với thu " +
                    "nhập cao, khoảng cách đô thị-nông thôn được thu hẹp, môi trường được bảo vệ. " +
                    "Đây là thắng lợi của đường lối đúng đắn, vận dụng sáng tạo chủ nghĩa Mác-Lênin.";
            case UNEVEN_DEVELOPMENT ->
                    "Đô thị hóa bùng nổ nhưng nông thôn bị bỏ lại quá xa phía sau. " +
                    "Gap công nghệ đô thị-nông thôn vượt ngưỡng 50, kéo Equality xuống dưới 40. " +
                    "Hàng triệu nông dân ly hương ồ ạt, giai cấp công-nông bị chia rẽ sâu sắc. " +
                    "Mâu thuẫn vùng miền tạo ra sự phát triển không bền vững — Ending 2.";
            case DEPENDENCY_TRAP ->
                    "Năng suất kinh tế tăng cao nhờ công nghệ nước ngoài, nhưng Innovation (I) quá thấp. " +
                    "Việt Nam hoàn toàn phụ thuộc vào bản quyền và công nghệ từ các tập đoàn ngoại. " +
                    "Một quyết định địa chính trị của đối tác có thể làm sụp đổ toàn bộ nền kinh tế. " +
                    "Đây là bẫy lệ thuộc điển hình mà Lênin đã cảnh báo — Ending 3.";
            case STABILITY_COLLAPSE ->
                    "Chỉ số ổn định xã hội rơi xuống mức thảm họa (S < -20). " +
                    "Đất nước rơi vào vòng xoáy khủng hoảng không thể kiểm soát. " +
                    "Bạo loạn, đình công, mất niềm tin vào hệ thống — Game Over. " +
                    "Cần bắt đầu lại với chiến lược phát triển cân bằng và công bằng hơn.";
        };
    }

    /**
     * Nhận xét học thuật theo quan điểm Mác-Lênin dựa trên kết cục và chỉ số cuối game
     */
    private String getAcademicComment(EndingType type, GameSession session) {
        String gapAnalysis = session.getGap() > 30
                ? "Sự chênh lệch lớn giữa T_urban (" + session.getTUrban() + ") và T_agri ("
                  + session.getTAgri() + ") thể hiện quy luật phát triển không đều, " +
                  "một hiện tượng tất yếu trong giai đoạn quá độ nhưng cần được kiểm soát. "
                : "Tỷ lệ T_urban/T_agri tương đối cân bằng, thể hiện sự phát triển hài hòa " +
                  "giữa công nghiệp và nông nghiệp theo tinh thần 'công nông liên minh'. ";

        return switch (type) {
            case PROSPERITY ->
                    gapAnalysis +
                    "Kết quả này chứng minh tính đúng đắn của đường lối CNH-HĐH gắn với phát triển " +
                    "kinh tế tri thức, bảo vệ môi trường — vận dụng sáng tạo chủ nghĩa Mác-Lênin " +
                    "vào điều kiện cụ thể của Việt Nam trong thế kỷ XXI.";
            case UNEVEN_DEVELOPMENT ->
                    gapAnalysis +
                    "Phát triển không đồng đều là biểu hiện của quy luật phát triển không đều " +
                    "mà Mác đã phân tích. Khi LLSX chỉ tập trung ở đô thị, QHSX nông thôn-đô thị " +
                    "trở nên mâu thuẫn gay gắt. CNH-HĐH thực sự phải đảm bảo cả hai cực đều phát triển.";
            case DEPENDENCY_TRAP ->
                    gapAnalysis +
                    "Bẫy lệ thuộc công nghệ là hình thức bóc lột giá trị thặng dư thông qua bản quyền " +
                    "và sở hữu trí tuệ — hình thức tư bản hiện đại mà Mác đã phân tích trong Tư bản luận. " +
                    "Tự chủ công nghệ (I cao) là điều kiện tiên quyết cho độc lập kinh tế thực sự.";
            case STABILITY_COLLAPSE ->
                    gapAnalysis +
                    "Sự sụp đổ ổn định xã hội là hệ quả tất yếu khi các mâu thuẫn nội tại " +
                    "tích tụ và bùng phát. Phép biện chứng duy vật nhắc nhở: lượng đổi dần " +
                    "đến chất đổi — khi mất ổn định tích lũy vượt ngưỡng, sụp đổ hệ thống là " +
                    "không thể tránh khỏi nếu không can thiệp kịp thời.";
        };
    }
}
