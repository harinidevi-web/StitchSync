-- Default admin user (password: Admin@123)
-- BCrypt hash generated offline — never store plain text
INSERT INTO users (name, email, password_hash, role)
VALUES (
           'StitchSync Admin',
           'admin@stitchsync.com',
           '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnBmcBlNHZO',
           'ADMIN'
       );

-- Seed categories
INSERT INTO categories (name, description) VALUES
                                               ('Blouse',   'Various blouse stitching styles'),
                                               ('Lehenga',  'Lehenga and skirt stitching'),
                                               ('Gown',     'Evening and bridal gowns'),
                                               ('Kurta',    'Kurta and salwar stitching'),
                                               ('Saree',    'Saree fall and blouse combo');

-- Seed services
INSERT INTO services (category_id, name, description, base_price, estimated_days)
VALUES
    (1, 'Plain Blouse Stitching',  'Basic blouse stitching',        450.00,  3),
    (1, 'Designer Blouse',         'Designer pattern blouse',        800.00,  5),
    (2, 'Lehenga Stitching',       'Full lehenga with waistband',   1200.00,  7),
    (3, 'Party Gown',              'Flared or mermaid party gown',  1500.00,  7),
    (3, 'Bridal Gown',             'Heavy work bridal gown',        3500.00, 14),
    (4, 'Basic Kurta',             'Simple straight kurta',          350.00,  3),
    (4, 'Anarkali Kurta',          'Full flared anarkali',           650.00,  5);

-- Seed customizations
INSERT INTO customizations (service_id, name, additional_price) VALUES
                                                                    (1, 'Mirror Work',       200.00),
                                                                    (1, 'Embroidery',        350.00),
                                                                    (1, 'Lace Border',       150.00),
                                                                    (2, 'Zardosi Work',      500.00),
                                                                    (2, 'Back Design',       250.00),
                                                                    (3, 'Dupatta Matching',  300.00),
                                                                    (3, 'Heavy Embroidery',  800.00),
                                                                    (5, 'Veil Attachment',   400.00),
                                                                    (5, 'Stone Work',        600.00);