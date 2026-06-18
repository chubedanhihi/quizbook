const jwt = require("jsonwebtoken");
// 🔥 ĐÃ FIX LỖI 1: Import User chuẩn từ models/index.js để giữ nguyên liên kết dữ liệu Sequelize
const { User } = require("../models");

// Middleware xác thực JWT token
const authMiddleware = async (req, res, next) => {
  try {
    const authHeader = req.headers.authorization;

    if (!authHeader || !authHeader.startsWith("Bearer ")) {
      return res.status(401).json({
        success: false,
        message: "Không có token xác thực. Vui lòng đăng nhập.",
      });
    }

    const token = authHeader.split(" ")[1];

    // Giải mã và xác thực token
    const decoded = jwt.verify(
      token,
      process.env.JWT_SECRET || "YOUR_SECRET_KEY",
    );

    // 🔥 ĐÃ FIX LỖI 2: Dự phòng bọc lót tất cả các kiểu đặt tên trường (id, userId, user_id)
    // Tránh việc bị undefined khi lúc login bạn ký tên trường khác
    const userId = decoded.id || decoded.userId || decoded.user_id;

    if (!userId) {
      return res.status(401).json({
        success: false,
        message: "Mã Token cấu trúc không hợp lệ. Thiếu thông tin ID!",
      });
    }

    // Tìm user trong database thực tế dưới MySQL
    const user = await User.findByPk(userId);

    if (!user) {
      return res.status(401).json({
        success: false,
        message:
          "Token không hợp lệ hoặc người dùng không tồn tại. Vui lòng đăng nhập lại.",
      });
    }

    if (!user.is_active) {
      return res.status(403).json({
        success: false,
        message: "Tài khoản đã bị khoá.",
      });
    }

    // Gắn thông tin user vào request để các route sau dùng
    req.user = user;
    next();
  } catch (error) {
    console.error("LỖI XÁC THỰC MIDDLEWARE:", error.message);
    if (error.name === "TokenExpiredError") {
      return res.status(401).json({
        success: false,
        message: "Token đã hết hạn. Vui lòng đăng nhập lại.",
      });
    }
    return res.status(401).json({
      success: false,
      message: "Token không hợp lệ hoặc sai khóa bảo mật.",
    });
  }
};

// Middleware kiểm tra quyền admin
const adminMiddleware = (req, res, next) => {
  if (req.user.role !== "admin") {
    return res.status(403).json({
      success: false,
      message: "Bạn không có quyền thực hiện thao tác này.",
    });
  }
  next();
};

module.exports = { authMiddleware, adminMiddleware };
