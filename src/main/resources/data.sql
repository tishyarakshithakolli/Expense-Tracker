INSERT INTO roles(name) VALUES ('ROLE_USER');
INSERT INTO roles(name) VALUES ('ROLE_ADMIN');

-- Password is 'password' encoded with BCrypt
INSERT INTO users(username, email, password, created_at) VALUES ('admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOcd.g.w75B.q', NOW());
INSERT INTO user_roles(user_id, role_id) VALUES (1, 2);

INSERT INTO categories(name, description) VALUES ('Food', 'Groceries and dining out');
INSERT INTO categories(name, description) VALUES ('Transport', 'Fuel, public transport, taxi');
INSERT INTO categories(name, description) VALUES ('Utilities', 'Electricity, water, internet bills');
