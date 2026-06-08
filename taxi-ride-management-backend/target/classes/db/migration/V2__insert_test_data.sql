INSERT INTO users (id, email, password_hash, role, balance, phone, created_at)
VALUES
    (1, 'passenger1@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFuQXvUq2qRfjNVwGs0dT9O', 'PASSENGER', 5000.00, '+79990000001', CURRENT_TIMESTAMP),
    (2, 'driver1@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFuQXvUq2qRfjNVwGs0dT9O', 'DRIVER', 0.00, '+79990000002', CURRENT_TIMESTAMP),
    (3, 'driver2@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFuQXvUq2qRfjNVwGs0dT9O', 'DRIVER', 0.00, '+79990000003', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE
SET email = EXCLUDED.email,
    password_hash = EXCLUDED.password_hash,
    role = EXCLUDED.role,
    balance = EXCLUDED.balance,
    phone = EXCLUDED.phone;

INSERT INTO vehicles (id, brand, model, license_plate, comfort_class, created_at)
VALUES
    (1, 'Toyota', 'Camry', 'A111AA777', 'COMFORT', CURRENT_TIMESTAMP),
    (2, 'Mercedes-Benz', 'E-Class', 'B222BB777', 'BUSINESS', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE
SET brand = EXCLUDED.brand,
    model = EXCLUDED.model,
    license_plate = EXCLUDED.license_plate,
    comfort_class = EXCLUDED.comfort_class;

INSERT INTO driver_profiles (id, user_id, vehicle_id, available, latitude, longitude, rating, updated_at)
VALUES
    (1, 2, 1, TRUE, 55.755864, 37.617698, 5.00, CURRENT_TIMESTAMP),
    (2, 3, 2, TRUE, 55.751244, 37.618423, 4.90, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE
SET user_id = EXCLUDED.user_id,
    vehicle_id = EXCLUDED.vehicle_id,
    available = EXCLUDED.available,
    latitude = EXCLUDED.latitude,
    longitude = EXCLUDED.longitude,
    rating = EXCLUDED.rating,
    updated_at = EXCLUDED.updated_at;

INSERT INTO tariffs (id, comfort_class, base_rate, per_km_rate, per_minute_rate)
VALUES
    (1, 'COMFORT', 199.00, 25.00, 12.00),
    (2, 'BUSINESS', 399.00, 45.00, 20.00)
ON CONFLICT (id) DO UPDATE
SET comfort_class = EXCLUDED.comfort_class,
    base_rate = EXCLUDED.base_rate,
    per_km_rate = EXCLUDED.per_km_rate,
    per_minute_rate = EXCLUDED.per_minute_rate;

SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('vehicles_id_seq', (SELECT MAX(id) FROM vehicles));
SELECT setval('driver_profiles_id_seq', (SELECT MAX(id) FROM driver_profiles));
SELECT setval('tariffs_id_seq', (SELECT MAX(id) FROM tariffs));
