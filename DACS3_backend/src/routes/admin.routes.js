// src/routes/admin.routes.js
const express = require("express");
const router = express.Router();
const adminController = require("../controllers/admin.controller");

// ─── 1. CỔNG QUẢN LÝ TÀI KHOẢN & DASHBOARD ──────────────────
router.get("/admin/users", adminController.getAllUsers);
router.put("/admin/users/:id/status", adminController.toggleUserStatus);
router.get("/admin/dashboard-stats", adminController.getDashboardStats);
router.get("/admin/notifications", adminController.getAllNotifications);
// Thêm dòng này vào khu vực quản lý thông báo trong file src/routes/admin.routes.js
router.post("/admin/notifications", adminController.createNotification);

// ─── 2. CỔNG QUẢN LÝ KHO SÁCH (BOOKS CRUD) ─────────────────
router.get("/admin/books", adminController.getAllBooks); // Lấy tất cả sách hiện tại
router.post("/admin/books", adminController.createBook); // Nhập thêm đầu sách mới
router.put("/admin/books/:id", adminController.updateBook); // Sửa đổi giá, sửa số lượng tồn kho
router.delete("/admin/books/:id", adminController.deleteBook); // Xóa/Ngưng hoạt động đầu sách

// ─── 3. CỔNG QUẢN LÝ ĐƠN HÀNG (ORDERS & SALES) ─────────────
router.get("/admin/orders", adminController.getAllOrders); // Lấy danh sách đơn hàng (Sách giấy/Ebook)
router.get("/admin/orders/:id", adminController.getOrderDetail); // Xem chi tiết các cuốn sách trong đơn hàng
router.put("/admin/orders/:id/status", adminController.updateOrderStatus); // Đổi trạng thái (Đang giao, Hủy, Hoàn thành)

// ─── 4. CỔNG QUẢN LÝ KHÓA HỌC (COURSES PORTAL) ──────────────
router.get("/admin/courses", adminController.getAllAdminCourses); // Lấy danh sách khóa học và bài tập
router.post("/admin/courses", adminController.createCourse); // Mở khóa học cấp độ mới
router.put("/admin/courses/:id/publish", adminController.toggleCoursePublish); // Duyệt/Ẩn khóa học trên app di động

module.exports = router;
