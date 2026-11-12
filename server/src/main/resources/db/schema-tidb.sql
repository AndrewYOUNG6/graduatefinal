-- StyleLab TiDB Cloud 初始化脚本（MySQL Compatible）
-- 由 Spring Boot 在 TiDB Profile 启动时自动执行，无需在 SQL Editor 手动运行。
-- 所有建表语句均使用 IF NOT EXISTS，重复启动不会清空已有数据。

CREATE DATABASE IF NOT EXISTS stylelab CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;
USE stylelab;

CREATE TABLE IF NOT EXISTS users (
  id VARCHAR(64) PRIMARY KEY,
  openid VARCHAR(128) NOT NULL UNIQUE,
  nickname VARCHAR(80) NOT NULL,
  avatar_url VARCHAR(500),
  status VARCHAR(20) NOT NULL DEFAULT 'active',
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
);

CREATE TABLE IF NOT EXISTS templates (
  id VARCHAR(64) PRIMARY KEY,
  name VARCHAR(80) NOT NULL,
  category VARCHAR(40),
  version VARCHAR(30) NOT NULL,
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  config_json JSON,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
);

CREATE TABLE IF NOT EXISTS tasks (
  id VARCHAR(64) PRIMARY KEY,
  owner_id VARCHAR(64) NOT NULL,
  owner_name VARCHAR(80),
  template_id VARCHAR(64),
  template_name VARCHAR(80),
  status VARCHAR(20) NOT NULL,
  progress INT NOT NULL DEFAULT 0,
  content_image VARCHAR(500),
  style_image VARCHAR(500),
  result_image VARCHAR(500),
  param_snapshot JSON,
  error_code VARCHAR(50),
  error_message VARCHAR(255),
  worker_id VARCHAR(80),
  retry_of VARCHAR(64),
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  started_at DATETIME(3),
  finished_at DATETIME(3),
  KEY idx_tasks_owner_created (owner_id, created_at),
  KEY idx_tasks_claim (status, created_at)
);

CREATE TABLE IF NOT EXISTS works (
  id VARCHAR(64) PRIMARY KEY,
  task_id VARCHAR(64),
  owner_id VARCHAR(64) NOT NULL,
  title VARCHAR(100) NOT NULL,
  description VARCHAR(500) NOT NULL DEFAULT '',
  author VARCHAR(80) NOT NULL,
  template_id VARCHAR(64),
  template_name VARCHAR(80),
  strength VARCHAR(20),
  mode VARCHAR(20) NOT NULL DEFAULT 'template',
  review_status VARCHAR(20) NOT NULL DEFAULT 'pending',
  publication_status VARCHAR(20) NOT NULL DEFAULT 'pending',
  review_reason VARCHAR(255) NOT NULL DEFAULT '',
  result_image VARCHAR(500),
  view_count BIGINT NOT NULL DEFAULT 0,
  like_count BIGINT NOT NULL DEFAULT 0,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  reviewed_at DATETIME(3),
  KEY idx_works_public (review_status, publication_status, created_at),
  KEY idx_works_owner (owner_id, created_at)
);

CREATE TABLE IF NOT EXISTS work_reviews (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  work_id VARCHAR(64) NOT NULL,
  admin_name VARCHAR(80) NOT NULL,
  decision VARCHAR(20) NOT NULL,
  reason VARCHAR(255) NOT NULL DEFAULT '',
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  KEY idx_reviews_work (work_id, created_at)
);

CREATE TABLE IF NOT EXISTS comments (
  id VARCHAR(64) PRIMARY KEY,
  work_id VARCHAR(64) NOT NULL,
  author_id VARCHAR(64) NOT NULL,
  author VARCHAR(80) NOT NULL,
  content VARCHAR(500) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'visible',
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  KEY idx_comments_work (work_id, status, created_at),
  KEY idx_comments_author (author_id, created_at)
);

CREATE TABLE IF NOT EXISTS work_likes (
  work_id VARCHAR(64) NOT NULL,
  user_id VARCHAR(64) NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (work_id, user_id)
);

CREATE TABLE IF NOT EXISTS audit_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  operator VARCHAR(80) NOT NULL,
  action VARCHAR(50) NOT NULL,
  target_type VARCHAR(30) NOT NULL,
  target_id VARCHAR(64) NOT NULL,
  detail VARCHAR(500) NOT NULL DEFAULT '',
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  KEY idx_audit_created (created_at),
  KEY idx_audit_target (target_type, target_id)
);
