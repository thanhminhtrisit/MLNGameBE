package com.mln.cnh_hdh_vietnam_2045.repository;

import com.mln.cnh_hdh_vietnam_2045.entity.ActionLog;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.ActionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository: Quản lý nhật ký hành động
 */
@Repository
public interface ActionLogRepository extends JpaRepository<ActionLog, Long> {

    /** Lấy toàn bộ nhật ký của một phiên game, theo thứ tự round */
    List<ActionLog> findByGameSessionIdOrderByRoundNumberAsc(Long sessionId);

    /** Lấy nhật ký của một round cụ thể trong phiên */
    List<ActionLog> findByGameSessionIdAndRoundNumber(Long sessionId, int roundNumber);

    /** Lấy nhật ký theo loại hành động trong phiên */
    List<ActionLog> findByGameSessionIdAndActionType(Long sessionId, ActionType actionType);

    /** Đếm số hành động đã thực hiện trong phiên (= số round đã qua) */
    int countByGameSessionId(Long sessionId);
}
