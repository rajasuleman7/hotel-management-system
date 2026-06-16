package database;

import java.sql.*;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:hotel.db";
    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
        }
        return connection;
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // ── Rooms ─────────────────────────────────────────
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS rooms (" +
                            "room_number TEXT PRIMARY KEY," +
                            "room_type TEXT NOT NULL," +
                            "price INTEGER NOT NULL," +
                            "status TEXT NOT NULL DEFAULT 'Available'" +
                            ")"
            );

            // ── Guests (cleaned: no room_type / checkin / checkout) ──
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS guests (" +
                            "guest_id TEXT PRIMARY KEY," +
                            "name TEXT NOT NULL," +
                            "cnic TEXT NOT NULL," +
                            "phone TEXT NOT NULL," +
                            "email TEXT NOT NULL" +
                            ")"
            );

            // ── Spa Bookings ──────────────────────────────────
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS spa_bookings (" +
                            "booking_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "guest_name TEXT NOT NULL," +
                            "guest_id TEXT NOT NULL," +
                            "service_type TEXT NOT NULL," +
                            "date TEXT NOT NULL," +
                            "time_slot TEXT NOT NULL," +
                            "therapist_pref TEXT" +
                            ")"
            );

            // ── Gym Access ────────────────────────────────────
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS gym_access (" +
                            "access_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "guest_name TEXT NOT NULL," +
                            "guest_id TEXT NOT NULL," +
                            "access_date TEXT NOT NULL," +
                            "session_type TEXT NOT NULL" +
                            ")"
            );

            // ── Pool Access ───────────────────────────────────
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS pool_access (" +
                            "access_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "guest_name TEXT NOT NULL," +
                            "guest_id TEXT NOT NULL," +
                            "date TEXT NOT NULL," +
                            "time_slot TEXT NOT NULL," +
                            "num_guests INTEGER NOT NULL" +
                            ")"
            );

            // ── Reservations ──────────────────────────────────
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS reservations (" +
                            "booking_ref TEXT PRIMARY KEY," +
                            "guest_id TEXT NOT NULL," +
                            "guest_name TEXT NOT NULL," +
                            "room_number TEXT NOT NULL," +
                            "checkin_date TEXT NOT NULL," +
                            "checkout_date TEXT NOT NULL," +
                            "status TEXT NOT NULL DEFAULT 'Pending'," +
                            "total_amount REAL," +
                            "created_at INTEGER NOT NULL DEFAULT 0" +
                            ")"
            );

            // ── Seed rooms ONLY if empty ──────────────────────
            ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) AS cnt FROM rooms"
            );
            if (rs.next() && rs.getInt("cnt") == 0) {
                stmt.execute(
                        "INSERT INTO rooms VALUES " +
                                // ── Floor 1 — Singles & Doubles ──
                                "('101','Single',5000,'Available')," +
                                "('102','Single',5000,'Available')," +
                                "('103','Single',5200,'Available')," +
                                "('104','Single',5200,'Available')," +
                                "('105','Double',8000,'Available')," +
                                "('106','Double',8000,'Available')," +
                                "('107','Double',8500,'Available')," +
                                // ── Floor 2 — Doubles & Deluxe ──
                                "('201','Double',8500,'Available')," +
                                "('202','Double',8500,'Available')," +
                                "('203','Deluxe',12000,'Available')," +
                                "('204','Deluxe',12000,'Available')," +
                                "('205','Deluxe',12500,'Available')," +
                                "('206','Deluxe',12500,'Available')," +
                                "('207','Family',15000,'Available')," +
                                // ── Floor 3 — Premium ──
                                "('301','Suite',18000,'Available')," +
                                "('302','Suite',18000,'Available')," +
                                "('303','Suite',19000,'Available')," +
                                "('304','Family',15000,'Available')," +
                                "('305','Family',15500,'Available')," +
                                "('306','Suite',20000,'Available')"
                );
            }

            System.out.println("Database ready.");

        } catch (SQLException e) {
            System.err.println("DB init error: " + e.getMessage());
        }
    }
}