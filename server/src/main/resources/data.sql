MERGE INTO works KEY(id) VALUES ('demo-work-1','雨后的旧街','林间风','经典油画','pending','pending','',NULL,CURRENT_TIMESTAMP,NULL);
MERGE INTO works KEY(id) VALUES ('demo-work-2','山色有无中','一页山水','东方水墨','approved','published','',NULL,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP);
MERGE INTO tasks KEY(id) VALUES ('demo-task-1','林间风','经典油画','success',100,NULL,CURRENT_TIMESTAMP);
MERGE INTO tasks KEY(id) VALUES ('demo-task-2','测试用户','柔和水彩','failed',72,'推理服务响应超时',CURRENT_TIMESTAMP);
MERGE INTO comments KEY(id) VALUES ('demo-comment-1','demo-work-2','白桃汽水','留白处理得很好。','visible',CURRENT_TIMESTAMP);
