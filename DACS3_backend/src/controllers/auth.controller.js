// src/controllers/auth.controller.js
const bcrypt = require("bcryptjs");
const jwt = require("jsonwebtoken");
const { User } = require("../models");

// ─── Helper: Tạo JWT token ────────────────────────────────
const generateToken = (userId) => {
  return jwt.sign({ id: userId }, process.env.JWT_SECRET, {
    expiresIn: process.env.JWT_EXPIRES_IN || "7d",
  });
};

// ─── Helper: Format thông tin user trả về client ──────────
const formatUser = (user) => ({
  id: user.id,
  fullName: user.full_name,
  email: user.email,
  avatarUrl: user.avatar_url,
  role: user.role,
});

// ─────────────────────────────────────────────────────────
// POST /api/auth/register
// Body: { fullName, email, password }
// ─────────────────────────────────────────────────────────
const register = async (req, res) => {
  try {
    const { fullName, email, password } = req.body;

    // Validate đầu vào
    if (!fullName || !email || !password) {
      return res.status(400).json({
        success: false,
        message: "Vui lòng điền đầy đủ thông tin",
      });
    }

    if (password.length < 6) {
      return res.status(400).json({
        success: false,
        message: "Mật khẩu phải có ít nhất 6 ký tự",
      });
    }

    // Kiểm tra email đã tồn tại chưa
    const existingUser = await User.findOne({ where: { email } });
    if (existingUser) {
      return res.status(400).json({
        success: false,
        message: "Email này đã được đăng ký. Vui lòng dùng email khác.",
      });
    }

    // Mã hoá mật khẩu với bcrypt (salt rounds = 10)
    const passwordHash = await bcrypt.hash(password, 10);

    // Tạo user mới trong database
    const newUser = await User.create({
      full_name: fullName,
      email: email.toLowerCase(),
      password_hash: passwordHash,
      role: "student",
    });

    // Tạo JWT token
    const token = generateToken(newUser.id);

    return res.status(201).json({
      success: true,
      message: "Đăng ký thành công!",
      data: {
        token,
        user: formatUser(newUser),
      },
    });
  } catch (error) {
    console.error("Register error:", error);
    return res.status(500).json({
      success: false,
      message: "Lỗi server. Vui lòng thử lại sau.",
    });
  }
};

// ─────────────────────────────────────────────────────────
// POST /api/auth/login
// Body: { email, password }
// ─────────────────────────────────────────────────────────
const login = async (req, res) => {
  try {
    const { email, password } = req.body;

    // Validate đầu vào
    if (!email || !password) {
      return res.status(400).json({
        success: false,
        message: "Vui lòng nhập email và mật khẩu",
      });
    }

    // Tìm user theo email
    const user = await User.findOne({
      where: { email: email.toLowerCase() },
    });

    if (!user) {
      return res.status(401).json({
        success: false,
        message: "Email hoặc mật khẩu không đúng",
      });
    }

    // Kiểm tra tài khoản có bị khoá không
    if (!user.is_active) {
      return res.status(403).json({
        success: false,
        message: "Tài khoản đã bị khoá. Liên hệ admin để được hỗ trợ.",
      });
    }

    // So sánh mật khẩu với hash trong database
    const isPasswordValid = await bcrypt.compare(password, user.password_hash);
    if (!isPasswordValid) {
      return res.status(401).json({
        success: false,
        message: "Email hoặc mật khẩu không đúng",
      });
    }

    // Tạo JWT token
    const token = generateToken(user.id);

    return res.status(200).json({
      success: true,
      message: "Đăng nhập thành công!",
      data: {
        token,
        user: formatUser(user),
      },
    });
  } catch (error) {
    console.error("Login error:", error);
    return res.status(500).json({
      success: false,
      message: "Lỗi server. Vui lòng thử lại sau.",
    });
  }
};

// ─────────────────────────────────────────────────────────
// GET /api/auth/me  (cần token)
// Lấy thông tin user đang đăng nhập
// ─────────────────────────────────────────────────────────
const getMe = async (req, res) => {
  try {
    return res.status(200).json({
      success: true,
      message: "Lấy thông tin thành công",
      data: {
        user: formatUser(req.user),
      },
    });
  } catch (error) {
    return res.status(500).json({
      success: false,
      message: "Lỗi server.",
    });
  }
};

// ─── 🌟 ĐÃ FIX ĐỒNG BỘ: Xuất module theo dạng truyền thống để map chuẩn khít với authController.tên_hàm ───
module.exports = {
  register: register,
  login: login,
  getMe: getMe,
};
