package com.mln.cnh_hdh_vietnam_2045.repository;

import com.mln.cnh_hdh_vietnam_2045.entity.EventOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository: Quản lý lựa chọn của sự kiện
 */
@Repository
public interface EventOptionRepository extends JpaRepository<EventOption, Long> {

    /** Lấy tất cả lựa chọn của một sự kiện */
    List<EventOption> findByGameEventId(Long gameEventId);
}
