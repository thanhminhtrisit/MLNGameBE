package com.mln.cnh_hdh_vietnam_2045.dto;

import com.mln.cnh_hdh_vietnam_2045.entity.EventOption;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO: Một lựa chọn trong sự kiện
 * Sub-DTO dùng trong EventDTO (list options)
 *
 * Frontend hiển thị danh sách options để người chơi chọn phản ứng với event.
 * moralJustification chỉ hiển thị SAU KHI người chơi đã chọn (không spoil trước).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventOptionDTO {

    /** ID lựa chọn (dùng để gửi lên khi submit) */
    private Long id;

    /** Nội dung lựa chọn hiển thị cho người chơi */
    private String optionText;

    /**
     * Lý giải đạo đức / chính trị MLN
     * null khi gửi về (chưa chọn), có giá trị sau khi người chơi đã chọn
     */
    private String moralJustification;

    // ==================== TÁC ĐỘNG (chỉ hiển thị khi showEffects=true) ====================

    /** Thay đổi T_urban nếu chọn option này */
    private int tUrbanEffect;

    /** Thay đổi T_agri nếu chọn option này */
    private int tAgriEffect;

    /** Thay đổi mức công nghiệp hóa */
    private int industrializationEffect;

    /** Thay đổi thiệt hại môi trường */
    private int environmentalDamageEffect;

    /** Thay đổi ngân sách */
    private int budgetEffect;

    /** Tác động trực tiếp lên Stability (nếu có) */
    private double stabilityDirectEffect;

    /** Chuyển đổi từ Entity (không kèm moralJustification - chưa chọn) */
    public static EventOptionDTO fromEntity(EventOption option) {
        return EventOptionDTO.builder()
                .id(option.getId())
                .optionText(option.getOptionText())
                .moralJustification(null) // Ẩn trước khi chọn
                .tUrbanEffect(option.getTUrbanEffect())
                .tAgriEffect(option.getTAgriEffect())
                .industrializationEffect(option.getIndustrializationEffect())
                .environmentalDamageEffect(option.getEnvironmentalDamageEffect())
                .budgetEffect(option.getBudgetEffect())
                .stabilityDirectEffect(option.getStabilityDirectEffect())
                .build();
    }

    /**
     * Chuyển đổi từ Entity (kèm moralJustification - đã chọn xong)
     * Dùng khi hiển thị kết quả sau khi người chơi đã chọn
     */
    public static EventOptionDTO fromEntityWithJustification(EventOption option) {
        EventOptionDTO dto = fromEntity(option);
        dto.setMoralJustification(option.getMoralJustification());
        return dto;
    }
}
