package com.mln.cnh_hdh_vietnam_2045.controller;

import com.mln.cnh_hdh_vietnam_2045.dto.AdminSessionDTO;
import com.mln.cnh_hdh_vietnam_2045.dto.ApiResponse;
import com.mln.cnh_hdh_vietnam_2045.dto.GameStateDTO;
import com.mln.cnh_hdh_vietnam_2045.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller: Trang quản trị Admin
 *
 * ⚠️ KIẾN TRÚC: chỉ inject AdminService (interface).
 *    KHÔNG dùng AdminServiceImpl trực tiếp.
 *
 * Endpoints:
 *   GET /api/admin/sessions      → danh sách tất cả phiên game
 *   GET /api/admin/session/{id}  → chi tiết đầy đủ một phiên
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")   // cho phép ReactTS gọi từ bất kỳ origin
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Quản lý và thống kê phiên game")
public class AdminController {

    /** Inject SERVICE INTERFACE — không inject Impl */
    private final AdminService adminService;

    // ================================================================
    //  GET /api/admin/sessions
    //  Danh sách tất cả phiên game
    // ================================================================

    /**
     * Lấy tất cả phiên game của toàn bộ người chơi.
     *
     * Response: List<AdminSessionDTO> — mỗi phần tử gồm:
     *   - sessionId, playerName, avatarId
     *   - currentRound, status, endingType
     *   - Chỉ số cuối: T_urban, T_agri, Gap, E, S, P, Innovation, Budget
     *   - totalActions (số lần chọn policy + event option)
     *   - finalScore (null nếu đang chơi)
     *   - createdAt, updatedAt
     */
    @GetMapping("/sessions")
    @Operation(
        summary     = "Tất cả phiên game",
        description = "Danh sách mọi phiên kèm chỉ số cuối và thống kê hành động"
    )
    public ResponseEntity<ApiResponse<List<AdminSessionDTO>>> getAllSessions() {

        List<AdminSessionDTO> sessions = adminService.getAllSessions();
        return ResponseEntity.ok(
                ApiResponse.ok("Tổng số phiên: " + sessions.size(), sessions)
        );
    }

    // ================================================================
    //  GET /api/admin/session/{id}
    //  Chi tiết đầy đủ một phiên
    // ================================================================

    /**
     * Lấy chi tiết đầy đủ một phiên game (admin view).
     *
     * Response: GameStateDTO — tương tự GET /api/session/{id} nhưng:
     *   - Admin có thể xem bất kỳ phiên (kể cả đã kết thúc)
     *   - Bao gồm đầy đủ List<RegionDTO> (4 vùng: Urban/Agri/Industry/RD)
     *   - Bao gồm pendingEvent nếu phiên đang dở
     */
    @GetMapping("/session/{id}")
    @Operation(
        summary     = "Chi tiết phiên game",
        description = "Toàn bộ trạng thái, vùng lãnh thổ và sự kiện của một phiên bất kỳ"
    )
    public ResponseEntity<ApiResponse<GameStateDTO>> getSessionDetail(
            @PathVariable Long id) {

        GameStateDTO detail = adminService.getSessionDetail(id);
        return ResponseEntity.ok(ApiResponse.ok(detail));
    }
}
