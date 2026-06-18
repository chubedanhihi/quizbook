const { Lesson, Vocabulary, Quiz, Question, UserProgress } = require("../models");

// GET /api/lessons/:id — Chi tiết bài học
const getLessonById = async (req, res) => {
  try {
    const lesson = await Lesson.findByPk(req.params.id, {
      include: [
        { model: Vocabulary },
        {
          model: Quiz,
          include: [{ model: Question }],
        },
      ],
    });

    if (!lesson)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy bài học" });

    res.json({ success: true, data: lesson });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// GET /api/lessons/:id/vocabularies — Từ vựng của bài học
const getLessonVocabularies = async (req, res) => {
  try {
    const vocabularies = await Vocabulary.findAll({
      where: { lesson_id: req.params.id },
    });
    res.json({ success: true, data: vocabularies });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// POST /api/lessons/:id/progress — Cập nhật tiến độ học
const updateProgress = async (req, res) => {
  try {
    const { progressPercent, timeSpent, isCompleted } = req.body;
    const userId = req.user.id;
    const lessonId = req.params.id;

    const [progress, created] = await UserProgress.findOrCreate({
      where: { user_id: userId, lesson_id: lessonId },
      defaults: {
        user_id: userId,
        lesson_id: lessonId,
        progress_percent: progressPercent || 0,
        time_spent: timeSpent || 0,
        is_completed: isCompleted || false,
        last_accessed: new Date(),
        completed_at: isCompleted ? new Date() : null,
      },
    });

    if (!created) {
      await progress.update({
        progress_percent: progressPercent || progress.progress_percent,
        time_spent: (progress.time_spent || 0) + (timeSpent || 0),
        is_completed: isCompleted || progress.is_completed,
        last_accessed: new Date(),
        completed_at:
          isCompleted && !progress.completed_at
            ? new Date()
            : progress.completed_at,
      });
    }

    res.json({
      success: true,
      message: "Cập nhật tiến độ thành công",
      data: progress,
    });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// GET /api/lessons/progress — Tiến độ học của user
const getUserProgress = async (req, res) => {
  try {
    const progress = await UserProgress.findAll({
      where: { user_id: req.user.id },
      include: [
        { model: Lesson, attributes: ["id", "title", "type", "course_id"] },
      ],
    });
    res.json({ success: true, data: progress });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// POST /api/lessons (admin)
const createLesson = async (req, res) => {
  try {
    const lesson = await Lesson.create(req.body);
    res.status(201).json({ success: true, data: lesson });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

module.exports = {
  getLessonById,
  getLessonVocabularies,
  updateProgress,
  getUserProgress,
  createLesson,
};
