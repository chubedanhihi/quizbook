const express = require("express");
const router = express.Router();
const {
  getBooks,
  getBookById,
  getMyBooks,
  updateReadingProgress,
  createReview,
  createBook,
  updateBook,
} = require("../controllers/book.controller");
const {
  authMiddleware,
  adminMiddleware,
} = require("../middlewares/auth.middleware");

router.get("/", getBooks);
router.get("/my", authMiddleware, getMyBooks);
router.get("/:id", getBookById);
router.put("/my/:bookId/progress", authMiddleware, updateReadingProgress);
router.post("/:id/reviews", authMiddleware, createReview);
router.post("/", authMiddleware, adminMiddleware, createBook);
router.put("/:id", authMiddleware, adminMiddleware, updateBook);

module.exports = router;
