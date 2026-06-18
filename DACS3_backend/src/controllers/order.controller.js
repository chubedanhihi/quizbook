const { 
  Order, 
  OrderItem, 
  Payment, 
  UserBook, 
  Book, 
  Cart, 
  CartItem, 
  sequelize 
} = require('../models');

// Tạo mã đơn hàng
const generateOrderCode = () => `DACS3${Date.now().toString().slice(-8)}`;

// POST /api/orders — Tạo đơn hàng
const createOrder = async (req, res) => {
    const t = await sequelize.transaction();
    try {
        const { items, shippingAddress, paymentMethod, note } = req.body;

        if (!items || items.length === 0) {
            return res.status(400).json({ success: false, message: 'Giỏ hàng trống' });
        }

        // Tính tổng tiền
        let totalAmount = 0;
        const orderItemsData = [];

        for (const item of items) {
            const book = await Book.findByPk(item.bookId);
            if (!book) throw new Error(`Không tìm thấy sách ID ${item.bookId}`);
            if (book.book_type === 'physical' && book.stock < item.quantity) {
                throw new Error(`Sách "${book.title}" không đủ số lượng`);
            }

            const subtotal = book.price * item.quantity;
            totalAmount += subtotal;
            orderItemsData.push({
                book_id: book.id,
                quantity: item.quantity,
                unit_price: book.price,
                subtotal
            });
        }

        // Tạo đơn hàng
        const order = await Order.create({
            user_id: req.user.id,
            order_code: generateOrderCode(),
            total_amount: totalAmount,
            status: 'pending',
            shipping_address: shippingAddress,
            note
        }, { transaction: t });

        // Tạo order items
        for (const item of orderItemsData) {
            await OrderItem.create({ order_id: order.id, ...item }, { transaction: t });
        }

        // Tạo payment record
        await Payment.create({
            order_id: order.id,
            amount: totalAmount,
            method: paymentMethod || 'cod',
            status: 'pending'
        }, { transaction: t });

        // Nếu COD → tự động cấp quyền ebook ngay
        if (paymentMethod === 'cod') {
            for (const item of orderItemsData) {
                const book = await Book.findByPk(item.book_id);
                if (book.book_type === 'ebook') {
                    await UserBook.findOrCreate({
                        where: { user_id: req.user.id, book_id: item.book_id },
                        defaults: {
                            user_id: req.user.id,
                            book_id: item.book_id,
                            order_id: order.id,
                            purchased_at: new Date()
                        },
                        transaction: t
                    });
                }
                // Giảm tồn kho sách giấy
                if (book.book_type === 'physical') {
                    await book.decrement('stock', { by: item.quantity, transaction: t });
                }
            }
            await order.update({ status: 'paid' }, { transaction: t });
            await Payment.update({ status: 'success', paid_at: new Date() },
                { where: { order_id: order.id }, transaction: t });
        }

        await t.commit();

        res.status(201).json({
            success: true,
            message: 'Đặt hàng thành công!',
            data: { orderCode: order.order_code, totalAmount, status: order.status }
        });
    } catch (err) {
        await t.rollback();
        res.status(500).json({ success: false, message: err.message });
    }
};

// GET /api/orders — Lịch sử đơn hàng
const getOrders = async (req, res) => {
    try {
        const { status } = req.query;
        const where = { user_id: req.user.id };
        if (status) where.status = status;

        const orders = await Order.findAll({
            where,
            include: [{
                model: OrderItem,
                include: [{ model: Book, attributes: ['id', 'title', 'cover_url', 'book_type'] }]
            }],
            order: [['ordered_at', 'DESC']]
        });

        res.json({ success: true, data: orders });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

// GET /api/orders/:id — Chi tiết đơn hàng
const getOrderById = async (req, res) => {
    try {
        const order = await Order.findOne({
            where: { id: req.params.id, user_id: req.user.id },
            include: [
                {
                    model: OrderItem,
                    include: [{ model: Book }]
                },
                { model: Payment }
            ]
        });

        if (!order) return res.status(404).json({ success: false, message: 'Không tìm thấy đơn hàng' });

        res.json({ success: true, data: order });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

// PUT /api/orders/:id/cancel — Huỷ đơn hàng
const cancelOrder = async (req, res) => {
    try {
        const order = await Order.findOne({
            where: { id: req.params.id, user_id: req.user.id }
        });

        if (!order) return res.status(404).json({ success: false, message: 'Không tìm thấy đơn hàng' });
        if (order.status !== 'pending') {
            return res.status(400).json({ success: false, message: 'Chỉ huỷ được đơn hàng đang chờ xác nhận' });
        }

        await order.update({ status: 'cancelled' });
        await Payment.update({ status: 'failed' }, { where: { order_id: order.id } });

        res.json({ success: true, message: 'Huỷ đơn hàng thành công' });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

// PUT /api/orders/:id/status (admin) — Cập nhật trạng thái
const updateOrderStatus = async (req, res) => {
    try {
        const { status } = req.body;
        const order = await Order.findByPk(req.params.id);
        if (!order) return res.status(404).json({ success: false, message: 'Không tìm thấy đơn hàng' });

        await order.update({ status });

        // Nếu done → cấp quyền ebook
        if (status === 'done') {
            const items = await OrderItem.findAll({ where: { order_id: order.id }, include: [Book] });
            for (const item of items) {
                if (item.Book.book_type === 'ebook') {
                    await UserBook.findOrCreate({
                        where: { user_id: order.user_id, book_id: item.book_id },
                        defaults: {
                            user_id: order.user_id,
                            book_id: item.book_id,
                            order_id: order.id,
                            purchased_at: new Date()
                        }
                    });
                }
            }
        }

        res.json({ success: true, message: 'Cập nhật trạng thái thành công' });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

module.exports = { createOrder, getOrders, getOrderById, cancelOrder, updateOrderStatus };