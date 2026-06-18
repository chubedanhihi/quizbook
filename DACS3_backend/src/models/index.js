// ─── models/index.js — Khai báo tất cả models + associations ─────
const { sequelize } = require("../config/database");
const { DataTypes } = require("sequelize");

// ── User ──────────────────────────────────────────────────
const User = sequelize.define(
  "User",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    full_name: { type: DataTypes.STRING(100), allowNull: false },
    email: { type: DataTypes.STRING(150), allowNull: false, unique: true },
    password_hash: { type: DataTypes.STRING(255), allowNull: false },
    avatar_url: { type: DataTypes.STRING(255), allowNull: true },
    role: { type: DataTypes.ENUM("student", "admin"), defaultValue: "student" },
    phone: { type: DataTypes.STRING(15), allowNull: true },
    google_id: { type: DataTypes.STRING(100), allowNull: true },
    is_active: { type: DataTypes.BOOLEAN, defaultValue: true },
  },
  { tableName: "users", underscored: true },
);

// ── Course ────────────────────────────────────────────────
const Course = sequelize.define(
  "Course",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    title: { type: DataTypes.STRING(200), allowNull: false },
    description: DataTypes.TEXT,
    level: {
      type: DataTypes.ENUM("A1", "A2", "B1", "B2", "C1", "C2"),
      allowNull: false,
    },
    thumbnail_url: DataTypes.STRING(255),
    total_lessons: { type: DataTypes.INTEGER, defaultValue: 0 },
    is_published: { type: DataTypes.BOOLEAN, defaultValue: false },
    created_by: DataTypes.INTEGER,
  },
  { tableName: "courses", underscored: true },
);

// ── Lesson ────────────────────────────────────────────────
const Lesson = sequelize.define(
  "Lesson",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    course_id: { type: DataTypes.INTEGER, allowNull: false },
    title: { type: DataTypes.STRING(200), allowNull: false },
    type: {
      type: DataTypes.ENUM("vocabulary", "grammar", "listening", "reading"),
      allowNull: false,
    },
    content: DataTypes.TEXT,
    audio_url: DataTypes.STRING(255),
    duration_minutes: { type: DataTypes.INTEGER, defaultValue: 0 },
    order_index: { type: DataTypes.INTEGER, defaultValue: 0 },
    is_published: { type: DataTypes.BOOLEAN, defaultValue: false },
  },
  { tableName: "lessons", underscored: true },
);

// ── Vocabulary ────────────────────────────────────────────
const Vocabulary = sequelize.define(
  "Vocabulary",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    lesson_id: { type: DataTypes.INTEGER, allowNull: false },
    word: { type: DataTypes.STRING(100), allowNull: false },
    meaning: { type: DataTypes.STRING(255), allowNull: false },
    phonetic: DataTypes.STRING(100),
    audio_url: DataTypes.STRING(255),
    example: DataTypes.TEXT,
    image_url: DataTypes.STRING(255),
    word_type: DataTypes.STRING(30),
  },
  { tableName: "vocabularies", underscored: true, timestamps: false },
);

// ── Quiz ──────────────────────────────────────────────────
const Quiz = sequelize.define(
  "Quiz",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    lesson_id: { type: DataTypes.INTEGER, allowNull: false },
    title: { type: DataTypes.STRING(200), allowNull: false },
    time_limit: DataTypes.INTEGER,
    pass_score: { type: DataTypes.INTEGER, defaultValue: 60 },
    total_questions: { type: DataTypes.INTEGER, defaultValue: 0 },
  },
  { tableName: "quizzes", underscored: true, timestamps: false },
);

// ── Question ──────────────────────────────────────────────
const Question = sequelize.define(
  "Question",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    quiz_id: { type: DataTypes.INTEGER, allowNull: false },
    content: { type: DataTypes.TEXT, allowNull: false },
    type: {
      type: DataTypes.ENUM("multiple_choice", "fill_blank", "true_false"),
      defaultValue: "multiple_choice",
    },
    options: DataTypes.JSON,
    correct_answer: { type: DataTypes.STRING(255), allowNull: false },
    score: { type: DataTypes.INTEGER, defaultValue: 10 },
    explanation: DataTypes.TEXT,
  },
  { tableName: "questions", underscored: true, timestamps: false },
);

// ── UserProgress ──────────────────────────────────────────
const UserProgress = sequelize.define(
  "UserProgress",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    user_id: { type: DataTypes.INTEGER, allowNull: false },
    lesson_id: { type: DataTypes.INTEGER, allowNull: false },
    is_completed: { type: DataTypes.BOOLEAN, defaultValue: false },
    progress_percent: { type: DataTypes.INTEGER, defaultValue: 0 },
    time_spent: { type: DataTypes.INTEGER, defaultValue: 0 },
    last_accessed: DataTypes.DATE,
    completed_at: DataTypes.DATE,
  },
  { tableName: "user_progress", underscored: true, updatedAt: false },
);

// ── QuizResult ────────────────────────────────────────────
const QuizResult = sequelize.define(
  "QuizResult",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    user_id: { type: DataTypes.INTEGER, allowNull: false },
    quiz_id: { type: DataTypes.INTEGER, allowNull: false },
    total_score: { type: DataTypes.INTEGER, defaultValue: 0 },
    correct_count: { type: DataTypes.INTEGER, defaultValue: 0 },
    is_passed: { type: DataTypes.BOOLEAN, defaultValue: false },
    answers: DataTypes.JSON,
    taken_at: { type: DataTypes.DATE, defaultValue: DataTypes.NOW },
  },
  { tableName: "quiz_results", underscored: true, updatedAt: false },
);

// ── BookCategory ──────────────────────────────────────────
const BookCategory = sequelize.define(
  "BookCategory",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    name: { type: DataTypes.STRING(100), allowNull: false },
    slug: { type: DataTypes.STRING(120), allowNull: false, unique: true },
    parent_id: DataTypes.INTEGER,
    description: DataTypes.TEXT,
  },
  { tableName: "book_categories", underscored: true, timestamps: false },
);

// ── Book ──────────────────────────────────────────────────
const Book = sequelize.define(
  "Book",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    category_id: DataTypes.INTEGER,
    title: { type: DataTypes.STRING(255), allowNull: false },
    author: { type: DataTypes.STRING(150), allowNull: false },
    publisher: DataTypes.STRING(150),
    description: DataTypes.TEXT,
    cover_url: DataTypes.STRING(255),
    file_url: DataTypes.STRING(255),
    price: { type: DataTypes.DECIMAL(10, 2), allowNull: false },
    original_price: DataTypes.DECIMAL(10, 2),
    book_type: {
      type: DataTypes.ENUM("ebook", "physical"),
      defaultValue: "physical",
    },
    stock: { type: DataTypes.INTEGER, defaultValue: 0 },
    isbn: DataTypes.STRING(20),
    avg_rating: { type: DataTypes.DECIMAL(2, 1), defaultValue: 0 },
    is_active: { type: DataTypes.BOOLEAN, defaultValue: true },
  },
  { tableName: "books", underscored: true },
);

// ── Review ────────────────────────────────────────────────
const Review = sequelize.define(
  "Review",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    user_id: { type: DataTypes.INTEGER, allowNull: false },
    book_id: { type: DataTypes.INTEGER, allowNull: false },
    rating: { type: DataTypes.TINYINT, allowNull: false },
    comment: DataTypes.TEXT,
  },
  { tableName: "reviews", underscored: true, updatedAt: false },
);

// ── Cart & CartItem ───────────────────────────────────────
const Cart = sequelize.define(
  "Cart",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    user_id: { type: DataTypes.INTEGER, allowNull: false, unique: true },
  },
  { tableName: "cart", underscored: true },
);

const CartItem = sequelize.define(
  "CartItem",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    cart_id: { type: DataTypes.INTEGER, allowNull: false },
    book_id: { type: DataTypes.INTEGER, allowNull: false },
    quantity: { type: DataTypes.INTEGER, defaultValue: 1 },
  },
  { tableName: "cart_items", underscored: true, updatedAt: false },
);

// ── Order & OrderItem ─────────────────────────────────────
const Order = sequelize.define(
  "Order",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    user_id: { type: DataTypes.INTEGER, allowNull: false },
    order_code: { type: DataTypes.STRING(30), allowNull: false, unique: true },
    total_amount: { type: DataTypes.DECIMAL(12, 2), allowNull: false },
    status: {
      type: DataTypes.ENUM("pending", "paid", "shipping", "done", "cancelled"),
      defaultValue: "pending",
    },
    shipping_address: DataTypes.TEXT,
    note: DataTypes.TEXT,
    ordered_at: { type: DataTypes.DATE, defaultValue: DataTypes.NOW },
  },
  {
    tableName: "orders",
    underscored: true,
    createdAt: "ordered_at",
    updatedAt: false,
  },
);

const OrderItem = sequelize.define(
  "OrderItem",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    order_id: { type: DataTypes.INTEGER, allowNull: false },
    book_id: { type: DataTypes.INTEGER, allowNull: false },
    quantity: { type: DataTypes.INTEGER, defaultValue: 1 },
    unit_price: { type: DataTypes.DECIMAL(10, 2), allowNull: false },
    subtotal: { type: DataTypes.DECIMAL(12, 2), allowNull: false },
  },
  { tableName: "order_items", underscored: true, timestamps: false },
);

// ── Payment ───────────────────────────────────────────────
const Payment = sequelize.define(
  "Payment",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    order_id: { type: DataTypes.INTEGER, allowNull: false, unique: true },
    amount: { type: DataTypes.DECIMAL(12, 2), allowNull: false },
    method: {
      type: DataTypes.ENUM("vnpay", "stripe", "cod", "momo"),
      allowNull: false,
    },
    status: {
      type: DataTypes.ENUM("pending", "success", "failed", "refunded"),
      defaultValue: "pending",
    },
    transaction_id: DataTypes.STRING(100),
    gateway_response: DataTypes.JSON,
    paid_at: DataTypes.DATE,
  },
  { tableName: "payments", underscored: true, timestamps: false },
);

// ── UserBook ──────────────────────────────────────────────
const UserBook = sequelize.define(
  "UserBook",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    user_id: { type: DataTypes.INTEGER, allowNull: false },
    book_id: { type: DataTypes.INTEGER, allowNull: false },
    order_id: { type: DataTypes.INTEGER, allowNull: false },
    purchased_at: { type: DataTypes.DATE, defaultValue: DataTypes.NOW },
    last_page_read: { type: DataTypes.INTEGER, defaultValue: 0 },
    reading_progress: { type: DataTypes.INTEGER, defaultValue: 0 },
  },
  { tableName: "user_books", underscored: true, timestamps: false },
);

// ── Notification ──────────────────────────────────────────
const Notification = sequelize.define(
  "Notification",
  {
    id: { type: DataTypes.INTEGER, primaryKey: true, autoIncrement: true },
    user_id: { type: DataTypes.INTEGER, allowNull: false },
    title: { type: DataTypes.STRING(150), allowNull: false },
    body: { type: DataTypes.TEXT, allowNull: false },
    type: {
      type: DataTypes.ENUM("reminder", "order", "system"),
      defaultValue: "system",
    },
    is_read: { type: DataTypes.BOOLEAN, defaultValue: false },
  },
  {
    tableName: "notifications",
    underscored: true,
    createdAt: "created_at",
    updatedAt: false,
  },
);

// ── Associations ──────────────────────────────────────────
// 1. Phân hệ khóa học & học tập
Course.hasMany(Lesson, { foreignKey: "course_id", as: "lessons" });
Lesson.belongsTo(Course, { foreignKey: "course_id", as: "course" });

Lesson.hasMany(Vocabulary, { foreignKey: "lesson_id", as: "vocabularies" });
Vocabulary.belongsTo(Lesson, { foreignKey: "lesson_id", as: "lesson" });

Lesson.hasMany(Quiz, { foreignKey: "lesson_id", as: "quizzes" });
Quiz.belongsTo(Lesson, { foreignKey: "lesson_id", as: "lesson" });

Quiz.hasMany(Question, { foreignKey: "quiz_id", as: "questions" });
Question.belongsTo(Quiz, { foreignKey: "quiz_id", as: "quiz" });

User.hasMany(UserProgress, { foreignKey: "user_id" });
UserProgress.belongsTo(User, { foreignKey: "user_id" });
Lesson.hasMany(UserProgress, { foreignKey: "lesson_id" });
UserProgress.belongsTo(Lesson, { foreignKey: "lesson_id" });

// 2. Phân hệ Sách & Danh mục
BookCategory.hasMany(Book, { foreignKey: "category_id", as: "books" });
Book.belongsTo(BookCategory, { foreignKey: "category_id", as: "category" });

Book.hasMany(Review, { foreignKey: "book_id", as: "reviews" });
Review.belongsTo(Book, { foreignKey: "book_id", as: "book" });
User.hasMany(Review, { foreignKey: "user_id", as: "reviews" });
Review.belongsTo(User, { foreignKey: "user_id", as: "user" });

// 3. Giỏ hàng & Đơn hàng
User.hasOne(Cart, { foreignKey: "user_id", as: "cart" });
Cart.belongsTo(User, { foreignKey: "user_id", as: "user" });
Cart.hasMany(CartItem, { foreignKey: "cart_id", as: "items" });
CartItem.belongsTo(Cart, { foreignKey: "cart_id", as: "cart" });
Book.hasMany(CartItem, { foreignKey: "book_id", as: "cartItems" });
CartItem.belongsTo(Book, { foreignKey: "book_id", as: "book" });

User.hasMany(Order, { foreignKey: "user_id", as: "orders" });
Order.belongsTo(User, { foreignKey: "user_id", as: "user" });
Order.hasMany(OrderItem, { foreignKey: "order_id", as: "items" });
OrderItem.belongsTo(Order, { foreignKey: "order_id", as: "order" });
Book.hasMany(OrderItem, { foreignKey: "book_id", as: "orderItems" });
OrderItem.belongsTo(Book, { foreignKey: "book_id", as: "book" });

Order.hasOne(Payment, { foreignKey: "order_id", as: "payment" });
Payment.belongsTo(Order, { foreignKey: "order_id", as: "order" });

User.hasMany(UserBook, { foreignKey: "user_id", as: "userBooks" });
UserBook.belongsTo(User, { foreignKey: "user_id", as: "user" });
Book.hasMany(UserBook, { foreignKey: "book_id", as: "userBooks" });
UserBook.belongsTo(Book, { foreignKey: "book_id", as: "book" });

User.hasMany(Notification, { foreignKey: "user_id", as: "notifications" });
Notification.belongsTo(User, { foreignKey: "user_id", as: "user" });

// 🔥 ĐÃ FIX EXPORT TRIỆT ĐỂ: Bổ sung đầy đủ UserProgress và QuizResult vào exports
module.exports = {
  sequelize,
  User,
  Course,
  Lesson,
  Vocabulary,
  Quiz,
  Question,
  UserProgress, // 👈 Đã bổ sung
  QuizResult, // 👈 Đã bổ sung
  BookCategory,
  Book,
  Review,
  Cart,
  CartItem,
  Order,
  OrderItem,
  Payment,
  UserBook,
  Notification,
};
