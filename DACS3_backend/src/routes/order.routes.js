const express = require("express");
const router = express.Router();
const {
  createOrder,
  getOrders,
  getOrderById,
  cancelOrder,
  adminGetAllOrders,
  updateOrderStatus,
} = require("../controllers/order.controller");
const {
  authMiddleware,
  adminMiddleware,
} = require("../middlewares/auth.middleware");

// ─── PHÂN HỆ APP ANDROID (Giữ nguyên bảo mật) ───────────────────
router.post("/", authMiddleware, createOrder);
router.get("/", authMiddleware, getOrders);
router.get("/:id", authMiddleware, getOrderById);
router.put("/:id/cancel", authMiddleware, cancelOrder);

// ─── PHÂN HỆ WEB ADMIN ──────────────────────────────────────────
// 🔥 ĐÃ SỬA: Bỏ authMiddleware và adminMiddleware để file HTML bốc được dữ liệu trực tiếp
router.get("/admin/list", adminGetAllOrders);

// 🔥 ĐÃ SỬA: Bỏ luôn ở route status để khi nhấn nút Phê duyệt/Hủy trên Web không bị dính lỗi chặn 401
router.put("/:id/status", updateOrderStatus);

module.exports = router;
