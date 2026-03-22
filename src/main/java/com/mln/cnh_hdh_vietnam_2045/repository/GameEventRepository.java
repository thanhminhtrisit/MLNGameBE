package com.mln.cnh_hdh_vietnam_2045.repository;

import com.mln.cnh_hdh_vietnam_2045.entity.GameEvent;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.EventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository: Quản lý sự kiện game
 */
@Repository
public interface GameEventRepository extends JpaRepository<GameEvent, Long> {

    /**
     * Lấy Fixed Event của một round cụ thể
     * Fixed Event xảy ra ở round: 1, 2, 5, 8, 12, 15
     */
    Optional<GameEvent> findByTypeAndFixedRound(EventType type, int fixedRound);

    /**
     * Lấy tất cả Random Events để kiểm tra điều kiện trigger
     * Trigger conditions: GAP>50, I<20, E<40, STABILITY<20, BUDGET>60...
     */
    List<GameEvent> findByType(EventType type);

    /** Kiểm tra DB đã có dữ liệu seed chưa */
    boolean existsByType(EventType type);
}
