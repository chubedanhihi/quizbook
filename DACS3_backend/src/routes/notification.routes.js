const express = require("express");
const router = express.Router();
const { Notification, User } = require("../models");

// ✅ THÊM: API lấy thông báo của user theo token
router.get("/", async (req, res) => {
  try {
    const authHeader = req.headers.authorization;
    if (!authHeader) {
      return res.status(401).json({ success: false, message: "Thiếu token" });
    }

    // Lấy token và giải mã
    const token = authHeader.split(" ")[1];
    const jwt = require("jsonwebtoken");
    const decoded = jwt.verify(token, process.env.JWT_SECRET);
    const userId = decoded.id;

    const notis = await Notification.findAll({
      where: { user_id: userId },
      order: [["created_at", "DESC"]],
    });

    res.json({ success: true, data: notis });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// API lấy tất cả thông báo cho Admin
router.get("/admin/all", async (req, res) => {
  try {
    const notis = await Notification.findAll({
      include: [{ model: User, attributes: ["full_name", "email"] }],
      order: [["created_at", "DESC"]],
    });
    res.json({ success: true, data: notis });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// API gửi thông báo mới
router.post("/send", async (req, res) => {
  try {
    const { user_id, title, body, type } = req.body;
    const newNoti = await Notification.create({ user_id, title, body, type });
    res.json({ success: true, data: newNoti });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

module.exports = router;
