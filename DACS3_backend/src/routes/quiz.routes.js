const express = require('express');
const router = express.Router();
const quizController = require('../controllers/quiz.controller');

// Đổi tên hẳn thành /lesson-quiz để không bao giờ bị trùng
router.get('/lesson-quiz', quizController.getQuestionsByLesson);

// Giữ nguyên các route cũ của bạn bên dưới
router.get('/questions/:quizId', quizController.getQuestions);
router.post('/user-progress', quizController.updateProgress);

module.exports = router;