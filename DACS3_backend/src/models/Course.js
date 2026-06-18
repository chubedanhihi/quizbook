// src/models/Course.js
const { Model, DataTypes } = require("sequelize");

module.exports = (sequelize) => {
  class Course extends Model {
    static associate(models) {
      // 🔥 ĐỊNH NGHĨA QUAN HỆ: 1 khóa học có nhiều bài học (hasMany)
      // Bí danh 'as: "lessons"' bắt buộc phải trùng khớp với tên gọi ở Controller và Android
      Course.hasMany(models.Lesson, {
        foreignKey: "course_id",
        as: "lessons",
        onDelete: "CASCADE",
        onUpdate: "CASCADE",
      });
    }
  }

  Course.init(
    {
      id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true,
      },
      title: {
        type: DataTypes.STRING(200),
        allowNull: false,
      },
      description: {
        type: DataTypes.TEXT,
        allowNull: true,
      },
      level: {
        type: DataTypes.ENUM("A1", "A2", "B1", "B2", "C1", "C2"),
        allowNull: false,
      },
      thumbnail_url: {
        type: DataTypes.STRING(255),
        allowNull: true,
      },
      total_lessons: {
        type: DataTypes.INTEGER,
        defaultValue: 0,
      },
      is_published: {
        type: DataTypes.BOOLEAN,
        defaultValue: false,
      },
      created_by: {
        type: DataTypes.INTEGER,
        allowNull: true,
      },
    },
    {
      sequelize,
      modelName: "Course",
      tableName: "courses", // Khớp tên bảng trong MySQL
      underscored: true, // Tự động hiểu các trường dạng created_at, updated_at
    },
  );

  return Course;
};
