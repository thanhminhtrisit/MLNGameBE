package com.mln.cnh_hdh_vietnam_2045.service.impl;

import com.mln.cnh_hdh_vietnam_2045.dto.AdminSessionDTO;
import com.mln.cnh_hdh_vietnam_2045.dto.GameStateDTO;
import com.mln.cnh_hdh_vietnam_2045.dto.RegionDTO;
import com.mln.cnh_hdh_vietnam_2045.entity.GameSession;
import com.mln.cnh_hdh_vietnam_2045.entity.RegionState;
import com.mln.cnh_hdh_vietnam_2045.repository.ActionLogRepository;
import com.mln.cnh_hdh_vietnam_2045.repository.GameSessionRepository;
import com.mln.cnh_hdh_vietnam_2045.repository.RegionStateRepository;
import com.mln.cnh_hdh_vietnam_2045.service.AdminService;
import com.mln.cnh_hdh_vietnam_2045.util.FormulaCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service Implementation: Trang quản trị Admin
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminServiceImpl implements AdminService {

    private final GameSessionRepository sessionRepository;
    private final RegionStateRepository regionRepository;
    private final ActionLogRepository   logRepository;
    private final FormulaCalculator     formula;

    // ==================== getAllSessions ====================

    /**
     * Lấy tất cả phiên, kèm totalActions từ ActionLog
     */
    @Override
    public List<AdminSessionDTO> getAllSessions() {
        return sessionRepository.findAll()
                .stream()
                .map(this::toAdminDTO)
                .toList();
    }

    // ==================== getSessionDetail ====================

    /**
     * Lấy chi tiết đầy đủ một phiên (admin có thể xem bất kỳ phiên nào)
     */
    @Override
    public GameStateDTO getSessionDetail(Long sessionId) {
        GameSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên game ID: " + sessionId));

        List<RegionState> regions = regionRepository.findByGameSessionId(sessionId);
        double totalPop = regions.stream().mapToDouble(RegionState::getPopulation).sum();
        int income = formula.calculateBudgetIncome(totalPop, FormulaCalculator.BUDGET_MULTIPLIER_DEFAULT);
        int labor  = (int) Math.round(totalPop * 0.6);

        List<RegionDTO> regionDTOs = regions.stream().map(RegionDTO::fromEntity).toList();

        GameStateDTO dto = GameStateDTO.fromEntity(session);
        dto.setPopulation(totalPop);
        dto.setBudgetIncome(income);
        dto.setLabor(labor);
        dto.setRegions(regionDTOs);

        return dto;
    }

    // ==================== getSessionsByUser ====================

    @Override
    public List<AdminSessionDTO> getSessionsByUser(Long userId) {
        return sessionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toAdminDTO)
                .toList();
    }

    // ==================== deleteSession ====================

    @Override
    @Transactional
    public void deleteSession(Long sessionId) {
        if (!sessionRepository.existsById(sessionId)) {
            throw new RuntimeException("Không tìm thấy phiên game ID: " + sessionId);
        }
        // Cascade đã cấu hình trong Entity → tự động xóa RegionState + ActionLog
        sessionRepository.deleteById(sessionId);
    }

    // ==================== PRIVATE HELPER ====================

    /**
     * Chuyển GameSession → AdminSessionDTO, kèm totalActions
     */
    private AdminSessionDTO toAdminDTO(GameSession session) {
        AdminSessionDTO dto = AdminSessionDTO.fromEntity(session);

        // Đếm tổng số hành động (policy + event option choices)
        int totalActions = logRepository.countByGameSessionId(session.getId());
        dto.setTotalActions(totalActions);

        // Tính finalScore nếu game đã kết thúc
        if (session.getEndingType() != null) {
            int score = formula.calculateFinalScore(
                    session.getIndustrialization(),
                    session.getEquality(),
                    session.getStability(),
                    session.getEnvironmentalDamage()
            );
            dto.setFinalScore(score);
        }

        return dto;
    }
}
