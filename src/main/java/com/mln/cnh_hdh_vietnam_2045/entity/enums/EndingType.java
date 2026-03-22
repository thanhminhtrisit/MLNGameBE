package com.mln.cnh_hdh_vietnam_2045.entity.enums;

/**
 * 4 Kết cục game CNH-HĐH Việt Nam 2045 (điều kiện chính xác từ tài liệu)
 *
 * Ending 1 - PROSPERITY:
 *   T_urban ≥ 80 AND innovation ≥ 60 AND equality ≥ 65 AND gap ≤ 25
 *   → CNH-HĐH Thành công rực rỡ
 *
 * Ending 2 - UNEVEN_DEVELOPMENT:
 *   T_urban ≥ 70 AND gap ≥ 50 AND equality < 40
 *   → Phát triển không đồng đều (Đứt gãy đô thị - nông thôn)
 *
 * Ending 3 - DEPENDENCY_TRAP:
 *   productivity ≥ 70 AND innovation < 30
 *   → Bẫy lệ thuộc (Năng suất cao nhờ công nghệ ngoại, không tự chủ)
 *
 * Ending 4 - STABILITY_COLLAPSE:
 *   Stability S < -20 → Game Over NGAY LẬP TỨC (ưu tiên kiểm tra trước)
 *   → Sụp đổ hệ thống
 */
public enum EndingType {
    PROSPERITY,
    UNEVEN_DEVELOPMENT,
    DEPENDENCY_TRAP,
    STABILITY_COLLAPSE
}
