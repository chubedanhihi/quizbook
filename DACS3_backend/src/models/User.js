module.exports = (sequelize, DataTypes) => {
  const User = sequelize.define(
    "User",
    {
      id: { 
        type: DataTypes.INTEGER, 
        primaryKey: true, 
        autoIncrement: true 
      },
      full_name: { 
        type: DataTypes.STRING(100), 
        allowNull: false 
      },
      email: {
        type: DataTypes.STRING(150),
        allowNull: false,
        unique: true,
        validate: { isEmail: true },
      },
      password_hash: { 
        type: DataTypes.STRING(255), 
        allowNull: false 
      },
      avatar_url: {
        type: DataTypes.STRING(255),
        allowNull: true,
        defaultValue: null,
      },
      role: {
        type: DataTypes.ENUM("student", "admin"),
        defaultValue: "student",
      },
      phone: { 
        type: DataTypes.STRING(15), 
        allowNull: true 
      },
      is_active: { 
        type: DataTypes.BOOLEAN, 
        defaultValue: true 
      },
    },
    {
      tableName: "users",
      timestamps: true,
      underscored: true, // Chuyển camelCase trong code thành snake_case trong DB
      createdAt: "created_at",
      updatedAt: "updated_at",
    }
  );

  User.associate = (models) => {
    User.hasMany(models.Notification, { foreignKey: "user_id" });
    User.hasMany(models.Order, { foreignKey: "user_id" });
    User.hasMany(models.Review, { foreignKey: "user_id" });
  };

  return User;
};