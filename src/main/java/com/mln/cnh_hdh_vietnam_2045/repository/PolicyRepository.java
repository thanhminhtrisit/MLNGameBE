package com.mln.cnh_hdh_vietnam_2045.repository;

import com.mln.cnh_hdh_vietnam_2045.entity.Policy;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.PolicyCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository: Quản lý chính sách game
 */
@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {

    /** Lấy chính sách theo phân loại */
    List<Policy> findByCategory(PolicyCategory category);

    /**
     * Lấy chính sách người chơi có thể mua được (budget đủ)
     * Dùng để lọc danh sách chính sách hợp lệ mỗi round
     */
    List<Policy> findByCostLessThanEqual(int budget);

    /** Kiểm tra DB đã có dữ liệu seed chưa (dùng cho DataInitializer) */
    boolean existsByCategory(PolicyCategory category);
}
