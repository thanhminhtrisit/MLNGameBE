package com.mln.cnh_hdh_vietnam_2045.service;

import com.mln.cnh_hdh_vietnam_2045.dto.EndingDTO;
import com.mln.cnh_hdh_vietnam_2045.dto.GameStateDTO;
import com.mln.cnh_hdh_vietnam_2045.dto.StartRequestDTO;

/**
 * Service Interface: Toàn bộ logic game CNH-HĐH Việt Nam 2045
 *
 * Controller chỉ được inject và gọi interface này.
 * KHÔNG inject trực tiếp GameServiceImpl.
 *
 * Flow một round:
 *   startGame → processRound (applyPolicy → triggerFixedEvent
 *             → triggerRandomEvent → calculateStability → checkEnding)
 *   → nếu có event: chooseEventOption
 *   → lặp lại đến round 15 hoặc game over
 */
public interface GameService {

    /**
     * Khởi tạo phiên game mới
     * - Tự động tạo User từ fullName (nếu chưa tồn tại)
     * - Tạo GameSession với chỉ số ban đầu
     * - Tạo 4 RegionState (Urban / Agri / Industry / RD)
     * - Trigger Fixed Event round 1 → trả về pendingEvent nếu có
     *
     * @param dto  thông tin bắt đầu: fullName + avatarId
     * @return GameStateDTO trạng thái ban đầu
     */
    GameStateDTO startGame(StartRequestDTO dto);

    /**
     * Lấy trạng thái game hiện tại
     * Bao gồm tất cả chỉ số, vùng lãnh thổ, sự kiện đang chờ
     *
     * @param sessionId ID phiên game
     * @return GameStateDTO đầy đủ
     */
    GameStateDTO getGameState(Long sessionId);

    /**
     * Xử lý một round:
     *   1. Kiểm tra session hợp lệ (IN_PROGRESS, không có pending event)
     *   2. Kiểm tra budget đủ để dùng policy
     *   3. applyPolicy → cập nhật T_urban, T_agri, I, env, budget
     *   4. triggerFixedEvent → nếu round có fixed event, set pendingEvent
     *   5. triggerRandomEvent → kiểm tra điều kiện, nếu thỏa, set pendingEvent
     *   6. calculateStability → tính lại Gap, E, S
     *   7. checkEnding → kiểm tra 4 điều kiện kết thúc
     *   8. Tăng round, regenerate budget, lưu ActionLog + GameSession
     *
     * @param sessionId  ID phiên game
     * @param policyId   ID chính sách người chơi chọn
     * @return GameStateDTO trạng thái sau round + pendingEvent nếu có event
     */
    GameStateDTO processRound(Long sessionId, Long policyId);

    /**
     * Người chơi chọn option phản ứng với sự kiện đang chờ
     *   1. Kiểm tra session có pending event không
     *   2. Áp dụng tác động của EventOption
     *   3. Tính lại Gap, E, S
     *   4. checkEnding
     *   5. Lưu ActionLog (EVENT_OPTION_CHOICE)
     *   6. Xóa pending event
     *
     * @param sessionId      ID phiên game
     * @param eventOptionId  ID lựa chọn event option
     * @return GameStateDTO trạng thái sau khi xử lý event
     */
    GameStateDTO chooseEventOption(Long sessionId, Long eventOptionId);

    /**
     * Lấy thông tin kết cục game (chỉ khi status = GAME_OVER)
     * Bao gồm: EndingType, mô tả, radarData, academicComment, finalScore
     *
     * @param sessionId ID phiên game đã kết thúc
     * @return EndingDTO đầy đủ
     */
    EndingDTO getEnding(Long sessionId);
}
