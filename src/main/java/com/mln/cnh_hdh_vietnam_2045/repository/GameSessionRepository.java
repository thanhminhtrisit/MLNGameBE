package com.mln.cnh_hdh_vietnam_2045.repository;

import com.mln.cnh_hdh_vietnam_2045.entity.GameSession;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.GameStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository: Quản lý phiên chơi game
 */
@Repository
public interface GameSessionRepository extends JpaRepository<GameSession, Long> {

    /** Lấy phiên đang chơi (IN_PROGRESS) của một User */
    Optional<GameSession> findByUserIdAndStatus(Long userId, GameStatus status);

    /** Lấy toàn bộ lịch sử phiên của một User, mới nhất trước */
    List<GameSession> findByUserIdOrderByCreatedAtDesc(Long userId);

    /** Đếm số phiên đã hoàn thành của User */
    int countByUserIdAndStatus(Long userId, GameStatus status);
}
