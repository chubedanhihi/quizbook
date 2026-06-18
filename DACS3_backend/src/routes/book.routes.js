const express = require("express");
const router = express.Router();

// Gọi chính xác các hàm xử lý từ file book.controller.js gộp chung
const {
  getBooks,
  getBookById,
  getMyBooks,
  updateReadingProgress,
  createReview,
  adminGetBooks, // 🔥 Đảm bảo hàm bốc danh sách cho Admin đã được gọi
  adminAddBook, // 🔥 Đảm bảo hàm nhập sách cho Admin đã được gọi
  adminStopSellingBook, // 🔥 Đảm bảo hàm ngưng bán cho Admin đã được gọi
} = require("../controllers/book.controller");

// ─── 1. ROUTE WEB ADMIN (Đưa lên đầu để Express ưu tiên quét trước) ───
router.get("/admin/list", adminGetBooks);
router.post("/admin/add", adminAddBook);
router.delete("/admin/:id", adminStopSellingBook);

// ─── 2. ROUTE CHO APP DI ĐỘNG ANDROID (Xếp ở dưới) ───────────────────
router.get("/", getBooks);
router.get("/my", getMyBooks);
router.get("/:id", getBookById);
router.put("/my/:bookId/progress", updateReadingProgress);
router.post("/:id/reviews", createReview);

module.exports = router;
