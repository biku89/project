ALTER TABLE customer
ALTER COLUMN name set NOT NULL;

ALTER TABLE customer
ALTER COLUMN email set NOT NULL;

ALTER TABLE customer
    ADD CONSTRAINT uq_customer_email UNIQUE (email);