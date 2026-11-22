
USE retail_db;

-- =====================================================
-- TASK 1: CREATE VIEWS
-- =====================================================

-- 1A. Create vw_order_summary
-- Display order details without cost_price and supplier.

CREATE VIEW vw_order_summary AS
SELECT
    o.order_id,
    c.customer_name,
    o.order_date,
    o.status,
    p.product_name,
    oi.quantity,
    oi.unit_price
FROM orders o
JOIN customers c
    ON o.customer_id = c.customer_id
JOIN order_items oi
    ON o.order_id = oi.order_id
JOIN products p
    ON oi.product_id = p.product_id;

-- Check view
SELECT * FROM vw_order_summary;


-- 1B. Create vw_low_stock
-- Display products whose quantity is below 10.

CREATE VIEW vw_low_stock AS
SELECT
    product_id,
    product_name,
    category,
    quantity
FROM products
WHERE quantity < 10;

-- Check low stock
SELECT * FROM vw_low_stock;


-- 1C. Create an updatable view with CHECK OPTION
-- Only products having quantity >= 10 can be updated
-- through this view if they continue to satisfy the condition.

CREATE VIEW vw_available_products AS
SELECT
    product_id,
    product_name,
    quantity,
    selling_price
FROM products
WHERE quantity >= 10
WITH CHECK OPTION;

-- Valid update
UPDATE vw_available_products
SET quantity = 12
WHERE product_id = 1;

-- Invalid update (will generate an error)
-- UPDATE vw_available_products
-- SET quantity = 5
-- WHERE product_id = 1;

-- Verify
SELECT * FROM vw_available_products;


-- =====================================================
-- TASK 2: STORED PROCEDURE TO PLACE ORDER
-- =====================================================

DELIMITER //

CREATE PROCEDURE sp_place_order(
    IN p_customer_id INT,
    IN p_product_id INT,
    IN p_quantity INT,
    OUT p_order_id INT
)
BEGIN

    DECLARE v_stock INT;
    DECLARE v_price DECIMAL(10,2);
    DECLARE v_count INT;

    -- If any SQL error occurs, rollback the transaction
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    -- Validate order quantity
    IF p_quantity <= 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Invalid order quantity';
    END IF;

    -- Check whether customer exists
    SELECT COUNT(*)
    INTO v_count
    FROM customers
    WHERE customer_id = p_customer_id;

    IF v_count = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Customer not found';
    END IF;

    -- Check whether product exists
    SELECT COUNT(*)
    INTO v_count
    FROM products
    WHERE product_id = p_product_id;

    IF v_count = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Product not found';
    END IF;

    -- Fetch available stock and selling price
    SELECT quantity, selling_price
    INTO v_stock, v_price
    FROM products
    WHERE product_id = p_product_id
    FOR UPDATE;

    -- Check stock availability
    IF v_stock < p_quantity THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Insufficient stock';
    END IF;

    -- Insert new order
    INSERT INTO orders(customer_id, status)
    VALUES(p_customer_id, 'pending');

    -- Get automatically generated order ID
    SET p_order_id = LAST_INSERT_ID();

    -- Insert product details into order_items
    INSERT INTO order_items
    (order_id, product_id, quantity, unit_price)
    VALUES
    (p_order_id, p_product_id, p_quantity, v_price);

    -- Reduce stock in products table
    UPDATE products
    SET quantity = quantity - p_quantity
    WHERE product_id = p_product_id;

    -- Save all changes
    COMMIT;

END //

DELIMITER ;


-- Execute order procedure
CALL sp_place_order(1, 1, 2, @order_id);

-- Display generated order number
SELECT @order_id AS generated_order_number;

-- Verify order
SELECT * FROM orders;
SELECT * FROM order_items;
SELECT * FROM products;


-- =====================================================
-- TASK 3: STORED FUNCTION TO CALCULATE TAX
-- =====================================================

DELIMITER //

CREATE FUNCTION fn_order_total_with_tax(
    p_order_id INT
)
RETURNS DECIMAL(10,2)
READS SQL DATA
BEGIN

    DECLARE v_subtotal DECIMAL(10,2);

    -- Calculate order subtotal
    SELECT COALESCE(SUM(quantity * unit_price), 0)
    INTO v_subtotal
    FROM order_items
    WHERE order_id = p_order_id;

    -- Add 18% GST
    RETURN v_subtotal * 1.18;

END //

DELIMITER ;


-- Use function inside SELECT
SELECT
    order_id,
    fn_order_total_with_tax(order_id) AS total_with_tax
FROM orders;


-- =====================================================
-- TASK 4: CURSOR-BASED PROCEDURE
-- Find orders pending for more than 3 days
-- Insert follow-up records one by one
-- =====================================================

-- Insert sample old orders for testing
INSERT INTO orders
(customer_id, order_date, status)
VALUES
(1, '2026-11-15 10:00:00', 'pending'),
(2, '2026-11-19 10:00:00', 'pending'),
(3, '2026-11-10 10:00:00', 'pending'),
(1, '2026-11-18 10:00:00', 'delivered');


DELIMITER //

CREATE PROCEDURE sp_pending_order_followups()
BEGIN

    DECLARE done INT DEFAULT 0;
    DECLARE v_order_id INT;

    -- Declare cursor to fetch pending orders older than 3 days
    -- NOT EXISTS prevents duplicate follow-up records
    DECLARE cur CURSOR FOR
        SELECT order_id
        FROM orders
        WHERE status = 'pending'
        AND order_date < NOW() - INTERVAL 3 DAY
        AND NOT EXISTS (
            SELECT 1
            FROM order_followups f
            WHERE f.order_id = orders.order_id
        );

    -- Handler executes when no more rows are available
    DECLARE CONTINUE HANDLER FOR NOT FOUND
        SET done = 1;

    -- Open cursor
    OPEN cur;

    -- Start loop
    read_loop: LOOP

        -- Fetch one order ID
        FETCH cur INTO v_order_id;

        -- Stop when all records are fetched
        IF done = 1 THEN
            LEAVE read_loop;
        END IF;

        -- Insert follow-up for current order
        INSERT INTO order_followups
        (order_id, message)
        VALUES
        (
            v_order_id,
            'Order pending for more than 3 days. Follow-up required'
        );

    END LOOP;

    -- Close cursor
    CLOSE cur;

END //

DELIMITER ;


-- Execute cursor procedure
CALL sp_pending_order_followups();

-- Display follow-up records
SELECT * FROM order_followups;


-- =====================================================
-- TASK 4B: SET-BASED APPROACH
-- Same operation without using a cursor
-- =====================================================

INSERT INTO order_followups
(order_id, message)

SELECT
    o.order_id,
    'Order pending for more than 3 days. Follow-up required'

FROM orders o

WHERE o.status = 'pending'

AND o.order_date < NOW() - INTERVAL 3 DAY

AND NOT EXISTS (
    SELECT 1
    FROM order_followups f
    WHERE f.order_id = o.order_id
);

-- Verify follow-up records
SELECT * FROM order_followups;


-- =====================================================
-- TASK 5: SIGNAL SQLSTATE '45000'
-- Create a procedure to check stock availability
-- =====================================================

DELIMITER //

CREATE PROCEDURE sp_check_stock(
    IN p_product_id INT,
    IN p_quantity INT
)
BEGIN

    DECLARE v_stock INT;
    DECLARE v_count INT;

    -- Check whether product exists
    SELECT COUNT(*)
    INTO v_count
    FROM products
    WHERE product_id = p_product_id;

    IF v_count = 0 THEN

        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Product not found';

    ELSE

        -- Get available quantity
        SELECT quantity
        INTO v_stock
        FROM products
        WHERE product_id = p_product_id;

        -- Validate requested quantity
        IF p_quantity <= 0 THEN

            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Invalid quantity';

        ELSEIF v_stock < p_quantity THEN

            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Insufficient stock';

        ELSE

            SELECT 'Stock Available' AS message;

        END IF;

    END IF;

END //

DELIMITER ;


-- Test 1: Stock available
CALL sp_check_stock(1, 2);

-- Test 2: Insufficient stock (expected error)
-- CALL sp_check_stock(3, 100);

-- Test 3: Product not found (expected error)
-- CALL sp_check_stock(999, 2);


-- =====================================================
-- FINAL VERIFICATION
-- =====================================================

-- View all products
SELECT * FROM products;

-- View all customers
SELECT * FROM customers;

-- View all orders
SELECT * FROM orders;

-- View all order items
SELECT * FROM order_items;

-- View all follow-ups
SELECT * FROM order_followups;

-- View order summary
SELECT * FROM vw_order_summary;

-- View low stock products
SELECT * FROM vw_low_stock;

-- Calculate order totals with tax
SELECT
    order_id,
    fn_order_total_with_tax(order_id) AS total_with_tax
FROM orders;
