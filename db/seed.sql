USE createbox;

-- 六个演示项目，覆盖待立项、进行中、已结题、已获奖
INSERT IGNORE INTO project
    (id, name, track, team_name, status, start_date, midterm_date, finish_date, award_date, description)
VALUES
    (1, '智慧农业监测平台', '科技创新', '绿野先锋队', 'IN_PROGRESS', '2026-03-01', '2026-05-10', NULL, NULL,
     '面向校园试验田的环境监测与数据看板项目。'),
    (2, '校园共享工具柜', '创业计划', '便利小队', 'PENDING', NULL, NULL, NULL, NULL,
     '通过共享工具柜解决校园临时工具借用问题。'),
    (3, '智能垃圾分类助手', '学科竞赛', '清源团队', 'COMPLETED', '2025-03-15', '2025-06-01', '2025-11-20', NULL,
     '结合图像识别的校园垃圾分类辅助工具。'),
    (4, '文物数字化修复', '科技创新', '数字文保队', 'AWARDED', '2025-01-10', '2025-05-20', '2025-09-30', '2025-12-08',
     '面向地方文物的数字化采集与修复展示。'),
    (5, '低代码实验平台', '开源创新', 'CodeCraft', 'IN_PROGRESS', '2026-04-12', NULL, NULL, NULL,
     '为实验课程提供可配置的低代码流程工具。'),
    (6, '乡村教育调研', '社会调研', '星火队', 'COMPLETED', '2025-02-20', '2025-07-05', '2025-10-18', NULL,
     '围绕乡村教育资源使用情况的调研项目。');

-- 每个项目至少一名负责人，部分项目补充核心成员
INSERT IGNORE INTO project_member
    (project_id, name, student_no, college, role)
VALUES
    (1, '林晓雨', '2023001001', '计算机学院', 'LEADER'),
    (1, '周明', '2023001002', '计算机学院', 'CORE'),
    (2, '陈思远', '2023002001', '商学院', 'LEADER'),
    (3, '王佳宁', '2023003001', '人工智能学院', 'LEADER'),
    (3, '李响', '2023003002', '人工智能学院', 'MEMBER'),
    (4, '赵文博', '2023004001', '数字媒体学院', 'LEADER'),
    (5, '孙泽宇', '2023005001', '软件学院', 'LEADER'),
    (6, '许安然', '2023006001', '教育学院', 'LEADER');

-- 给部分项目补充成果标签，便于详情页展示
INSERT IGNORE INTO project_achievement
    (project_id, type)
VALUES
    (1, 'OPEN_SOURCE'),
    (3, 'SOFTWARE_COPYRIGHT'),
    (4, 'COMPETITION_AWARD'),
    (4, 'PATENT'),
    (6, 'PAPER');

