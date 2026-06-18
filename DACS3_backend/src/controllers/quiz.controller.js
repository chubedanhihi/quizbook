// src/controllers/quiz.controller.js
const db = require("../config/database");

const quizController = {
  // 1. Lấy danh sách câu hỏi dựa theo quizId từ Params (Dành cho phân hệ khác)
  getQuestions: async (req, res) => {
    try {
      const { quizId } = req.params;
      const result = await db.sequelize.query(
        "SELECT * FROM questions WHERE quiz_id = ?",
        {
          replacements: [quizId],
          type: db.sequelize.QueryTypes.SELECT,
        },
      );
      return res.status(200).json({ success: true, data: result });
    } catch (error) {
      return res
        .status(500)
        .json({ success: false, message: "Lỗi Server", error: error.message });
    }
  },

  // 2. Lưu tiến độ khi học viên hoàn thành bài test trắc nghiệm
  updateProgress: async (req, res) => {
    try {
      const { user_id, quiz_id } = req.body;
      await db.sequelize.query(
        'INSERT INTO user_progress (user_id, quiz_id, status) VALUES (?, ?, "completed") ON DUPLICATE KEY UPDATE status="completed"',
        {
          replacements: [user_id, quiz_id],
          type: db.sequelize.QueryTypes.INSERT,
        },
      );
      return res
        .status(200)
        .json({ success: true, message: "Cập nhật tiến độ thành công!" });
    } catch (error) {
      return res.status(500).json({
        success: false,
        message: "Lỗi khi lưu tiến độ",
        error: error.message,
      });
    }
  },

  // 3. API phục vụ song song Web Admin và App di động lọc theo bài học
  getQuestionsByLesson: async (req, res) => {
    try {
      // Chấp nhận cả camelCase và snake_case gửi từ các nền tảng khác nhau
      const lessonId =
        req.query.lesson_id || req.query.lessonId || req.query.quizId;
      if (!lessonId)
        return res
          .status(400)
          .json({ success: false, message: "Thiếu ID bài học rồi!" });

      // 🔥 ĐÃ FIX CÂU LỆCH SQL: Dùng INNER JOIN nối bảng questions và quizzes để truy vấn chuẩn theo lesson_id
      let sqlQuery = `
        SELECT q.* FROM questions q
        INNER JOIN quizzes qz ON q.quiz_id = qz.id
        WHERE qz.lesson_id = ? 
        ORDER BY q.id ASC
      `;

      let result = await db.sequelize.query(sqlQuery, {
        replacements: [lessonId],
        type: db.sequelize.QueryTypes.SELECT,
      });

      let targetRows = Array.isArray(result) ? result : [];

      // Nếu bài học thực sự trống (chưa tạo câu hỏi), trả về mảng rỗng sạch sẽ thay vì dữ liệu giả lập sai cấu trúc
      if (targetRows.length === 0) {
        return res.status(200).json({ success: true, data: [] });
      }

      // Chuẩn hóa trường JSON options từ chuỗi text dưới MySQL thành dạng mảng Array an toàn cho Android
      const formattedRows = targetRows.map((q) => {
        if (typeof q.options === "string" && q.options.trim() !== "") {
          try {
            q.options = JSON.parse(q.options);
          } catch (e) {
            q.options = q.options.includes(",")
              ? q.options
                  .split(",")
                  .map((i) => i.trim().replace(/^["']|["']$/g, ""))
              : ["Đáp án A", "Đáp án B", "Đáp án C", "Đáp án D"];
          }
        }
        // Phòng hờ cột options bị trống hoặc lỗi dữ liệu trong MySQL
        if (!Array.isArray(q.options) || q.options.length === 0) {
          q.options = ["A", "B", "C", "D"];
        }
        return q;
      });

      // Trả về gói dữ liệu JSON có thuộc tính success đồng bộ hoàn hảo với các nền tảng nhận diện
      return res.status(200).json({ success: true, data: formattedRows });
    } catch (error) {
      console.error("❌ LỖI TRUY VẤN CÂU HỎI THEO LESSON:", error.message);
      return res
        .status(500)
        .json({ success: false, message: "Lỗi Server", error: error.message });
    }
  },
};

module.exports = quizController;
