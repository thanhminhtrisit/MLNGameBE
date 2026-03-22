package com.mln.cnh_hdh_vietnam_2045.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO Request: Bắt đầu phiên game mới
 * Frontend gửi lên khi người chơi nhấn "Bắt đầu chơi"
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartRequestDTO {

    /**
     * Họ và tên đầy đủ của người chơi
     * Hiển thị trên màn hình game và kết cục
     */
    @NotBlank(message = "Tên người chơi không được để trống")
    @Size(min = 2, max = 100, message = "Tên phải từ 2 đến 100 ký tự")
    private String fullName;

    /**
     * ID avatar người chơi chọn — String key từ FE
     * Ví dụ: "ntd", "tts", "vvk", "ldc", "nvl", "ntb"
     */
    @NotBlank(message = "Avatar ID không được để trống")
    private String avatarId;
}
