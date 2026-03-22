package com.mln.cnh_hdh_vietnam_2045.dto;

import com.mln.cnh_hdh_vietnam_2045.entity.GameEvent;
import com.mln.cnh_hdh_vietnam_2045.entity.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO Response: Thông tin sự kiện xảy ra trong round
 *
 * Dùng trong 2 ngữ cảnh:
 * 1. Trả về trong GameStateDTO.pendingEvent → người chơi cần chọn option
 * 2. Trả về trong ActionLog khi xem lịch sử
 *
 * moralJustification của Event: ý nghĩa MLN của toàn bộ sự kiện
 * moralJustification của từng Option: lý giải riêng cho từng cách phản ứng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventDTO {

    /** ID sự kiện */
    private Long id;

    /** Tiêu đề sự kiện (ngắn gọn, giật tít) */
    private String title;

    /** Mô tả chi tiết diễn biến sự kiện */
    private String description;

    /**
     * Lý giải ý nghĩa sự kiện theo quan điểm MLN - XHCN
     * Ví dụ: "Đây là biểu hiện của mâu thuẫn giữa LLSX và QHSX trong giai đoạn quá độ"
     */
    private String moralJustification;

    /** Loại sự kiện: FIXED (cố định theo round) hay RANDOM (theo điều kiện) */
    private EventType eventType;

    /**
     * Danh sách lựa chọn phản ứng của người chơi
     * Thường có 2-3 options, mỗi option khác nhau về tư tưởng và tác động
     */
    private List<EventOptionDTO> options;

    /** Chuyển đổi từ Entity sang DTO (options chưa bao gồm moralJustification) */
    public static EventDTO fromEntity(GameEvent event, List<EventOptionDTO> optionDTOs) {
        return EventDTO.builder()
                .id(event.getId())
                .title(event.getName())
                .description(event.getDescription())
                .moralJustification(event.getMoralJustification())
                .eventType(event.getType())
                .options(optionDTOs)
                .build();
    }
}
