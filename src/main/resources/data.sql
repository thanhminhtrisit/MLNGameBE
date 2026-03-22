-- ============================================================
--  SEED DATA: CNH-HĐH Việt Nam 2045
--  PostgreSQL — chạy sau khi Hibernate tạo schema
--
--  Bao gồm:
--    • 12 Policy  (6 lĩnh vực: ECONOMIC, SOCIAL, POLITICAL,
--                               AGRARIAN, URBAN, ENVIRONMENTAL)
--    •  8 Fixed Event  (Round 1, 2, 3, 4, 5, 8, 12, 15)
--    • 12 Random Event (trigger theo điều kiện chỉ số)
--    • 40 EventOption  (2 option A/B cho mỗi event)
-- ============================================================


-- ============================================================
--  POLICIES  (12 chính sách)
--
--  Cột effects ánh xạ vào GameSession:
--    t_urban_effect            → session.tUrban
--    t_agri_effect             → session.tAgri
--    industrialization_effect  → session.innovation  (I)
--    environmental_damage_effect → session.environmentalDamage
--    budget_effect             → session.budget (ngoài cost)
-- ============================================================

INSERT INTO policies
    (id, name, description, moral_justification, category, cost,
     t_urban_effect, t_agri_effect, industrialization_effect,
     environmental_damage_effect, budget_effect)
VALUES

-- ── URBAN ─────────────────────────────────────────────────────────
(1,
 'Phủ sóng 5G và Hạ tầng số Đô thị',
 'Đầu tư phủ sóng 5G, xây dựng trung tâm dữ liệu và hỗ trợ tập đoàn công nghệ lớn tại Hà Nội, TP.HCM.',
 'Phát triển LLSX công nghệ cao tại đô thị là bước tiên phong CNH-HĐH. Phù hợp quy luật LLSX phát triển trước, kéo theo biến đổi QHSX theo sau.',
 'URBAN', 500,
 15, 0, 2, 3, 0),

-- ── AGRARIAN ──────────────────────────────────────────────────────
(2,
 'Phổ cập Kỹ năng số Nông thôn',
 'Mở các lớp đào tạo ngắn hạn về thương mại điện tử và công nghệ tưới tiêu thông minh cho nông dân trên toàn quốc.',
 'Thực hiện nguyên tắc công-nông liên minh của Lênin. Giảm Gap đô thị-nông thôn là điều kiện để Equality bền vững, tránh Ending 2.',
 'AGRARIAN', 300,
 0, 10, 3, 0, 0),

-- ── ECONOMIC ──────────────────────────────────────────────────────
(3,
 'Trải thảm đỏ FDI — Miễn thuế 10 năm',
 'Miễn thuế 10 năm và cung cấp đất giá rẻ cho nhà máy thâm dụng lao động. Tăng tốc xuất khẩu gia công lắp ráp.',
 'Sử dụng tư bản ngoại để tích lũy ban đầu theo tinh thần NEP của Lênin. Nhưng chỉ là giai đoạn tạm thời — nếu I không tăng sẽ rơi vào Ending 3 (Bẫy lệ thuộc).',
 'ECONOMIC', 200,
 15, 0, -5, 8, 400),

(4,
 'Chỉ cấp phép FDI có Trung tâm R&D',
 'Ép các tập đoàn nước ngoài xây phòng thí nghiệm và thuê kỹ sư Việt Nam cùng nghiên cứu.',
 'Gắn thu hút FDI với tự chủ công nghệ: biến Khoa học thành LLSX trực tiếp. Đây là cách tiếp thu LLSX mà không đánh mất chủ quyền kỹ thuật.',
 'ECONOMIC', 600,
 8, 0, 12, 5, 100),

-- ── SOCIAL ────────────────────────────────────────────────────────
(5,
 'Đào tạo nghề 4.0 — Trường nghề STEM hiện đại',
 'Xây dựng hệ thống trường nghề hiện đại đào tạo kỹ sư nội địa, tập trung STEM và kỹ năng số 4.0.',
 'Đào tạo con người là đầu tư vào LLSX bền vững nhất. Người lao động có kỹ năng = LLSX tiên tiến = nền tảng CNXH hiện đại.',
 'SOCIAL', 300,
 3, 3, 15, 0, 0),

(6,
 'Chính sách An sinh Xã hội Toàn diện',
 'Tăng lương tối thiểu, mở rộng bảo hiểm xã hội, hỗ trợ lao động phi chính thức và vùng sâu vùng xa.',
 'Giải quyết công bằng xã hội là điều kiện tiên quyết để ổn định. E tăng → SocialUnrest giảm → P tăng → kinh tế phát triển bền vững.',
 'SOCIAL', 350,
 0, 5, 3, -5, -200),

-- ── POLITICAL ─────────────────────────────────────────────────────
(7,
 'Quỹ Đổi mới Sáng tạo Quốc gia',
 'Tài trợ kỹ sư Việt Nam tự viết phần mềm thay thế công nghệ ngoại. Ưu tiên AI, chip nội địa, phần mềm quản lý sản xuất.',
 'Biến Khoa học - Kỹ thuật thành LLSX trực tiếp theo Mác. Tự chủ công nghệ là con đường thoát khỏi bẫy lệ thuộc tư bản ngoại quốc và giải quyết Event Bẫy bản quyền.',
 'POLITICAL', 500,
 2, 2, 20, 0, -100),

-- ── AGRARIAN ──────────────────────────────────────────────────────
(8,
 'Cơ giới hóa và Hiện đại hóa Nông nghiệp',
 'Đưa máy gặt, máy cấy, hệ thống tưới thông minh vào đồng ruộng. Hỗ trợ nông dân tiếp cận công nghệ chính xác.',
 'Giải phóng sức lao động nông thôn khỏi lao động cơ bắp — đây là CNH-HĐH nông nghiệp đúng lộ trình Mác đề ra. Gap giảm → QHSX phù hợp LLSX → Equality tăng.',
 'AGRARIAN', 400,
 0, 18, 3, 2, 0),

(9,
 'Hạ tầng Internet và Số hóa Nông thôn',
 'Phủ sóng internet tốc độ cao đến 100% xã vùng sâu vùng xa, kết nối nông dân với thị trường số.',
 'Xóa bỏ khoảng cách đô thị-nông thôn bằng hạ tầng số là biểu hiện cụ thể của chính sách công bằng XHCN. T_agri tăng → Gap giảm → E tăng → S tăng.',
 'AGRARIAN', 250,
 0, 12, 5, 0, 0),

-- ── ENVIRONMENTAL ─────────────────────────────────────────────────
(10,
 'Chương trình Công nghiệp Xanh Bền vững',
 'Chuyển đổi khu công nghiệp sang năng lượng tái tạo, áp dụng tiêu chuẩn phát thải quốc tế ISO 14001.',
 'Phát triển bền vững là điều kiện để CNXH tồn tại lâu dài. Tài nguyên thiên nhiên là của chung toàn xã hội — bảo vệ môi trường là bảo vệ LLSX cho các thế hệ sau.',
 'ENVIRONMENTAL', 350,
 5, 3, 8, -15, -50),

(11,
 'Luật Bảo vệ Môi trường Nghiêm ngặt',
 'Ban hành và thực thi luật môi trường khắt khe: đóng cửa nhà máy vi phạm, phạt nặng xả thải.',
 'Bảo vệ tài nguyên thiên nhiên là bảo vệ tư liệu sản xuất của toàn xã hội. Môi trường ô nhiễm là biểu hiện của mâu thuẫn giữa lợi ích tư nhân và lợi ích công cộng theo Mác.',
 'ENVIRONMENTAL', 150,
 0, 2, 2, -20, -100),

-- ── ECONOMIC ──────────────────────────────────────────────────────
(12,
 'Khu Kinh tế Đặc biệt Công nghệ cao',
 'Thành lập khu kinh tế đặc biệt với hạ tầng đẳng cấp quốc tế, thu hút tập đoàn công nghệ cao toàn cầu.',
 'Tập trung nguồn lực tạo điểm bứt phá LLSX — chiến lược đầu tàu dẫn dắt CNH-HĐH. Cần lan tỏa đồng đều để tránh Ending 2 (Đứt gãy).',
 'ECONOMIC', 700,
 20, 0, 15, 10, 500)

ON CONFLICT (id) DO NOTHING;


-- ============================================================
--  GAME EVENTS — FIXED  (8 sự kiện cố định theo round)
--
--  Round 1 : Bình minh 4.0
--  Round 2 : Cơn lốc FDI
--  Round 3 : Bài toán Nhân lực
--  Round 4 : Tự chủ hay Ngoại lực
--  Round 5 : Hiệp định FTA
--  Round 8 : Số hóa Nông thôn
--  Round 12: Khủng hoảng Chip
--  Round 15: Tổng kết 2045
-- ============================================================

INSERT INTO game_events
    (id, name, description, moral_justification, type, fixed_round, trigger_condition)
VALUES

(1,
 'Bình minh Kỷ nguyên 4.0',
 'Thế giới bùng nổ Cách mạng Công nghiệp lần thứ tư. Việt Nam đứng trước cơ hội bứt phá nhưng nguồn lực có hạn. Chọn một hướng đi mũi nhọn để bắt đầu.',
 'Cách mạng CN 4.0 là bước nhảy vọt của LLSX toàn cầu. Theo Mác, quốc gia nào nắm được LLSX tiên tiến sẽ giữ vị thế thống trị. Đây là thời cơ lịch sử không được bỏ lỡ.',
 'FIXED', 1, NULL),

(2,
 'Cơn lốc FDI — Cơ hội hay Cái bẫy?',
 'Các tập đoàn điện tử lớn từ Hàn Quốc, Đài Loan, Mỹ muốn đầu tư vào Việt Nam. Đây là cơ hội tăng vọt công nghệ nhưng đi kèm rủi ro lệ thuộc.',
 'Thu hút FDI là tận dụng mâu thuẫn nội tại của CNTB để phát triển LLSX. Lênin đã làm điều tương tự với NEP. Nhưng cần tỉnh táo: lệ thuộc công nghệ = mất tự chủ = nguy cơ Ending 3.',
 'FIXED', 2, NULL),

(3,
 'Bài toán Nhân lực — Người hay Máy?',
 'Máy móc hiện đại đã về nhưng không tìm được người vận hành đủ trình độ tại Việt Nam. Các nhà máy đang cần giải pháp ngay.',
 'Mâu thuẫn giữa LLSX (máy móc hiện đại) và QHSX (trình độ lao động thấp) là biểu hiện điển hình trong giai đoạn quá độ. Giải quyết bằng con người hay bằng thuê ngoại viện?',
 'FIXED', 3, NULL),

(4,
 'Tự chủ hay Ngoại lực — Lối thoát cho Lệ thuộc?',
 'Doanh nghiệp đang kẹt giữa hai gọng kìm: năng suất cao nhờ ngoại viện nhưng Innovation (I) thấp, chi phí bản quyền ăn mòn ngân sách mỗi round. Đã đến lúc chọn lối thoát.',
 'Đây là bài toán kinh điển giữa ngoại lực và nội lực. Lênin nhấn mạnh: tự chủ kinh tế là nền tảng tự chủ chính trị. Tiếp tục lệ thuộc hay đầu tư giải phóng?',
 'FIXED', 4, NULL),

(5,
 'Hiệp định FTA Thế hệ mới',
 'Việt Nam vừa ký kết hiệp định thương mại tự do thế hệ mới với khối EU và CPTPP. Cơ hội xuất khẩu bùng nổ nhưng nông nghiệp nội địa chịu áp lực cạnh tranh lớn.',
 'FTA mở rộng thị trường xuất khẩu — thúc đẩy P. Nhưng theo biện chứng duy vật: cơ hội luôn đi kèm thách thức. Tận dụng mà không bảo vệ nông nghiệp → Gap tăng → Ending 2.',
 'FIXED', 5, NULL),

(6,
 'Số hóa Nông thôn — Cuộc cách mạng Xanh 2.0',
 'Chính phủ phát động chương trình số hóa nông thôn toàn quốc. Đây là cơ hội thu hẹp Gap và nâng cao Equality, nhưng cần nguồn lực lớn.',
 'Hiện đại hóa nông nghiệp là yêu cầu khách quan của CNH-HĐH theo Mác. Giai cấp nông dân cần được trang bị LLSX tiên tiến để không bị bỏ lại phía sau trong quá trình phát triển.',
 'FIXED', 8, NULL),

(7,
 'Khủng hoảng Chip Toàn cầu',
 'Căng thẳng địa chính trị gây đứt gãy chuỗi cung ứng chip bán dẫn. Các nhà máy điện tử Việt Nam đứng trước nguy cơ đình trệ sản xuất.',
 'Khủng hoảng chip là minh chứng rõ ràng nhất về nguy hiểm của lệ thuộc LLSX vào tư bản ngoại. CNTB tạo ra sự phụ thuộc lẫn nhau rồi dùng nó làm vũ khí địa chính trị.',
 'FIXED', 12, NULL),

(8,
 'Tổng kết CNH-HĐH 2045 — Đánh giá Cuối cùng',
 'Năm 2045, Đại hội Đảng tổng kết 20 năm thực hiện CNH-HĐH. Đây là thời điểm định hình di sản lịch sử của giai đoạn phát triển quan trọng nhất.',
 'Lịch sử sẽ phán xét đường lối CNH-HĐH dựa trên kết quả cụ thể: T_urban, T_agri, Innovation, Equality. Mác nhấn mạnh: lý luận phải được kiểm chứng qua thực tiễn.',
 'FIXED', 15, NULL)

ON CONFLICT (id) DO NOTHING;


-- ============================================================
--  GAME EVENTS — RANDOM  (12 sự kiện ngẫu nhiên)
--
--  trigger_condition khớp với FormulaCalculator.evaluateTriggerCondition()
--  Mã trigger:
--    BAY_BAN_QUYEN  → I < 25
--    LY_HUONG       → Gap > 50
--    DINH_CONG      → E < 30
--    BAO_DONG       → E ≤ 10
--    TAY_CHAI       → E < 40
--    TN_40          → T_urban tăng > 10 so với round trước
--    O_NHIEM        → P > 60 & E < 50
--    CHAY_MAU       → E < 40 & I > 40
--    RAC_THAI       → P > 70
--    DEEPFAKE       → E < 40 & T_urban > 60
--    STARTUP        → ngẫu nhiên ~20%
--    GIA_CONG       → I < 30
-- ============================================================

INSERT INTO game_events
    (id, name, description, moral_justification, type, fixed_round, trigger_condition)
VALUES

(9,
 'Bẫy Bản quyền Phần mềm',
 'Vì Innovation (I) quá thấp, các tập đoàn nước ngoài đột ngột tăng phí bản quyền phần mềm quản lý nhà máy lên gấp đôi. Ngân sách bị đe dọa.',
 'Đây là biểu hiện của sự chiếm đoạt giá trị thặng dư thông qua sở hữu trí tuệ — hình thức bóc lột hiện đại mà Mác đã phân tích. Thoát bẫy bằng cách nâng I lên ≥ 25.',
 'RANDOM', NULL, 'BAY_BAN_QUYEN'),

(10,
 'Làn sóng Ly hương Ồ ạt',
 'Gap công nghệ đô thị-nông thôn quá lớn. Thanh niên bỏ ruộng vườn đổ xô ra thành phố tìm việc, nông thôn thiếu lao động trầm trọng.',
 'Ly hương hàng loạt là hệ quả tất yếu của phát triển không đồng đều — quy luật kinh tế chính trị Mác đã cảnh báo. Gap > 50 là dấu hiệu nguy hiểm dẫn đến Ending 2.',
 'RANDOM', NULL, 'LY_HUONG'),

(11,
 'Làn sóng Đình công Toàn quốc',
 'Công nhân ở nhiều khu công nghiệp đồng loạt đình công đòi tăng lương và cải thiện điều kiện làm việc. Sản xuất đình trệ.',
 'Đình công là biểu hiện của đấu tranh giai cấp giữa công nhân và tư bản theo lý luận Mác-Lênin. Equality < 30 là tín hiệu giai cấp lao động không còn chịu đựng được sự bóc lột.',
 'RANDOM', NULL, 'DINH_CONG'),

(12,
 'Bạo động Giai cấp',
 'Bất bình đẳng chạm đáy. Bạo loạn nổ ra ở nhiều tỉnh thành, đám đông tấn công các khu công nghiệp và văn phòng chính quyền.',
 'Khi Equality ≤ 10, mâu thuẫn giai cấp bùng phát thành xung đột vũ trang. Đây là quy luật lịch sử Mác đã chỉ ra: áp bức tột độ dẫn đến cách mạng tột độ. Cần hành động khẩn cấp.',
 'RANDOM', NULL, 'BAO_DONG'),

(13,
 'Tẩy chay Quốc tế — Nhãn hàng Rời bỏ',
 'Các nhãn hàng quốc tế bị áp lực từ tổ chức nhân quyền, bắt đầu rút khỏi Việt Nam vì điều kiện lao động kém. Xuất khẩu sụt giảm.',
 'Sự kiện này phản ánh mâu thuẫn giữa lợi nhuận ngắn hạn và phát triển bền vững. Equality thấp không chỉ là vấn đề nội bộ mà còn ảnh hưởng đến vị thế quốc tế.',
 'RANDOM', NULL, 'TAY_CHAI'),

(14,
 'Thất nghiệp 4.0 — Robot Thay người',
 'Công nghệ đô thị tăng quá nhanh, robot và AI thay thế hàng loạt công nhân nhà máy. Tỷ lệ thất nghiệp tăng đột biến.',
 'Tự động hóa là biểu hiện mâu thuẫn giữa LLSX (robot) và QHSX (quan hệ lao động cũ). Theo Mác, cần cải cách QHSX — đào tạo lại lao động — để LLSX và QHSX phù hợp nhau.',
 'RANDOM', NULL, 'TN_40'),

(15,
 'Ô nhiễm Nguồn nước Nghiêm trọng',
 'Phát triển công nghiệp quá nhanh mà thiếu kiểm soát môi trường gây ô nhiễm sông ngòi, ảnh hưởng nước sinh hoạt hàng triệu người.',
 'Ô nhiễm môi trường là biểu hiện của mâu thuẫn giữa lợi ích sản xuất tư nhân ngắn hạn và lợi ích cộng đồng dài hạn. Đây là giới hạn của phát triển LLSX thiếu định hướng XHCN.',
 'RANDOM', NULL, 'O_NHIEM'),

(16,
 'Chảy máu Chất xám',
 'Kỹ sư giỏi và nhà nghiên cứu xuất sắc liên tục di cư ra nước ngoài vì thu nhập thấp và môi trường làm việc kém. Năng lực Innovation bị đe dọa.',
 'Chảy máu chất xám xảy ra khi Equality thấp nhưng I cao — người tài thấy không có tương lai trong nước. Mác nhấn mạnh: LLSX là con người, mất nhân tài = mất LLSX quan trọng nhất.',
 'RANDOM', NULL, 'CHAY_MAU'),

(17,
 'Khủng hoảng Rác thải Điện tử',
 'Năng suất công nghiệp bùng nổ kéo theo rác thải điện tử tràn ngập. Việt Nam trở thành bãi rác công nghệ của thế giới.',
 'Rác thải điện tử là mặt trái của CNH nhanh thiếu bền vững. Theo biện chứng duy vật: lượng đổi (sản xuất tăng) kéo theo chất đổi (hệ quả môi trường). Cần cân bằng P và môi trường.',
 'RANDOM', NULL, 'RAC_THAI'),

(18,
 'Tấn công Deepfake và Khủng hoảng Tin giả',
 'Khi công nghệ cao nhưng xã hội bất ổn, các thế lực thù địch tung deepfake chống chính quyền. Niềm tin xã hội sụt giảm.',
 'Deepfake là vũ khí chiến tranh thông tin thời đại 4.0 — tận dụng mâu thuẫn xã hội để khuếch đại bất ổn. Chỉ có Equality cao mới tạo nền tảng xã hội ổn định trước tin giả.',
 'RANDOM', NULL, 'DEEPFAKE'),

(19,
 'Bùng nổ Phong trào Startup',
 'Hệ sinh thái khởi nghiệp đột ngột bùng nổ với hàng trăm startup công nghệ nông nghiệp và fintech nhận vốn quốc tế.',
 'Startup là biểu hiện của năng lực sáng tạo nội sinh — LLSX tự phát triển từ bên trong. Đây là tín hiệu tích cực về tự chủ công nghệ và động lực đổi mới sáng tạo quốc gia.',
 'RANDOM', NULL, 'STARTUP'),

(20,
 'Cơn sốt Gia công Giá rẻ',
 'Nhiều tập đoàn quốc tế chỉ muốn đặt nhà máy gia công lắp ráp giá rẻ tại Việt Nam, không chuyển giao công nghệ. Innovation (I) bị kéo xuống.',
 'Gia công giá rẻ là bẫy kinh tế điển hình: tăng GDP ngắn hạn nhưng không tích lũy LLSX. Theo Mác, đây là hình thức xuất khẩu lao động rẻ mạt — giá trị thặng dư chảy về tư bản ngoại.',
 'RANDOM', NULL, 'GIA_CONG')

ON CONFLICT (id) DO NOTHING;


-- ============================================================
--  EVENT OPTIONS  (2 option A/B cho mỗi event = 40 options)
--
--  Cột: id, event_id, option_text, moral_justification,
--       t_urban_effect, t_agri_effect, industrialization_effect,
--       environmental_damage_effect, budget_effect, stability_direct_effect
-- ============================================================

INSERT INTO event_options
    (id, event_id, option_text, moral_justification,
     t_urban_effect, t_agri_effect, industrialization_effect,
     environmental_damage_effect, budget_effect, stability_direct_effect)
VALUES

-- ── Round 1: Bình minh 4.0 (event_id = 1) ────────────────────────
(1, 1,
 '[A] Tập trung hạ tầng số Đô thị — Ưu tiên Lực lượng sản xuất',
 'Phát triển LLSX đô thị là bước đi tiên phong nhưng cần chú ý Gap sẽ tăng. LLSX phát triển nhanh mà QHSX không theo kịp dễ dẫn đến bất ổn.',
 15, 0, 2, 3, -500, 0.0),

(2, 1,
 '[B] Phổ cập kỹ năng số Nông thôn — Ưu tiên Quan hệ sản xuất',
 'Củng cố QHSX, đảm bảo người lao động không bị bỏ lại phía sau. Gap giảm, Equality tăng — nền tảng ổn định bền vững hơn dù tăng trưởng chậm hơn.',
 0, 10, 3, 0, -300, 0.0),

-- ── Round 2: Cơn lốc FDI (event_id = 2) ─────────────────────────
(3, 2,
 '[A] Trải thảm đỏ — Đón nhận mọi dự án lắp ráp',
 'Tận dụng tư bản ngoại để tăng tốc P ngắn hạn. Nhưng I giảm → nguy cơ Ending 3. Đây là lựa chọn của NEP: chấp nhận tư bản tạm thời để tích lũy.',
 15, 0, -5, 8, -200, 0.0),

(4, 2,
 '[B] Có chọn lọc — Chỉ cấp phép dự án có trung tâm R&D',
 'Đầu tư dài hạn vào tự chủ công nghệ. I tăng mạnh, tránh Ending 3. Phù hợp định hướng CNXH: không phụ thuộc tư bản ngoại về LLSX.',
 8, 0, 12, 5, -600, 0.0),

-- ── Round 3: Bài toán nhân lực (event_id = 3) ────────────────────
(5, 3,
 '[A] Thuê chuyên gia nước ngoài vận hành nhà máy',
 'Giải quyết ngay vấn đề LLSX ngắn hạn nhưng không tích lũy tri thức nội địa. Equality giảm do chênh lệch lương lớn. I không tăng — bẫy lệ thuộc tiếp diễn.',
 10, 0, 0, 2, -400, 0.0),

(6, 3,
 '[B] Đào tạo nghề 4.0 STEM trong nước',
 'Đầu tư vào con người — LLSX bền vững nhất. Tuy hiệu quả chậm hơn nhưng xây dựng năng lực nội sinh. I tăng mạnh, giúp thoát khỏi Bẫy bản quyền.',
 3, 3, 15, 0, -300, 0.0),

-- ── Round 4: Tự chủ hay Ngoại lực (event_id = 4) ─────────────────
(7, 4,
 '[A] Thành lập Quỹ Đổi mới Sáng tạo Quốc gia',
 'Biến Khoa học thành LLSX trực tiếp — con đường thoát Bẫy lệ thuộc về lâu dài. Ngắn hạn P giảm do xáo trộn hệ thống, nhưng đây là lựa chọn XHCN đúng đắn.',
 2, 2, 20, 0, -500, 0.0),

(8, 4,
 '[B] Cơ giới hóa Nông nghiệp điểm — Thu hẹp Gap',
 'Giải quyết mất cân bằng đô thị-nông thôn, tăng Equality. Gap giảm → S tăng → ổn định hơn. Nhưng I không tăng, vẫn cần giải quyết Bẫy lệ thuộc sau.',
 0, 18, 3, 2, -400, 0.0),

-- ── Round 5: Hiệp định FTA (event_id = 5) ────────────────────────
(9, 5,
 '[A] Tận dụng FTA — Đẩy mạnh xuất khẩu công nghiệp',
 'Mở rộng thị trường xuất khẩu, tăng P và ngân sách. Nhưng tập trung vào đô thị sẽ làm Gap tăng. Cần bù đắp bằng chính sách nông nghiệp ở round tiếp theo.',
 10, 0, 5, 5, 400, 0.0),

(10, 5,
 '[B] Đàm phán bảo vệ Nông nghiệp nội địa',
 'Bảo vệ nông dân khỏi cạnh tranh không lành mạnh từ nông sản nhập khẩu. T_agri tăng, Gap giảm. Phù hợp nguyên tắc bảo vệ giai cấp nông dân theo Lênin.',
 0, 8, 5, 0, -100, 0.0),

-- ── Round 8: Số hóa Nông thôn (event_id = 6) ─────────────────────
(11, 6,
 '[A] Đầu tư hạ tầng số nông thôn toàn diện',
 'Hiện đại hóa toàn diện nông thôn — thu hẹp Gap mạnh mẽ. T_agri tăng cao, Equality cải thiện. Đây là biện pháp XHCN triệt để nhất để giải quyết bất bình đẳng vùng miền.',
 0, 15, 5, 0, -600, 0.0),

(12, 6,
 '[B] Hỗ trợ nông dân thương mại điện tử',
 'Kết nối nông dân với thị trường số — giải pháp tiết kiệm hơn, tăng thu nhập nông dân. Equality tăng, Gap giảm vừa phải. Phù hợp nguồn lực có hạn.',
 0, 10, 3, 0, -300, 3.0),

-- ── Round 12: Khủng hoảng Chip (event_id = 7) ────────────────────
(13, 7,
 '[A] Khẩn cấp phát triển chip nội địa',
 'Đầu tư lớn vào R&D chip nội địa — I tăng vọt, thoát phụ thuộc hoàn toàn. Chi phí cao nhưng đây là con đường duy nhất đảm bảo tự chủ LLSX công nghệ lâu dài.',
 5, 0, 20, 0, -600, 0.0),

(14, 7,
 '[B] Đa dạng hóa nguồn nhập khẩu chip',
 'Giải pháp tình thế: đa dạng nhà cung cấp để giảm rủi ro. Nhanh, rẻ hơn nhưng không giải quyết gốc rễ lệ thuộc. I không tăng — nguy cơ khủng hoảng chip tiếp theo vẫn còn.',
 5, 0, 0, 0, 200, 2.0),

-- ── Round 15: Tổng kết 2045 (event_id = 8) ───────────────────────
(15, 8,
 '[A] Tuyên bố thắng lợi CNH-HĐH — Di sản Lịch sử',
 'Công bố thành tựu CNH-HĐH với thế giới. Nếu các chỉ số đạt ngưỡng Ending 1, đây là khoảnh khắc lịch sử. Stability và Equality tăng nhờ tinh thần đoàn kết dân tộc.',
 3, 3, 3, -5, 0, 5.0),

(16, 8,
 '[B] Đánh giá toàn diện — Cam kết tiếp tục hoàn thiện',
 'Nhìn nhận cả thành tựu lẫn hạn chế. Thể hiện tinh thần tự phê bình và phê bình của Đảng — phẩm chất MLN. Equality tăng nhờ sự thành thật với nhân dân.',
 0, 5, 5, -3, 0, 3.0),


-- ── EVENT: Bẫy Bản quyền (event_id = 9) ─────────────────────────
(17, 9,
 '[A] Đàm phán giảm phí bản quyền với tập đoàn nước ngoài',
 'Giải pháp tình thế: giảm gánh nặng ngân sách ngay lập tức. Nhưng vẫn phụ thuộc LLSX ngoại. I tăng nhẹ nhờ quá trình đàm phán giúp hiểu rõ hơn về công nghệ.',
 0, 0, 3, 0, -200, 0.0),

(18, 9,
 '[B] Đầu tư khẩn cấp R&D — Thoát Bẫy triệt để',
 'Chi phí cao hơn ngắn hạn nhưng I tăng mạnh. Khi I ≥ 25, Bẫy bản quyền biến mất hoàn toàn. Đây là con đường XHCN: tự chủ công nghệ thay vì lệ thuộc mãi mãi.',
 2, 0, 15, 0, -400, 0.0),

-- ── EVENT: Ly hương Ồ ạt (event_id = 10) ────────────────────────
(19, 10,
 '[A] Đầu tư mạnh vào nông thôn — Giữ chân lao động',
 'T_agri tăng, Gap giảm, Equality cải thiện. Đây là giải pháp gốc rễ của vấn đề ly hương: khi nông thôn có cơ hội tốt, người dân sẽ không rời bỏ.',
 0, 10, 3, 0, -400, 2.0),

(20, 10,
 '[B] Xây dựng nhà ở xã hội tại đô thị cho người nhập cư',
 'Chấp nhận đô thị hóa, quản lý tốt hơn. T_urban tăng, budget giảm. Gap không giảm nhưng Equality tăng nhờ điều kiện sống cải thiện. Không giải quyết gốc rễ.',
 5, 0, 0, 3, -300, 1.0),

-- ── EVENT: Đình công (event_id = 11) ─────────────────────────────
(21, 11,
 '[A] Đàm phán tăng lương và cải thiện điều kiện làm việc',
 'Giải quyết mâu thuẫn lao động-tư bản bằng đàm phán hòa bình. Equality tăng, Stability trực tiếp cải thiện. Theo Lênin: giai cấp công nhân có quyền đấu tranh cho quyền lợi chính đáng.',
 0, 0, 0, 0, -300, 5.0),

(22, 11,
 '[B] Thắt chặt quản lý — Đảm bảo sản xuất tiếp tục',
 'Dập tắt đình công bằng biện pháp hành chính. P ngắn hạn được bảo vệ nhưng mâu thuẫn không được giải quyết. I và Equality giảm do tinh thần làm việc xuống thấp.',
 0, 0, -5, 0, 100, -5.0),

-- ── EVENT: Bạo động Giai cấp (event_id = 12) ─────────────────────
(23, 12,
 '[A] Cải cách khẩn cấp — Phân phối lại tài sản',
 'Biện pháp mạnh: cải cách QHSX theo hướng công bằng hơn. Chi phí ngân sách lớn nhưng Stability tăng mạnh. Theo Mác: chỉ cải cách QHSX triệt để mới giải quyết được mâu thuẫn giai cấp.',
 0, 5, 3, -5, -500, 10.0),

(24, 12,
 '[B] Thiết quân luật — Trấn áp tức thì',
 'Giải pháp cực đoan: dập tắt bạo loạn bằng vũ lực. Stability giảm thêm do mất lòng dân. I và P đều giảm. Đây là con đường dẫn thẳng đến Ending 4 nếu không thay đổi chính sách.',
 0, 0, -10, 0, 0, -10.0),

-- ── EVENT: Tẩy chay Quốc tế (event_id = 13) ─────────────────────
(25, 13,
 '[A] Cải thiện tiêu chuẩn lao động và phúc lợi',
 'Giải quyết nguyên nhân gốc rễ của tẩy chay. Equality tăng, I tăng nhờ môi trường làm việc tốt hơn. Phù hợp định hướng CNXH: người lao động là chủ thể, không phải công cụ.',
 0, 3, 5, -3, -300, 3.0),

(26, 13,
 '[B] Chiến dịch truyền thông — Phản bác tẩy chay',
 'Chi phí thấp hơn, bảo vệ hình ảnh ngắn hạn. Nhưng không giải quyết vấn đề gốc rễ. Equality không tăng — nguy cơ tẩy chay tiếp diễn ở các round sau.',
 2, 0, 2, 0, -200, 1.0),

-- ── EVENT: Thất nghiệp 4.0 (event_id = 14) ───────────────────────
(27, 14,
 '[A] Chương trình đào tạo lại lao động toàn quốc',
 'Đầu tư vào tái đào tạo lao động bị thay thế bởi tự động hóa. I tăng mạnh, Equality cải thiện. Đây là QHSX phải thích ứng với LLSX mới — biện chứng duy vật trong thực tiễn.',
 3, 3, 8, 0, -300, 3.0),

(28, 14,
 '[B] Trợ cấp thất nghiệp dài hạn',
 'Giải pháp nhân đạo ngắn hạn nhưng không giải quyết vấn đề tái cơ cấu lao động. Budget giảm nhiều. Stability tăng nhẹ do xoa dịu xã hội.',
 0, 0, 0, 0, -400, 5.0),

-- ── EVENT: Ô nhiễm Nguồn nước (event_id = 15) ────────────────────
(29, 15,
 '[A] Đầu tư hệ thống xử lý nước và công nghệ sạch',
 'Giải quyết triệt để vấn đề môi trường. Environmental_Damage giảm mạnh, Equality cải thiện. Bảo vệ sức khỏe nhân dân là trách nhiệm của nhà nước XHCN.',
 0, 2, 3, -15, -400, 2.0),

(30, 15,
 '[B] Đình chỉ nhà máy vi phạm — Xử lý nghiêm',
 'Biện pháp hành chính nhanh. Environmental_Damage giảm vừa phải, T_urban giảm do đình chỉ sản xuất. Gửi tín hiệu mạnh đến doanh nghiệp về nghĩa vụ môi trường.',
 -5, 2, 0, -10, 0, 1.0),

-- ── EVENT: Chảy máu Chất xám (event_id = 16) ─────────────────────
(31, 16,
 '[A] Chính sách đãi ngộ đặc biệt giữ chân nhân tài',
 'Tăng lương, cải thiện môi trường nghiên cứu, đầu tư phòng lab hiện đại. I tăng, Equality tăng nhờ phân phối thu nhập tốt hơn cho lao động tri thức.',
 3, 0, 5, 0, -300, 2.0),

(32, 16,
 '[B] Hợp tác từ xa — Mạng lưới chuyên gia Kiều bào',
 'Tận dụng chuyên gia Việt Nam đang ở nước ngoài qua cộng tác từ xa. Chi phí thấp, I tăng nhẹ. Không giải quyết triệt để nhưng phù hợp nguồn lực.',
 0, 0, 3, 0, -100, 1.0),

-- ── EVENT: Rác thải Điện tử (event_id = 17) ──────────────────────
(33, 17,
 '[A] Xây dựng trung tâm tái chế — Kinh tế tuần hoàn',
 'Biến rác thải thành tài nguyên — mô hình kinh tế tuần hoàn XHCN. Environmental_Damage giảm mạnh. I tăng nhờ công nghệ tái chế. Chi phí lớn nhưng bền vững.',
 2, 0, 5, -20, -300, 0.0),

(34, 17,
 '[B] Xuất khẩu rác thải sang nước thứ ba',
 'Giải pháp tình thế: chuyển vấn đề sang nơi khác. Environmental_Damage tăng nhẹ vì không xử lý gốc rễ. Stability_direct giảm do dư luận phản đối. Chi phí thấp.',
 0, 0, 0, 5, 100, -3.0),

-- ── EVENT: Deepfake (event_id = 18) ──────────────────────────────
(35, 18,
 '[A] Đầu tư an ninh mạng và năng lực phát hiện Deepfake',
 'Xây dựng năng lực kỹ thuật phòng thủ. I tăng nhờ phát triển AI phát hiện tin giả. Stability cải thiện dần khi niềm tin được khôi phục.',
 2, 0, 5, 0, -300, 3.0),

(36, 18,
 '[B] Hạn chế mạng xã hội — Kiểm soát thông tin',
 'Biện pháp tức thời nhưng gây phản ứng ngược. I giảm nhẹ do hạn chế tiếp cận thông tin. Stability giảm do bất bình về kiểm duyệt. Không bền vững.',
 0, 0, -3, 0, 0, -5.0),

-- ── EVENT: Sáng kiến Startup (event_id = 19) ─────────────────────
(37, 19,
 '[A] Hỗ trợ vốn mồi và không gian làm việc cho Startup',
 'Kích thích đổi mới sáng tạo nội sinh. I tăng mạnh, T_urban tăng nhờ hệ sinh thái số. Đây là biểu hiện tích cực của LLSX tự phát triển từ bên trong.',
 5, 0, 10, 0, -200, 2.0),

(38, 19,
 '[B] Để thị trường tự điều tiết — Không can thiệp',
 'Tiết kiệm ngân sách. Startup tự phát triển theo quy luật thị trường. I tăng nhẹ. Phù hợp khi nguồn lực hạn chế, nhưng tốc độ tăng trưởng chậm hơn.',
 2, 0, 5, 0, 0, 1.0),

-- ── EVENT: Cơn sốt Gia công (event_id = 20) ──────────────────────
(39, 20,
 '[A] Nâng cấp lên sản xuất giá trị cao — Thoát Gia công',
 'Từ chối gia công giá rẻ, đàm phán chuyển giao công nghệ và nâng cấp chuỗi giá trị. I tăng mạnh. Đây là con đường thoát Bẫy gia công theo định hướng XHCN.',
 5, 0, 12, 3, -400, 0.0),

(40, 20,
 '[B] Tiếp tục gia công — Tích lũy vốn ngắn hạn',
 'Chấp nhận gia công thêm vài round để tích lũy ngân sách. I giảm nhẹ, budget tăng. Chiến lược NEP ngắn hạn nhưng cần thoát ra trước khi P ≥ 70 và I < 30 → Ending 3.',
 5, 0, -3, 5, 300, 0.0)

ON CONFLICT (id) DO NOTHING;
