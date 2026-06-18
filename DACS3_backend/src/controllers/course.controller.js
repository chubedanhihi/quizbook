// src/controllers/course.controller.js

// Gọi chính xác Model đã được liên kết thông qua cấu trúc models/index.js
const { Course, Lesson } = require("../models");
const { Op } = require("sequelize");

// GET /api/courses — Lấy danh sách khoá học tổng quan
const getCourses = async (req, res) => {
  try {
    const { level, search } = req.query;
    const where = { is_published: true };

    if (level) where.level = level;
    if (search) {
      where.title = { [Op.like]: `%${search}%` };
    }

    const courses = await Course.findAll({
      where,
      attributes: [
        "id",
        "title",
        "description",
        "level",
        "thumbnail_url",
        "total_lessons",
      ],
      order: [["created_at", "DESC"]],
    });

    res.json({ success: true, data: courses });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// GET /api/courses/:id — Chi tiết khoá học kèm bài học con (Dành cho App Android)
const getCourseById = async (req, res) => {
  try {
    // 🔥 DÙNG ORM CHUẨN: Tự động kết nối, đóng gói mảng "lessons" lồng gọn vào trường data
    const course = await Course.findByPk(req.params.id, {
      attributes: [
        "id",
        "title",
        "description",
        "level",
        "thumbnail_url",
        "total_lessons",
      ],
      include: [
        {
          model: Lesson,
          as: "lessons", // Khớp khít bí danh viết thường đã khai báo ở models/index.js
          where: { is_published: true },
          attributes: [
            "id",
            "course_id",
            "title",
            "type",
            "content",
            "audio_url",
            "duration_minutes",
            "order_index",
          ],
          required: false,
        },
      ],
      order: [["lessons", "order_index", "ASC"]], // Sắp xếp thứ tự bài học tăng dần
    });

    if (!course) {
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy khoá học" });
    }

    res.json({ success: true, data: course });
  } catch (err) {
    console.error("❌ LỖI TRUY VẤN ORM CHI TIẾT KHÓA HỌC:", err.message);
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
      is_published: true,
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
