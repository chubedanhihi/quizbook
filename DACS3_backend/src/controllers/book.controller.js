const { Book, BookCategory, Review, UserBook, User } = require("../models");
const { Op } = require("sequelize");

// GET /api/books — Danh sách sách
const getBooks = async (req, res) => {
  try {
    const { category, search, bookType, page = 1, limit = 10 } = req.query;
    const where = { is_active: true };

    if (category) where.category_id = category;
    if (bookType) where.book_type = bookType;
    if (search) {
      where[Op.or] = [
        { title: { [Op.like]: `%${search}%` } },
        { author: { [Op.like]: `%${search}%` } },
      ];
    }

    const offset = (page - 1) * limit;
    const { count, rows } = await Book.findAndCountAll({
      where,
      include: [{ model: BookCategory, attributes: ["id", "name"] }],
      order: [["created_at", "DESC"]],
      limit: parseInt(limit),
      offset,
    });

    res.json({
      success: true,
      data: rows,
      pagination: {
        total: count,
        page: parseInt(page),
        limit: parseInt(limit),
      },
    });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// GET /api/books/:id — Chi tiết sách
const getBookById = async (req, res) => {
  try {
    const book = await Book.findByPk(req.params.id, {
      include: [
        { model: BookCategory, attributes: ["id", "name"] },
        {
          model: Review,
          include: [
            { model: User, attributes: ["id", "full_name", "avatar_url"] },
          ],
          limit: 10,
          order: [["created_at", "DESC"]],
        },
      ],
    });

    if (!book)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy sách" });

    res.json({ success: true, data: book });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// GET /api/books/my — Sách đã mua
const getMyBooks = async (req, res) => {
  try {
    const userBooks = await UserBook.findAll({
      where: { user_id: req.user.id },
      include: [{ model: Book }],
      order: [["purchased_at", "DESC"]],
    });
    res.json({ success: true, data: userBooks });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// PUT /api/books/my/:bookId/progress — Cập nhật tiến độ đọc
const updateReadingProgress = async (req, res) => {
  try {
    const { lastPageRead, readingProgress } = req.body;
    const userBook = await UserBook.findOne({
      where: { user_id: req.user.id, book_id: req.params.bookId },
    });

    if (!userBook)
      return res
        .status(404)
        .json({ success: false, message: "Bạn chưa mua sách này" });

    await userBook.update({
      last_page_read: lastPageRead,
      reading_progress: readingProgress,
    });
    res.json({ success: true, message: "Cập nhật tiến độ đọc thành công" });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// POST /api/books/:id/reviews — Đánh giá sách
const createReview = async (req, res) => {
  try {
    const { rating, comment } = req.body;
    if (!rating || rating < 1 || rating > 5) {
      return res
        .status(400)
        .json({ success: false, message: "Rating phải từ 1-5" });
    }

    const existing = await Review.findOne({
      where: { user_id: req.user.id, book_id: req.params.id },
    });
    if (existing)
      return res
        .status(400)
        .json({ success: false, message: "Bạn đã đánh giá sách này rồi" });

    const review = await Review.create({
      user_id: req.user.id,
      book_id: req.params.id,
      rating,
      comment,
    });

    // Cập nhật avg_rating của sách
    const allReviews = await Review.findAll({
      where: { book_id: req.params.id },
    });
    const avgRating =
      allReviews.reduce((sum, r) => sum + r.rating, 0) / allReviews.length;
    await Book.update(
      { avg_rating: avgRating.toFixed(1) },
      { where: { id: req.params.id } },
    );

    res
      .status(201)
      .json({ success: true, message: "Đánh giá thành công", data: review });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// POST /api/books (admin)
const createBook = async (req, res) => {
  try {
    const book = await Book.create(req.body);
    res.status(201).json({ success: true, data: book });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// PUT /api/books/:id (admin)
const updateBook = async (req, res) => {
  try {
    const book = await Book.findByPk(req.params.id);
    if (!book)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy sách" });
    await book.update(req.body);
    res.json({ success: true, data: book });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

module.exports = {
  getBooks,
  getBookById,
  getMyBooks,
  updateReadingProgress,
  createReview,
  createBook,
  updateBook,
};
