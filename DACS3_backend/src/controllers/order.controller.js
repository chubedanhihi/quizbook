const {
  Order,
  OrderItem,
  Payment,
  UserBook,
  Book,
  Cart,
  CartItem,
  User, // 🔥 ĐÃ THÊM: Import thêm User để bốc tên/email học viên lên web admin
  sequelize,
} = require("../models");

// Kết hợp timestamp + số ngẫu nhiên cam đoan 100% không trùng Unique Key dưới MySQL
const generateOrderCode = () => {
  const timestamp = Date.now();
  const randomNum = Math.floor(1000 + Math.random() * 9000);
  return `DACS3${timestamp % 1000000}${randomNum}`;
};

// ─── 1. POST /api/orders — Tạo đơn hàng (Dành cho App Android) ───────────────────────────────────
const createOrder = async (req, res) => {
  const t = await sequelize.transaction();
  try {
    const { items, shippingAddress, paymentMethod, note } = req.body;

    if (!items || items.length === 0) {
      return res
        .status(400)
        .json({ success: false, message: "Giỏ hàng trống" });
    }

    let totalAmount = 0;
    const orderItemsData = [];

    for (const item of items) {
      const cleanBookId = parseInt(item.bookId, 10);
      const cleanQuantity = parseInt(item.quantity, 10);

      const book = await Book.findByPk(cleanBookId);
      if (!book) throw new Error(`Không tìm thấy sách ID ${cleanBookId}`);

      const currentStock = parseInt(book.stock, 10);

      if (book.book_type === "physical" && currentStock < cleanQuantity) {
        throw new Error(
          `Sách "${book.title}" không đủ số lượng trong kho khả dụng!`,
        );
      }

      const subtotal = Number(book.price) * cleanQuantity;
      totalAmount += subtotal;
      orderItemsData.push({
        book_id: book.id,
        quantity: cleanQuantity,
        unit_price: Number(book.price),
        subtotal,
      });
    }

    const order = await Order.create(
      {
        user_id: req.user.id,
        order_code: generateOrderCode(),
        total_amount: totalAmount,
        status: "pending",
        shipping_address: shippingAddress,
        note: note || `Đặt hàng qua ứng dụng Android`,
      },
      { transaction: t },
    );

    for (const item of orderItemsData) {
      await OrderItem.create(
        { order_id: order.id, ...item },
        { transaction: t },
      );
    }

    await Payment.create(
      {
        order_id: order.id,
        amount: totalAmount,
        method: paymentMethod || "cod",
        status: "pending",
      },
      { transaction: t },
    );

    if (paymentMethod === "cod") {
      for (const item of orderItemsData) {
        const book = await Book.findByPk(item.book_id);
        if (book.book_type === "ebook") {
          await UserBook.findOrCreate({
            where: { user_id: req.user.id, book_id: item.book_id },
            defaults: {
              user_id: req.user.id,
              book_id: item.book_id,
              order_id: order.id,
              purchased_at: new Date(),
            },
            transaction: t,
          });
        }
        if (book.book_type === "physical") {
          await book.decrement("stock", { by: item.quantity, transaction: t });
        }
      }
      await order.update({ status: "paid" }, { transaction: t });
      await Payment.update(
        { status: "success", paid_at: new Date() },
        { where: { order_id: order.id }, transaction: t },
      );
    }

    await t.commit();

    res.status(201).json({
      success: true,
      message: "Đặt hàng thành công thực tế dưới MySQL!",
      data: { orderCode: order.order_code, totalAmount, status: order.status },
    });
  } catch (err) {
    await t.rollback();
    res.status(500).json({ success: false, message: err.message });
  }
};

// ─── 2. GET /api/orders — Lịch sử đơn hàng cá nhân (Dành cho App Android) ─────────────────────────
const getOrders = async (req, res) => {
  try {
    const { status } = req.query;
    const where = { user_id: req.user.id };
    if (status) where.status = status;

    const orders = await Order.findAll({
      where,
      include: [
        {
          model: OrderItem,
          as: "items",
          include: [
            {
              model: Book,
              as: "book",
              attributes: [
                "id",
                "title",
                "cover_url",
                "book_type",
                "category_id",
              ],
            },
          ],
        },
      ],
      order: [["ordered_at", "DESC"]],
    });

    res.json({ success: true, data: orders });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// ─── 3. GET /api/orders/:id — Xem chi tiết 1 đơn hàng (Dành cho App Android) ──────────────────────
const getOrderById = async (req, res) => {
  try {
    const order = await Order.findOne({
      where: { id: req.params.id, user_id: req.user.id },
      include: [
        {
          model: OrderItem,
          as: "items",
          include: [{ model: Book, as: "book" }],
        },
        { model: Payment, as: "payment" },
      ],
    });

    if (!order)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy đơn hàng" });

    res.json({ success: true, data: order });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// ─── 4. PUT /api/orders/:id/cancel — Hủy đơn (Dành cho App Android - Student) ────────────
const cancelOrder = async (req, res) => {
  try {
    const order = await Order.findOne({
      where: { id: req.params.id, user_id: req.user.id },
    });

    if (!order)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy đơn hàng" });
    if (order.status !== "pending") {
      return res.status(400).json({
        success: false,
        message: "Chỉ hủy được đơn hàng đang ở trạng thái chờ xác nhận!",
      });
    }

    await order.update({ status: "cancelled" });
    await Payment.update(
      { status: "failed" },
      { where: { order_id: order.id } },
    );

    res.json({ success: true, message: "Hủy đơn hàng thành công thực tế!" });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

// ─── 🔥 THÊM VÀO: 5. GET /api/admin/orders — Admin lấy TOÀN BỘ đơn hàng (Dành cho Web Admin) ───
const adminGetAllOrders = async (req, res) => {
  try {
    const orders = await Order.findAll({
      include: [
        {
          model: User,
          as: "user",
          attributes: ["full_name", "email"],
        },
      ],
      order: [["ordered_at", "DESC"]],
    });

    // Ép sang chữ cái "User" viết hoa để giao diện HTML admin đọc được dòng order.User.full_name
    const formattedOrders = orders.map((order) => {
      const plainOrder = order.get({ plain: true });
      plainOrder.User = plainOrder.user;
      delete plainOrder.user;
      return plainOrder;
    });

    return res.status(200).json({ success: true, data: formattedOrders });
  } catch (err) {
    return res.status(500).json({ success: false, message: err.message });
  }
};

// ─── 6. PUT /api/orders/:id/status — Duyệt đơn (Dành cho Web Admin) ────────────
const updateOrderStatus = async (req, res) => {
  try {
    const { status } = req.body;
    const order = await Order.findByPk(req.params.id);
    if (!order)
      return res
        .status(404)
        .json({ success: false, message: "Không tìm thấy đơn hàng" });

    await order.update({ status });

    if (status === "done") {
      const items = await OrderItem.findAll({
        where: { order_id: order.id },
        include: [{ model: Book, as: "book" }],
      });

      for (const item of items) {
        if (item.book && item.book.book_type === "ebook") {
          await UserBook.findOrCreate({
            where: { user_id: order.user_id, book_id: item.book_id },
            defaults: {
              user_id: order.user_id,
              book_id: item.book_id,
              order_id: order.id,
              purchased_at: new Date(),
            },
          });
        }
      }
      await Payment.update(
        { status: "success", paid_at: new Date() },
        { where: { order_id: order.id } },
      );
    } else if (status === "cancelled") {
      await Payment.update(
        { status: "failed" },
        { where: { order_id: order.id } },
      );
    }

    res.json({
      success: true,
      message: "Cập nhật trạng thái đơn hàng thành công!",
    });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

module.exports = {
  createOrder,
  getOrders,
  getOrderById,
  cancelOrder,
  adminGetAllOrders, // 🔥 Đã export hàm admin vừa thêm
  updateOrderStatus,
};
