-- Idempotent StyleLab management-console demo data. All business identifiers use the demo- prefix.
INSERT IGNORE INTO users(id,openid,nickname,avatar_url,status,created_at,updated_at) VALUES
('demo-user-1','demo-openid-1','林墨','','active',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 8 DAY),CURRENT_TIMESTAMP),
('demo-user-2','demo-openid-2','小满','','active',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 6 DAY),CURRENT_TIMESTAMP),
('demo-user-3','demo-openid-3','白露','','active',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 3 DAY),CURRENT_TIMESTAMP),
('demo-user-4','demo-openid-4','远山','','active',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP);

INSERT IGNORE INTO tasks(id,client_request_id,owner_id,owner_name,mode,template_id,template_name,strength,status,progress,content_image_id,result_image_id,selected_image_id,param_snapshot,error_code,error_message,worker_id,heartbeat_at,lease_until,attempt_count,created_at,started_at,finished_at) VALUES
('demo-task-01','demo-request-01','demo-user-1','林墨','template','oil','经典油画','medium','success',100,'demo-img-content','demo-img-original','demo-img-edited','{"modelVersion":"styleid-demo-0.1","strength":"medium"}',NULL,NULL,'demo-worker',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 7 DAY),NULL,1,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 7 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 7 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 7 DAY)),
('demo-task-02','demo-request-02','demo-user-2','小满','template','ink','东方水墨','strong','success',100,'demo-img-content','demo-img-original','demo-img-original','{"modelVersion":"styleid-demo-0.1","strength":"strong"}',NULL,NULL,'demo-worker',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 6 DAY),NULL,1,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 6 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 6 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 6 DAY)),
('demo-task-03','demo-request-03','demo-user-2','小满','template','anime','清新动漫','medium','failed',100,'demo-img-content',NULL,NULL,'{"modelVersion":"styleid-demo-0.1"}','GPU_OOM','显存不足，请降低输出尺寸','demo-worker',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 5 DAY),NULL,2,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 5 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 5 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 5 DAY)),
('demo-task-04','demo-request-04','demo-user-3','白露','template','watercolor','柔和水彩','weak','success',100,'demo-img-content','demo-img-original','demo-img-original','{"modelVersion":"styleid-demo-0.1"}',NULL,NULL,'demo-worker',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 4 DAY),NULL,1,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 4 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 4 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 4 DAY)),
('demo-task-05','demo-request-05','demo-user-3','白露','template','oil','经典油画','strong','failed',100,'demo-img-content',NULL,NULL,'{"modelVersion":"styleid-demo-0.1"}','INFERENCE_TIMEOUT','推理超过最大等待时间','demo-worker',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 3 DAY),NULL,1,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 3 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 3 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 3 DAY)),
('demo-task-06','demo-request-06','demo-user-4','远山','template','ink','东方水墨','medium','processing',62,'demo-img-content',NULL,NULL,'{"modelVersion":"styleid-demo-0.1"}',NULL,NULL,'demo-worker',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 45 MINUTE),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 20 MINUTE),1,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 2 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 2 DAY),NULL),
('demo-task-07','demo-request-07','demo-user-1','林墨','template','anime','清新动漫','weak','waiting',0,'demo-img-content',NULL,NULL,'{"modelVersion":"styleid-demo-0.1"}',NULL,NULL,NULL,NULL,NULL,0,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY),NULL,NULL),
('demo-task-08','demo-request-08','demo-user-4','远山','template','oil','经典油画','medium','waiting',0,'demo-img-content',NULL,NULL,'{"modelVersion":"styleid-demo-0.1"}',NULL,NULL,NULL,NULL,NULL,0,CURRENT_TIMESTAMP,NULL,NULL),
('demo-task-09','demo-request-09','demo-user-1','林墨','template','watercolor','柔和水彩','medium','success',100,'demo-img-content','demo-img-original','demo-img-original','{"modelVersion":"styleid-demo-0.1"}',NULL,NULL,'demo-worker',CURRENT_TIMESTAMP,NULL,1,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY)),
('demo-task-missing','demo-request-missing','demo-user-4','远山','template','oil','经典油画','medium','success',100,'demo-img-content',NULL,NULL,'{"modelVersion":"styleid-demo-0.1"}',NULL,NULL,'demo-worker',CURRENT_TIMESTAMP,NULL,1,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP);

INSERT IGNORE INTO image_edits(id,task_id,owner_id,source_image_id,output_image_id,edit_snapshot,created_at) VALUES
('demo-edit-01','demo-task-01','demo-user-1','demo-img-original','demo-img-edited','{"cropRatio":"1:1","rotation":90,"scale":1.2,"outputWidth":640,"outputHeight":480}',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 7 DAY));

INSERT IGNORE INTO works(id,task_id,owner_id,title,description,author,template_id,template_name,strength,mode,review_status,publication_status,review_reason,result_image_id,view_count,like_count,created_at,published_at,reviewed_at) VALUES
('demo-work-01','demo-task-01','demo-user-1','雨后的旧街','雨停以后，街灯和积水都变成了油画笔触。欢迎大家看看这次构图。','林墨','oil','经典油画','medium','template','pending','pending','','demo-img-edited',128,18,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 2 HOUR),NULL,NULL),
('demo-work-02','demo-task-02','demo-user-2','山水留白','尝试把城市天际线转成水墨留白效果。','小满','ink','东方水墨','strong','template','pending','pending','','demo-img-original',76,11,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 70 MINUTE),NULL,NULL),
('demo-work-03','demo-task-04','demo-user-3','春日水彩','柔和水彩版本，颜色比原图更轻。','白露','watercolor','柔和水彩','weak','template','approved','published','','demo-img-original',322,46,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 4 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 4 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 4 DAY)),
('demo-work-04','demo-task-09','demo-user-1','动漫街角','清晰轮廓与明快颜色的测试作品。','林墨','anime','清新动漫','weak','template','approved','published','','demo-img-original',211,35,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY)),
('demo-work-05','demo-task-02','demo-user-2','重复投稿测试','用于展示驳回状态和原因。','小满','ink','东方水墨','medium','template','rejected','rejected','与已有作品内容重复','demo-img-original',12,0,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 3 DAY),NULL,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 3 DAY)),
('demo-work-06','demo-task-04','demo-user-3','暂时下架作品','用于测试下架、恢复和审核历史。','白露','watercolor','柔和水彩','medium','template','offline','offline','收到用户反馈，暂时下架复核','demo-img-original',420,52,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 5 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 5 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY)),
('demo-work-07','demo-task-missing','demo-user-4','缺图异常作品','故意缺少投稿图片，用来触发完整性播报。','远山','oil','经典油画','medium','template','pending','pending','',NULL,0,0,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 40 MINUTE),NULL,NULL);

INSERT IGNORE INTO comments(id,work_id,author_id,author,content,status,review_reason,reviewed_by,reviewed_at,created_at,updated_at,deleted_at) VALUES
('demo-comment-01','demo-work-01','demo-user-2','小满','积水里的倒影很有感觉 🎨✨','visible','',NULL,NULL,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 100 MINUTE),CURRENT_TIMESTAMP,NULL),
('demo-comment-02','demo-work-01','demo-user-3','白露','构图很舒服，油画笔触也没有盖住主体。','visible','',NULL,NULL,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 90 MINUTE),CURRENT_TIMESTAMP,NULL),
('demo-comment-03','demo-work-01','demo-user-4','远山','这条评论用于测试隐藏后的审核上下文。','hidden','偏离作品讨论主题','admin',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 30 MINUTE),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 80 MINUTE),CURRENT_TIMESTAMP,NULL),
('demo-comment-04','demo-work-01','demo-user-2','小满','已删除内容仍应对管理员可见。','deleted','用户发布不当内容','admin',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 20 MINUTE),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 70 MINUTE),CURRENT_TIMESTAMP,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 20 MINUTE)),
('demo-comment-05','demo-work-02','demo-user-1','林墨','水墨留白很适合这个场景 👍','visible','',NULL,NULL,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 60 MINUTE),CURRENT_TIMESTAMP,NULL),
('demo-comment-06','demo-work-02','demo-user-3','白露','远处层次可以再淡一点。','visible','',NULL,NULL,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 50 MINUTE),CURRENT_TIMESTAMP,NULL),
('demo-comment-07','demo-work-03','demo-user-1','林墨','颜色很轻盈 🌸','visible','',NULL,NULL,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 3 DAY),CURRENT_TIMESTAMP,NULL),
('demo-comment-08','demo-work-03','demo-user-4','远山','喜欢这个透明叠色。','visible','',NULL,NULL,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 2 DAY),CURRENT_TIMESTAMP,NULL),
('demo-comment-09','demo-work-04','demo-user-2','小满','轮廓非常清楚 😍','visible','',NULL,NULL,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 20 HOUR),CURRENT_TIMESTAMP,NULL),
('demo-comment-10','demo-work-04','demo-user-3','白露','适合做头像。','visible','',NULL,NULL,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 18 HOUR),CURRENT_TIMESTAMP,NULL),
('demo-comment-11','demo-work-06','demo-user-1','林墨','下架前的历史评论。','visible','',NULL,NULL,DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 3 DAY),CURRENT_TIMESTAMP,NULL),
('demo-comment-12','demo-work-06','demo-user-2','小满','希望复核后恢复。','hidden','下架期间暂不展示','admin',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY),DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 2 DAY),CURRENT_TIMESTAMP,NULL),
('demo-comment-13','demo-work-03','demo-user-2','小满','👏👏👏','visible','',NULL,NULL,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,NULL),
('demo-comment-14','demo-work-04','demo-user-4','远山','不错的演示作品','visible','',NULL,NULL,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,NULL),
('demo-comment-15','demo-work-01','demo-user-1','林墨','谢谢大家的建议。','visible','',NULL,NULL,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,NULL),
('demo-comment-16','demo-work-02','demo-user-4','远山','期待审核通过。','visible','',NULL,NULL,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,NULL);

INSERT IGNORE INTO work_reviews(id,work_id,admin_name,decision,reason,created_at) VALUES
(900001,'demo-work-03','admin','approved','图片和说明符合社区规范',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 4 DAY)),
(900002,'demo-work-04','admin','approved','审核通过',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY)),
(900003,'demo-work-05','admin','rejected','与已有作品内容重复',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 3 DAY)),
(900004,'demo-work-06','admin','approved','首次审核通过',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 5 DAY)),
(900005,'demo-work-06','admin','offline','收到用户反馈，暂时下架复核',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY)),
(900006,'demo-work-01','demo-reviewer','rejected','演示历史：补充说明后可重新提交',DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 1 DAY));

INSERT INTO audit_logs(operator,action,target_type,target_id,detail,created_at)
SELECT 'admin','DEMO_SEED','system','demo-seed','初始化管理后台演示数据',CURRENT_TIMESTAMP
WHERE NOT EXISTS(SELECT 1 FROM audit_logs WHERE target_id='demo-seed' AND action='DEMO_SEED');
