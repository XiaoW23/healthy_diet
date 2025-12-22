DROP TABLE IF EXISTS analysis_history;
DROP TABLE IF EXISTS foods;
DROP TABLE IF EXISTS food_categories;
DROP TABLE IF EXISTS healthyfoodsmanager;
DROP TABLE IF EXISTS users;

CREATE TABLE foods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    calories DOUBLE NOT NULL,
    protein DOUBLE NOT NULL,
    carbohydrates DOUBLE NOT NULL,
    fat DOUBLE NOT NULL,
    vitamin_c DOUBLE DEFAULT 0 COMMENT '维生素C含量(mg/100g)',
    dietary_fiber DOUBLE DEFAULT 0 COMMENT '膳食纤维含量(g/100g)',
    unit VARCHAR(50) NOT NULL DEFAULT '100g',
    description TEXT,
    image_url VARCHAR(1024),
    category VARCHAR(50) DEFAULT '其他',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_food_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE analysis_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    height DOUBLE NOT NULL COMMENT '身高(cm)',
    weight DOUBLE NOT NULL COMMENT '体重(kg)',
    target_weight DOUBLE COMMENT '目标体重(kg)',
    age INT NOT NULL COMMENT '年龄',
    gender VARCHAR(10) NOT NULL COMMENT '性别',
    activity_level INT COMMENT '运动等级',
    bmi DOUBLE COMMENT 'BMI指数',
    bmr DOUBLE COMMENT '基础代谢率',
    tdee DOUBLE COMMENT '每日总能量消耗',
    recommended_calories DOUBLE COMMENT '推荐热量',
    recommended_protein DOUBLE COMMENT '推荐蛋白质',
    recommended_carbs DOUBLE COMMENT '推荐碳水',
    recommended_fat DOUBLE COMMENT '推荐脂肪',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_created (user_id, created_at),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci; 