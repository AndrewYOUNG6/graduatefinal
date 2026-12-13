-- StyleLab TiDB Cloud schema v0.4 development baseline.
CREATE DATABASE IF NOT EXISTS stylelab CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;
USE stylelab;

CREATE TABLE IF NOT EXISTS users (id VARCHAR(64) PRIMARY KEY,openid VARCHAR(128) NOT NULL UNIQUE,nickname VARCHAR(80) NOT NULL,avatar_url VARCHAR(500),status VARCHAR(20) NOT NULL DEFAULT 'active',created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3));
CREATE TABLE IF NOT EXISTS templates (id VARCHAR(64) PRIMARY KEY,name VARCHAR(80) NOT NULL,category VARCHAR(40),description VARCHAR(500) NOT NULL DEFAULT '',cover_url VARCHAR(500),example_url VARCHAR(500),reference_image_url VARCHAR(500),reference_image_id VARCHAR(64),version VARCHAR(30) NOT NULL,enabled TINYINT(1) NOT NULL DEFAULT 1,complete TINYINT(1) NOT NULL DEFAULT 0,config_json JSON,created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3));
CREATE TABLE IF NOT EXISTS template_parameters (id VARCHAR(64) PRIMARY KEY,template_id VARCHAR(64),strength VARCHAR(20) NOT NULL,model_version VARCHAR(80) NOT NULL,config_version VARCHAR(30) NOT NULL,parameters_json JSON NOT NULL,enabled TINYINT(1) NOT NULL DEFAULT 1,created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),UNIQUE KEY uk_template_strength_version(template_id,strength,config_version));
CREATE TABLE IF NOT EXISTS image_resources (id VARCHAR(64) PRIMARY KEY,owner_id VARCHAR(64) NOT NULL,resource_type VARCHAR(30) NOT NULL,original_name VARCHAR(255) NOT NULL,storage_path VARCHAR(500) NOT NULL,content_type VARCHAR(80) NOT NULL,size_bytes BIGINT NOT NULL,width INT NOT NULL,height INT NOT NULL,sha256 VARCHAR(64) NOT NULL,status VARCHAR(20) NOT NULL DEFAULT 'active',created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),KEY idx_images_owner(owner_id,created_at));
CREATE TABLE IF NOT EXISTS template_reference_history (id BIGINT PRIMARY KEY AUTO_INCREMENT,template_id VARCHAR(64) NOT NULL,old_image_id VARCHAR(64) NOT NULL,new_image_id VARCHAR(64) NOT NULL,changed_by VARCHAR(80) NOT NULL,created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),KEY idx_template_ref_history(template_id,created_at));
CREATE TABLE IF NOT EXISTS tasks (id VARCHAR(64) PRIMARY KEY,client_request_id VARCHAR(80),owner_id VARCHAR(64) NOT NULL,owner_name VARCHAR(80),mode VARCHAR(20) NOT NULL DEFAULT 'template',template_id VARCHAR(64),template_name VARCHAR(80),strength VARCHAR(20),status VARCHAR(20) NOT NULL,progress INT NOT NULL DEFAULT 0,content_image_id VARCHAR(64),style_image_id VARCHAR(64),result_image_id VARCHAR(64),selected_image_id VARCHAR(64),content_image VARCHAR(500),style_image VARCHAR(500),result_image VARCHAR(500),param_snapshot JSON,error_code VARCHAR(50),error_message VARCHAR(255),worker_id VARCHAR(80),lease_until DATETIME(3),heartbeat_at DATETIME(3),retry_of VARCHAR(64),attempt_count INT NOT NULL DEFAULT 0,favorite TINYINT(1) NOT NULL DEFAULT 0,deleted TINYINT(1) NOT NULL DEFAULT 0,created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),started_at DATETIME(3),finished_at DATETIME(3),UNIQUE KEY uk_tasks_owner_request(owner_id,client_request_id),KEY idx_tasks_owner_created(owner_id,created_at),KEY idx_tasks_claim(status,created_at));
CREATE TABLE IF NOT EXISTS works (id VARCHAR(64) PRIMARY KEY,task_id VARCHAR(64),owner_id VARCHAR(64) NOT NULL,title VARCHAR(100) NOT NULL,description VARCHAR(500) NOT NULL DEFAULT '',author VARCHAR(80) NOT NULL,template_id VARCHAR(64),template_name VARCHAR(80),strength VARCHAR(20),mode VARCHAR(20) NOT NULL DEFAULT 'template',review_status VARCHAR(20) NOT NULL DEFAULT 'pending',publication_status VARCHAR(20) NOT NULL DEFAULT 'pending',review_reason VARCHAR(255) NOT NULL DEFAULT '',result_image VARCHAR(500),result_image_id VARCHAR(64),view_count BIGINT NOT NULL DEFAULT 0,like_count BIGINT NOT NULL DEFAULT 0,created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),published_at DATETIME(3),reviewed_at DATETIME(3),KEY idx_works_public(review_status,publication_status,created_at),KEY idx_works_owner(owner_id,created_at));
CREATE TABLE IF NOT EXISTS work_reviews (id BIGINT PRIMARY KEY AUTO_INCREMENT,work_id VARCHAR(64) NOT NULL,admin_name VARCHAR(80) NOT NULL,decision VARCHAR(20) NOT NULL,reason VARCHAR(255) NOT NULL DEFAULT '',created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),KEY idx_reviews_work(work_id,created_at));
CREATE TABLE IF NOT EXISTS comments (id VARCHAR(64) PRIMARY KEY,work_id VARCHAR(64) NOT NULL,author_id VARCHAR(64) NOT NULL,author VARCHAR(80) NOT NULL,content VARCHAR(500) NOT NULL,status VARCHAR(20) NOT NULL DEFAULT 'visible',review_reason VARCHAR(255) NOT NULL DEFAULT '',reviewed_by VARCHAR(80),reviewed_at DATETIME(3),created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),deleted_at DATETIME(3),KEY idx_comments_work(work_id,status,created_at),KEY idx_comments_author(author_id,created_at));
CREATE TABLE IF NOT EXISTS image_edits (id VARCHAR(64) PRIMARY KEY,task_id VARCHAR(64) NOT NULL,owner_id VARCHAR(64) NOT NULL,source_image_id VARCHAR(64) NOT NULL,output_image_id VARCHAR(64) NOT NULL,edit_snapshot JSON NOT NULL,created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),deleted_at DATETIME(3),KEY idx_image_edits_task(task_id,created_at),KEY idx_image_edits_output(output_image_id));
CREATE TABLE IF NOT EXISTS work_likes (work_id VARCHAR(64) NOT NULL,user_id VARCHAR(64) NOT NULL,created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),PRIMARY KEY(work_id,user_id));
CREATE TABLE IF NOT EXISTS task_favorites (task_id VARCHAR(64) NOT NULL,user_id VARCHAR(64) NOT NULL,created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),PRIMARY KEY(task_id,user_id));
CREATE TABLE IF NOT EXISTS audit_logs (id BIGINT PRIMARY KEY AUTO_INCREMENT,operator VARCHAR(80) NOT NULL,action VARCHAR(50) NOT NULL,target_type VARCHAR(30) NOT NULL,target_id VARCHAR(64) NOT NULL,detail VARCHAR(500) NOT NULL DEFAULT '',created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),KEY idx_audit_created(created_at),KEY idx_audit_target(target_type,target_id));

-- Idempotent upgrade path from the v0.3 prototype schema.
ALTER TABLE templates ADD COLUMN IF NOT EXISTS description VARCHAR(500) NOT NULL DEFAULT '';
ALTER TABLE templates ADD COLUMN IF NOT EXISTS cover_url VARCHAR(500);
ALTER TABLE templates ADD COLUMN IF NOT EXISTS example_url VARCHAR(500);
ALTER TABLE templates ADD COLUMN IF NOT EXISTS reference_image_url VARCHAR(500);
ALTER TABLE templates ADD COLUMN IF NOT EXISTS reference_image_id VARCHAR(64);
ALTER TABLE templates ADD COLUMN IF NOT EXISTS complete TINYINT(1) NOT NULL DEFAULT 0;
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS client_request_id VARCHAR(80);
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS mode VARCHAR(20) NOT NULL DEFAULT 'template';
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS strength VARCHAR(20);
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS content_image_id VARCHAR(64);
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS style_image_id VARCHAR(64);
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS result_image_id VARCHAR(64);
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS selected_image_id VARCHAR(64);
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS lease_until DATETIME(3);
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS heartbeat_at DATETIME(3);
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS attempt_count INT NOT NULL DEFAULT 0;
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS favorite TINYINT(1) NOT NULL DEFAULT 0;
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS deleted TINYINT(1) NOT NULL DEFAULT 0;
ALTER TABLE works ADD COLUMN IF NOT EXISTS description VARCHAR(500) NOT NULL DEFAULT '';
ALTER TABLE works ADD COLUMN IF NOT EXISTS view_count BIGINT NOT NULL DEFAULT 0;
ALTER TABLE works ADD COLUMN IF NOT EXISTS like_count BIGINT NOT NULL DEFAULT 0;
ALTER TABLE works ADD COLUMN IF NOT EXISTS published_at DATETIME(3);
ALTER TABLE works ADD COLUMN IF NOT EXISTS deleted TINYINT(1) NOT NULL DEFAULT 0;
ALTER TABLE works ADD COLUMN IF NOT EXISTS deleted_at DATETIME(3);
ALTER TABLE works ADD COLUMN IF NOT EXISTS result_image_id VARCHAR(64);
ALTER TABLE comments ADD COLUMN IF NOT EXISTS review_reason VARCHAR(255) NOT NULL DEFAULT '';
ALTER TABLE comments ADD COLUMN IF NOT EXISTS reviewed_by VARCHAR(80);
ALTER TABLE comments ADD COLUMN IF NOT EXISTS reviewed_at DATETIME(3);
ALTER TABLE comments ADD COLUMN IF NOT EXISTS updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3);
ALTER TABLE comments ADD COLUMN IF NOT EXISTS deleted_at DATETIME(3);

UPDATE tasks SET selected_image_id=result_image_id WHERE selected_image_id IS NULL AND result_image_id IS NOT NULL;
UPDATE works w JOIN tasks t ON t.id=w.task_id SET w.result_image_id=t.result_image_id WHERE w.result_image_id IS NULL;
CREATE INDEX IF NOT EXISTS idx_tasks_status_created ON tasks(status,created_at);
CREATE INDEX IF NOT EXISTS idx_works_review_created ON works(review_status,created_at);
CREATE INDEX IF NOT EXISTS idx_reviews_work_created ON work_reviews(work_id,created_at);
