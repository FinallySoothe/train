-- 健身打卡应用建库脚本（MySQL 5.7）
CREATE DATABASE IF NOT EXISTS fitness DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE fitness;

-- 动作库
CREATE TABLE IF NOT EXISTS exercise (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(64)  NOT NULL COMMENT '动作名称',
    day_type    VARCHAR(16)  NOT NULL COMMENT '训练日类型: UPPER_A/LOWER_A/UPPER_B/LOWER_B',
    target_sets INT          NOT NULL COMMENT '目标组数',
    rep_range   VARCHAR(32)  NOT NULL COMMENT '次数范围, 如 6-8',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '页面排序',
    PRIMARY KEY (id),
    KEY idx_day_type (day_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动作库';

-- 每周训练任务
CREATE TABLE IF NOT EXISTS workout_session (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    user_id        BIGINT      NULL COMMENT '所属用户',
    week_start     DATE        NOT NULL COMMENT '所属周的周一',
    day_type       VARCHAR(16) NOT NULL COMMENT '训练日类型',
    scheduled_date DATE        NOT NULL COMMENT '当前安排日期(可推迟)',
    status         VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/DONE/MISSED',
    completed_at   DATETIME    NULL COMMENT '完成时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_week_day (user_id, week_start, day_type),
    KEY idx_scheduled (scheduled_date),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每周训练任务';

-- 动作组记录
CREATE TABLE IF NOT EXISTS workout_set_log (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    user_id     BIGINT        NULL COMMENT '所属用户',
    session_id  BIGINT        NOT NULL COMMENT '所属训练任务',
    exercise_id BIGINT        NOT NULL COMMENT '动作',
    set_no      INT           NOT NULL COMMENT '第几组',
    weight_kg   DECIMAL(5,2)  NOT NULL DEFAULT 0 COMMENT '重量kg(自重动作填0)',
    reps        INT           NOT NULL COMMENT '完成次数',
    PRIMARY KEY (id),
    KEY idx_session (session_id),
    KEY idx_exercise (exercise_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动作组记录';

-- 六餐打卡
CREATE TABLE IF NOT EXISTS meal_log (
    id        BIGINT     NOT NULL AUTO_INCREMENT,
    user_id   BIGINT     NULL COMMENT '所属用户',
    log_date  DATE       NOT NULL COMMENT '日期',
    meal_type INT        NOT NULL COMMENT '1早餐 2上午加餐 3午餐 4下午加餐 5晚餐 6练后加餐',
    checked   TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否完成',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_date_meal (user_id, log_date, meal_type),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='六餐打卡';

-- 体重记录
CREATE TABLE IF NOT EXISTS weight_record (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT       NULL COMMENT '所属用户',
    record_date DATE         NOT NULL COMMENT '日期',
    weight_kg   DECIMAL(5,2) NOT NULL COMMENT '体重kg',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_date (user_id, record_date),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体重记录';

-- 动作种子数据（与增肌增重计划一致）
INSERT INTO exercise (name, day_type, target_sets, rep_range, sort_order) VALUES
-- 上肢 A（推为主）
('杠铃卧推',           'UPPER_A', 4, '6-8',   1),
('坐姿哑铃推肩',       'UPPER_A', 3, '8-10',  2),
('上斜哑铃卧推',       'UPPER_A', 3, '8-10',  3),
('高位下拉',           'UPPER_A', 3, '8-10',  4),
('哑铃侧平举',         'UPPER_A', 3, '12-15', 5),
('绳索下压(肱三头)',   'UPPER_A', 3, '10-12', 6),
-- 下肢 A
('杠铃深蹲',           'LOWER_A', 4, '6-8',   1),
('罗马尼亚硬拉',       'LOWER_A', 3, '8-10',  2),
('腿举',               'LOWER_A', 3, '10-12', 3),
('坐姿腿屈伸',         'LOWER_A', 3, '12-15', 4),
('站姿提踵',           'LOWER_A', 4, '12-15', 5),
('卷腹/悬垂举腿',      'LOWER_A', 3, '15',    6),
-- 上肢 B（拉为主）
('杠铃划船',           'UPPER_B', 4, '6-8',   1),
('引体向上',           'UPPER_B', 3, '力竭',  2),
('坐姿绳索划船',       'UPPER_B', 3, '10-12', 3),
('哑铃卧推',           'UPPER_B', 3, '8-10',  4),
('杠铃/哑铃弯举(肱二头)', 'UPPER_B', 3, '10-12', 5),
('面拉(肩后束)',       'UPPER_B', 3, '15',    6),
-- 下肢 B + 弱点
('传统硬拉',           'LOWER_B', 4, '5-6',   1),
('哑铃箭步蹲',         'LOWER_B', 3, '10/腿', 2),
('腿弯举',             'LOWER_B', 3, '10-12', 3),
('髋外展或臀桥',       'LOWER_B', 3, '12',    4),
('提踵',               'LOWER_B', 4, '15',    5),
('平板支撑',           'LOWER_B', 3, '60秒',  6);

-- ============================================
-- 用户登录与数据隔离改造（v2）
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    username     VARCHAR(32)  NOT NULL COMMENT '用户名',
    password     VARCHAR(128) NOT NULL COMMENT 'BCrypt密码哈希',
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

-- 注：user_id 列与唯一键已并入上方建表语句；存量库请执行 schema-v2.sql 增量迁移
