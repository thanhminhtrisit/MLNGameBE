package com.mln.cnh_hdh_vietnam_2045.service;

import com.mln.cnh_hdh_vietnam_2045.dto.AdminSessionDTO;
import com.mln.cnh_hdh_vietnam_2045.dto.GameStateDTO;

import java.util.List;

/**
 * Service Interface: Trang quản trị Admin
 *
 * Controller chỉ được inject và gọi interface này.
 * KHÔNG inject trực tiếp AdminServiceImpl.
 */
public interface AdminService {

    /**
     * Lấy tất cả phiên game (tất cả người chơi)
     * Hiển thị bảng tổng hợp trên trang admin
     *
     * @return danh sách AdminSessionDTO, mới nhất trước
     */
    List<AdminSessionDTO> getAllSessions();

    /**
     * Lấy chi tiết đầy đủ một phiên game (admin view)
     * Bao gồm cả chỉ số và danh sách vùng
     *
     * @param sessionId  ID phiên game
     * @return GameStateDTO đầy đủ
     */
    GameStateDTO getSessionDetail(Long sessionId);

    /**
     * Lấy phiên game của một người chơi cụ thể
     *
     * @param userId  ID người chơi
     * @return danh sách phiên theo userId, mới nhất trước
     */
    List<AdminSessionDTO> getSessionsByUser(Long userId);

    /**
     * Xóa một phiên game (chỉ admin)
     * Cascade xóa cả RegionState và ActionLog liên quan
     *
     * @param sessionId  ID phiên game cần xóa
     */
    void deleteSession(Long sessionId);
}
