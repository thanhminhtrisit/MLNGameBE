package com.mln.cnh_hdh_vietnam_2045.entity;

import com.mln.cnh_hdh_vietnam_2045.entity.enums.EventType;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

/**
 * Entity: Sự kiện trong game (đặt tên GameEvent tránh xung đột với java.util.EventObject)
 *
 * Có 2 loại sự kiện:
 * - FIXED: cố định ở round 1, 2, 5, 8, 12, 15
 * - RANDOM: kích hoạt khi thỏa điều kiện (Gap>50, I<20, E<40, Stability<20, P>60...)
 *
 * Mỗi sự kiện có nhiều lựa chọn (EventOption) để người chơi phản ứng.
 * Mỗi sự kiện có moralJustification theo quan điểm XHCN.
 */
@Entity
@Table(name = "game_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GameEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên sự kiện */
    @Column(nullable = false, length = 200)
    private String name;

    /** Mô tả nội dung sự kiện */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Lý giải ý nghĩa sự kiện theo quan điểm MLN - XHCN
     * Ví dụ: "Khủng hoảng tài chính là biểu hiện của mâu thuẫn nội tại trong CNTB"
     */
    @Column(name = "moral_justification", columnDefinition = "TEXT")
    private String moralJustification;

    /** Loại sự kiện: FIXED hoặc RANDOM */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType type;

    /**
     * Round xuất hiện (chỉ dùng cho FIXED events)
     * Các round có Fixed Event: 1, 2, 5, 8, 12, 15
     * null nếu là RANDOM event
     */
    @Column(name = "fixed_round")
    private Integer fixedRound;

    /**
     * Điều kiện kích hoạt (chỉ dùng cho RANDOM events)
     * Cú pháp: "GAP>50", "I<20", "E<40", "STABILITY<20", "BUDGET>60"
     * null nếu là FIXED event
     */
    @Column(name = "trigger_condition", length = 100)
    private String triggerCondition;

    /**
     * Danh sách lựa chọn khi sự kiện xảy ra
     * Người chơi phải chọn 1 trong các EventOption
     * OneToMany: 1 sự kiện có nhiều lựa chọn
     */
    @OneToMany(mappedBy = "gameEvent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<EventOption> options;
}
