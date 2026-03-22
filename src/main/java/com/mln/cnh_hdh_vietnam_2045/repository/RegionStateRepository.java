package com.mln.cnh_hdh_vietnam_2045.repository;

import com.mln.cnh_hdh_vietnam_2045.entity.RegionState;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.RegionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository: Quản lý trạng thái từng vùng lãnh thổ
 */
@Repository
public interface RegionStateRepository extends JpaRepository<RegionState, Long> {

    /** Lấy tất cả vùng của một phiên game */
    List<RegionState> findByGameSessionId(Long sessionId);

    /** Lấy một vùng cụ thể trong phiên game */
    Optional<RegionState> findByGameSessionIdAndRegionType(Long sessionId, RegionType regionType);
}
