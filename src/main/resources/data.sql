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
