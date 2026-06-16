-- Hotel Management System — Database Schema
-- SQLite 3 — run this to initialise a fresh database

CREATE TABLE IF NOT EXISTS rooms (
    room_id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_number TEXT NOT NULL UNIQUE,
    room_type TEXT NOT NULL,       -- Single, Double, Suite
    price_per_night REAL NOT NULL,
    status TEXT DEFAULT 'Available' -- Available, Occupied, Maintenance
);

CREATE TABLE IF NOT EXISTS guests (
    guest_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    email TEXT,
    phone TEXT,
    address TEXT,
    registration_date TEXT DEFAULT (date('now'))
);

CREATE TABLE IF NOT EXISTS reservations (
    reservation_id INTEGER PRIMARY KEY AUTOINCREMENT,
    guest_id INTEGER NOT NULL,
    room_id INTEGER NOT NULL,
    check_in_date TEXT NOT NULL,
    check_out_date TEXT NOT NULL,
    status TEXT DEFAULT 'Active',   -- Active, CheckedIn, CheckedOut, Cancelled
    created_at TEXT DEFAULT (datetime('now')),
    FOREIGN KEY (guest_id) REFERENCES guests(guest_id),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id)
);

CREATE TABLE IF NOT EXISTS bookings (
    booking_id INTEGER PRIMARY KEY AUTOINCREMENT,
    guest_id INTEGER NOT NULL,
    facility_type TEXT NOT NULL,    -- Spa, Gym, Pool
    booking_date TEXT NOT NULL,
    time_slot TEXT,
    status TEXT DEFAULT 'Booked',
    FOREIGN KEY (guest_id) REFERENCES guests(guest_id)
);

CREATE TABLE IF NOT EXISTS invoices (
    invoice_id INTEGER PRIMARY KEY AUTOINCREMENT,
    reservation_id INTEGER NOT NULL,
    total_amount REAL NOT NULL,
    nights INTEGER NOT NULL,
    issued_at TEXT DEFAULT (datetime('now')),
    FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id)
);

-- Seed default room data
INSERT OR IGNORE INTO rooms (room_number, room_type, price_per_night) VALUES
('101', 'Single', 80.00),
('102', 'Single', 80.00),
('201', 'Double', 120.00),
('202', 'Double', 120.00),
('301', 'Suite', 250.00),
('302', 'Suite', 250.00);
