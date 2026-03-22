package com.mln.cnh_hdh_vietnam_2045.entity.enums;

/**
 * Loại sự kiện trong game
 *
 * FIXED  - Sự kiện cố định: xảy ra đúng round được chỉ định (1, 2, 5, 8, 12, 15)
 * RANDOM - Sự kiện ngẫu nhiên: kích hoạt khi thỏa điều kiện (Gap>50, I<20, E<40...)
 */
public enum EventType {
    FIXED,
    RANDOM
}
