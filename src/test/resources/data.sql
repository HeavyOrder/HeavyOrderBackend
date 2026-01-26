INSERT INTO members (member_id, email, password, role, phone_number, business_name, business_number, address)
VALUES (1, 'supplier@test.com', '1234', 'SUPPLIER', '010-1111-1111', '공급사', '111', '서울');

INSERT INTO members (member_id, email, password, role, phone_number, business_name, business_number, address)
VALUES (2, 'shop@test.com', '1234', 'REPAIR_SHOP', '010-2222-2222', '정비소', '222', '부산');

-- 2. Product (supplier_id에 member id 넣기)
INSERT INTO products (product_id, supplier_id, name, description, price)
VALUES (1, 1, '부품1', '설명', 10000);

-- 3. Inventory (shop_id, product_id에 id 넣기)
INSERT INTO inventories (inventory_id, shop_id, product_id, quantity, safety_quantity)
VALUES (1, 2, 1, 100, 10);

-- 4. PurchaseOrder (shop_id=buyer, supplier_id=supplier)
INSERT INTO purchase_orders (order_id, shop_id, supplier_id, total_amount, order_status)
VALUES (1, 2, 1, 10000, 'PENDING');

-- 5. PurchaseOrderItem
INSERT INTO purchase_order_items (order_item_id, order_id, product_id, quantity, unit_price_snapshot)
VALUES (1, 1, 1, 1, 10000);