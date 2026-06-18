const jwt = require("jsonwebtoken");
const User = require("../models/User");

// Middleware xác thực JWT token
// Dùng cho các route cần đăng nhập mới truy cập được
const authMiddleware = async (req, res, next) => {
  try {
    // Lấy token từ header Authorization
    // Format: "Bearer <token>"
    const authHeader = req.headers.authorization;

    if (!authHeader || !authHeader.startsWith("Bearer ")) {
      return res.status(401).json({
        success: false,
        message: "Không có token xác thực. Vui lòng đăng nhập.",
      });
    }

    const token = authHeader.split(" ")[1];

    // Giải mã và xác thực token
    const decoded = jwt.verify(token, process.env.JWT_SECRET);

    // Tìm user trong database
    const user = await User.findByPk(decoded.id);

    if (!user) {
      return res.status(401).json({
        success: false,
        message: "Token không hợp lệ. Vui lòng đăng nhập lại.",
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
    if (error.name === "TokenExpiredError") {
      return res.status(401).json({
        success: false,
        message: "Token đã hết hạn. Vui lòng đăng nhập lại.",
      });
    }
    return res.status(401).json({
      success: false,
      message: "Token không hợp lệ.",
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
