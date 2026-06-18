// src/routes/quiz.routes.js
const express = require("express");
const router = express.Router();
const quizController = require("../controllers/quiz.controller");

// 🔥 ĐÃ ĐỒNG BỘ: Định nghĩa cổng /questions để nhận tham số query (?lesson_id=...)
// Đường dẫn đầy đủ khi gọi sẽ là: http://localhost:3000/api/quizzes/questions
router.get("/questions", quizController.getQuestionsByLesson);

// Giữ nguyên các route cũ của bạn bên dưới phục vụ App Android
router.get("/questions/:quizId", quizController.getQuestions);
router.post("/user-progress", quizController.updateProgress);

module.exports = router;
