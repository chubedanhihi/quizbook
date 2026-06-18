// src/models/Lesson.js
const { Model, DataTypes } = require("sequelize");

module.exports = (sequelize) => {
  class Lesson extends Model {
    static associate(models) {
      // 🔥 ĐỊNH NGHĨA QUAN HỆ: 1 bài học thuộc về 1 khóa học duy nhất
      Lesson.belongsTo(models.Course, {
        foreignKey: "course_id",
        as: "course",
      });
    }
  }

  Lesson.init(
    {
      id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true,
      },
      course_id: {
        type: DataTypes.INTEGER,
        allowNull: false,
      },
      title: {
        type: DataTypes.STRING(200),
        allowNull: false,
      },
      type: {
        type: DataTypes.ENUM("vocabulary", "grammar", "listening", "reading"),
        allowNull: false,
      },
      content: {
        type: DataTypes.TEXT,
        allowNull: true,
      },
      audio_url: {
        type: DataTypes.STRING(255),
        allowNull: true,
      },
      duration_minutes: {
        type: DataTypes.INTEGER,
        defaultValue: 0,
      },
      order_index: {
        type: DataTypes.INTEGER,
        defaultValue: 0,
      },
      is_published: {
        type: DataTypes.BOOLEAN,
        defaultValue: false,
      },
    },
    {
      sequelize,
      modelName: "Lesson",
      tableName: "lessons", // Khớp tên bảng trong MySQL
      underscored: true,
    },
  );

  return Lesson;
};
