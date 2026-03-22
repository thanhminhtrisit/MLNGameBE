package com.mln.cnh_hdh_vietnam_2045.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity: Người chơi (tài khoản)
 * Một User có thể có nhiều phiên chơi (GameSession)
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên hiển thị của người chơi */
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    /** Email (tùy chọn, dùng cho auth sau này) */
    @Column(name = "email", unique = true, length = 100)
    private String email;

    /** Hash mật khẩu (bcrypt) - nullable vì có thể chơi guest */
    @Column(name = "password_hash")
    private String passwordHash;

    /**
     * Danh sách phiên game của người chơi
     * mappedBy trỏ về field "user" trong GameSession
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude   // Tránh vòng lặp toString
    @EqualsAndHashCode.Exclude
    private List<GameSession> gameSessions;

    /** Thời điểm tạo tài khoản */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
