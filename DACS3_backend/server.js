const express = require("express");
const cors = require("cors");
require("dotenv").config();

const { sequelize } = require("./src/models/index");

// ─── Import Routes & Controllers ───────────────────────────
const authRoutes = require("./src/routes/auth.routes");
const courseRoutes = require("./src/routes/course.routes");
const lessonRoutes = require("./src/routes/lesson.routes");
const quizRoutes = require("./src/routes/quiz.routes");
const bookRoutes = require("./src/routes/book.routes");
const orderRoutes = require("./src/routes/order.routes");
const notificationRoutes = require("./src/routes/notification.routes");
const vocabularyRoutes = require("./src/routes/vocabulary.routes");
const adminRoutes = require("./src/routes/admin.routes");

const quizController = require("./src/controllers/quiz.controller");

const app = express();
const PORT = process.env.PORT || 3000;

// ─── Middlewares ───────────────────────────────────────────
app.use(
  cors({
    origin: "*",
    methods: ["GET", "POST", "PUT", "DELETE", "PATCH"],
    allowedHeaders: ["Content-Type", "Authorization"],
  }),
);
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// ─── 🌟 ƯU TIÊN TUYỆT ĐỐI CÁC ROUTE PHỤC VỤ WEB ADMIN & APP ───
// 🔥 Đã đưa lên đầu: Đảm bảo không bị nuốt route /api/books/admin/list
app.use("/api/books", bookRoutes);
app.use("/api/orders", orderRoutes);

// ─── 🌟 LUỒNG CHẠY THẬT ĐỒNG BỘ ĐỊNH TUYẾN CHUẨN VỚI RETROFIT ───
app.get("/api/quizzes/questions", quizController.getQuestionsByLesson);

// ─── Routes Configuration còn lại ──────────────────────────
app.use("/api/auth", authRoutes);
app.use("/api/courses", courseRoutes);
app.use("/api/lessons", lessonRoutes);
app.use("/api/quizzes", quizRoutes);
app.use("/api/notifications", notificationRoutes);
app.use("/api/vocabularies", vocabularyRoutes);

// 🔥 ĐỂ DƯỚI CÙNG: Tuyến đường tổng hợp Web Admin không lo xung đột nhánh con
app.use("/api", adminRoutes);

// Health Check
app.get("/api/health", (req, res) =>
  res.json({
    success: true,
    message: "DACS3 API dữ liệu thật đang chạy hoàn hảo!",
    timestamp: new Date(),
  }),
);

// 404 Handler
app.use((req, res) =>
  res.status(404).json({
    success: false,
    message: `Route ${req.method} ${req.url} không tồn tại`,
  }),
);

// Global Error Handler
app.use((err, req, res, next) => {
  console.error("🔥 Error:", err.stack);
  res.status(500).json({
    success: false,
    message: err.message || "Lỗi server nội bộ",
  });
});

// ─── Database Connection & Server Start ──────────────────────
sequelize
  .authenticate()
  .then(() => {
    console.log("✅ Kết nối MySQL thành công");
    return sequelize.sync({ force: false });
  })
  .then(() => {
    app.listen(PORT, "0.0.0.0", () => {
      console.log(`🚀 Server DATA THẬT tại http://localhost:${PORT}`);
    });
  })
  .catch((err) => {
    console.error("❌ Lỗi khởi động:", err.message);
    process.exit(1);
  });
