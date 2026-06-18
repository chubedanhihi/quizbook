// src/models/Book.js
const { Model, DataTypes } = require("sequelize");

module.exports = (sequelize) => {
  class Book extends Model {
    static associate(models) {
      // 🔥 MỐI QUAN HỆ: Một cuốn sách thuộc về một danh mục (BookCategory)
      Book.belongsTo(models.BookCategory, {
        foreignKey: "category_id",
        as: "category",
        onDelete: "CASCADE",
        onUpdate: "CASCADE",
      });

      // MỐI QUAN HỆ: Một cuốn sách có thể xuất hiện trong nhiều đánh giá (Review)
      if (models.Review) {
        Book.hasMany(models.Review, { foreignKey: "book_id", as: "reviews" });
      }

      // MỐI QUAN HỆ: Một cuốn sách có thể nằm trong nhiều chi tiết giỏ hàng (CartItem)
      if (models.CartItem) {
        Book.hasMany(models.CartItem, {
          foreignKey: "book_id",
          as: "cartItems",
        });
      }

      // MỐI QUAN HỆ: Một cuốn sách có thể nằm trong nhiều chi tiết đơn hàng (OrderItem)
      if (models.OrderItem) {
        Book.hasMany(models.OrderItem, {
          foreignKey: "book_id",
          as: "orderItems",
        });
      }
    }
  }

  Book.init(
    {
      id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true,
      },
      category_id: {
        type: DataTypes.INTEGER,
        allowNull: true,
      },
      title: {
        type: DataTypes.STRING(255),
        allowNull: false,
      },
      author: {
        type: DataTypes.STRING(150),
        allowNull: false,
      },
      publisher: {
        type: DataTypes.STRING(150),
        allowNull: true,
      },
      description: {
        type: DataTypes.TEXT,
        allowNull: true,
      },
      cover_url: {
        type: DataTypes.STRING(255),
        allowNull: true,
      },
      file_url: {
        type: DataTypes.STRING(255),
        allowNull: true,
      },
      price: {
        type: DataTypes.DECIMAL(10, 2),
        allowNull: false,
      },
      original_price: {
        type: DataTypes.DECIMAL(10, 2),
        allowNull: true,
      },
      book_type: {
        type: DataTypes.ENUM("ebook", "physical"),
        defaultValue: "physical",
      },
      stock: {
        type: DataTypes.INTEGER,
        defaultValue: 0,
      },
      isbn: {
        type: DataTypes.STRING(20),
        allowNull: true,
      },
      avg_rating: {
        type: DataTypes.DECIMAL(2, 1),
        defaultValue: 0.0,
      },
      is_active: {
        type: DataTypes.BOOLEAN,
        defaultValue: true,
      },
    },
    {
      sequelize,
      modelName: "Book",
      tableName: "books", // Khớp khít tên bảng thực tế dưới MySQL của bạn
      underscored: true, // Tự động chuyển đổi camelCase thành snake_case (created_at, updated_at)
    },
  );

  return Book;
};
