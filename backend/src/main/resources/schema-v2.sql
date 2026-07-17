-- 健身打卡应用 v2 增量脚本（用户登录与数据隔离）
USE fitness;

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    username     VARCHAR(32)  NOT NULL COMMENT '用户名',
    password     VARCHAR(128) NOT NULL COMMENT 'BCrypt密码哈希',
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

-- 给现有业务表增加 user_id
ALTER TABLE workout_session  ADD COLUMN user_id BIGINT NULL COMMENT '所属用户' AFTER id;
ALTER TABLE workout_set_log  ADD COLUMN user_id BIGINT NULL COMMENT '所属用户' AFTER id;
ALTER TABLE meal_log         ADD COLUMN user_id BIGINT NULL COMMENT '所属用户' AFTER id;
ALTER TABLE weight_record    ADD COLUMN user_id BIGINT NULL COMMENT '所属用户' AFTER id;

-- 为 user_id 建索引
ALTER TABLE workout_session  ADD KEY idx_user_id (user_id);
ALTER TABLE workout_set_log  ADD KEY idx_user_id (user_id);
ALTER TABLE meal_log         ADD KEY idx_user_id (user_id);
ALTER TABLE weight_record    ADD KEY idx_user_id (user_id);

-- 重建唯一键：原唯一键不含 user_id，多用户生成同一周任务/同日打卡会撞约束
ALTER TABLE workout_session  DROP INDEX uk_week_day,  ADD UNIQUE KEY uk_user_week_day (user_id, week_start, day_type);
ALTER TABLE meal_log         DROP INDEX uk_date_meal, ADD UNIQUE KEY uk_user_date_meal (user_id, log_date, meal_type);
ALTER TABLE weight_record    DROP INDEX uk_date,      ADD UNIQUE KEY uk_user_date (user_id, record_date);
