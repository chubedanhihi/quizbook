// Dòng 1: Lấy các Model từ file index.js (để dùng Course, Lesson...)
const { Course, Lesson, UserProgress } = require("../models");

// Dòng 2: Lấy trực tiếp Op từ thư viện sequelize (để dùng tìm kiếm Op.like)
const { Op } = require("sequelize");

// GET /api/courses — Lấy danh sách khoá học
const getCourses = async (req, res) => {
  try {
    const { level, search } = req.query;
    const where = { is_published: true };

    if (level) where.level = level;
    if (search) {
      // Không cần require lại Op ở đây nữa
      where.title = { [Op.like]: `%${search}%` };
    }

    const courses = await Course.findAll({
      where,
      order: [["created_at", "DESC"]],
    });

    res.json({ success: true, data: courses });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// GET /api/courses/:id — Chi tiết khoá học
const getCourseById = async (req, res) => {
  try {
    const course = await Course.findByPk(req.params.id, {
      include: [
        {
          model: Lesson,
          where: { is_published: true },
          required: false,
          order: [["order_index", "ASC"]],
        },
      ],
    });

    if (!course)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy khoá học" });

    res.json({ success: true, data: course });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// POST /api/courses — Tạo khoá học (admin)
const createCourse = async (req, res) => {
  try {
    const { title, description, level, thumbnailUrl } = req.body;
    if (!title || !level)
      return res
        .status(400)
        .json({ success: false, message: "Thiếu thông tin bắt buộc" });

    const course = await Course.create({
      title,
      description,
      level,
      thumbnail_url: thumbnailUrl,
      created_by: req.user.id,
    });

    res.status(201).json({
      success: true,
      message: "Tạo khoá học thành công",
      data: course,
    });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// PUT /api/courses/:id — Cập nhật khoá học (admin)
const updateCourse = async (req, res) => {
  try {
    const course = await Course.findByPk(req.params.id);
    if (!course)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy khoá học" });

    await course.update(req.body);
    res.json({ success: true, message: "Cập nhật thành công", data: course });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// DELETE /api/courses/:id — Xoá khoá học (admin)
const deleteCourse = async (req, res) => {
  try {
    const course = await Course.findByPk(req.params.id);
    if (!course)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy khoá học" });

    await course.destroy();
    res.json({ success: true, message: "Xoá khoá học thành công" });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

module.exports = {
  getCourses,
  getCourseById,
  createCourse,
  updateCourse,
  deleteCourse,
};
