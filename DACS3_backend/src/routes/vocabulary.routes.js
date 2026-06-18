// src/routes/vocabulary.routes.js
const express = require("express");
const router = express.Router();
const vocabularyController = require("../controllers/vocabulary.controller");

// Định nghĩa cổng để Android kết nối: http://localhost:3000/api/vocabularies/lesson?lesson_id=1
router.get("/lesson", vocabularyController.getVocabulariesByLesson);

module.exports = router;
