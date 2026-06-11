INSERT INTO supplier (id, name, contact_person, phone, email, address, qualification_number, is_qualified, is_deleted, created_at, updated_at)
VALUES (1, '国药集团化学试剂有限公司', '张经理', '021-56789012', 'sales@sinopharm.com', '上海市黄浦区南京东路100号', 'SUP-2024-001', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO supplier (id, name, contact_person, phone, email, address, qualification_number, is_qualified, is_deleted, created_at, updated_at)
VALUES (2, '西格玛奥德里奇(上海)贸易有限公司', '李经理', '021-67890123', 'sales@sigmaaldrich.com', '上海市浦东新区张江高科技园区', 'SUP-2024-002', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO material (id, name, cas_number, molecular_formula, category, hazard_level, unit, specification, is_deleted, created_at, updated_at)
VALUES (1, '盐酸', '7647-01-0', 'HCl', 'HAZARDOUS_CHEMICAL', 'HIGH', '瓶', '500mL AR级', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO material (id, name, cas_number, molecular_formula, category, hazard_level, unit, specification, is_deleted, created_at, updated_at)
VALUES (2, '无水乙醇', '64-17-5', 'C2H5OH', 'REAGENT', 'LOW', '瓶', '500mL AR级', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO material (id, name, cas_number, molecular_formula, category, hazard_level, unit, specification, is_deleted, created_at, updated_at)
VALUES (3, '高锰酸钾', '7722-64-7', 'KMnO4', 'HAZARDOUS_CHEMICAL', 'MEDIUM', '瓶', '500g AR级', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO incompatibility_rule (id, material_category_a, material_category_b, rule_type, description, severity, reference, is_deleted, created_at, updated_at)
VALUES (1, 'OXIDIZER', 'FLAMMABLE', 'MIX_PROHIBITED', '氧化剂与易燃物禁止混存，接触可能引起自燃或爆炸', 'CRITICAL', 'GB 15603-2022 危险化学品仓库储存通则', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO incompatibility_rule (id, material_category_a, material_category_b, rule_type, description, severity, reference, is_deleted, created_at, updated_at)
VALUES (2, 'ACID', 'BASE', 'SEPARATE_STORAGE', '酸与碱必须分仓储存，避免接触发生剧烈中和反应', 'WARNING', 'GB 15603-2022 危险化学品仓库储存通则', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO storage_limit_rule (id, hazard_level, temp_zone, max_quantity, unit, location_type, description, is_deleted, created_at, updated_at)
VALUES (1, 'HIGH', 'ROOM_TEMP', 50, '瓶', 'CABINET', '高危化学品常温存储上限50瓶', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO storage_limit_rule (id, hazard_level, temp_zone, max_quantity, unit, location_type, description, is_deleted, created_at, updated_at)
VALUES (2, 'EXTREMELY_HAZARDOUS', 'COOL', 10, '瓶', 'SAFE_CABINET', '剧毒化学品冷藏存储上限10瓶', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO storage_location (id, name, code, temp_zone, capacity, current_usage, is_deleted, created_at, updated_at)
VALUES (1, 'A区化学品柜', 'LOC-A001', 'ROOM_TEMP', 100.00, 0.00, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO storage_location (id, name, code, temp_zone, capacity, current_usage, is_deleted, created_at, updated_at)
VALUES (2, 'B区冷藏柜', 'LOC-B001', 'COOL', 50.00, 0.00, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
