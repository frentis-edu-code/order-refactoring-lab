INSERT INTO customer (id, name, grade, email) VALUES (1, '김우수', 'VIP', 'vip@example.com');
INSERT INTO customer (id, name, grade, email) VALUES (2, '이골드', 'GOLD', 'gold@example.com');
INSERT INTO customer (id, name, grade, email) VALUES (3, '박실버', 'SILVER', 'silver@example.com');
INSERT INTO customer (id, name, grade, email) VALUES (4, '최일반', 'BASIC', 'basic@example.com');
INSERT INTO customer (id, name, grade, email) VALUES (5, '정신규', 'BASIC', NULL);

INSERT INTO product (id, name, price, stock) VALUES (1, '볼펜 12색 세트', 1000, 500);
INSERT INTO product (id, name, price, stock) VALUES (2, '스프링 노트', 3500, 200);
INSERT INTO product (id, name, price, stock) VALUES (3, 'USB 메모리 64GB', 12000, 30);
INSERT INTO product (id, name, price, stock) VALUES (4, '무선 키보드', 45000, 50);
INSERT INTO product (id, name, price, stock) VALUES (5, '27인치 모니터', 250000, 5);
INSERT INTO product (id, name, price, stock) VALUES (6, '스티커 낱장', 1, 100000);

-- 최일반(4번 회원)의 이전 주문 1건
INSERT INTO orders (customer_id, region, coupon_code, subtotal, discount, shipping_fee, total_amount, created_at)
VALUES (4, 'SEOUL', NULL, 7000, 0, 3000, 10000, TIMESTAMP '2026-11-20 10:30:00');
INSERT INTO order_item (order_id, product_id, quantity, unit_price)
VALUES ((SELECT MAX(id) FROM orders), 2, 2, 3500);
