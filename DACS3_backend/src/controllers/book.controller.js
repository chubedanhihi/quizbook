const { Book, BookCategory, UserBook, Review } = require("../models");

// ─── [APP ANDROID] 1. GET /api/books — Lấy danh sách tất cả sách đang bán ───
const getBooks = async (req, res) => {
  try {
    const books = await Book.findAll({
      where: { is_active: true },
      include: [
        {
          model: BookCategory,
          as: "category",
          attributes: ["name"],
        },
      ],
      order: [["id", "DESC"]],
    });

    const formattedBooks = books.map((book) => {
      const b = book.toJSON();
      b.price = b.price ? Number(b.price) : 0.0;
      b.original_price = b.original_price ? Number(b.original_price) : b.price;
      b.avg_rating = b.avg_rating ? parseFloat(b.avg_rating) : 0.0;
      b.stock = b.stock ? parseInt(b.stock) : 0;
      b.category_id = b.category_id ? parseInt(b.category_id) : 0;
      b.category_name = b.category ? b.category.name : "Tài liệu";
      delete b.category; 
      return b;
    });

    return res.status(200).json({ success: true, data: formattedBooks });
  } catch (error) {
    console.error("❌ LỖI GET BOOKS TỪ APP:", error.message);
    return res
      .status(500)
      .json({ success: false, message: "Lỗi Server", error: error.message });
  }
};

// ─── [APP ANDROID] 2. GET /api/books/:id — Xem chi tiết một cuốn sách ───
const getBookById = async (req, res) => {
  try {
    const book = await Book.findByPk(req.params.id, {
      include: [{ model: BookCategory, as: "category", attributes: ["name"] }],
    });

    if (!book) {
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy cuốn sách này" });
    }

    const b = book.toJSON();
    b.price = b.price ? Number(b.price) : 0.0;
    b.original_price = b.original_price ? Number(b.original_price) : b.price;
    b.avg_rating = b.avg_rating ? parseFloat(b.avg_rating) : 0.0;
    b.stock = b.stock ? parseInt(b.stock) : 0;
    b.category_id = b.category_id ? parseInt(b.category_id) : 0;
    b.category_name = b.category ? b.category.name : "Tài liệu";
    delete b.category; 

    b.title = b.title || "Sách học tiếng Anh";
    b.author = b.author || "Đang cập nhật";
    b.cover_url = b.cover_url || "";
    b.file_url = b.file_url || "";
    b.publisher = b.publisher || "Đang cập nhật";
    b.description = b.description || "Chưa có mô tả chi tiết.";
    b.isbn = b.isbn || "";
    b.book_type = b.book_type || "physical";

    return res.status(200).json({ success: true, data: b });
  } catch (error) {
    console.error("❌ LỖI XEM CHI TIẾT SÁCH:", error.message);
    return res
      .status(500)
      .json({ success: false, message: "Lỗi hệ thống", error: error.message });
  }
};

// ─── [APP ANDROID] 3. GET /api/books/my — Lấy danh sách tủ sách cá nhân (Ebook đã mua) ───
const getMyBooks = async (req, res) => {
  try {
    const userId = req.user.id;
    const myBooks = await UserBook.findAll({
      where: { user_id: userId },
      include: [
        {
          model: Book,
          as: "book", // 🔥 ĐÃ FIX ALIAS: Ép dùng chữ thường khớp hoàn toàn với models/index.js của bạn
          attributes: [
            "id",
            "title",
            "author",
            "cover_url",
            "file_url",
            "book_type",
            "price",
          ],
        },
      ],
      order: [["purchased_at", "DESC"]],
    });

    const formattedMyBooks = myBooks.map((item) => {
      const i = item.toJSON();
      if (i.book) { // 🔥 ĐÃ FIX chữ hoa/thường: Tránh bị lỗi crash bóc tách trường object phẳng
        i.book.price = i.book.price ? Number(i.book.price) : 0.0;
      }
      return i;
    });

    return res.status(200).json({ success: true, data: formattedMyBooks });
  } catch (error) {
    return res.status(500).json({ success: false, message: error.message });
  }
};

// ─── [APP ANDROID] 4. PUT /api/books/my/:bookId/progress — Cập nhật tiến độ đọc ───
const updateReadingProgress = async (req, res) => {
  try {
    const userId = req.user.id;
    const { bookId } = req.params;
    const { last_page_read, reading_progress } = req.body;

    const userBook = await UserBook.findOne({
      where: { user_id: userId, book_id: bookId },
    });

    if (!userBook) {
      return res
        .status(404)
        .json({ success: false, message: "Bạn chưa sở hữu cuốn sách này!" });
    }

    await userBook.update({
      last_page_read: last_page_read || userBook.last_page_read,
      reading_progress: reading_progress || userBook.reading_progress,
    });

    return res
      .status(200)
      .json({ success: true, message: "Cập nhật tiến độ đọc thành công!" });
  } catch (error) {
    return res.status(500).json({ success: false, message: error.message });
  }
};

// ─── [APP ANDROID] 5. POST /api/books/:id/reviews — Học viên đánh giá ───
const createReview = async (req, res) => {
  try {
    const userId = req.user.id;
    const bookId = req.params.id;
    const { rating, comment } = req.body;

    if (!rating) {
      return res
        .status(400)
        .json({ success: false, message: "Vui lòng để lại số sao đánh giá" });
    }

    const newReview = await Review.create({
      user_id: userId,
      book_id: bookId,
      rating,
      comment,
    });

    const reviews = await Review.findAll({ where: { book_id: bookId } });
    const totalRating = reviews.reduce((sum, r) => sum + r.rating, 0);
    const newAvgRating = (totalRating / reviews.length).toFixed(1);

    await Book.update({ avg_rating: newAvgRating }, { where: { id: bookId } });

    return res
      .status(201)
      .json({
        success: true,
        message: "Đăng tải đánh giá thành công!",
        data: newReview,
      });
  } catch (error) {
    return res.status(500).json({ success: false, message: error.message });
  }
};

// ─── [WEB ADMIN] 6. GET /api/books/admin/list — Admin lấy toàn bộ kho sách ───
const adminGetBooks = async (req, res) => {
  try {
    const books = await Book.findAll({ order: [["id", "DESC"]] });
    return res.status(200).json({ success: true, data: books });
  } catch (err) {
    return res.status(500).json({ success: false, error: err.message });
  }
};

// ─── [WEB ADMIN] 7. POST /api/books/admin/add — Admin nhập thêm sách mới ───
const adminAddBook = async (req, res) => {
  try {
    const { title, author, book_type, price, stock } = req.body;
    if (!title || !author || !price) {
      return res.status(400).json({ success: false, error: "Vui lòng nhập đầy đủ thông tin bắt buộc!" });
    }

    const newBook = await Book.create({
      title,
      author,
      book_type: book_type || "physical",
      price: parseFloat(price),
      stock: book_type === "ebook" ? 0 : parseInt(stock || 10, 10),
      is_active: true,
      category_id: 1, // Gán danh mục mặc định
    });

    return res.status(201).json({ success: true, data: newBook });
  } catch (err) {
    return res.status(500).json({ success: false, error: err.message });
  }
};

// ─── [WEB ADMIN] 8. DELETE /api/books/admin/:id — Admin ngừng bán sách đầu ra ───
const adminStopSellingBook = async (req, res) => {
  try {
    const book = await Book.findByPk(req.params.id);
    if (!book) return res.status(404).json({ success: false, error: "Không tìm thấy sách!" });

    await book.update({ is_active: false }); // Cập nhật trạng thái ngưng bán mềm chống lỗi đơn hàng cũ
    return res.status(200).json({ success: true, message: "Đã ngưng bán thành công!" });
  } catch (err) {
    return res.status(500).json({ success: false, error: err.message });
  }
};

// Giữ lại 2 hàm cũ để dùng nếu cần mở rộng route admin nội bộ riêng
const createBook = async (req, res) => { /* Giữ khung ẩn */ };
const updateBook = async (req, res) => { /* Giữ khung ẩn */ };

module.exports = {
  getBooks,
  getBookById,
  getMyBooks,
  updateReadingProgress,
  createReview,
  adminGetBooks,         // 🔥 ĐÃ EXPORT
  adminAddBook,          // 🔥 ĐÃ EXPORT
  adminStopSellingBook,  // 🔥 ĐÃ EXPORT
  createBook,
  updateBook,
};