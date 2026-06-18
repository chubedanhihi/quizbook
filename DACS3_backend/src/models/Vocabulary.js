// src/models/Vocabulary.js
const { Model, DataTypes } = require("sequelize");

module.exports = (sequelize) => {
  class Vocabulary extends Model {
    static associate(models) {
      // Một từ vựng sẽ thuộc về một bài học (Lesson) cố định
      Vocabulary.belongsTo(models.Lesson, {
        foreignKey: "lesson_id",
        as: "lesson",
      });
    }
  }

  Vocabulary.init(
    {
      id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true,
      },
      lesson_id: {
        type: DataTypes.INTEGER,
        allowNull: false,
      },
      word: {
        type: DataTypes.STRING(100),
        allowNull: false,
      },
      meaning: {
        type: DataTypes.STRING(255),
        allowNull: false,
      },
      phonetic: {
        type: DataTypes.STRING(100),
        allowNull: true,
      },
      audio_url: {
        type: DataTypes.STRING(255),
        allowNull: true,
      },
      example: {
        type: DataTypes.TEXT,
        allowNull: true,
      },
      image_url: {
        type: DataTypes.STRING(255),
        allowNull: true,
      },
      word_type: {
        type: DataTypes.STRING(30),
        allowNull: true,
      },
    },
    {
      sequelize,
      modelName: "Vocabulary",
      tableName: "vocabularies", // Khớp khít tên bảng trong database MySQL của bạn
      timestamps: false, // Tắt timestamps vì bảng vocabularies của bạn không dùng created_at/updated_at
    },
  );

  return Vocabulary;
};
