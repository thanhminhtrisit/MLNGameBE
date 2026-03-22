package com.mln.cnh_hdh_vietnam_2045.repository;

import com.mln.cnh_hdh_vietnam_2045.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository: Quản lý người chơi
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Tìm User theo username (dùng cho login / kiểm tra trùng tên) */
    Optional<User> findByUsername(String username);

    /** Kiểm tra username đã tồn tại chưa */
    boolean existsByUsername(String username);
}
