-- 1. Create the database named 'intern'
CREATE DATABASE intern;

-- 2. Use the 'intern' database
USE intern;

-- 3. Create the 'auction' table
CREATE TABLE auction (
    id INT AUTO_INCREMENT PRIMARY KEY,  -- Unique ID for each item
    ITEM_NAME VARCHAR(255) NOT NULL,    -- Name of the item
    IMAGE LONGBLOB,                     -- Image of the item as a binary large object
    PRICE DECIMAL(10, 2) NOT NULL       -- Price of the item
);

-- 4. Insert a test record (Optional)
INSERT INTO auction (ITEM_NAME, PRICE) VALUES ('Sample Item', 19.99);

-- (You can add more records here as needed)
