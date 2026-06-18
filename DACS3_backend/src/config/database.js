const { Sequelize } = require("sequelize");
require("dotenv").config();

// Kết nối MySQL bằng Sequelize ORM
const sequelize = new Sequelize(
  process.env.DB_NAME, // Tên database
  process.env.DB_USER, // Username MySQL
  process.env.DB_PASSWORD, // Password MySQL
  {
    host: process.env.DB_HOST,
    port: process.env.DB_PORT,
    dialect: "mysql",
    logging: false, // Tắt log SQL query (bật lại nếu cần debug)
    pool: {
      max: 5,
      min: 0,
      acquire: 30000,
      idle: 10000,
    },
  },
);

module.exports = { sequelize };
