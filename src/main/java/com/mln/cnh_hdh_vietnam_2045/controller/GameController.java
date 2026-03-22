package com.mln.cnh_hdh_vietnam_2045.controller;

import com.mln.cnh_hdh_vietnam_2045.dto.*;
import com.mln.cnh_hdh_vietnam_2045.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller: Game CNH-HĐH Việt Nam 2045
 *
 * ⚠️ KIẾN TRÚC: chỉ inject GameService (interface).
 *    KHÔNG dùng GameServiceImpl trực tiếp.
 *
 * Endpoints:
 *   POST /api/start                        → bắt đầu game mới
 *   GET  /api/session/{id}                 → lấy trạng thái hiện tại
 *   POST /api/play/{sessionId}             → thực hiện một round (chọn Policy)
 *   POST /api/event-option/{sessionId}     → chọn option phản ứng sự kiện (A/B)
 *   GET  /api/ending/{sessionId}           → lấy kết cục game (khi GAME_OVER)
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")   // cho phép ReactTS gọi từ bất kỳ origin
@RequiredArgsConstructor
@Tag(name = "Game", description = "API chính của game CNH-HĐH Việt Nam 2045")
public class GameController {

    /** Inject SERVICE INTERFACE — không inject Impl */
    private final GameService gameService;

    // ================================================================
    //  POST /api/start
    //  Bắt đầu phiên game mới
    // ================================================================

    /**
     * Bắt đầu game mới.
     *
     * Request body:
     *   { "fullName": "Nguyễn Văn A", "avatarId": 3 }
     *
     * Xử lý nội bộ (GameServiceImpl):
     *   1. Tạo User từ fullName (nếu chưa có)
     *   2. Tạo GameSession với chỉ số khởi đầu
     *   3. Khởi tạo 4 RegionState (Urban / Agri / Industry / RD)
     *   4. Tính Budget ban đầu: B+ = P × 10
     *   5. Trigger Fixed Event Round 1 "Bình minh 4.0"
     *
     * Response: GameStateDTO (trạng thái ban đầu + pendingEvent Round 1)
     */
    @PostMapping("/start")
    @Operation(
        summary     = "Bắt đầu game mới",
        description = "Tạo phiên chơi, khởi tạo chỉ số và kích hoạt Fixed Event Round 1"
    )
    public ResponseEntity<ApiResponse<GameStateDTO>> startGame(
            @Valid @RequestBody StartRequestDTO request) {

        GameStateDTO state = gameService.startGame(request);
        return ResponseEntity.ok(
                ApiResponse.ok("Phiên game mới đã bắt đầu! Chào mừng " + request.getFullName(), state)
        );
    }

    // ================================================================
    //  GET /api/session/{id}
    //  Lấy trạng thái phiên game
    // ================================================================

    /**
     * Lấy toàn bộ trạng thái game của một phiên.
     *
     * Response: GameStateDTO gồm:
     *   - Tất cả chỉ số: T_urban, T_agri, Gap, E, S, P, Budget, Innovation
     *   - currentRound, status, endingType
     *   - List<RegionDTO> (4 vùng)
     *   - pendingEvent (nếu có sự kiện đang chờ xử lý)
     */
    @GetMapping("/session/{id}")
    @Operation(
        summary     = "Lấy trạng thái game",
        description = "Trả về toàn bộ chỉ số, vùng lãnh thổ và sự kiện đang chờ (nếu có)"
    )
    public ResponseEntity<ApiResponse<GameStateDTO>> getSession(
            @PathVariable Long id) {

        GameStateDTO state = gameService.getGameState(id);
        return ResponseEntity.ok(ApiResponse.ok(state));
    }

    // ================================================================
    //  POST /api/play/{sessionId}
    //  Thực hiện một round
    // ================================================================

    /**
     * Chọn Policy và xử lý một round.
     *
     * Request body:
     *   { "policyId": 5 }
     *
     * Xử lý nội bộ (GameServiceImpl.processRound):
     *   1. Kiểm tra session đang IN_PROGRESS, không có pendingEvent
     *   2. Kiểm tra Budget đủ để dùng Policy
     *   3. applyPolicy → T_urban/T_agri/I/env/budget thay đổi
     *   4. recalculateAll → Gap → E → SocialUnrest → S → T → P
     *   5. checkEnding → S < -20 ? Ending 4 (Game Over ngay)
     *   6. triggerFixedEvent (round 2,5,8,12,15)
     *   7. triggerRandomEvent (12 điều kiện: I<25, Gap>50, E<40...)
     *   8. Budget += P × 10, currentRound++
     *   9. Lưu ActionLog snapshot
     *
     * Response:
     *   - GameStateDTO sau round
     *   - pendingEvent ≠ null → client phải gọi POST /event-option trước round tiếp
     *   - status = GAME_OVER → xem kết cục tại GET /ending/{sessionId}
     */
    @PostMapping("/play/{sessionId}")
    @Operation(
        summary     = "Thực hiện round",
        description = "Chọn chính sách, hệ thống tính lại Gap/E/S/P và kiểm tra 4 điều kiện ending"
    )
    public ResponseEntity<ApiResponse<GameStateDTO>> playRound(
            @PathVariable Long sessionId,
            @Valid @RequestBody ProcessRoundRequest request) {

        GameStateDTO state = gameService.processRound(sessionId, request.getPolicyId());

        // Thông điệp động theo trạng thái trả về
        String message;
        if ("GAME_OVER".equals(state.getStatus().name())) {
            message = "Game kết thúc! Kết cục: " + state.getEndingType();
        } else if (state.getPendingEvent() != null) {
            message = "Sự kiện xảy ra: " + state.getPendingEvent().getTitle()
                    + " — Hãy chọn phương án phản ứng!";
        } else {
            message = "Round " + (state.getCurrentRound() - 1)
                    + " hoàn thành. Bắt đầu Round " + state.getCurrentRound();
        }

        return ResponseEntity.ok(ApiResponse.ok(message, state));
    }

    // ================================================================
    //  POST /api/event-option/{sessionId}
    //  Chọn option A/B phản ứng với sự kiện đang chờ
    // ================================================================

    /**
     * Người chơi chọn phương án phản ứng với sự kiện (A hoặc B).
     *
     * Request body:
     *   { "eventOptionId": 3 }
     *
     * Xử lý nội bộ (GameServiceImpl.chooseEventOption):
     *   1. Lấy EventOption từ DB theo eventOptionId
     *   2. applyEventOption → cập nhật T_urban, T_agri, I, env, budget
     *      (bao gồm cả stabilityDirectEffect nếu có)
     *   3. recalculateAll → Gap → E → SocialUnrest → S → T → P
     *   4. checkEnding → nếu S < -20, set GAME_OVER ngay
     *   5. Lưu ActionLog (actionType = EVENT_OPTION_CHOICE)
     *   6. Lưu session
     *
     * Response:
     *   - GameStateDTO trạng thái sau khi áp dụng lựa chọn
     *   - pendingEvent = null (đã giải quyết xong)
     *   - Nếu status = GAME_OVER → gọi GET /ending/{sessionId}
     *
     * Lưu ý: Phải gọi endpoint này TRƯỚC khi gọi POST /play/{sessionId} tiếp theo
     *         nếu state trả về có pendingEvent != null
     */
    @PostMapping("/event-option/{sessionId}")
    @Operation(
        summary     = "Chọn phương án phản ứng sự kiện",
        description = "Áp dụng lựa chọn A/B, tính lại Gap/E/S/P, kiểm tra ending. " +
                      "Phải gọi trước khi chơi round tiếp nếu có pendingEvent."
    )
    public ResponseEntity<ApiResponse<GameStateDTO>> chooseEventOption(
            @PathVariable Long sessionId,
            @Valid @RequestBody ChooseOptionRequest request) {

        GameStateDTO state = gameService.chooseEventOption(sessionId, request.getEventOptionId());

        String message;
        if ("GAME_OVER".equals(state.getStatus().name())) {
            message = "Lựa chọn đã áp dụng. Game kết thúc! Kết cục: " + state.getEndingType();
        } else {
            message = "Đã xử lý sự kiện. Tiếp tục Round " + state.getCurrentRound();
        }

        return ResponseEntity.ok(ApiResponse.ok(message, state));
    }

    // ================================================================
    //  GET /api/ending/{sessionId}
    //  Lấy màn hình kết cục game
    // ================================================================

    /**
     * Lấy thông tin kết cục đầy đủ khi game kết thúc (status = GAME_OVER).
     *
     * Response: EndingDTO gồm:
     *   - endingType: PROSPERITY / UNEVEN_DEVELOPMENT / DEPENDENCY_TRAP / STABILITY_COLLAPSE
     *   - title, description: mô tả văn học kết cục
     *   - finalRound: round kết thúc
     *   - radarData: 6 trục biểu đồ spider chart (I, E, T_urban, T_agri, env, S)
     *   - academicComment: phân tích theo quan điểm Mác-Lênin
     *   - finalScore (0-100), achievementRank: xếp hạng thành tích
     *
     * Lỗi 400 nếu game chưa kết thúc (status = IN_PROGRESS).
     */
    @GetMapping("/ending/{sessionId}")
    @Operation(
        summary     = "Lấy kết cục game",
        description = "Trả về EndingDTO đầy đủ khi game GAME_OVER: " +
                      "4 endings, radar chart, nhận xét học thuật MLN, điểm và xếp hạng"
    )
    public ResponseEntity<ApiResponse<EndingDTO>> getEnding(
            @PathVariable Long sessionId) {

        EndingDTO ending = gameService.getEnding(sessionId);
        return ResponseEntity.ok(
                ApiResponse.ok("Kết thúc game — " + ending.getTitle(), ending)
        );
    }
}
