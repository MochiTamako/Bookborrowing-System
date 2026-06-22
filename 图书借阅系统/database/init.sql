-- 图书借阅系统数据库初始化脚本
-- 课程设计：数据库原理课程设计
-- 说明：包含表结构、约束、初始数据、视图和存储过程

CREATE DATABASE IF NOT EXISTS library_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE library_system;

DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS reader;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(100) NOT NULL COMMENT '密码',
  role VARCHAR(20) NOT NULL COMMENT '角色',
  real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

CREATE TABLE reader (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '读者ID',
  reader_no VARCHAR(30) NOT NULL UNIQUE COMMENT '读者编号',
  name VARCHAR(50) NOT NULL COMMENT '姓名',
  phone VARCHAR(20) COMMENT '手机号',
  email VARCHAR(100) COMMENT '邮箱',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='读者表';

CREATE TABLE category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
  name VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称',
  description VARCHAR(200) COMMENT '分类说明'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书分类表';

CREATE TABLE book (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图书ID',
  book_no VARCHAR(30) NOT NULL UNIQUE COMMENT '图书编号',
  title VARCHAR(100) NOT NULL COMMENT '书名',
  author VARCHAR(50) NOT NULL COMMENT '作者',
  publisher VARCHAR(100) COMMENT '出版社',
  category_id BIGINT NOT NULL COMMENT '分类ID',
  price DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '价格',
  total_count INT NOT NULL DEFAULT 0 COMMENT '总册数',
  available_count INT NOT NULL DEFAULT 0 COMMENT '可借册数',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1上架 0下架',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  CONSTRAINT fk_book_category FOREIGN KEY (category_id) REFERENCES category(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

CREATE TABLE borrow_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '借阅记录ID',
  book_id BIGINT NOT NULL COMMENT '图书ID',
  reader_id BIGINT NOT NULL COMMENT '读者ID',
  borrow_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借出时间',
  due_time DATETIME NOT NULL COMMENT '应还时间',
  return_time DATETIME NULL COMMENT '归还时间',
  status VARCHAR(20) NOT NULL DEFAULT 'BORROWED' COMMENT '状态：BORROWED/RETURNED/OVERDUE',
  note VARCHAR(200) COMMENT '备注',
  CONSTRAINT fk_record_book FOREIGN KEY (book_id) REFERENCES book(id),
  CONSTRAINT fk_record_reader FOREIGN KEY (reader_id) REFERENCES reader(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

INSERT INTO sys_user(username, password, role, real_name) VALUES
('admin', '123456', 'ADMIN', '管理员XXX'),
('reader1', '123456', 'READER', '读者XXX');

INSERT INTO category(name, description) VALUES
('数据库', '数据库相关图书'),
('编程语言', '程序设计相关图书'),
('软件工程', '软件开发与工程管理');

INSERT INTO reader(reader_no, name, phone, email) VALUES
('R2026001', '张三', '13800000001', 'zhangsan@example.com'),
('R2026002', '李四', '13800000002', 'lisi@example.com');

INSERT INTO book(book_no, title, author, publisher, category_id, price, total_count, available_count) VALUES
('B2026001', 'MySQL从入门到精通', '张某', '机械工业出版社', 1, 89.00, 10, 8),
('B2026002', 'Java Web开发实战', '李某', '人民邮电出版社', 2, 79.00, 12, 11),
('B2026003', '软件工程导论', '王某', '清华大学出版社', 3, 68.00, 8, 8);

DELIMITER $$
CREATE PROCEDURE sp_borrow_book(IN p_book_id BIGINT, IN p_reader_id BIGINT, IN p_days INT)
BEGIN
  DECLARE v_count INT;
  SELECT available_count INTO v_count FROM book WHERE id = p_book_id FOR UPDATE;
  IF v_count > 0 THEN
    INSERT INTO borrow_record(book_id, reader_id, borrow_time, due_time, status)
    VALUES (p_book_id, p_reader_id, NOW(), DATE_ADD(NOW(), INTERVAL p_days DAY), 'BORROWED');
    UPDATE book SET available_count = available_count - 1 WHERE id = p_book_id;
  ELSE
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '库存不足';
  END IF;
END$$
DELIMITER ;

CREATE OR REPLACE VIEW v_book_borrow_stat AS
SELECT c.name AS category_name, COUNT(b.id) AS book_count, SUM(b.total_count) AS total_copy
FROM category c
LEFT JOIN book b ON b.category_id = c.id
GROUP BY c.id, c.name;

CREATE OR REPLACE VIEW v_overdue_record AS
SELECT r.id, bk.title, rd.name AS reader_name, r.borrow_time, r.due_time
FROM borrow_record r
JOIN book bk ON r.book_id = bk.id
JOIN reader rd ON r.reader_id = rd.id
WHERE r.status = 'BORROWED' AND r.due_time < NOW();
