-- ========================================
-- 회원 (members)
-- ========================================
-- 1: 관리자
INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('admin@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'ADMIN', '010-0000-0000', '관리자', '서울시 중구', false);

-- 2: 공업사1
INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('shop1@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'REPAIR_SHOP', '010-1111-1111', '한국중장비정비', '경기도 이천시 중장비로 12', false);

-- 3: 공업사2
INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('shop2@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'REPAIR_SHOP', '010-1111-2222', '대림중장비서비스', '경기도 평택시 산업단지로 35', false);

-- 4: 부품사1
INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('supplier1@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'SUPPLIER', '010-2222-1111', 'HD파워텍', '경기도 화성시 남양읍 부품로 5', false);

-- 5: 부품사2
INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('supplier2@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'SUPPLIER', '010-2222-2222', '두산파츠코리아', '인천광역시 연수구 공단로 88', false);

-- 6: 장비기사
INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('driver1@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'DRIVER', '010-3333-1111', NULL, NULL, false);

-- ========================================
-- 고객 (customers) - 공업사1 소속
-- ========================================
INSERT IGNORE INTO customers (name, phone_number, driver_id, shop_id, created_at, updated_at)
VALUES ('홍길동', '010-4444-1111', 6, 2, NOW(), NOW());

INSERT IGNORE INTO customers (name, phone_number, driver_id, shop_id, created_at, updated_at)
VALUES ('김철수', '010-4444-2222', NULL, 2, NOW(), NOW());

INSERT IGNORE INTO customers (name, phone_number, driver_id, shop_id, created_at, updated_at)
VALUES ('이영희', '010-4444-3333', NULL, 2, NOW(), NOW());

-- 공업사2 소속
INSERT IGNORE INTO customers (name, phone_number, driver_id, shop_id, created_at, updated_at)
VALUES ('박민수', '010-4444-4444', NULL, 3, NOW(), NOW());

-- ========================================
-- 부품 (products) - 부품사1 (HD파워텍)
-- ========================================
INSERT IGNORE INTO products (supplier_id, name, description, price, image_url, created_at, updated_at)
VALUES (4, '브레이카 치즐', '유압 브레이커 끝단 소모품, 직경 68mm', 350000, 'https://res.cloudinary.com/dm87iokak/image/upload/v1773559834/chisel_ovlwcc.avif', NOW(), NOW());

INSERT IGNORE INTO products (supplier_id, name, description, price, image_url, created_at, updated_at)
VALUES (4, '회전링크', '굴삭기 상부 선회용 스윙 베어링', 1200000, 'https://res.cloudinary.com/dm87iokak/image/upload/v1773559835/rotation_aswrpr.png', NOW(), NOW());

INSERT IGNORE INTO products (supplier_id, name, description, price, image_url, created_at, updated_at)
VALUES (4, '유압 실린더 씰 키트', '붐 실린더용 씰 키트 (오링 포함)', 180000, 'https://res.cloudinary.com/dm87iokak/image/upload/v1773559835/seal_jwgzli.avif', NOW(), NOW());

-- 부품사2 (두산파츠코리아)
INSERT IGNORE INTO products (supplier_id, name, description, price, image_url, created_at, updated_at)
VALUES (5, '버킷 투스 세트', '굴삭기 버킷 이빨 6개 세트', 420000, 'https://res.cloudinary.com/dm87iokak/image/upload/v1773559835/tooth_igdvra.jpg', NOW(), NOW());

INSERT IGNORE INTO products (supplier_id, name, description, price, image_url, created_at, updated_at)
VALUES (5, '트랙 슈', '굴삭기 하부 트랙 패드 (개당)', 85000, 'https://res.cloudinary.com/dm87iokak/image/upload/v1773559835/trackshoe_lrvjpn.webp', NOW(), NOW());

-- ========================================
-- 재고 (inventories) - 공업사1 보유 재고
-- ========================================
INSERT IGNORE INTO inventories (shop_id, product_id, quantity, safety_quantity, created_at, updated_at)
VALUES (2, 1, 5, 2, NOW(), NOW());

INSERT IGNORE INTO inventories (shop_id, product_id, quantity, safety_quantity, created_at, updated_at)
VALUES (2, 2, 2, 1, NOW(), NOW());

INSERT IGNORE INTO inventories (shop_id, product_id, quantity, safety_quantity, created_at, updated_at)
VALUES (2, 4, 3, 1, NOW(), NOW());

-- ========================================
-- 주문 (purchase_orders) - 공업사1 → 부품사1
-- ========================================
INSERT IGNORE INTO purchase_orders (shop_id, supplier_id, total_amount, order_status, receiver_name, phone_number, address, created_at, updated_at)
VALUES (2, 4, 880000, 'APPROVED', '한국중장비정비 김사장', '010-1111-1111', '경기도 이천시 중장비로 12', NOW(), NOW());

-- 주문 항목
INSERT IGNORE INTO purchase_order_items (order_id, product_id, quantity, unit_price_snapshot, created_at, updated_at)
VALUES (1, 1, 2, 350000, NOW(), NOW());

INSERT IGNORE INTO purchase_order_items (order_id, product_id, quantity, unit_price_snapshot, created_at, updated_at)
VALUES (1, 3, 1, 180000, NOW(), NOW());

-- 공업사1 → 부품사2 (대기중 주문)
INSERT IGNORE INTO purchase_orders (shop_id, supplier_id, total_amount, order_status, receiver_name, phone_number, address, created_at, updated_at)
VALUES (2, 5, 340000, 'PENDING', '한국중장비정비 김사장', '010-1111-1111', '경기도 이천시 중장비로 12', NOW(), NOW());

INSERT IGNORE INTO purchase_order_items (order_id, product_id, quantity, unit_price_snapshot, created_at, updated_at)
VALUES (2, 5, 4, 85000, NOW(), NOW());

-- ========================================
-- 위치 정보 업데이트 (공업사, 기사)
-- ========================================
UPDATE members SET latitude = 37.2748, longitude = 127.4447 WHERE email = 'shop1@test.com';
UPDATE members SET latitude = 37.0588, longitude = 127.0636 WHERE email = 'shop2@test.com';
UPDATE members SET latitude = 37.2411, longitude = 127.1775 WHERE email = 'driver1@test.com';

-- 공업사3 추가 (수원 - 슬롯 다양성 테스트용)
INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('shop3@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'REPAIR_SHOP', '010-1111-3333', '수원중장비센터', '경기도 수원시 영통구 산업로 99', false);
UPDATE members SET latitude = 37.2636, longitude = 127.0286 WHERE email = 'shop3@test.com';

-- 서울 공업사 추가
INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('shop4@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'REPAIR_SHOP', '010-1111-4444', '강남중장비정비', '서울시 강남구 테헤란로 101', false);
UPDATE members SET latitude = 37.5172, longitude = 127.0473 WHERE email = 'shop4@test.com';

INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('shop5@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'REPAIR_SHOP', '010-1111-5555', '영등포중장비서비스', '서울시 영등포구 영등포로 55', false);
UPDATE members SET latitude = 37.5264, longitude = 126.8963 WHERE email = 'shop5@test.com';

INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('shop6@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'REPAIR_SHOP', '010-1111-6666', '노원중장비정비소', '서울시 노원구 노원로 200', false);
UPDATE members SET latitude = 37.6543, longitude = 127.0565 WHERE email = 'shop6@test.com';

-- 영동지방 공업사 추가
INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('shop7@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'REPAIR_SHOP', '010-1111-7777', '강릉중장비정비', '강원도 강릉시 경강로 2100', false);
UPDATE members SET latitude = 37.7519, longitude = 128.8760 WHERE email = 'shop7@test.com';

INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('shop8@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'REPAIR_SHOP', '010-1111-8888', '강릉산업장비서비스', '강원도 강릉시 하슬라로 140', false);
UPDATE members SET latitude = 37.7636, longitude = 128.9019 WHERE email = 'shop8@test.com';

INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('shop9@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'REPAIR_SHOP', '010-1111-9999', '동해중장비센터', '강원도 동해시 천곡로 77', false);
UPDATE members SET latitude = 37.5247, longitude = 129.1143 WHERE email = 'shop9@test.com';

INSERT IGNORE INTO members (email, password, role, phone_number, business_name, address, deleted)
VALUES ('shop10@test.com', '$2a$10$actpdaXrRI34xCA/h4Khpe/6A1C2ETpBQA13Boc4jr4bg0vn8zo.O', 'REPAIR_SHOP', '010-1112-1010', '속초중장비정비소', '강원도 속초시 중앙로 183', false);
UPDATE members SET latitude = 38.2070, longitude = 128.5918 WHERE email = 'shop10@test.com';

-- ========================================
-- 예약 (reservations) - 장비기사(6) → 공업사
-- ========================================
INSERT IGNORE INTO reservations (driver_id, shop_id, reservation_time, reservation_status, memo, created_at, updated_at)
VALUES (6, 2, '2026-02-20 10:00:00', 'PENDING', '브레이카 오일 누유 점검 요청', NOW(), NOW());

INSERT IGNORE INTO reservations (driver_id, shop_id, reservation_time, reservation_status, memo, created_at, updated_at)
VALUES (6, 3, '2026-02-21 14:00:00', 'APPROVED', '회전링크 이상 소음 점검', NOW(), NOW());

INSERT IGNORE INTO reservations (driver_id, shop_id, reservation_time, reservation_status, memo, created_at, updated_at)
VALUES (6, 2, '2026-02-19 09:00:00', 'COMPLETED', '버킷 투스 교체 완료', NOW(), NOW());

-- 슬롯 조회 테스트용 (오늘 날짜 - 10:00/14:00 불가, 11:00 CANCELED라 가능)
INSERT IGNORE INTO reservations (driver_id, shop_id, reservation_time, reservation_status, memo, created_at, updated_at)
VALUES (6, 2, '2026-03-19 10:00:00', 'PENDING', '엔진오일 점검 요청', NOW(), NOW());

INSERT IGNORE INTO reservations (driver_id, shop_id, reservation_time, reservation_status, memo, created_at, updated_at)
VALUES (6, 2, '2026-03-19 14:00:00', 'APPROVED', '유압 실린더 점검', NOW(), NOW());

INSERT IGNORE INTO reservations (driver_id, shop_id, reservation_time, reservation_status, memo, created_at, updated_at)
VALUES (6, 2, '2026-03-19 11:00:00', 'CANCELED', '취소된 예약 - 슬롯 재오픈 확인용', NOW(), NOW());

-- ========================================
-- 굴착기 브랜드 (excavator_brands)
-- ========================================
INSERT IGNORE INTO excavator_brands (name, name_en, alias, created_at, updated_at) VALUES
('현대건설기계', 'hyundai',  '현대,HD현대',  NOW(), NOW()),
('디벨론',       'develon',  '두산,디벨론',  NOW(), NOW()),
('볼보건설기계', 'volvo',    '볼보',         NOW(), NOW()),
('캐터필러',     'cat',      '캣,CAT',       NOW(), NOW()),
('코마츠',       'komatsu',  '코마츠,고마쓰',NOW(), NOW()),
('히타치',       'hitachi',  '히타치',       NOW(), NOW());

-- ========================================
-- 굴착기 기종 (excavator_models)
-- 브랜드별 CROSS JOIN: JSON은 한 번만 작성, 모델 목록은 UNION ALL로 확장
-- ========================================

-- [현대건설기계] engine_oil=500h, hydraulic_oil=4000h, hydraulic_filter 1차 500h 후 1,000h
INSERT IGNORE INTO excavator_models (brand_id, name, type, ton_weight, size_category, note, maintenance_rules, created_at, updated_at)
SELECT b.brand_id, v.name, v.type, v.ton, v.sz, v.note,
'[{"partCode":"engine_oil","partName":"엔진오일","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"HX 시리즈 표준"},{"partCode":"oil_filter","partName":"엔진오일 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":"엔진오일 교체 시 동시 교체"},{"partCode":"air_filter","partName":"에어 클리너","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":"매일 또는 50h","note":"분진 현장 단축"},{"partCode":"fuel_filter","partName":"연료 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"hydraulic_filter","partName":"유압오일 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":"1차 이후 1,000h 주기"},{"partCode":"hydraulic_oil","partName":"유압오일","intervalHours":4000,"breakerIntervalHours":1500,"inspectionCycle":"매일 (레벨 확인)","note":"브레이커 작업 시 1,000~2,000h로 단축"},{"partCode":"coolant","partName":"냉각수","intervalHours":4000,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"또는 2년 주기"},{"partCode":"swing_gear_oil","partName":"선회 기어오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"travel_gear_oil","partName":"주행 감속기 오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"grease","partName":"그리스 주입","intervalHours":null,"breakerIntervalHours":null,"inspectionCycle":"매일 (8~10h 작업 후)","note":"전체 주유점"},{"partCode":"bucket_tooth","partName":"버킷 투스","intervalHours":300,"breakerIntervalHours":null,"inspectionCycle":"매주 육안 확인","note":"토질에 따라 편차 큼"},{"partCode":"swing_bearing","partName":"선회 베어링","intervalHours":5000,"breakerIntervalHours":null,"inspectionCycle":"정기 점검","note":"소음 발생 시 즉시 점검"}]',
NOW(), NOW()
FROM excavator_brands b,
(SELECT 'HX17AZ'    name,'CRAWLER' type,1.7  ton,'SMALL'       sz,'미니, 영세 주택/조경 현장'    note
 UNION ALL SELECT 'HX35AZ',   'CRAWLER',3.5, 'SMALL',      '미니, 협소 구간'
 UNION ALL SELECT 'HX65A',    'CRAWLER',6.0, 'SMALL',      'MT형=산판용'
 UNION ALL SELECT 'HX85A',    'CRAWLER',8.5, 'SMALL',      ''
 UNION ALL SELECT 'HX140A CR','CRAWLER',14.0,'MEDIUM',     'CR=소선회'
 UNION ALL SELECT 'HX150A',   'CRAWLER',15.0,'MEDIUM',     '가장 많이 쓰이는 범용'
 UNION ALL SELECT 'HX220A',   'CRAWLER',22.0,'MEDIUM',     '도로/토목 현장 주력'
 UNION ALL SELECT 'HX235A CR','CRAWLER',23.5,'MEDIUM',     '소선회형'
 UNION ALL SELECT 'HX320A',   'CRAWLER',32.0,'LARGE',      ''
 UNION ALL SELECT 'HX400A',   'CRAWLER',40.0,'LARGE',      ''
 UNION ALL SELECT 'HX520A',   'CRAWLER',52.0,'LARGE',      '대규모 토목·광산'
 UNION ALL SELECT 'HX800A',   'CRAWLER',80.0,'EXTRA_LARGE',''
 UNION ALL SELECT 'HW65A',    'WHEEL',  6.0, 'SMALL',      '도로 자력주행 가능'
 UNION ALL SELECT 'HW155A',   'WHEEL',  15.0,'MEDIUM',     ''
 UNION ALL SELECT 'HW165A',   'WHEEL',  16.0,'MEDIUM',     ''
 UNION ALL SELECT 'HW210A',   'WHEEL',  21.0,'MEDIUM',     '도시 및 도로 작업 주력') v
WHERE b.name_en = 'hyundai';

-- [디벨론] engine_oil=500h (7세대 기준), hydraulic_filter 1차 250h 후 1,000h, hydraulic_oil=4000h
INSERT IGNORE INTO excavator_models (brand_id, name, type, ton_weight, size_category, note, maintenance_rules, created_at, updated_at)
SELECT b.brand_id, v.name, v.type, v.ton, v.sz, v.note,
'[{"partCode":"engine_oil","partName":"엔진오일","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"DX-7세대 기준 (구형 두산 시절 250h)"},{"partCode":"oil_filter","partName":"엔진오일 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":"엔진오일 교체 시 동시 교체"},{"partCode":"air_filter","partName":"에어 클리너","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":"매일 또는 50h","note":"분진 현장 단축"},{"partCode":"fuel_filter","partName":"연료 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"hydraulic_filter","partName":"유압오일 필터","intervalHours":250,"breakerIntervalHours":null,"inspectionCycle":null,"note":"1차 250h 교체, 이후 1,000h 주기"},{"partCode":"hydraulic_oil","partName":"유압오일","intervalHours":4000,"breakerIntervalHours":1500,"inspectionCycle":"매일 (레벨 확인)","note":"브레이커 작업 시 1,000~2,000h로 단축"},{"partCode":"coolant","partName":"냉각수","intervalHours":4000,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"또는 2년 주기"},{"partCode":"swing_gear_oil","partName":"선회 기어오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"travel_gear_oil","partName":"주행 감속기 오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"grease","partName":"그리스 주입","intervalHours":null,"breakerIntervalHours":null,"inspectionCycle":"매일 (8~10h 작업 후)","note":"전체 주유점"},{"partCode":"bucket_tooth","partName":"버킷 투스","intervalHours":300,"breakerIntervalHours":null,"inspectionCycle":"매주 육안 확인","note":"토질에 따라 편차 큼"},{"partCode":"swing_bearing","partName":"선회 베어링","intervalHours":5000,"breakerIntervalHours":null,"inspectionCycle":"정기 점검","note":"소음 발생 시 즉시 점검"}]',
NOW(), NOW()
FROM excavator_brands b,
(SELECT 'DX17Z-7' name, 'CRAWLER' type, 1.7 ton, 'SMALL' sz, '미니' note
 UNION ALL SELECT 'DX35Z-7',   'CRAWLER',3.5, 'SMALL', '미니'
 UNION ALL SELECT 'DX63-7',    'CRAWLER',6.0, 'SMALL', 'MT형(DX65MT-7)=산판용'
 UNION ALL SELECT 'DX85R-7',   'CRAWLER',8.5, 'SMALL', 'R=소선회'
 UNION ALL SELECT 'DX140LC-7', 'CRAWLER',14.0,'MEDIUM',''
 UNION ALL SELECT 'DX160LC-7', 'CRAWLER',16.0,'MEDIUM',''
 UNION ALL SELECT 'DX225LC-7', 'CRAWLER',22.0,'MEDIUM','현장 주력 기종'
 UNION ALL SELECT 'DX235LCR-7','CRAWLER',23.5,'MEDIUM','소선회형'
 UNION ALL SELECT 'DX300LC-7', 'CRAWLER',30.0,'LARGE', ''
 UNION ALL SELECT 'DX320LC-7', 'CRAWLER',32.0,'LARGE', ''
 UNION ALL SELECT 'DX380LC-7', 'CRAWLER',38.0,'LARGE', ''
 UNION ALL SELECT 'DX480LC-7', 'CRAWLER',48.0,'LARGE', ''
 UNION ALL SELECT 'DX100W-7',  'WHEEL',  10.0,'MEDIUM','도로 주행 가능'
 UNION ALL SELECT 'DX140W-7',  'WHEEL',  14.0,'MEDIUM',''
 UNION ALL SELECT 'DX170W-7',  'WHEEL',  17.0,'MEDIUM',''
 UNION ALL SELECT 'DX210W-7',  'WHEEL',  21.0,'MEDIUM','도시 작업 주력') v
WHERE b.name_en = 'develon';

-- [볼보건설기계] engine_oil=1,000h (EC E/F세대 공식 롱드레인), hydraulic_oil=4,000h
INSERT IGNORE INTO excavator_models (brand_id, name, type, ton_weight, size_category, note, maintenance_rules, created_at, updated_at)
SELECT b.brand_id, v.name, v.type, v.ton, v.sz, v.note,
'[{"partCode":"engine_oil","partName":"엔진오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"EC E/F세대 공식 1,000h (롱드레인 오일 + 오일 모니터링 시스템)"},{"partCode":"oil_filter","partName":"엔진오일 필터","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":"엔진오일 교체 시 동시 교체"},{"partCode":"air_filter","partName":"에어 클리너","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":"매일 또는 50h","note":"분진 현장 단축"},{"partCode":"fuel_filter","partName":"연료 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"hydraulic_filter","partName":"유압오일 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":"1차 이후 1,000h 주기"},{"partCode":"hydraulic_oil","partName":"유압오일","intervalHours":4000,"breakerIntervalHours":1500,"inspectionCycle":"매일 (레벨 확인)","note":"브레이커 작업 시 1,000~2,000h로 단축"},{"partCode":"coolant","partName":"냉각수","intervalHours":4000,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"또는 2년 주기"},{"partCode":"swing_gear_oil","partName":"선회 기어오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"travel_gear_oil","partName":"주행 감속기 오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"grease","partName":"그리스 주입","intervalHours":null,"breakerIntervalHours":null,"inspectionCycle":"매일 (8~10h 작업 후)","note":"전체 주유점"},{"partCode":"bucket_tooth","partName":"버킷 투스","intervalHours":300,"breakerIntervalHours":null,"inspectionCycle":"매주 육안 확인","note":"토질에 따라 편차 큼"},{"partCode":"swing_bearing","partName":"선회 베어링","intervalHours":5000,"breakerIntervalHours":null,"inspectionCycle":"정기 점검","note":"소음 발생 시 즉시 점검"}]',
NOW(), NOW()
FROM excavator_brands b,
(SELECT 'EC15E' name, 'CRAWLER' type, 1.5 ton, 'SMALL' sz, '미니' note
 UNION ALL SELECT 'EC25D', 'CRAWLER',2.5, 'SMALL', ''
 UNION ALL SELECT 'EC55D', 'CRAWLER',5.5, 'SMALL', ''
 UNION ALL SELECT 'EC80D', 'CRAWLER',8.0, 'SMALL', ''
 UNION ALL SELECT 'EC140D','CRAWLER',14.0,'MEDIUM',''
 UNION ALL SELECT 'EC160D','CRAWLER',16.0,'MEDIUM',''
 UNION ALL SELECT 'EC200D','CRAWLER',20.0,'MEDIUM',''
 UNION ALL SELECT 'EC210D','CRAWLER',21.0,'MEDIUM','현장 주력'
 UNION ALL SELECT 'EC220D','CRAWLER',22.0,'MEDIUM',''
 UNION ALL SELECT 'EC250D','CRAWLER',25.0,'MEDIUM',''
 UNION ALL SELECT 'EC300D','CRAWLER',30.0,'LARGE', ''
 UNION ALL SELECT 'EC350D','CRAWLER',35.0,'LARGE', ''
 UNION ALL SELECT 'EC380D','CRAWLER',38.0,'LARGE', ''
 UNION ALL SELECT 'EC480D','CRAWLER',48.0,'LARGE', ''
 UNION ALL SELECT 'EW60D', 'WHEEL',  6.0, 'SMALL', ''
 UNION ALL SELECT 'EW140D','WHEEL',  14.0,'MEDIUM',''
 UNION ALL SELECT 'EW160D','WHEEL',  16.0,'MEDIUM',''
 UNION ALL SELECT 'EW210D','WHEEL',  21.0,'MEDIUM','도로·도심 주력') v
WHERE b.name_en = 'volvo';

-- [캐터필러] engine_oil=250h (현장 지배적인 구형 D/E세대 기준), hydraulic_oil=2,000h
INSERT IGNORE INTO excavator_models (brand_id, name, type, ton_weight, size_category, note, maintenance_rules, created_at, updated_at)
SELECT b.brand_id, v.name, v.type, v.ton, v.sz, v.note,
'[{"partCode":"engine_oil","partName":"엔진오일","intervalHours":250,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"구형 D/E세대 현장 지배적 (신형 차세대 500h)"},{"partCode":"oil_filter","partName":"엔진오일 필터","intervalHours":250,"breakerIntervalHours":null,"inspectionCycle":null,"note":"엔진오일 교체 시 동시 교체"},{"partCode":"air_filter","partName":"에어 클리너","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":"매일 또는 50h","note":"분진 현장 단축"},{"partCode":"fuel_filter","partName":"연료 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"hydraulic_filter","partName":"유압오일 필터","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":"케이스드레인·파일럿 필터 포함 1,000h 주기"},{"partCode":"hydraulic_oil","partName":"유압오일","intervalHours":2000,"breakerIntervalHours":1000,"inspectionCycle":"매일 (레벨 확인)","note":"CAT 320D 매뉴얼 기준 2,000h; 브레이커 작업 시 1,000h"},{"partCode":"coolant","partName":"냉각수","intervalHours":4000,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"또는 2년 주기"},{"partCode":"swing_gear_oil","partName":"선회 기어오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"travel_gear_oil","partName":"주행 감속기 오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"grease","partName":"그리스 주입","intervalHours":null,"breakerIntervalHours":null,"inspectionCycle":"매일 (8~10h 작업 후)","note":"전체 주유점"},{"partCode":"bucket_tooth","partName":"버킷 투스","intervalHours":300,"breakerIntervalHours":null,"inspectionCycle":"매주 육안 확인","note":"토질에 따라 편차 큼"},{"partCode":"swing_bearing","partName":"선회 베어링","intervalHours":5000,"breakerIntervalHours":null,"inspectionCycle":"정기 점검","note":"소음 발생 시 즉시 점검"}]',
NOW(), NOW()
FROM excavator_brands b,
(SELECT '301.7' name, 'CRAWLER' type, 1.7 ton, 'SMALL' sz, '미니' note
 UNION ALL SELECT '302.7','CRAWLER',2.7, 'SMALL',      '미니'
 UNION ALL SELECT '305',  'CRAWLER',5.0, 'SMALL',      ''
 UNION ALL SELECT '308',  'CRAWLER',8.0, 'SMALL',      ''
 UNION ALL SELECT '313',  'CRAWLER',13.0,'MEDIUM',     ''
 UNION ALL SELECT '315',  'CRAWLER',15.0,'MEDIUM',     ''
 UNION ALL SELECT '320',  'CRAWLER',20.0,'MEDIUM',     '세계 베스트셀러 기종'
 UNION ALL SELECT '323',  'CRAWLER',23.0,'MEDIUM',     ''
 UNION ALL SELECT '330',  'CRAWLER',30.0,'LARGE',      ''
 UNION ALL SELECT '340',  'CRAWLER',40.0,'LARGE',      ''
 UNION ALL SELECT '352',  'CRAWLER',52.0,'LARGE',      ''
 UNION ALL SELECT '395',  'CRAWLER',95.0,'EXTRA_LARGE','광산용') v
WHERE b.name_en = 'cat';

-- [코마츠] engine_oil=500h, hydraulic_oil=5,000h (Super UNIST 전용유 기준)
INSERT IGNORE INTO excavator_models (brand_id, name, type, ton_weight, size_category, note, maintenance_rules, created_at, updated_at)
SELECT b.brand_id, v.name, v.type, v.ton, v.sz, v.note,
'[{"partCode":"engine_oil","partName":"엔진오일","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"PC200-8/PC210-10 매뉴얼 기준"},{"partCode":"oil_filter","partName":"엔진오일 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":"엔진오일 교체 시 동시 교체"},{"partCode":"air_filter","partName":"에어 클리너","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":"매일 또는 50h","note":"분진 현장 단축"},{"partCode":"fuel_filter","partName":"연료 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"hydraulic_filter","partName":"유압오일 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":"1차 500h 교체, 이후 1,000h 주기"},{"partCode":"hydraulic_oil","partName":"유압오일","intervalHours":5000,"breakerIntervalHours":1500,"inspectionCycle":"매일 (레벨 확인)","note":"Super UNIST 전용유 기준; 범용유 사용 시 2,000~3,000h. 브레이커 작업 시 단축"},{"partCode":"coolant","partName":"냉각수","intervalHours":4000,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"또는 2년 주기"},{"partCode":"swing_gear_oil","partName":"선회 기어오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"travel_gear_oil","partName":"주행 감속기 오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"grease","partName":"그리스 주입","intervalHours":null,"breakerIntervalHours":null,"inspectionCycle":"매일 (8~10h 작업 후)","note":"전체 주유점"},{"partCode":"bucket_tooth","partName":"버킷 투스","intervalHours":300,"breakerIntervalHours":null,"inspectionCycle":"매주 육안 확인","note":"토질에 따라 편차 큼"},{"partCode":"swing_bearing","partName":"선회 베어링","intervalHours":5000,"breakerIntervalHours":null,"inspectionCycle":"정기 점검","note":"소음 발생 시 즉시 점검"}]',
NOW(), NOW()
FROM excavator_brands b,
(SELECT 'PC18MR' name, 'CRAWLER' type, 1.8 ton, 'SMALL' sz, '미니' note
 UNION ALL SELECT 'PC30MR','CRAWLER',3.0, 'SMALL', ''
 UNION ALL SELECT 'PC50MR','CRAWLER',5.0, 'SMALL', ''
 UNION ALL SELECT 'PC78MR','CRAWLER',8.0, 'SMALL', ''
 UNION ALL SELECT 'PC130', 'CRAWLER',13.0,'MEDIUM','일제 국내 베스트셀러'
 UNION ALL SELECT 'PC160', 'CRAWLER',16.0,'MEDIUM',''
 UNION ALL SELECT 'PC200', 'CRAWLER',20.0,'MEDIUM','일제 국내 베스트셀러'
 UNION ALL SELECT 'PC210', 'CRAWLER',21.0,'MEDIUM',''
 UNION ALL SELECT 'PC220', 'CRAWLER',22.0,'MEDIUM',''
 UNION ALL SELECT 'PC240', 'CRAWLER',24.0,'MEDIUM',''
 UNION ALL SELECT 'PC300', 'CRAWLER',30.0,'LARGE', ''
 UNION ALL SELECT 'PC350', 'CRAWLER',35.0,'LARGE', ''
 UNION ALL SELECT 'PC400', 'CRAWLER',40.0,'LARGE', ''
 UNION ALL SELECT 'PC490', 'CRAWLER',49.0,'LARGE', '') v
WHERE b.name_en = 'komatsu';

-- [히타치] engine_oil=500h (ZX 시리즈 일반 사양), hydraulic_oil=4,000h
INSERT IGNORE INTO excavator_models (brand_id, name, type, ton_weight, size_category, note, maintenance_rules, created_at, updated_at)
SELECT b.brand_id, v.name, v.type, v.ton, v.sz, v.note,
'[{"partCode":"engine_oil","partName":"엔진오일","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"ZX 시리즈 일반 사양 기준"},{"partCode":"oil_filter","partName":"엔진오일 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":"엔진오일 교체 시 동시 교체"},{"partCode":"air_filter","partName":"에어 클리너","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":"매일 또는 50h","note":"분진 현장 단축"},{"partCode":"fuel_filter","partName":"연료 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"hydraulic_filter","partName":"유압오일 필터","intervalHours":500,"breakerIntervalHours":null,"inspectionCycle":null,"note":"1차 이후 1,000h 주기"},{"partCode":"hydraulic_oil","partName":"유압오일","intervalHours":4000,"breakerIntervalHours":1500,"inspectionCycle":"매일 (레벨 확인)","note":"브레이커 작업 시 1,000~2,000h로 단축"},{"partCode":"coolant","partName":"냉각수","intervalHours":4000,"breakerIntervalHours":null,"inspectionCycle":"매일 (레벨 확인)","note":"또는 2년 주기"},{"partCode":"swing_gear_oil","partName":"선회 기어오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"travel_gear_oil","partName":"주행 감속기 오일","intervalHours":1000,"breakerIntervalHours":null,"inspectionCycle":null,"note":""},{"partCode":"grease","partName":"그리스 주입","intervalHours":null,"breakerIntervalHours":null,"inspectionCycle":"매일 (8~10h 작업 후)","note":"전체 주유점"},{"partCode":"bucket_tooth","partName":"버킷 투스","intervalHours":300,"breakerIntervalHours":null,"inspectionCycle":"매주 육안 확인","note":"토질에 따라 편차 큼"},{"partCode":"swing_bearing","partName":"선회 베어링","intervalHours":5000,"breakerIntervalHours":null,"inspectionCycle":"정기 점검","note":"소음 발생 시 즉시 점검"}]',
NOW(), NOW()
FROM excavator_brands b,
(SELECT 'ZX17U' name, 'CRAWLER' type, 1.7 ton, 'SMALL' sz, '미니' note
 UNION ALL SELECT 'ZX35U',  'CRAWLER',3.5, 'SMALL', '미니'
 UNION ALL SELECT 'ZX60',   'CRAWLER',6.0, 'SMALL', ''
 UNION ALL SELECT 'ZX85USB','CRAWLER',8.5, 'SMALL', ''
 UNION ALL SELECT 'ZX130',  'CRAWLER',13.0,'MEDIUM',''
 UNION ALL SELECT 'ZX160',  'CRAWLER',16.0,'MEDIUM',''
 UNION ALL SELECT 'ZX200',  'CRAWLER',20.0,'MEDIUM',''
 UNION ALL SELECT 'ZX210',  'CRAWLER',21.0,'MEDIUM',''
 UNION ALL SELECT 'ZX225',  'CRAWLER',22.5,'MEDIUM',''
 UNION ALL SELECT 'ZX240',  'CRAWLER',24.0,'MEDIUM',''
 UNION ALL SELECT 'ZX300',  'CRAWLER',30.0,'LARGE', ''
 UNION ALL SELECT 'ZX350',  'CRAWLER',35.0,'LARGE', ''
 UNION ALL SELECT 'ZX490',  'CRAWLER',49.0,'LARGE', '') v
WHERE b.name_en = 'hitachi';
