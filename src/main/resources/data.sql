-- ========================================
-- 회원 (members)
-- ========================================
-- 1: 관리자
INSERT INTO members (email, password, role, phone_number, business_name, business_number, address)
VALUES ('admin@test.com', '1234', 'ADMIN', '010-0000-0000', '관리자', '000-00-00000', '서울시 중구');

-- 2: 공업사1
INSERT INTO members (email, password, role, phone_number, business_name, business_number, address)
VALUES ('shop1@test.com', '1234', 'REPAIR_SHOP', '010-1111-1111', '강남카센터', '111-11-11111', '서울시 강남구 테헤란로 1');

-- 3: 공업사2
INSERT INTO members (email, password, role, phone_number, business_name, business_number, address)
VALUES ('shop2@test.com', '1234', 'REPAIR_SHOP', '010-1111-2222', '서초오토', '111-22-22222', '서울시 서초구 서초대로 10');

-- 4: 부품사1
INSERT INTO members (email, password, role, phone_number, business_name, business_number, address)
VALUES ('supplier1@test.com', '1234', 'SUPPLIER', '010-2222-1111', '현대부품', '222-11-11111', '경기도 화성시 산업로 5');

-- 5: 부품사2
INSERT INTO members (email, password, role, phone_number, business_name, business_number, address)
VALUES ('supplier2@test.com', '1234', 'SUPPLIER', '010-2222-2222', '대한파츠', '222-22-22222', '경기도 안산시 공단로 3');

-- 6: 장비기사
INSERT INTO members (email, password, role, phone_number, business_name, business_number, address)
VALUES ('driver1@test.com', '1234', 'DRIVER', '010-3333-1111', NULL, NULL, NULL);

-- ========================================
-- 고객 (customers) - 공업사1 소속
-- ========================================
INSERT INTO customers (name, phone_number, shop_id, created_at, updated_at)
VALUES ('홍길동', '010-4444-1111', 2, NOW(), NOW());

INSERT INTO customers (name, phone_number, shop_id, created_at, updated_at)
VALUES ('김철수', '010-4444-2222', 2, NOW(), NOW());

INSERT INTO customers (name, phone_number, shop_id, created_at, updated_at)
VALUES ('이영희', '010-4444-3333', 2, NOW(), NOW());

-- 공업사2 소속
INSERT INTO customers (name, phone_number, shop_id, created_at, updated_at)
VALUES ('박민수', '010-4444-4444', 3, NOW(), NOW());

-- ========================================
-- 부품 (products) - 부품사1
-- ========================================
INSERT INTO products (supplier_id, name, description, price, created_at, updated_at)
VALUES (4, '브레이크 패드', '전륜 브레이크 패드 세트', 45000, NOW(), NOW());

INSERT INTO products (supplier_id, name, description, price, created_at, updated_at)
VALUES (4, '엔진오일', '합성 엔진오일 5W-30 4L', 35000, NOW(), NOW());

INSERT INTO products (supplier_id, name, description, price, created_at, updated_at)
VALUES (4, '에어필터', '엔진 에어필터', 15000, NOW(), NOW());

-- 부품사2
INSERT INTO products (supplier_id, name, description, price, created_at, updated_at)
VALUES (5, '와이퍼 블레이드', '600mm 와이퍼 블레이드', 12000, NOW(), NOW());

INSERT INTO products (supplier_id, name, description, price, created_at, updated_at)
VALUES (5, '배터리', '12V 60Ah 자동차 배터리', 89000, NOW(), NOW());

-- ========================================
-- 재고 (inventories) - 공업사1 보유 재고
-- ========================================
INSERT INTO inventories (shop_id, product_id, quantity, safety_quantity, created_at, updated_at)
VALUES (2, 1, 10, 3, NOW(), NOW());

INSERT INTO inventories (shop_id, product_id, quantity, safety_quantity, created_at, updated_at)
VALUES (2, 2, 20, 5, NOW(), NOW());

INSERT INTO inventories (shop_id, product_id, quantity, safety_quantity, created_at, updated_at)
VALUES (2, 4, 8, 2, NOW(), NOW());

-- ========================================
-- 주문 (purchase_orders) - 공업사1 → 부품사1
-- ========================================
INSERT INTO purchase_orders (shop_id, supplier_id, total_amount, order_status, receiver_name, phone_number, address, created_at, updated_at)
VALUES (2, 4, 125000, 'APPROVED', '강남카센터 김사장', '010-1111-1111', '서울시 강남구 테헤란로 1', NOW(), NOW());

-- 주문 항목
INSERT INTO purchase_order_items (order_id, product_id, quantity, unit_price_snapshot, created_at, updated_at)
VALUES (1, 1, 2, 45000, NOW(), NOW());

INSERT INTO purchase_order_items (order_id, product_id, quantity, unit_price_snapshot, created_at, updated_at)
VALUES (1, 2, 1, 35000, NOW(), NOW());

-- 공업사1 → 부품사2 (대기중 주문)
INSERT INTO purchase_orders (shop_id, supplier_id, total_amount, order_status, receiver_name, phone_number, address, created_at, updated_at)
VALUES (2, 5, 89000, 'PENDING', '강남카센터 김사장', '010-1111-1111', '서울시 강남구 테헤란로 1', NOW(), NOW());

INSERT INTO purchase_order_items (order_id, product_id, quantity, unit_price_snapshot, created_at, updated_at)
VALUES (2, 5, 1, 89000, NOW(), NOW());

-- ========================================
-- 예약 (reservations) - 장비기사(6) → 공업사
-- ========================================
INSERT INTO reservations (driver_id, shop_id, reservation_time, reservation_status, memo, created_at, updated_at)
VALUES (6, 2, '2026-02-20 10:00:00', 'PENDING', '브레이크 소음 점검', NOW(), NOW());

INSERT INTO reservations (driver_id, shop_id, reservation_time, reservation_status, memo, created_at, updated_at)
VALUES (6, 3, '2026-02-21 14:00:00', 'APPROVED', '엔진오일 교체', NOW(), NOW());

INSERT INTO reservations (driver_id, shop_id, reservation_time, reservation_status, memo, created_at, updated_at)
VALUES (6, 2, '2026-02-19 09:00:00', 'COMPLETED', '와이퍼 교체 완료', NOW(), NOW());
