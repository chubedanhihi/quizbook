const db = require('../config/database');

const quizController = {
    // 1. Lấy danh sách câu hỏi dựa theo quizId
    getQuestions: async (req, res) => {
        try {
            const { quizId } = req.params;
            const [rows] = await db.sequelize.query('SELECT * FROM questions WHERE quiz_id = ?', {
                replacements: [quizId],
                type: db.sequelize.QueryTypes.SELECT
            });
            res.status(200).json(rows);
        } catch (error) {
            res.status(500).json({ message: "Lỗi Server", error: error.message });
        }
    },

    // 2. Lưu tiến độ khi hoàn thành bài
    updateProgress: async (req, res) => {
        try {
            const { user_id, quiz_id } = req.body;
            await db.sequelize.query(
                'INSERT INTO user_progress (user_id, quiz_id, status) VALUES (?, ?, "completed") ON DUPLICATE KEY UPDATE status="completed"',
                {
                    replacements: [user_id, quiz_id],
                    type: db.sequelize.QueryTypes.INSERT
                }
            );
            res.status(200).json({ message: "Cập nhật tiến độ thành công!" });
        } catch (error) {
            res.status(500).json({ message: "Lỗi khi lưu tiến độ", error: error.message });
        }
    },

    getQuestionsByLesson: async (req, res) => {
        try {
            const lessonId = req.query.lessonId || req.query.quizId;
            if (!lessonId) return res.status(400).json({ message: "Thiếu ID rồi!" });

            // 1. THỬ TÌM DỮ LIỆU THẬT VỚI CHÍNH CÁI ID ĐÓ (Không cần tính toán)
            let sqlQuery = `SELECT * FROM questions WHERE quiz_id = ? ORDER BY id ASC`;
            let result = await db.sequelize.query(sqlQuery, {
                replacements: [lessonId],
                type: db.sequelize.QueryTypes.SELECT
            });
            let targetRows = Array.isArray(result) ? (Array.isArray(result[0]) ? result[0] : result) : [];

            // 2. NẾU KHÔNG CÓ DỮ LIỆU THẬT, THỬ TÌM VỚI ID TỊNH TIẾN (Dành cho dải A1: 101 -> 1)
            if (targetRows.length === 0 && lessonId >= 100) {
                const altId = lessonId % 100;
                result = await db.sequelize.query(sqlQuery, {
                    replacements: [altId],
                    type: db.sequelize.QueryTypes.SELECT
                });
                targetRows = Array.isArray(result) ? (Array.isArray(result[0]) ? result[0] : result) : [];
            }

            // 3. NẾU VẪN KHÔNG CÓ THÌ MỚI DÙNG DATA MẪU (Bọc lót cuối cùng)
            if (targetRows.length === 0) {
                const currentLevel = (parseInt(lessonId) >= 200) ? "A2" : "A1";
                const fallbackData = [{ id: 999, quiz_id: parseInt(lessonId), content: "Dữ liệu mẫu: Làm sao để học tốt?", options: ["Học chăm", "Học chơi", "Không học"], correct_answer: "Học chăm", type: "multiple_choice" }];
                return res.status(200).json(fallbackData);
            }

            // Chuẩn hóa dữ liệu trả về cho Android
            const formattedRows = targetRows.map(q => {
                if (typeof q.options === 'string') {
                    try {
                        q.options = JSON.parse(q.options);
                    } catch (e) {
                        q.options = q.options.includes(',') ? q.options.split(',').map(i => i.trim().replace(/^["']|["']$/g, '')) : ["Đáp án A", "Đáp án B", "Đáp án C", "Đáp án D"];
                    }
                }
                if (!Array.isArray(q.options) || q.options.length === 0) q.options = ["A", "B", "C", "D"];
                return q;
            });

            return res.status(200).json(formattedRows);

        } catch (error) {
            return res.status(500).json({ message: "Lỗi Server", error: error.message });
        }
    }
};

module.exports = quizController;