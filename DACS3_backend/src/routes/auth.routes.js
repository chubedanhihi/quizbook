// src/routes/auth.routes.js
const express = require("express");
const router = express.Router();
const { register, login, getMe } = require("../controllers/auth.controller");
const { authMiddleware } = require("../middlewares/auth.middleware");

// ─── Routes cho Người dùng (App Android) ─────────────────
router.post("/register", register);
router.post("/login", login);
router.get("/me", authMiddleware, getMe);

module.exports = router;
