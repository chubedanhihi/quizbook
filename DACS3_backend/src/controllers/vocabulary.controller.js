// src/controllers/vocabulary.controller.js
const { Vocabulary } = require("../models");

const vocabularyController = {
  // GET /api/vocabularies/lesson?lesson_id=1 — Lấy từ vựng theo ID bài học cho App Android
  getVocabulariesByLesson: async (req, res) => {
    try {
      // 🔥 Nhận tham số lesson_id viết thường có gạch dưới đồng bộ với @Query("lesson_id") trên Android
      const lessonId = req.query.lesson_id || req.query.lessonId;

      if (!lessonId) {
        return res
          .status(400)
          .json({
            success: false,
            message: "Thiếu ID bài học (lesson_id) rồi!",
          });
      }

      // Dùng ORM tìm tất cả từ vựng có lesson_id tương ứng trong MySQL
      const vocabularies = await Vocabulary.findAll({
        where: { lesson_id: lessonId },
        order: [["id", "ASC"]], // Sắp xếp theo thứ tự thêm vào tăng dần
      });

      // Trả về gói JSON chuẩn mà Android đang đợi nạp vào bóc tách
      return res.status(200).json({
        success: true,
        data: vocabularies,
      });
    } catch (error) {
      console.error("❌ LỖI LẤY TỪ VỰNG THEO BÀI HỌC:", error.message);
      return res.status(500).json({
        success: false,
        message: "Lỗi hệ thống Server khi lấy từ vựng",
        error: error.message,
      });
    }
  },
};

module.exports = vocabularyController;
