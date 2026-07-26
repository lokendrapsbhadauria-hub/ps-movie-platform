-- Seed Data for PS Movie Platform

-- Admin User (password: admin123)
INSERT INTO users (id, email, phone, password_hash, first_name, last_name, city, role, is_verified, is_active, created_at, updated_at)
VALUES ('a0000000-0000-0000-0000-000000000001', 'admin@psmovies.com', '9999999999', '$2b$12$DBtAiodE9uBxEsQLcoL4CebPBXaIRTUhE2sQOnKSkI5CC1RR12O7q', 'Admin', 'PS Movies', 'Delhi', 'ROLE_ADMIN', true, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Theatre Partner (password: partner123)
INSERT INTO users (id, email, phone, password_hash, first_name, last_name, city, role, is_verified, is_active, created_at, updated_at)
VALUES ('a0000000-0000-0000-0000-000000000002', 'partner@psmovies.com', '9888888888', '$2b$12$9MEY2HwGouxg8m2HvNn91egyBX1EkR0ufHVl5vRVKWV2C91bjlk5y', 'Rajesh', 'Kumar', 'Delhi', 'ROLE_PARTNER', true, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Theatre Partner entry
INSERT INTO theatre_partners (id, company_name, contact_person, email, phone, password_hash, is_verified, is_active, commission_rate, created_at, updated_at)
VALUES ('b0000000-0000-0000-0000-000000000001', 'PVR Cinemas', 'Rajesh Kumar', 'partner@psmovies.com', '9888888888', '$2b$12$9MEY2HwGouxg8m2HvNn91egyBX1EkR0ufHVl5vRVKWV2C91bjlk5y', true, true, 10.00, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Cities
INSERT INTO cities (id, name, state, country, is_active)
VALUES ('c0000000-0000-0000-0000-000000000001', 'Delhi', 'Delhi', 'India', true)
ON CONFLICT (id) DO NOTHING;

INSERT INTO cities (id, name, state, country, is_active)
VALUES ('c0000000-0000-0000-0000-000000000002', 'Mumbai', 'Maharashtra', 'India', true)
ON CONFLICT (id) DO NOTHING;

INSERT INTO cities (id, name, state, country, is_active)
VALUES ('c0000000-0000-0000-0000-000000000003', 'Bangalore', 'Karnataka', 'India', true)
ON CONFLICT (id) DO NOTHING;

-- Theatres
INSERT INTO theatres (id, partner_id, city_id, name, address, latitude, longitude, contact_phone, total_screens, integration_type, timeout_seconds, retry_attempts, is_active, created_at, updated_at)
VALUES ('d0000000-0000-0000-0000-000000000001', 'b0000000-0000-0000-0000-000000000001', 'c0000000-0000-0000-0000-000000000001', 'PVR Select Citywalk', 'A-2, Press Enclave Marg, Saket, New Delhi', 28.5289, 77.2190, '01112345678', 4, 'MANAGED', 10, 3, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO theatres (id, partner_id, city_id, name, address, latitude, longitude, contact_phone, total_screens, integration_type, timeout_seconds, retry_attempts, is_active, created_at, updated_at)
VALUES ('d0000000-0000-0000-0000-000000000002', 'b0000000-0000-0000-0000-000000000001', 'c0000000-0000-0000-0000-000000000001', 'INOX Nehru Place', 'Epicentre, Hospitality District, New Delhi', 28.5491, 77.2534, '01112345679', 3, 'MANAGED', 10, 3, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO theatres (id, partner_id, city_id, name, address, latitude, longitude, contact_phone, total_screens, integration_type, timeout_seconds, retry_attempts, is_active, created_at, updated_at)
VALUES ('d0000000-0000-0000-0000-000000000003', 'b0000000-0000-0000-0000-000000000001', 'c0000000-0000-0000-0000-000000000002', 'PVR Phoenix Mall', 'Senapati Bapat Marg, Lower Parel, Mumbai', 19.0131, 72.8573, '02212345678', 5, 'MANAGED', 10, 3, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Screens
INSERT INTO screens (id, theatre_id, name, total_seats, screen_type, has_dolby_atmos, has_imax, has3d, is_active, created_at)
VALUES ('e0000000-0000-0000-0000-000000000001', 'd0000000-0000-0000-0000-000000000001', 'Screen 1 - IMAX', 150, 'IMAX', true, true, true, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO screens (id, theatre_id, name, total_seats, screen_type, has_dolby_atmos, has_imax, has3d, is_active, created_at)
VALUES ('e0000000-0000-0000-0000-000000000002', 'd0000000-0000-0000-0000-000000000001', 'Screen 2 - Dolby Atmos', 120, 'DOLBY', true, false, false, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO screens (id, theatre_id, name, total_seats, screen_type, has_dolby_atmos, has_imax, has3d, is_active, created_at)
VALUES ('e0000000-0000-0000-0000-000000000003', 'd0000000-0000-0000-0000-000000000002', 'Screen 1 - Premium', 100, 'PREMIUM', true, false, true, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO screens (id, theatre_id, name, total_seats, screen_type, has_dolby_atmos, has_imax, has3d, is_active, created_at)
VALUES ('e0000000-0000-0000-0000-000000000004', 'd0000000-0000-0000-0000-000000000002', 'Screen 2 - Standard', 80, 'STANDARD', false, false, false, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO screens (id, theatre_id, name, total_seats, screen_type, has_dolby_atmos, has_imax, has3d, is_active, created_at)
VALUES ('e0000000-0000-0000-0000-000000000005', 'd0000000-0000-0000-0000-000000000003', 'Screen 1 - IMAX', 200, 'IMAX', true, true, true, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO screens (id, theatre_id, name, total_seats, screen_type, has_dolby_atmos, has_imax, has3d, is_active, created_at)
VALUES ('e0000000-0000-0000-0000-000000000006', 'd0000000-0000-0000-0000-000000000003', 'Screen 2 - Standard', 100, 'STANDARD', false, false, false, true, NOW())
ON CONFLICT (id) DO NOTHING;

-- Seat Layouts for Screen 1 IMAX (150 seats: rows A-J, 15 seats each)
-- VIP rows A-B, Premium rows C-E, Regular rows F-J
INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000001', 'A', n, 'VIP', 1.50, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000001', 'B', n, 'VIP', 1.50, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000001', 'C', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000001', 'D', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000001', 'E', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000001', 'F', n, 'REGULAR', 1.00, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000001', 'G', n, 'REGULAR', 1.00, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000001', 'H', n, 'REGULAR', 1.00, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000001', 'I', n, 'REGULAR', 1.00, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000001', 'J', n, 'REGULAR', 1.00, true
FROM generate_series(1, 15) n;

-- Seat Layouts for Screen 2 Dolby Atmos (120 seats: rows A-H, 15 seats each)
INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000002', 'A', n, 'VIP', 1.50, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000002', 'B', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000002', 'C', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000002', 'D', n, 'REGULAR', 1.00, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000002', 'E', n, 'REGULAR', 1.00, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000002', 'F', n, 'REGULAR', 1.00, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000002', 'G', n, 'REGULAR', 1.00, true
FROM generate_series(1, 15) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000002', 'H', n, 'REGULAR', 1.00, true
FROM generate_series(1, 15) n;

-- Seat Layouts for Screen 3 Premium (100 seats: rows A-G, ~14 seats each)
INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000003', 'A', n, 'VIP', 1.50, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000003', 'B', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000003', 'C', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000003', 'D', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000003', 'E', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000003', 'F', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000003', 'G', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

-- Seat Layouts for Screen 4 Standard (80 seats: rows A-F, ~13 seats each)
INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000004', 'A', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 13) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000004', 'B', n, 'REGULAR', 1.00, true
FROM generate_series(1, 13) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000004', 'C', n, 'REGULAR', 1.00, true
FROM generate_series(1, 13) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000004', 'D', n, 'REGULAR', 1.00, true
FROM generate_series(1, 13) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000004', 'E', n, 'REGULAR', 1.00, true
FROM generate_series(1, 13) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000004', 'F', n, 'REGULAR', 1.00, true
FROM generate_series(1, 13) n;

-- Seat Layouts for Screen 5 IMAX Mumbai (200 seats: rows A-N, ~14 seats each)
INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'A', n, 'VIP', 1.50, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'B', n, 'VIP', 1.50, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'C', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'D', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'E', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'F', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'G', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'H', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'I', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'J', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'K', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'L', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'M', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000005', 'N', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

-- Seat Layouts for Screen 6 Standard Mumbai (100 seats: rows A-G, ~14 seats each)
INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000006', 'A', n, 'PREMIUM', 1.25, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000006', 'B', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000006', 'C', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000006', 'D', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000006', 'E', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000006', 'F', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

INSERT INTO seat_layouts (id, screen_id, row_label, seat_number, seat_type, price_multiplier, is_active)
SELECT uuid_generate_v4(), 'e0000000-0000-0000-0000-000000000006', 'G', n, 'REGULAR', 1.00, true
FROM generate_series(1, 14) n;

-- Movies
INSERT INTO movies (id, title, description, duration_minutes, genre, release_date, end_date, director, poster_url, trailer_url, rating, is_active, created_at, updated_at)
VALUES ('f0000000-0000-0000-0000-000000000001', 'Pushpa 2: The Rule', 'Pushpa Raj returns in an epic saga of power, rebellion, and unforgettable action sequences.', 180, 'Action', '2024-12-05', '2025-02-28', 'Sukumar', '', 'https://www.youtube.com/watch?v=C6XcvfGdmsc', 4.5, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO movies (id, title, description, duration_minutes, genre, release_date, end_date, director, poster_url, trailer_url, rating, is_active, created_at, updated_at)
VALUES ('f0000000-0000-0000-0000-000000000002', 'Singham Again', 'The much-awaited third installment of the Singham franchise brings back Bajirao Singham.', 145, 'Action', '2024-11-01', '2025-01-15', 'Rohit Shetty', '', 'https://www.youtube.com/watch?v=IYkQfbYwcBY', 3.8, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO movies (id, title, description, duration_minutes, genre, release_date, end_date, director, poster_url, trailer_url, rating, is_active, created_at, updated_at)
VALUES ('f0000000-0000-0000-0000-000000000003', 'Bhool Bhulaiyaa 3', 'Rooh Baba is back with a double dose of horror-comedy as he faces two mysterious spirits.', 158, 'Horror Comedy', '2024-11-01', '2025-01-10', 'Anees Bazmee', '', 'https://www.youtube.com/watch?v=3H0Jv2XjdpM', 3.5, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO movies (id, title, description, duration_minutes, genre, release_date, end_date, director, poster_url, trailer_url, rating, is_active, created_at, updated_at)
VALUES ('f0000000-0000-0000-0000-000000000004', '12th Fail', 'The inspiring true story of Manoj Sharma who overcame extreme poverty to become an IPS officer.', 147, 'Drama', '2023-10-27', '2024-03-31', 'Vidhu Vinod Chopra', '', 'https://www.youtube.com/watch?v=m9Tr1qG4xVQ', 4.8, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO movies (id, title, description, duration_minutes, genre, release_date, end_date, director, poster_url, trailer_url, rating, is_active, created_at, updated_at)
VALUES ('f0000000-0000-0000-0000-000000000005', 'Dune: Part Two', 'Paul Atreides unites with the Fremen to wage war against House Harkonnen.', 166, 'Sci-Fi', '2024-03-01', '2024-06-30', 'Denis Villeneuve', '', 'https://www.youtube.com/watch?v=Way9Dexny3w', 4.6, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO movies (id, title, description, duration_minutes, genre, release_date, end_date, director, poster_url, trailer_url, rating, is_active, created_at, updated_at)
VALUES ('f0000000-0000-0000-0000-000000000006', 'Stree 2', 'The women of Chanderi face a new supernatural threat in the form of Sarkata.', 150, 'Horror Comedy', '2024-08-15', '2024-12-31', 'Amar Kaushik', '', 'https://www.youtube.com/watch?v=0lVqie6NlNg', 4.0, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Movie Languages (ElementCollection)
INSERT INTO movie_languages (movie_id, language) VALUES ('f0000000-0000-0000-0000-000000000001', 'Hindi');
INSERT INTO movie_languages (movie_id, language) VALUES ('f0000000-0000-0000-0000-000000000001', 'Telugu');
INSERT INTO movie_languages (movie_id, language) VALUES ('f0000000-0000-0000-0000-000000000001', 'Tamil');
INSERT INTO movie_languages (movie_id, language) VALUES ('f0000000-0000-0000-0000-000000000001', 'Malayalam');

INSERT INTO movie_languages (movie_id, language) VALUES ('f0000000-0000-0000-0000-000000000002', 'Hindi');
INSERT INTO movie_languages (movie_id, language) VALUES ('f0000000-0000-0000-0000-000000000002', 'Marathi');

INSERT INTO movie_languages (movie_id, language) VALUES ('f0000000-0000-0000-0000-000000000003', 'Hindi');

INSERT INTO movie_languages (movie_id, language) VALUES ('f0000000-0000-0000-0000-000000000004', 'Hindi');

INSERT INTO movie_languages (movie_id, language) VALUES ('f0000000-0000-0000-0000-000000000005', 'English');
INSERT INTO movie_languages (movie_id, language) VALUES ('f0000000-0000-0000-0000-000000000005', 'Hindi');

INSERT INTO movie_languages (movie_id, language) VALUES ('f0000000-0000-0000-0000-000000000006', 'Hindi');

-- Movie Cast (ElementCollection)
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000001', 'Allu Arjun');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000001', 'Rashmika Mandanna');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000001', 'Fahadh Faasil');

INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000002', 'Ajay Devgn');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000002', 'Kareena Kapoor');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000002', 'Ranveer Singh');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000002', 'Deepika Padukone');

INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000003', 'Kartik Aaryan');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000003', 'Vidya Balan');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000003', 'Madhuri Dixit');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000003', 'Triptii Dimri');

INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000004', 'Vikrant Massey');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000004', 'Medha Shankar');

INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000005', 'Timothée Chalamet');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000005', 'Zendaya');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000005', 'Austin Butler');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000005', 'Florence Pugh');

INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000006', 'Shraddha Kapoor');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000006', 'Rajkummar Rao');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000006', 'Pankaj Tripathi');
INSERT INTO movie_cast (movie_id, cast_member) VALUES ('f0000000-0000-0000-0000-000000000006', 'Aparshakti Khurana');

-- Shows - Today and upcoming days for Pushpa 2 at PVR Select Citywalk Screen 1
INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000001', 'f0000000-0000-0000-0000-000000000001', 'e0000000-0000-0000-0000-000000000001', CURRENT_DATE, '10:00', 'Hindi', 250.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000002', 'f0000000-0000-0000-0000-000000000001', 'e0000000-0000-0000-0000-000000000001', CURRENT_DATE, '14:00', 'Telugu', 280.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000003', 'f0000000-0000-0000-0000-000000000001', 'e0000000-0000-0000-0000-000000000001', CURRENT_DATE, '18:00', 'Hindi', 300.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000004', 'f0000000-0000-0000-0000-000000000001', 'e0000000-0000-0000-0000-000000000001', CURRENT_DATE + 1, '10:00', 'Hindi', 250.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000005', 'f0000000-0000-0000-0000-000000000001', 'e0000000-0000-0000-0000-000000000001', CURRENT_DATE + 1, '14:00', 'Hindi', 280.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

-- Singham Again at PVR Select Citywalk Screen 2
INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000006', 'f0000000-0000-0000-0000-000000000002', 'e0000000-0000-0000-0000-000000000002', CURRENT_DATE, '11:00', 'Hindi', 200.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000007', 'f0000000-0000-0000-0000-000000000002', 'e0000000-0000-0000-0000-000000000002', CURRENT_DATE, '16:00', 'Marathi', 180.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000008', 'f0000000-0000-0000-0000-000000000002', 'e0000000-0000-0000-0000-000000000002', CURRENT_DATE + 1, '11:00', 'Hindi', 200.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

-- Bhool Bhulaiyaa 3 at INOX Nehru Place Screen 3
INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000009', 'f0000000-0000-0000-0000-000000000003', 'e0000000-0000-0000-0000-000000000003', CURRENT_DATE, '10:30', 'Hindi', 220.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000010', 'f0000000-0000-0000-0000-000000000003', 'e0000000-0000-0000-0000-000000000003', CURRENT_DATE, '14:30', 'Hindi', 250.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000011', 'f0000000-0000-0000-0000-000000000003', 'e0000000-0000-0000-0000-000000000003', CURRENT_DATE, '19:00', 'Hindi', 280.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

-- 12th Fail at INOX Screen 4
INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000012', 'f0000000-0000-0000-0000-000000000004', 'e0000000-0000-0000-0000-000000000004', CURRENT_DATE, '12:00', 'Hindi', 150.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000013', 'f0000000-0000-0000-0000-000000000004', 'e0000000-0000-0000-0000-000000000004', CURRENT_DATE, '17:30', 'Hindi', 150.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

-- Dune Part Two at PVR Phoenix Mumbai Screen 5
INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000014', 'f0000000-0000-0000-0000-000000000005', 'e0000000-0000-0000-0000-000000000005', CURRENT_DATE, '11:00', 'English', 350.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000015', 'f0000000-0000-0000-0000-000000000005', 'e0000000-0000-0000-0000-000000000005', CURRENT_DATE, '15:00', 'Hindi', 320.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

-- Stree 2 at PVR Phoenix Mumbai Screen 6
INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000016', 'f0000000-0000-0000-0000-000000000006', 'e0000000-0000-0000-0000-000000000006', CURRENT_DATE, '13:00', 'Hindi', 200.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000017', 'f0000000-0000-0000-0000-000000000006', 'e0000000-0000-0000-0000-000000000006', CURRENT_DATE + 1, '13:00', 'Hindi', 200.00, true, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO shows (id, movie_id, screen_id, show_date, show_time, language, base_price, is_active, created_at)
VALUES ('10000000-0000-0000-0000-000000000018', 'f0000000-0000-0000-0000-000000000006', 'e0000000-0000-0000-0000-000000000006', CURRENT_DATE + 2, '13:00', 'Hindi', 200.00, true, NOW())
ON CONFLICT (id) DO NOTHING;
