// src/controllers/admin.controller.js
const models = require("../models/index");
const { User, Course, Lesson, Book, BookCategory, Order, OrderItem, Payment } =
  models;

// ==========================================
// 1. PHÂN HỆ QUẢN LÝ USER & DASHBOARD
// ==========================================
exports.getAllUsers = async (req, res) => {
  try {
    const users = await User.findAll({
      attributes: ["id", "full_name", "email", "role", "phone", "is_active"],
      order: [["id", "DESC"]],
    });
    return res.json({ success: true, data: users });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

exports.toggleUserStatus = async (req, res) => {
  try {
    const userId = req.params.id;
    const { is_active } = req.body;
    const user = await User.findByPk(userId);
    if (!user)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy người dùng" });

    user.is_active = is_active;
    await user.save();
    return res.json({
      success: true,
      message: "Cập nhật trạng thái tài khoản thành công!",
    });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

exports.getDashboardStats = async (req, res) => {
  try {
    const totalUsers = await User.count({ where: { role: "student" } });
    const totalCourses = await Course.count();
    const totalBooks = await Book.count();
    const totalRevenue =
      (await Order.sum("total_amount", {
        where: { status: ["done", "paid"] },
      })) || 0;

    return res.json({
      success: true,
      data: { totalUsers, totalCourses, totalBooks, totalRevenue },
    });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

exports.getAllNotifications = async (req, res) => {
  try {
    const { Notification } = models;
    if (Notification) {
      const notifications = await Notification.findAll({
        order: [["id", "DESC"]],
      });
      return res.json({ success: true, data: notifications });
    }
    return res.json({ success: true, data: [] });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

// ==========================================
// 2. PHÂN HỆ QUẢN LÝ KHO SÁCH (BOOK & CATEGORY)
// ==========================================

// Lấy danh sách tất cả sách kèm thông tin Danh mục (Category)
exports.getAllBooks = async (req, res) => {
  try {
    const books = await Book.findAll({
      include: [{ model: BookCategory, attributes: ["name"] }],
      order: [["id", "DESC"]],
    });
    return res.json({ success: true, data: books });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

// Thêm một đầu sách mới vào kho
exports.createBook = async (req, res) => {
  try {
    const {
      category_id,
      title,
      author,
      publisher,
      description,
      cover_url,
      file_url,
      price,
      original_price,
      book_type,
      stock,
      isbn,
    } = req.body;

    const newBook = await Book.create({
      category_id,
      title,
      author,
      publisher,
      description,
      cover_url,
      file_url,
      price,
      original_price,
      book_type,
      stock,
      isbn,
    });
    return res.status(201).json({
      success: true,
      message: "Thêm sách vào kho thành công!",
      data: newBook,
    });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

// Cập nhật số lượng tồn kho hoặc thông tin sách
exports.updateBook = async (req, res) => {
  try {
    const bookId = req.params.id;
    const book = await Book.findByPk(bookId);
    if (!book)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy sách này" });

    await book.update(req.body);
    return res.json({
      success: true,
      message: "Cập nhật thông tin sách thành công!",
      data: book,
    });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

// Xóa sách khỏi hệ thống (hoặc ẩn bằng cách chuyển is_active = false)
exports.deleteBook = async (req, res) => {
  try {
    const bookId = req.params.id;
    const book = await Book.findByPk(bookId);
    if (!book)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy sách này" });

    // Thay vì xóa cứng, ta cập nhật trạng thái hoạt động để không bị gãy dữ liệu Đơn hàng cũ
    book.is_active = false;
    await book.save();
    return res.json({
      success: true,
      message: "Đã ngưng kinh doanh đầu sách này thành công!",
    });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

// ==========================================
// 3. PHÂN HỆ QUẢN LÝ ĐƠN HÀNG (ORDER & PAYMENT)
// ==========================================

// Lấy toàn bộ danh sách đơn hàng của hệ thống kèm thông tin User mua hàng
exports.getAllOrders = async (req, res) => {
  try {
    const orders = await Order.findAll({
      include: [
        { model: User, attributes: ["full_name", "email", "phone"] },
        { model: Payment, attributes: ["method", "status", "paid_at"] },
      ],
      order: [["ordered_at", "DESC"]],
    });
    return res.json({ success: true, data: orders });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

// Xem chi tiết một đơn hàng (Các sản phẩm bên trong đơn)
exports.getOrderDetail = async (req, res) => {
  try {
    const orderId = req.params.id;
    const orderItems = await OrderItem.findAll({
      where: { order_id: orderId },
      include: [
        { model: Book, attributes: ["title", "cover_url", "book_type"] },
      ],
    });
    return res.json({ success: true, data: orderItems });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

// Cập nhật trạng thái đơn hàng (pending -> shipping -> done hoặc cancelled)
exports.updateOrderStatus = async (req, res) => {
  try {
    const orderId = req.params.id;
    const { status } = req.body; // 'pending', 'paid', 'shipping', 'done', 'cancelled'

    const order = await Order.findByPk(orderId);
    if (!order)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy đơn hàng" });

    order.status = status;
    await order.save();

    // Đồng bộ trạng thái sang bảng Payment nếu đơn hàng được xác nhận hủy hoặc chuyển sang Paid thành công
    const payment = await Payment.findOne({ where: { order_id: orderId } });
    if (payment) {
      if (status === "done" || status === "paid") payment.status = "success";
      if (status === "cancelled") payment.status = "failed";
      await payment.save();
    }

    return res.json({
      success: true,
      message: `Đã cập nhật trạng thái đơn hàng thành: ${status}`,
    });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

// ==========================================
// 4. PHÂN HỆ QUẢN LÝ KHÓA HỌC & BÀI HỌC (COURSE)
// ==========================================

// 🔥 ĐÃ FIX LỖI TRỐNG BÀI HỌC: Bốc trực tiếp Model liên kết và sửa cấu trúc order chuẩn Sequelize
// ==========================================
// 4. PHÂN HỆ QUẢN LÝ KHÓA HỌC & BÀI HỌC (COURSE)
// ==========================================

// 🔥 ĐÃ FIX DỨT ĐIỂM: Thêm bí danh 'as: "lessons"' để tránh gãy liên kết cấu trúc Model mới
exports.getAllAdminCourses = async (req, res) => {
  try {
    const CourseModel = models.Course;
    const LessonModel = models.Lesson;

    const courses = await CourseModel.findAll({
      include: [
        {
          model: LessonModel,
          // 🔥 THÊM DÒNG NÀY: Khớp chính xác alias đã cấu hình trong models/index.js
          as: "lessons", 
          attributes: [
            "id",
            "title",
            "type",
            "duration_minutes",
            "order_index",
          ],
          required: false,
        },
      ],
      // 🔥 ĐÃ FIX CÚ PHÁP ORDER: Truyền đúng cấu trúc mảng phân cấp với bí danh "lessons" viết thường
      order: [
        ["id", "DESC"],
        ["lessons", "order_index", "ASC"],
      ],
    });
    return res.json({ success: true, data: courses });
  } catch (error) {
    // In lỗi ra terminal backend để dễ quan sát nếu còn bất kỳ xung đột nào khác
    console.error("❌ LỖI ADMIN GET ALL COURSES:", error.message);
    return res.status(500).json({ success: false, error: error.message });
  }
};
// Tạo một khóa học học tiếng Anh mới (A1, B1, B2...)
exports.createCourse = async (req, res) => {
  try {
    const { title, description, level, thumbnail_url } = req.body;
    const newCourse = await Course.create({
      title,
      description,
      level,
      thumbnail_url,
      is_published: false,
    });
    return res.status(201).json({
      success: true,
      message: "Tạo khóa học mới thành công!",
      data: newCourse,
    });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

// Xuất bản hoặc ẩn khóa học khỏi App Android học viên
exports.toggleCoursePublish = async (req, res) => {
  try {
    const courseId = req.params.id;
    const { is_published } = req.body;

    const course = await Course.findByPk(courseId);
    if (!course)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy khóa học" });

    course.is_published = is_published;
    await course.save();

    return res.json({
      success: true,
      message: is_published
        ? "Đã công khai khóa học lên ứng dụng!"
        : "Đã ẩn khóa học thành công!",
    });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};

// API Admin tạo và phát hành thông báo mới xuống App học viên
exports.createNotification = async (req, res) => {
  try {
    const { Notification } = models;
    const { user_id, title, body, type } = req.body;

    if (!user_id || !title || !body) {
      return res.status(400).json({
        success: false,
        message: "Vui lòng điền đầy đủ thông tin bắt buộc",
      });
    }

    const newNotification = await Notification.create({
      user_id,
      title,
      body,
      type: type || "system",
      is_read: false,
    });

    return res.status(201).json({
      success: true,
      message: "Phát hành thông báo đến học viên thành công!",
      data: newNotification,
    });
  } catch (error) {
    return res.status(500).json({ success: false, error: error.message });
  }
};
