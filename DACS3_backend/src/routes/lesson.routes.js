const express = require("express");
const router = express.Router();
const {
  getLessonById,
  getLessonVocabularies,
  updateProgress,
  getUserProgress,
  createLesson,
} = require("../controllers/lesson.controller");
const {
  authMiddleware,
  adminMiddleware,
} = require("../middlewares/auth.middleware");

router.get("/progress", authMiddleware, getUserProgress);
router.get("/:id", getLessonById);
router.get("/:id/vocabularies", getLessonVocabularies);
router.post("/:id/progress", authMiddleware, updateProgress);
router.post("/", authMiddleware, adminMiddleware, createLesson);

module.exports = router;
