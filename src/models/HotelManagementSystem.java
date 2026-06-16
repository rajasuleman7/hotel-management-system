package models;

import database.DatabaseManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.FileInputStream;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

//  CS3009 – Software Engineering | Spring 2026
//  Hotel Management System – The Lobby Lab
//
//  SPRINT 1: Front Desk Management
//            - View Available Rooms
//            - Guest Registration
//            - Registered Guests List
//            - Input Validation
//
//  SPRINT 2: Guest Leisure & Facility Management
//            - Spa Booking + List
//            - Gym Access + List
//            - Swimming Pool Access + List
//            - Facility Availability View
//
//  SPRINT 3: Room Reservation & Checkout Management
//            - Make Reservation
//            - Check In Guest
//            - Check Out & Invoice
//            - View All Reservations

public class HotelManagementSystem extends Application {

    // ── Colour Palette ────────────────────────────────────────
    private static final String BG     = "#050816";
    private static final String CARD   = "#0D1221";
    private static final String BORDER = "#1E293B";
    private static final String TEXT   = "#F8FAFC";
    private static final String MUTED  = "#9CA3AF";
    private static final String PURPLE = "#7C3AED";
    private static final String GREEN  = "#22C55E";
    private static final String BLUE   = "#3B82F6";
    private static final String ORANGE = "#F59E0B";
    private static final String RED    = "#EF4444";

    // ── Pool capacity (max persons in one slot at once) ───────
    private static final int POOL_SLOT_CAPACITY = 10;

    private BorderPane root;
    private VBox sidebarVBox;
    private HBox activeNav = null;

    // ═══════════════════════════════════════════════════════════
    //  APPLICATION ENTRY POINT
    // ═══════════════════════════════════════════════════════════
    @Override
    public void start(Stage stage) {
        DatabaseManager.initializeDatabase();

        root = new BorderPane();
        root.setLeft(buildSidebar());
        showScreen("Dashboard");

        Rectangle2D screenBounds =
                Screen.getPrimary().getVisualBounds();

        Scene scene = new Scene(root,
                screenBounds.getWidth(),
                screenBounds.getHeight());

        stage.setTitle("Hotel Management System – The Lobby Lab");
        stage.setScene(scene);
        stage.setX(screenBounds.getMinX());
        stage.setY(screenBounds.getMinY());
        stage.setWidth(screenBounds.getWidth());
        stage.setHeight(screenBounds.getHeight());
        stage.setMaximized(true);
        stage.setMinWidth(1200);
        stage.setMinHeight(600);
        stage.show();
    }

    // ═══════════════════════════════════════════════════════════
    //  SIDEBAR WITH BACKGROUND IMAGE
    // ═══════════════════════════════════════════════════════════
    private StackPane buildSidebar() {
        StackPane wrap = new StackPane();
        wrap.setMinWidth(280);
        wrap.setPrefWidth(280);
        wrap.setMaxWidth(280);

        // bg.png hotel image (graceful fallback if missing)
        ImageView bgImg = new ImageView();
        try {
            Image img = null;
            try {
                img = new Image(
                        new FileInputStream("src/models/bg.png"));
            } catch (Exception ex) {
                java.io.InputStream is =
                        getClass().getResourceAsStream("/models/bg.png");
                if (is != null) img = new Image(is);
            }
            if (img != null) {
                bgImg.setImage(img);
                bgImg.setPreserveRatio(false);
                bgImg.setSmooth(true);
                bgImg.setFitWidth(280);
                bgImg.fitHeightProperty().bind(wrap.heightProperty());
            }
        } catch (Exception ignored) {}

        // dark gradient overlay over bg image
        VBox overlay = new VBox();
        overlay.setMinWidth(280);
        overlay.setPrefWidth(280);
        overlay.setMaxWidth(280);
        overlay.setStyle("""
            -fx-background-color: linear-gradient(
                to bottom,
                rgba(2,6,23,0.82),
                rgba(2,6,23,0.75),
                rgba(15,23,42,0.94)
            );
        """);

        // nav content layer
        sidebarVBox = new VBox(4);
        sidebarVBox.setMinWidth(280);
        sidebarVBox.setPrefWidth(280);
        sidebarVBox.setPadding(new Insets(24, 20, 20, 20));

        // ── Logo ─────────────────────────────────────────────
        HBox logo = new HBox(13);
        logo.setAlignment(Pos.CENTER_LEFT);
        logo.setPadding(new Insets(0, 0, 16, 0));

        Label icon = new Label("🏨");
        icon.setStyle("""
            -fx-background-color: linear-gradient(
                to bottom right, #6D5DFB, #3B2ABF);
            -fx-text-fill: white;
            -fx-font-size: 20px;
            -fx-padding: 12 14;
            -fx-background-radius: 12;
        """);

        VBox tb = new VBox(2);
        tb.getChildren().addAll(
                lbl("HOTEL MANAGEMENT", 13, true, TEXT),
                lbl("The Lobby Lab",    11, false, "#94A3B8"));
        logo.getChildren().addAll(icon, tb);
        sidebarVBox.getChildren().add(logo);
        sidebarVBox.getChildren().add(hline());

        // ── Make sidebar scrollable for many items ────────────
        ScrollPane navScroll = new ScrollPane();
        VBox navContent = new VBox(4);

        navContent.getChildren().add(secLbl("MAIN"));
        addNav(navContent, "⌂", "Dashboard",            "Dashboard");
        addNav(navContent, "▣", "View Available Rooms", "Rooms");
        addNav(navContent, "♙", "Guest Registration",   "GuestReg");
        addNav(navContent, "☷", "Registered Guests",    "GuestsList");

        navContent.getChildren().add(secLbl("FACILITIES"));
        addNav(navContent, "◈", "Spa Booking",           "Spa");
        addNav(navContent, "◉", "Gym Access",            "Gym");
        addNav(navContent, "◌", "Swimming Pool Access",  "Pool");
        addNav(navContent, "▦", "Facility Availability", "Facility");

        navContent.getChildren().add(secLbl("OPERATIONS"));
        addNav(navContent, "▤", "Make Reservation",      "Reservation");
        addNav(navContent, "✓", "Check In Guest",        "CheckIn");
        addNav(navContent, "◧", "Check Out & Invoice",   "CheckOut");
        addNav(navContent, "▥", "View All Reservations", "AllRes");

        navScroll.setContent(navContent);
        navScroll.setFitToWidth(true);
        navScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        navScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        navScroll.setStyle(
                "-fx-background:transparent;" +
                        "-fx-background-color:transparent;");
        VBox.setVgrow(navScroll, Priority.ALWAYS);
        sidebarVBox.getChildren().add(navScroll);
        sidebarVBox.getChildren().add(hline());

        // ── Admin Badge ───────────────────────────────────────
        HBox admin = new HBox(12);
        admin.setAlignment(Pos.CENTER_LEFT);
        admin.setPadding(new Insets(12, 0, 4, 0));

        Label av = new Label("AD");
        av.setStyle("""
            -fx-background-color: linear-gradient(
                to right,#6D5DFB,#3B82F6);
            -fx-text-fill:white; -fx-font-size:13px;
            -fx-font-weight:bold; -fx-padding:9 11;
            -fx-background-radius:50;
        """);

        VBox ut = new VBox(2);
        ut.getChildren().addAll(
                lbl("Admin User",     13, true,  TEXT),
                lbl("Receptionist",   11, false, "#94A3B8"));
        admin.getChildren().addAll(av, ut);
        sidebarVBox.getChildren().add(admin);

        // store nav items inside navContent for highlight logic
        sidebarVBox.setUserData(navContent);

        wrap.getChildren().addAll(bgImg, overlay, sidebarVBox);
        return wrap;
    }

    private void addNav(VBox parent, String ico,
                        String text, String screen) {
        HBox item = new HBox(14);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(11, 14, 11, 14));
        item.setStyle(navNormal());
        item.setUserData(screen);

        Label i = lbl(ico,  15, true,  "#CBD5E1");
        Label t = lbl(text, 13, false, "#CBD5E1");
        item.getChildren().addAll(i, t);

        item.setOnMouseEntered(e -> {
            if (item != activeNav) item.setStyle(navHover());
        });
        item.setOnMouseExited(e -> {
            if (item != activeNav) item.setStyle(navNormal());
        });
        item.setOnMouseClicked(e -> showScreen(screen));
        parent.getChildren().add(item);
    }

    // ═══════════════════════════════════════════════════════════
    //  SCREEN ROUTER
    // ═══════════════════════════════════════════════════════════
    private void showScreen(String screen) {
        // update sidebar highlight
        VBox navContent = (VBox) sidebarVBox.getUserData();
        if (navContent != null) {
            for (javafx.scene.Node n : navContent.getChildren()) {
                if (n instanceof HBox hb &&
                        hb.getUserData() instanceof String s) {
                    if (s.equals(screen)) {
                        if (activeNav != null)
                            activeNav.setStyle(navNormal());
                        hb.setStyle(navActive());
                        activeNav = hb;
                        hb.getChildren().forEach(c -> {
                            if (c instanceof Label l) {
                                l.setTextFill(Color.WHITE);
                                l.setFont(Font.font("Segoe UI",
                                        FontWeight.BOLD,
                                        l.getFont().getSize()));
                            }
                        });
                    } else {
                        hb.setStyle(navNormal());
                        hb.getChildren().forEach(c -> {
                            if (c instanceof Label l) {
                                l.setTextFill(Color.web("#CBD5E1"));
                                l.setFont(Font.font("Segoe UI",
                                        FontWeight.NORMAL,
                                        l.getFont().getSize()));
                            }
                        });
                    }
                }
            }
        }

        root.setCenter(switch (screen) {
            // ── Sprint 1 ──────────────────────────────────────
            case "Rooms"       -> buildRoomsScreen();
            case "GuestReg"    -> buildGuestRegScreen();
            case "GuestsList"  -> buildGuestsListScreen();
            // ── Sprint 2 ──────────────────────────────────────
            case "Spa"         -> buildSpaScreen();
            case "Gym"         -> buildGymScreen();
            case "Pool"        -> buildPoolScreen();
            case "Facility"    -> buildFacilityScreen();
            // ── Sprint 3 ──────────────────────────────────────
            case "Reservation" -> buildReservationScreen();
            case "CheckIn"     -> buildCheckInScreen();
            case "CheckOut"    -> buildCheckOutScreen();
            case "AllRes"      -> buildAllResScreen();
            // ── Dashboard ─────────────────────────────────────
            default            -> buildDashboard();
        });
    }

    // ═══════════════════════════════════════════════════════════
    //  DASHBOARD  (shows live DB stats + charts)
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildDashboard() {
        VBox page = new VBox(16);
        page.setPadding(new Insets(18, 32, 22, 32));
        page.setStyle("-fx-background-color:" + BG + ";");

        page.getChildren().add(buildTopBar());

        // heading
        VBox heading = new VBox(5);
        heading.getChildren().addAll(
                lbl("Welcome back, Admin 👋", 26, true, TEXT),
                lbl("Here's what's happening with your hotel today.",
                        14, false, MUTED));
        page.getChildren().add(heading);

        // ── Live stat cards (all from DB) ─────────────────────
        int[] s = liveStats();
        int totalRooms = s[4];
        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                statCard("▣", "Total Reservations",
                        String.valueOf(s[2]), "All time bookings",   PURPLE),
                statCard("▰", "Available Rooms",
                        String.valueOf(s[0]),
                        "of " + totalRooms + " rooms free",          GREEN),
                statCard("♟", "Registered Guests",
                        String.valueOf(s[1]), "In system",           BLUE),
                statCard("✓", "Checked In Now",
                        String.valueOf(s[3]), "Active stays",        ORANGE)
        );
        for (javafx.scene.Node n : stats.getChildren())
            HBox.setHgrow(n, Priority.ALWAYS);
        page.getChildren().add(stats);

        // ── Charts row ────────────────────────────────────────
        HBox middle = new HBox(16);
        VBox chart  = occupancyCard();
        VBox recent = recentReservationsCard();
        HBox.setHgrow(chart,  Priority.ALWAYS);
        HBox.setHgrow(recent, Priority.ALWAYS);
        middle.getChildren().addAll(chart, recent);
        page.getChildren().add(middle);

        // ── Room status + Revenue row ─────────────────────────
        HBox bottom = new HBox(16);
        VBox rooms   = roomStatusCard();
        VBox revenue = revenueCard();
        HBox.setHgrow(rooms,   Priority.ALWAYS);
        HBox.setHgrow(revenue, Priority.ALWAYS);
        bottom.getChildren().addAll(rooms, revenue);
        page.getChildren().add(bottom);

        ScrollPane sp = new ScrollPane(page);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setStyle("-fx-background:" + BG +
                ";-fx-background-color:" + BG + ";");
        return sp;
    }

    // ── Live DB stats helper ──────────────────────────────────
    //    [0] available  [1] guests  [2] reservations
    //    [3] checked-in [4] total rooms
    private int[] liveStats() {
        int[] s = new int[5];
        try (Connection c = DatabaseManager.getConnection();
             Statement st = c.createStatement()) {
            ResultSet r;
            r = st.executeQuery(
                    "SELECT COUNT(*) FROM rooms WHERE status='Available'");
            if (r.next()) s[0] = r.getInt(1);
            r = st.executeQuery("SELECT COUNT(*) FROM guests");
            if (r.next()) s[1] = r.getInt(1);
            r = st.executeQuery("SELECT COUNT(*) FROM reservations");
            if (r.next()) s[2] = r.getInt(1);
            r = st.executeQuery(
                    "SELECT COUNT(*) FROM reservations " +
                            "WHERE status='Checked In'");
            if (r.next()) s[3] = r.getInt(1);
            r = st.executeQuery("SELECT COUNT(*) FROM rooms");
            if (r.next()) s[4] = r.getInt(1);
        } catch (SQLException ignored) {}
        return s;
    }

    private HBox buildTopBar() {
        HBox top = new HBox(20);
        top.setAlignment(Pos.CENTER_LEFT);
        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);

        Label date = lbl(
                new SimpleDateFormat("EEEE, MMM d, yyyy")
                        .format(new Date()),
                13, false, MUTED);

        Label time = lbl(
                new SimpleDateFormat("hh:mm a")
                        .format(new Date()),
                13, true, "#C4B5FD");
        time.setPadding(new Insets(9, 16, 9, 16));
        time.setStyle("""
            -fx-background-color:#15122B;
            -fx-text-fill:#C4B5FD;
            -fx-background-radius:9;
        """);

        top.getChildren().addAll(grow, date, time);
        return top;
    }

    private VBox statCard(String icon, String title,
                          String number, String change,
                          String color) {
        VBox card = cardBase();
        card.setPrefHeight(115);
        HBox top = new HBox(14);
        top.setAlignment(Pos.CENTER_LEFT);

        Label ic = lbl(icon, 22, true, TEXT);
        ic.setAlignment(Pos.CENTER);
        ic.setMinSize(50, 50);
        ic.setStyle("""
            -fx-background-color:%s33;
            -fx-text-fill:white;
            -fx-background-radius:12;
        """.formatted(color));

        VBox data = new VBox(5);
        data.getChildren().addAll(
                lbl(title,  11, false, "#D1D5DB"),
                lbl(number, 26, true,  TEXT),
                lbl(change, 11, false, "#4ADE80"));
        top.getChildren().addAll(ic, data);
        card.getChildren().add(top);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private VBox occupancyCard() {
        VBox card = cardBase();
        card.setPrefHeight(275);
        card.getChildren().add(
                sectionHeader("Occupancy Overview", "This Week"));

        Pane graph = new Pane();
        graph.setPrefHeight(220);

        // grid lines
        for (int i = 0; i <= 4; i++) {
            Line h = new Line(45, 28 + i * 44, 490, 28 + i * 44);
            h.setStroke(Color.web("#1E293B"));
            graph.getChildren().add(h);
        }
        // y-axis labels
        String[] yL = {"100%","75%","50%","25%","0%"};
        for (int i = 0; i < yL.length; i++) {
            Label l = lbl(yL[i], 10, false, "#CBD5E1");
            l.setLayoutX(0);
            l.setLayoutY(20 + i * 44);
            graph.getChildren().add(l);
        }
        // line chart points
        double[][] pts = {
                {58,138},{130,114},{202,140},{274,78},
                {346,112},{418,90},{480,74}
        };
        Polyline line = new Polyline();
        for (double[] p : pts) line.getPoints().addAll(p[0], p[1]);
        line.setStroke(Color.web(PURPLE));
        line.setStrokeWidth(3);
        line.setFill(null);

        Polygon fill = new Polygon();
        fill.getPoints().addAll(58.0, 204.0);
        for (double[] p : pts) fill.getPoints().addAll(p[0], p[1]);
        fill.getPoints().addAll(480.0, 204.0);
        fill.setFill(Color.web("#6D28D933"));

        graph.getChildren().addAll(fill, line);
        for (double[] p : pts) {
            Circle c = new Circle(p[0], p[1], 4,
                    Color.web("#8B5CF6"));
            graph.getChildren().add(c);
        }
        // x-axis labels
        String[] days = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};
        for (int i = 0; i < days.length; i++) {
            Label m = lbl(days[i], 10, false, "#CBD5E1");
            m.setLayoutX(44 + i * 72);
            m.setLayoutY(210);
            graph.getChildren().add(m);
        }
        card.getChildren().add(graph);
        return card;
    }

    // ── Recent Reservations card — live from DB ───────────────
    private VBox recentReservationsCard() {
        VBox card = cardBase();
        card.setPrefHeight(275);
        card.getChildren().add(
                sectionHeader("Recent Reservations", "View All →"));

        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(
                     "SELECT guest_name,room_number,checkin_date," +
                             "checkout_date,status FROM reservations " +
                             "ORDER BY created_at DESC LIMIT 5")) {
            int count = 0;
            while (r.next()) {
                String status = r.getString("status");
                String color  = switch (status) {
                    case "Checked In","Completed" -> GREEN;
                    case "Pending"                -> ORANGE;
                    case "Cancelled"              -> RED;
                    default                       -> BLUE;
                };
                String name = r.getString("guest_name");
                if (name == null || name.isEmpty()) name = "?";
                card.getChildren().add(reservationRow(
                        name,
                        r.getString("room_number"),
                        r.getString("checkin_date") + " → " +
                                r.getString("checkout_date"),
                        status, color));
                count++;
            }
            if (count == 0)
                card.getChildren().add(
                        lbl("No reservations yet.", 13, false, MUTED));
        } catch (SQLException ignored) {
            card.getChildren().add(
                    lbl("Could not load data.", 13, false, MUTED));
        }
        return card;
    }

    private HBox reservationRow(String name, String room,
                                String date, String status,
                                String color) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(7, 0, 7, 0));

        // Safe initial char
        String initial = (name == null || name.isEmpty())
                ? "?" : String.valueOf(name.charAt(0)).toUpperCase();
        Label av = lbl(initial, 12, true, TEXT);
        av.setMinSize(32, 32);
        av.setAlignment(Pos.CENTER);
        av.setStyle("""
            -fx-background-color:#1E293B;
            -fx-background-radius:50;
        """);

        VBox info = new VBox(2);
        info.getChildren().addAll(
                lbl(name, 12, true,  TEXT),
                lbl(room, 11, false, MUTED));

        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);

        Label d = lbl(date, 10, false, "#CBD5E1");

        Label tag = lbl(status, 10, true, color);
        tag.setPadding(new Insets(4, 10, 4, 10));
        tag.setStyle("""
            -fx-background-color:%s22;
            -fx-text-fill:%s;
            -fx-background-radius:5;
        """.formatted(color, color));

        row.getChildren().addAll(av, info, grow, d, tag);
        return row;
    }

    // ── Room status card — live from DB ───────────────────────
    private VBox roomStatusCard() {
        VBox card = cardBase();
        card.setPrefHeight(175);
        card.getChildren().add(
                sectionHeader("Room Status", "View All"));

        int total = 0, avail = 0, booked = 0;
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement()) {
            ResultSet r = s.executeQuery(
                    "SELECT COUNT(*) FROM rooms");
            if (r.next()) total = r.getInt(1);
            r = s.executeQuery(
                    "SELECT COUNT(*) FROM rooms WHERE status='Available'");
            if (r.next()) avail = r.getInt(1);
            r = s.executeQuery(
                    "SELECT COUNT(*) FROM rooms WHERE status='Booked'");
            if (r.next()) booked = r.getInt(1);
        } catch (SQLException ignored) {}

        HBox row = new HBox(12);
        row.getChildren().addAll(
                miniRoom("▰", "Total Rooms", String.valueOf(total),         PURPLE),
                miniRoom("✓", "Available",   String.valueOf(avail),         GREEN),
                miniRoom("◧", "Booked",      String.valueOf(booked),        ORANGE),
                miniRoom("◨", "Checked In",  String.valueOf(liveStats()[3]), BLUE)
        );
        card.getChildren().add(row);
        return card;
    }

    private VBox miniRoom(String icon, String title,
                          String value, String color) {
        VBox box = new VBox(7);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(14));
        box.setStyle("""
            -fx-background-color:%s22;
            -fx-background-radius:11;
            -fx-border-color:%s44;
            -fx-border-radius:11;
        """.formatted(color, color));
        box.getChildren().addAll(
                lbl(icon,  20, true,  color),
                lbl(title, 11, false, "#E5E7EB"),
                lbl(value, 22, true,  TEXT));
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    // ── Revenue card — live from DB ───────────────────────────
    private VBox revenueCard() {
        VBox card = cardBase();
        card.setPrefHeight(190);
        card.getChildren().add(
                sectionHeader("Revenue Overview", "This Month"));

        double rev = 0;
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(
                     "SELECT COALESCE(SUM(total_amount),0) FROM reservations " +
                             "WHERE status='Completed'")) {
            if (r.next()) rev = r.getDouble(1);
        } catch (SQLException ignored) {}

        HBox content = new HBox(28);
        content.setAlignment(Pos.CENTER_LEFT);

        VBox left = new VBox(7);
        left.getChildren().addAll(
                lbl("PKR " + String.format("%,.0f", rev),
                        26, true, TEXT),
                lbl("Completed Checkouts", 12, false, "#E5E7EB"),
                lbl("Total revenue from checkouts",
                        11, false, MUTED));

        // donut chart
        StackPane donut = new StackPane();
        donut.setMinSize(100, 100);
        Circle outer = new Circle(46);
        outer.setFill(Color.TRANSPARENT);
        outer.setStroke(Color.web(PURPLE));
        outer.setStrokeWidth(13);
        Circle cut = new Circle(31);
        cut.setFill(Color.web(CARD));
        Label pct = lbl(rev > 0 ? "✓" : "—", 20, true, TEXT);
        donut.getChildren().addAll(outer, cut, pct);

        VBox legend = new VBox(10);
        legend.getChildren().addAll(
                legendRow("Completed",  "Checkouts",    PURPLE),
                legendRow("Pending",    "Reservations", ORANGE),
                legendRow("Active",     "Stays",        GREEN));

        content.getChildren().addAll(left, donut, legend);
        card.getChildren().add(content);
        return card;
    }

    private HBox legendRow(String name, String sub, String color) {
        HBox row = new HBox(9);
        row.setAlignment(Pos.CENTER_LEFT);
        Circle dot = new Circle(4, Color.web(color));
        VBox txt = new VBox(1);
        txt.getChildren().addAll(
                lbl(name, 11, true,  TEXT),
                lbl(sub,  10, false, MUTED));
        row.getChildren().addAll(dot, txt);
        row.setPrefWidth(170);
        return row;
    }

    // ═══════════════════════════════════════════════════════════
    //  SPRINT 1 — VIEW AVAILABLE ROOMS
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildRoomsScreen() {
        VBox page = screenPage();
        page.getChildren().add(pageHeader(
                "View Available Rooms",
                "Real-time room inventory with availability status.",
                "Sprint 1", GREEN));

        // room table with filter
        String[] cols = {"Room No","Room Type","Price (PKR)","Status"};
        TableView<ObservableList<String>> table = buildTable(cols);
        styleStatusCol(table, 3);

        ComboBox<String> filter = cbx(
                "All Rooms","Available Only","Booked Only");
        Button showBtn = primaryBtn("Show Rooms");

        Runnable load = () -> {
            table.getItems().clear();
            String sql = switch (filter.getValue()) {
                case "Available Only" ->
                        "SELECT * FROM rooms WHERE status='Available' ORDER BY room_number";
                case "Booked Only" ->
                        "SELECT * FROM rooms WHERE status='Booked' ORDER BY room_number";
                default -> "SELECT * FROM rooms ORDER BY room_number";
            };
            try (Connection c = DatabaseManager.getConnection();
                 Statement s = c.createStatement();
                 ResultSet r = s.executeQuery(sql)) {
                while (r.next())
                    table.getItems().add(
                            FXCollections.observableArrayList(
                                    r.getString("room_number"),
                                    r.getString("room_type"),
                                    "PKR " + r.getInt("price"),
                                    r.getString("status")));
            } catch (SQLException e) { showAlert(e.getMessage()); }
        };
        showBtn.setOnAction(e -> load.run());
        load.run();

        page.getChildren().addAll(
                toolbar(lbl("  Filter:", 13, false, MUTED),
                        filter, showBtn),
                table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return scrollWrap(page);
    }

    // ═══════════════════════════════════════════════════════════
    //  SPRINT 1 — GUEST REGISTRATION
    //  (cleaned: no room type / check-in / check-out — those
    //   belong to reservations, not registration)
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildGuestRegScreen() {
        VBox page = screenPage();
        page.getChildren().add(pageHeader(
                "Guest Registration",
                "Capture guest profile details with full input validation.",
                "Sprint 1", GREEN));

        VBox form = formCard();
        TextField fName  = tf("Full name");
        TextField fCnic  = tf("e.g. 12345-1234567-1");
        TextField fPhone = tf("e.g. 03001234567");
        TextField fEmail = tf("guest@email.com");

        form.getChildren().addAll(
                fr("Guest Name",      fName),
                fr("CNIC / Guest ID", fCnic),
                fr("Phone Number",    fPhone),
                fr("Email Address",   fEmail));

        Button btn = primaryBtn("Register Guest");
        Label  res = resLbl();

        btn.setOnAction(e -> {
            String name  = fName.getText().trim();
            String cnic  = fCnic.getText().trim();
            String phone = fPhone.getText().trim();
            String email = fEmail.getText().trim();

            if (anyEmpty(name, cnic, phone, email)) {
                err(res, "All fields are required."); return; }
            if (!isValidName(name)) {
                err(res, "Name must contain only letters and spaces, minimum 3 characters."); return; }
            if (!isValidCNIC(cnic)) {
                err(res, "CNIC must be in format 12345-1234567-1."); return; }
            if (!isValidPhone(phone)) {
                err(res, "Phone must be 11 digits and start with 03."); return; }
            if (!isValidEmail(email)) {
                err(res, "Invalid email format."); return; }

            // duplicate CNIC guard
            try (Connection c = DatabaseManager.getConnection();
                 PreparedStatement chk = c.prepareStatement(
                         "SELECT COUNT(*) FROM guests WHERE cnic=?")) {
                chk.setString(1, cnic);
                ResultSet r = chk.executeQuery();
                if (r.next() && r.getInt(1) > 0) {
                    err(res, "A guest with this CNIC is already registered."); return;
                }
            } catch (SQLException ex) {
                err(res, ex.getMessage()); return;
            }

            String id = "G-" + System.currentTimeMillis();
            try (Connection c = DatabaseManager.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "INSERT INTO guests(guest_id,name,cnic,phone,email) " +
                                 "VALUES(?,?,?,?,?)")) {
                ps.setString(1, id);
                ps.setString(2, name);
                ps.setString(3, cnic);
                ps.setString(4, phone);
                ps.setString(5, email);
                ps.executeUpdate();
                ok(res, "Guest registered! ID: " + id);
                fName.clear(); fCnic.clear();
                fPhone.clear(); fEmail.clear();
            } catch (SQLException ex) {
                err(res, ex.getMessage());
            }
        });

        page.getChildren().addAll(form, botRow(btn, res));
        return scrollWrap(page);
    }

    // ═══════════════════════════════════════════════════════════
    //  SPRINT 1 — REGISTERED GUESTS LIST (with delete)
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildGuestsListScreen() {
        VBox page = screenPage();
        page.getChildren().add(pageHeader(
                "Registered Guests",
                "View registered guest profiles and remove records when needed.",
                "Sprint 1", GREEN));

        TableView<ObservableList<String>> table = buildTable(
                "Guest ID", "Name", "CNIC", "Phone", "Email");

        Runnable load = () -> {
            table.getItems().clear();
            try (Connection c = DatabaseManager.getConnection();
                 Statement s = c.createStatement();
                 ResultSet r = s.executeQuery(
                         "SELECT guest_id,name,cnic,phone,email " +
                                 "FROM guests ORDER BY guest_id DESC")) {
                while (r.next()) {
                    table.getItems().add(FXCollections.observableArrayList(
                            r.getString("guest_id"),
                            r.getString("name"),
                            r.getString("cnic"),
                            r.getString("phone"),
                            r.getString("email")));
                }
            } catch (SQLException e) { showAlert(e.getMessage()); }
        };

        Button delete = dangerBtn("🗑  Delete Selected Guest");
        delete.setOnAction(e -> {
            ObservableList<String> selected =
                    table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Select a guest first."); return;
            }
            String guestId = selected.get(0);
            String guestName = selected.get(1);

            if (!confirm("Delete guest \"" + guestName + "\" (" + guestId + ")?\n\n" +
                    "This cannot be undone.")) return;

            try (Connection c = DatabaseManager.getConnection()) {
                // block delete if guest has active reservations
                PreparedStatement chk = c.prepareStatement(
                        "SELECT COUNT(*) FROM reservations " +
                                "WHERE guest_id=? AND status IN ('Pending','Checked In')");
                chk.setString(1, guestId);
                ResultSet r = chk.executeQuery();
                if (r.next() && r.getInt(1) > 0) {
                    showAlert("Cannot delete: guest has active reservations.\n" +
                            "Cancel or check out the reservation first.");
                    return;
                }

                // also clean up any facility bookings for the guest
                try (PreparedStatement d1 = c.prepareStatement(
                        "DELETE FROM spa_bookings WHERE guest_id=?")) {
                    d1.setString(1, guestId); d1.executeUpdate();
                }
                try (PreparedStatement d2 = c.prepareStatement(
                        "DELETE FROM gym_access WHERE guest_id=?")) {
                    d2.setString(1, guestId); d2.executeUpdate();
                }
                try (PreparedStatement d3 = c.prepareStatement(
                        "DELETE FROM pool_access WHERE guest_id=?")) {
                    d3.setString(1, guestId); d3.executeUpdate();
                }

                try (PreparedStatement del = c.prepareStatement(
                        "DELETE FROM guests WHERE guest_id=?")) {
                    del.setString(1, guestId);
                    del.executeUpdate();
                }
                load.run();
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        });

        Button refresh = secondaryBtn("↻  Refresh");
        refresh.setOnAction(e -> load.run());
        load.run();

        page.getChildren().addAll(toolbar(refresh, delete), table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return scrollWrap(page);
    }

    // ═══════════════════════════════════════════════════════════
    //  SPRINT 2 — SPA BOOKING (with stay-window validation)
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildSpaScreen() {
        VBox page = screenPage();
        page.getChildren().add(pageHeader(
                "Spa Booking",
                "Book wellness appointments within the guest's stay period.",
                "Sprint 2", ORANGE));

        VBox form = formCard();
        TextField fName = tf("Guest name");
        TextField fId   = tf("Guest ID (e.g. G-1234567890)");
        ComboBox<String> fSvc = cbx(
                "Massage", "Facial", "Body Therapy", "Aromatherapy");
        TextField fDate = tf("DD-MM-YYYY (must be within stay)");
        ComboBox<String> fSlot = cbx(
                "10:00 AM - 11:00 AM", "11:00 AM - 12:00 PM",
                "2:00 PM - 3:00 PM",   "4:00 PM - 5:00 PM");
        ComboBox<String> fTh = cbx(
                "No Preference", "Male Therapist", "Female Therapist");

        form.getChildren().addAll(
                fr("Guest Name",           fName),
                fr("Guest ID",             fId),
                fr("Service Type",         fSvc),
                fr("Date",                 fDate),
                fr("Time Slot",            fSlot),
                fr("Therapist Preference", fTh));

        Button book   = primaryBtn("Book Spa Appointment");
        Button viewAll = secondaryBtn("📋  View All Spa Bookings");
        Label  res    = resLbl();

        book.setOnAction(e -> {
            String name = fName.getText().trim();
            String gId  = fId.getText().trim();
            String date = fDate.getText().trim();

            if (anyEmpty(name, gId, date)) {
                err(res, "Name, Guest ID and date are required."); return; }
            if (!isValidName(name)) {
                err(res, "Guest name must contain only letters and spaces."); return; }
            if (!isValidGuestId(gId)) {
                err(res, "Invalid Guest ID format. Example: G-1234567890"); return; }
            if (!guestExists(gId)) {
                err(res, "Guest ID does not exist. Register guest first."); return; }
            if (!isValidDate(date)) {
                err(res, "Date must be valid and in DD-MM-YYYY format."); return; }
            if (!dateIsWithinActiveStay(gId, date)) {
                err(res, "Date must fall within the guest's active reservation period."); return; }

            try (Connection c = DatabaseManager.getConnection()) {
                PreparedStatement chk = c.prepareStatement(
                        "SELECT COUNT(*) FROM spa_bookings " +
                                "WHERE date=? AND time_slot=?");
                chk.setString(1, date);
                chk.setString(2, fSlot.getValue());
                ResultSet r = chk.executeQuery();
                if (r.next() && r.getInt(1) > 0) {
                    err(res, "Slot already booked for this date."); return; }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO spa_bookings(guest_name,guest_id," +
                                "service_type,date,time_slot,therapist_pref)" +
                                "VALUES(?,?,?,?,?,?)")) {
                    ps.setString(1, name);
                    ps.setString(2, gId);
                    ps.setString(3, fSvc.getValue());
                    ps.setString(4, date);
                    ps.setString(5, fSlot.getValue());
                    ps.setString(6, fTh.getValue());
                    ps.executeUpdate();
                }
                ok(res, "Spa appointment confirmed!");
                fName.clear(); fId.clear(); fDate.clear();
            } catch (SQLException ex) {
                err(res, ex.getMessage());
            }
        });

        viewAll.setOnAction(e -> showSpaBookingsDialog());

        page.getChildren().addAll(form, botRow(book, res),
                toolbar(viewAll));
        return scrollWrap(page);
    }

    private void showSpaBookingsDialog() {
        Stage dlg = new Stage();
        dlg.setTitle("All Spa Bookings");
        VBox v = screenPage();
        v.setPadding(new Insets(20));
        v.getChildren().add(lbl("Spa Bookings", 18, true, TEXT));

        TableView<ObservableList<String>> t = buildTable(
                "Booking ID", "Guest Name", "Guest ID",
                "Service", "Date", "Time Slot", "Therapist");
        Runnable load = () -> {
            t.getItems().clear();
            try (Connection c = DatabaseManager.getConnection();
                 Statement s = c.createStatement();
                 ResultSet r = s.executeQuery(
                         "SELECT booking_id,guest_name,guest_id," +
                                 "service_type,date,time_slot,therapist_pref " +
                                 "FROM spa_bookings ORDER BY booking_id DESC")) {
                while (r.next())
                    t.getItems().add(FXCollections.observableArrayList(
                            String.valueOf(r.getInt(1)), r.getString(2),
                            r.getString(3), r.getString(4),
                            r.getString(5), r.getString(6),
                            r.getString(7)));
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        };

        Button del = dangerBtn("🗑  Delete Selected");
        del.setOnAction(e -> {
            ObservableList<String> sel = t.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select a booking first."); return; }
            if (!confirm("Delete spa booking #" + sel.get(0) + "?")) return;
            try (Connection c = DatabaseManager.getConnection();
                 PreparedStatement p = c.prepareStatement(
                         "DELETE FROM spa_bookings WHERE booking_id=?")) {
                p.setInt(1, Integer.parseInt(sel.get(0)));
                p.executeUpdate();
                load.run();
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        });

        Button refresh = secondaryBtn("↻  Refresh");
        refresh.setOnAction(e -> load.run());
        load.run();

        v.getChildren().addAll(toolbar(refresh, del), t);
        VBox.setVgrow(t, Priority.ALWAYS);

        Scene s = new Scene(v, 1000, 600);
        dlg.setScene(s);
        dlg.show();
    }

    // ═══════════════════════════════════════════════════════════
    //  SPRINT 2 — GYM ACCESS (date-based, within stay)
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildGymScreen() {
        VBox page = screenPage();
        page.getChildren().add(pageHeader(
                "Gym Access Scheduling",
                "Assign gym sessions on dates within the guest's stay.",
                "Sprint 2", ORANGE));

        VBox form = formCard();
        TextField fName = tf("Guest name");
        TextField fId   = tf("Guest ID");
        TextField fDate = tf("DD-MM-YYYY (must be within stay)");
        ComboBox<String> fSess = cbx(
                "Morning", "Afternoon", "Evening", "Full Day");

        form.getChildren().addAll(
                fr("Guest Name",   fName),
                fr("Guest ID",     fId),
                fr("Access Date",  fDate),
                fr("Session Type", fSess));

        Button assign = primaryBtn("Assign Gym Access");
        Button viewAll = secondaryBtn("📋  View All Gym Access");
        Label  res = resLbl();

        assign.setOnAction(e -> {
            String name = fName.getText().trim();
            String gId  = fId.getText().trim();
            String date = fDate.getText().trim();

            if (anyEmpty(name, gId, date)) {
                err(res, "All fields are required."); return; }
            if (!isValidName(name)) {
                err(res, "Guest name must contain only letters and spaces."); return; }
            if (!isValidGuestId(gId)) {
                err(res, "Invalid Guest ID format. Example: G-1234567890"); return; }
            if (!guestExists(gId)) {
                err(res, "Guest ID does not exist. Register guest first."); return; }
            if (!isValidDate(date)) {
                err(res, "Date must be valid and in DD-MM-YYYY format."); return; }
            if (!dateIsWithinActiveStay(gId, date)) {
                err(res, "Date must fall within the guest's active reservation period."); return; }

            try (Connection c = DatabaseManager.getConnection()) {
                PreparedStatement chk = c.prepareStatement(
                        "SELECT COUNT(*) FROM gym_access " +
                                "WHERE guest_id=? AND access_date=? AND session_type=?");
                chk.setString(1, gId);
                chk.setString(2, date);
                chk.setString(3, fSess.getValue());
                ResultSet r = chk.executeQuery();
                if (r.next() && r.getInt(1) > 0) {
                    err(res, "Already assigned for this date and session."); return; }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO gym_access(guest_name,guest_id," +
                                "access_date,session_type) VALUES(?,?,?,?)")) {
                    ps.setString(1, name);
                    ps.setString(2, gId);
                    ps.setString(3, date);
                    ps.setString(4, fSess.getValue());
                    ps.executeUpdate();
                }
                ok(res, "Gym access assigned!");
                fName.clear(); fId.clear(); fDate.clear();
            } catch (SQLException ex) {
                err(res, ex.getMessage());
            }
        });

        viewAll.setOnAction(e -> showGymBookingsDialog());

        page.getChildren().addAll(form, botRow(assign, res),
                toolbar(viewAll));
        return scrollWrap(page);
    }

    private void showGymBookingsDialog() {
        Stage dlg = new Stage();
        dlg.setTitle("All Gym Access Records");
        VBox v = screenPage();
        v.setPadding(new Insets(20));
        v.getChildren().add(lbl("Gym Access Records", 18, true, TEXT));

        TableView<ObservableList<String>> t = buildTable(
                "Access ID", "Guest Name", "Guest ID",
                "Access Date", "Session Type");
        Runnable load = () -> {
            t.getItems().clear();
            try (Connection c = DatabaseManager.getConnection();
                 Statement s = c.createStatement();
                 ResultSet r = s.executeQuery(
                         "SELECT access_id,guest_name,guest_id," +
                                 "access_date,session_type " +
                                 "FROM gym_access ORDER BY access_id DESC")) {
                while (r.next())
                    t.getItems().add(FXCollections.observableArrayList(
                            String.valueOf(r.getInt(1)), r.getString(2),
                            r.getString(3), r.getString(4), r.getString(5)));
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        };

        Button del = dangerBtn("🗑  Delete Selected");
        del.setOnAction(e -> {
            ObservableList<String> sel = t.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select a record first."); return; }
            if (!confirm("Delete gym access #" + sel.get(0) + "?")) return;
            try (Connection c = DatabaseManager.getConnection();
                 PreparedStatement p = c.prepareStatement(
                         "DELETE FROM gym_access WHERE access_id=?")) {
                p.setInt(1, Integer.parseInt(sel.get(0)));
                p.executeUpdate();
                load.run();
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        });

        Button refresh = secondaryBtn("↻  Refresh");
        refresh.setOnAction(e -> load.run());
        load.run();

        v.getChildren().addAll(toolbar(refresh, del), t);
        VBox.setVgrow(t, Priority.ALWAYS);

        Scene s = new Scene(v, 950, 600);
        dlg.setScene(s);
        dlg.show();
    }

    // ═══════════════════════════════════════════════════════════
    //  SPRINT 2 — POOL ACCESS (with capacity + stay-window)
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildPoolScreen() {
        VBox page = screenPage();
        page.getChildren().add(pageHeader(
                "Swimming Pool Access",
                "Schedule pool sessions with per-slot capacity check.",
                "Sprint 2", ORANGE));

        VBox form = formCard();
        TextField fName = tf("Guest name");
        TextField fId   = tf("Guest ID");
        TextField fDate = tf("DD-MM-YYYY (must be within stay)");
        ComboBox<String> fSlot = cbx(
                "9:00 AM - 10:00 AM", "10:00 AM - 11:00 AM",
                "4:00 PM - 5:00 PM",  "5:00 PM - 6:00 PM");
        TextField fG = tf("1-10");

        form.getChildren().addAll(
                fr("Guest Name",       fName),
                fr("Guest ID",         fId),
                fr("Date",             fDate),
                fr("Time Slot",        fSlot),
                fr("Number of Guests", fG));

        Button confirm = primaryBtn("Confirm Pool Access");
        Button viewAll = secondaryBtn("📋  View All Pool Records");
        Label  res = resLbl();

        confirm.setOnAction(e -> {
            String name = fName.getText().trim();
            String gId  = fId.getText().trim();
            String date = fDate.getText().trim();
            String gc   = fG.getText().trim();

            if (anyEmpty(name, gId, date, gc)) {
                err(res, "All fields are required."); return; }
            if (!isValidName(name)) {
                err(res, "Guest name must contain only letters and spaces."); return; }
            if (!isValidGuestId(gId)) {
                err(res, "Invalid Guest ID format. Example: G-1234567890"); return; }
            if (!guestExists(gId)) {
                err(res, "Guest ID does not exist. Register guest first."); return; }
            if (!isValidDate(date)) {
                err(res, "Date must be valid and in DD-MM-YYYY format."); return; }
            if (!dateIsWithinActiveStay(gId, date)) {
                err(res, "Date must fall within the guest's active reservation period."); return; }
            if (!isValidGuestCount(gc)) {
                err(res, "Number of guests must be between 1 and 10."); return; }

            int n = Integer.parseInt(gc);

            try (Connection c = DatabaseManager.getConnection()) {
                PreparedStatement chk = c.prepareStatement(
                        "SELECT COALESCE(SUM(num_guests),0) FROM pool_access " +
                                "WHERE date=? AND time_slot=?");
                chk.setString(1, date);
                chk.setString(2, fSlot.getValue());
                ResultSet r = chk.executeQuery();
                int existing = r.next() ? r.getInt(1) : 0;
                if (existing + n > POOL_SLOT_CAPACITY) {
                    err(res, "Slot capacity exceeded. " +
                            (POOL_SLOT_CAPACITY - existing) + " spots left.");
                    return;
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO pool_access(guest_name,guest_id," +
                                "date,time_slot,num_guests) VALUES(?,?,?,?,?)")) {
                    ps.setString(1, name);
                    ps.setString(2, gId);
                    ps.setString(3, date);
                    ps.setString(4, fSlot.getValue());
                    ps.setInt(5, n);
                    ps.executeUpdate();
                }
                ok(res, "Pool access scheduled!");
                fName.clear(); fId.clear(); fDate.clear(); fG.clear();
            } catch (SQLException ex) {
                err(res, ex.getMessage());
            }
        });

        viewAll.setOnAction(e -> showPoolBookingsDialog());

        page.getChildren().addAll(form, botRow(confirm, res),
                toolbar(viewAll));
        return scrollWrap(page);
    }

    private void showPoolBookingsDialog() {
        Stage dlg = new Stage();
        dlg.setTitle("All Pool Access Records");
        VBox v = screenPage();
        v.setPadding(new Insets(20));
        v.getChildren().add(lbl("Pool Access Records", 18, true, TEXT));

        TableView<ObservableList<String>> t = buildTable(
                "Access ID", "Guest Name", "Guest ID",
                "Date", "Time Slot", "Guests");
        Runnable load = () -> {
            t.getItems().clear();
            try (Connection c = DatabaseManager.getConnection();
                 Statement s = c.createStatement();
                 ResultSet r = s.executeQuery(
                         "SELECT access_id,guest_name,guest_id," +
                                 "date,time_slot,num_guests " +
                                 "FROM pool_access ORDER BY access_id DESC")) {
                while (r.next())
                    t.getItems().add(FXCollections.observableArrayList(
                            String.valueOf(r.getInt(1)), r.getString(2),
                            r.getString(3), r.getString(4),
                            r.getString(5), String.valueOf(r.getInt(6))));
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        };

        Button del = dangerBtn("🗑  Delete Selected");
        del.setOnAction(e -> {
            ObservableList<String> sel = t.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select a record first."); return; }
            if (!confirm("Delete pool access #" + sel.get(0) + "?")) return;
            try (Connection c = DatabaseManager.getConnection();
                 PreparedStatement p = c.prepareStatement(
                         "DELETE FROM pool_access WHERE access_id=?")) {
                p.setInt(1, Integer.parseInt(sel.get(0)));
                p.executeUpdate();
                load.run();
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        });

        Button refresh = secondaryBtn("↻  Refresh");
        refresh.setOnAction(e -> load.run());
        load.run();

        v.getChildren().addAll(toolbar(refresh, del), t);
        VBox.setVgrow(t, Priority.ALWAYS);

        Scene s = new Scene(v, 950, 600);
        dlg.setScene(s);
        dlg.show();
    }

    // ═══════════════════════════════════════════════════════════
    //  SPRINT 2 — FACILITY AVAILABILITY VIEW
    //  Read-only summary; deletion handled via per-facility lists
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildFacilityScreen() {
        VBox page = screenPage();
        page.getChildren().add(pageHeader(
                "Facility Availability",
                "Real-time slot bookings across Spa, Gym and Pool.",
                "Sprint 2", ORANGE));

        TableView<ObservableList<String>> table = buildTable(
                "Facility", "Date", "Slot", "Guest ID", "Details");

        Runnable load = () -> {
            table.getItems().clear();
            try (Connection c = DatabaseManager.getConnection();
                 Statement s = c.createStatement()) {
                ResultSet r = s.executeQuery(
                        "SELECT date,time_slot,guest_id,service_type " +
                                "FROM spa_bookings ORDER BY booking_id DESC");
                while (r.next()) table.getItems().add(
                        FXCollections.observableArrayList(
                                "Spa", r.getString(1), r.getString(2),
                                r.getString(3), r.getString(4)));

                r = s.executeQuery(
                        "SELECT access_date,session_type,guest_id " +
                                "FROM gym_access ORDER BY access_id DESC");
                while (r.next()) table.getItems().add(
                        FXCollections.observableArrayList(
                                "Gym", r.getString(1), r.getString(2),
                                r.getString(3), "—"));

                r = s.executeQuery(
                        "SELECT date,time_slot,guest_id,num_guests " +
                                "FROM pool_access ORDER BY access_id DESC");
                while (r.next()) table.getItems().add(
                        FXCollections.observableArrayList(
                                "Pool", r.getString(1), r.getString(2),
                                r.getString(3),
                                r.getInt(4) + " guests"));
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        };

        Button refresh = secondaryBtn("↻  Refresh");
        refresh.setOnAction(e -> load.run());
        load.run();

        Label hint = lbl(
                "  ",
                12, false, MUTED);

        page.getChildren().addAll(toolbar(refresh, hint), table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return scrollWrap(page);
    }

    // ═══════════════════════════════════════════════════════════
    //  SPRINT 3 — MAKE RESERVATION (multi-night total_amount)
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildReservationScreen() {
        VBox page = screenPage();
        page.getChildren().add(pageHeader(
                "Make Reservation",
                "Create a room reservation for a registered guest.",
                "Sprint 3", PURPLE));

        VBox form = formCard();
        TextField fGId   = tf("Guest ID");
        TextField fGName = tf("Full name");
        ComboBox<String> fRoom = new ComboBox<>();
        fRoom.setMaxWidth(Double.MAX_VALUE);
        fRoom.setStyle(comboStyle());
        TextField fIn  = tf("DD-MM-YYYY");
        TextField fOut = tf("DD-MM-YYYY");

        Runnable loadRooms = () -> {
            fRoom.getItems().clear();
            try (Connection c = DatabaseManager.getConnection();
                 Statement s = c.createStatement();
                 ResultSet r = s.executeQuery(
                         "SELECT room_number,room_type,price " +
                                 "FROM rooms WHERE status='Available' " +
                                 "ORDER BY room_number")) {
                while (r.next())
                    fRoom.getItems().add(
                            r.getString("room_number") + " - " +
                                    r.getString("room_type") +
                                    " (PKR " + r.getInt("price") + "/night)");
                if (!fRoom.getItems().isEmpty())
                    fRoom.setValue(fRoom.getItems().get(0));
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        };
        loadRooms.run();

        form.getChildren().addAll(
                fr("Guest ID",                fGId),
                fr("Guest Name",              fGName),
                fr("Available Room",          fRoom),
                fr("Check-in (DD-MM-YYYY)",   fIn),
                fr("Check-out (DD-MM-YYYY)",  fOut));

        Button btn = primaryBtn("Create Reservation");
        Label  res = resLbl();

        btn.setOnAction(e -> {
            String gId   = fGId.getText().trim();
            String gName = fGName.getText().trim();
            String in    = fIn.getText().trim();
            String out   = fOut.getText().trim();
            if (anyEmpty(gId, gName, in, out) || fRoom.getValue() == null) {
                err(res, "All fields are required."); return; }
            if (!isValidGuestId(gId)) {
                err(res, "Invalid Guest ID format. Example: G-1234567890"); return; }
            if (!guestExists(gId)) {
                err(res, "Guest ID does not exist. Register guest first."); return; }
            if (!isValidName(gName)) {
                err(res, "Guest name must contain only letters and spaces."); return; }
            if (!isValidDate(in) || !isValidDate(out)) {
                err(res, "Dates must be valid and in DD-MM-YYYY format."); return; }
            if (!isCheckoutAfterCheckin(in, out)) {
                err(res, "Check-out date must be after check-in date."); return; }

            // ensure no other active reservation exists for this guest
            try (Connection c = DatabaseManager.getConnection();
                 PreparedStatement chk = c.prepareStatement(
                         "SELECT COUNT(*) FROM reservations " +
                                 "WHERE guest_id=? AND status IN ('Pending','Checked In')")) {
                chk.setString(1, gId);
                ResultSet r = chk.executeQuery();
                if (r.next() && r.getInt(1) > 0) {
                    err(res, "This guest already has an active reservation."); return;
                }
            } catch (SQLException ex) {
                err(res, ex.getMessage()); return;
            }

            String roomNo = fRoom.getValue().split(" - ")[0];
            int    nights = nightsBetween(in, out);
            String ref    = "BK-" + System.currentTimeMillis();

            try (Connection c = DatabaseManager.getConnection()) {
                // get room price for total
                int price = 0;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT price FROM rooms WHERE room_number=?")) {
                    ps.setString(1, roomNo);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) price = rs.getInt(1);
                }
                double total = (double) price * nights;

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO reservations(booking_ref,guest_id," +
                                "guest_name,room_number,checkin_date," +
                                "checkout_date,status,total_amount,created_at) " +
                                "VALUES(?,?,?,?,?,?,'Pending',?,?)")) {
                    ps.setString(1, ref);
                    ps.setString(2, gId);
                    ps.setString(3, gName);
                    ps.setString(4, roomNo);
                    ps.setString(5, in);
                    ps.setString(6, out);
                    ps.setDouble(7, total);
                    ps.setLong(8, System.currentTimeMillis());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE rooms SET status='Booked' WHERE room_number=?")) {
                    ps.setString(1, roomNo);
                    ps.executeUpdate();
                }

                ok(res, "Reservation created! Ref: " + ref +
                        " | " + nights + " nights | Total PKR " +
                        String.format("%,.0f", total));
                fGId.clear(); fGName.clear(); fIn.clear(); fOut.clear();
                loadRooms.run();
            } catch (SQLException ex) {
                err(res, ex.getMessage());
            }
        });

        page.getChildren().addAll(form, botRow(btn, res));
        return scrollWrap(page);
    }

    // ═══════════════════════════════════════════════════════════
    //  SPRINT 3 — CHECK IN GUEST
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildCheckInScreen() {
        VBox page = screenPage();
        page.getChildren().add(pageHeader(
                "Check In Guest",
                "Confirm guest arrival against an existing pending reservation.",
                "Sprint 3", PURPLE));

        VBox form = formCard();
        TextField fRef = tf("e.g. BK-1234567890");
        form.getChildren().add(fr("Booking Reference", fRef));

        TextArea info     = infoArea(8);
        Button lookupBtn  = secondaryBtn("🔍  Lookup");
        Button ciBtn      = primaryBtn("✅  Confirm Check-In");
        ciBtn.setDisable(true);
        final String[] refH = {null};

        lookupBtn.setOnAction(e -> {
            String ref = fRef.getText().trim();
            if (ref.isEmpty()) {
                info.setText("Enter a booking reference."); return; }
            if (!isValidBookingRef(ref)) {
                info.setText("Invalid booking reference format. Example: BK-1234567890"); return; }
            try (Connection c = DatabaseManager.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "SELECT * FROM reservations " +
                                 "WHERE booking_ref=? AND status='Pending'")) {
                ps.setString(1, ref);
                ResultSet r = ps.executeQuery();
                if (r.next()) {
                    refH[0] = ref;
                    info.setText(
                            "Booking Ref  :  " + r.getString("booking_ref") + "\n" +
                                    "Guest Name   :  " + r.getString("guest_name")  + "\n" +
                                    "Room         :  " + r.getString("room_number") + "\n" +
                                    "Check-In     :  " + r.getString("checkin_date")+ "\n" +
                                    "Check-Out    :  " + r.getString("checkout_date")+"\n" +
                                    "Status       :  " + r.getString("status")      + "\n" +
                                    "Total Amount :  PKR " +
                                    String.format("%,.0f", r.getDouble("total_amount")));
                    ciBtn.setDisable(false);
                } else {
                    info.setText("No pending reservation found for: " + ref);
                    ciBtn.setDisable(true);
                    refH[0] = null;
                }
            } catch (SQLException ex) {
                info.setText("Error: " + ex.getMessage());
            }
        });

        ciBtn.setOnAction(e -> {
            if (refH[0] == null) return;
            if (!confirm("Confirm check-in for " + refH[0] + "?")) return;
            try (Connection c = DatabaseManager.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "UPDATE reservations SET status='Checked In' " +
                                 "WHERE booking_ref=?")) {
                ps.setString(1, refH[0]);
                ps.executeUpdate();
                info.appendText("\n\n✅  Guest checked in successfully!");
                ciBtn.setDisable(true);
                refH[0] = null;
            } catch (SQLException ex) {
                info.setText("Error: " + ex.getMessage());
            }
        });

        page.getChildren().addAll(form, info, toolbar(lookupBtn, ciBtn));
        return scrollWrap(page);
    }

    // ═══════════════════════════════════════════════════════════
    //  SPRINT 3 — CHECK OUT & INVOICE (proper multi-night total)
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildCheckOutScreen() {
        VBox page = screenPage();
        page.getChildren().add(pageHeader(
                "Check Out & Invoice",
                "Process guest checkout and generate itemised invoice.",
                "Sprint 3", PURPLE));

        VBox form = formCard();
        TextField fRef = tf("Booking reference");
        form.getChildren().add(fr("Booking Reference", fRef));

        TextArea invoice  = infoArea(16);
        Button lookupBtn  = secondaryBtn("🔍  Lookup Reservation");
        Button coBtn      = primaryBtn("Confirm Check-Out");
        coBtn.setDisable(true);
        final String[] roomH = {null}, refH = {null};

        lookupBtn.setOnAction(e -> {
            String ref = fRef.getText().trim();
            if (ref.isEmpty()) {
                invoice.setText("Enter booking reference."); return; }
            if (!isValidBookingRef(ref)) {
                invoice.setText("Invalid booking reference format. Example: BK-1234567890"); return; }
            try (Connection c = DatabaseManager.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "SELECT rv.*,rm.price FROM reservations rv " +
                                 "JOIN rooms rm ON rv.room_number=rm.room_number " +
                                 "WHERE rv.booking_ref=? AND rv.status='Checked In'")) {
                ps.setString(1, ref);
                ResultSet r = ps.executeQuery();
                if (r.next()) {
                    refH[0]  = ref;
                    roomH[0] = r.getString("room_number");

                    String inDate  = r.getString("checkin_date");
                    String outDate = r.getString("checkout_date");
                    int nights = Math.max(1, nightsBetween(inDate, outDate));
                    double price = r.getDouble("price");
                    double room  = price * nights;

                    // pull facility extras
                    String gId = r.getString("guest_id");
                    int spaCount = countFor(c, "spa_bookings", gId);
                    int gymCount = countFor(c, "gym_access",   gId);
                    int poolCount = countFor(c, "pool_access", gId);
                    double spaCost  = spaCount * 3000.0;
                    double gymCost  = gymCount * 500.0;
                    double poolCost = poolCount * 1000.0;
                    double total = room + spaCost + gymCost + poolCost;

                    invoice.setText(String.format(
                            "================================================%n" +
                                    "             HOTEL CHECKOUT INVOICE              %n" +
                                    "================================================%n" +
                                    "  Booking Ref  : %s%n" +
                                    "  Guest Name   : %s%n" +
                                    "  Room         : %s%n" +
                                    "  Check-In     : %s%n" +
                                    "  Check-Out    : %s%n" +
                                    "  Nights       : %d%n" +
                                    "------------------------------------------------%n" +
                                    "  Room Charge  : PKR %,.0f x %d = PKR %,.0f%n" +
                                    "  Spa (%d)      : PKR %,.0f%n" +
                                    "  Gym (%d)      : PKR %,.0f%n" +
                                    "  Pool (%d)     : PKR %,.0f%n" +
                                    "------------------------------------------------%n" +
                                    "  TOTAL DUE    : PKR %,.0f%n" +
                                    "================================================%n",
                            ref, r.getString("guest_name"),
                            r.getString("room_number"), inDate, outDate,
                            nights, price, nights, room,
                            spaCount, spaCost,
                            gymCount, gymCost,
                            poolCount, poolCost,
                            total));

                    // store new total
                    try (PreparedStatement upd = c.prepareStatement(
                            "UPDATE reservations SET total_amount=? " +
                                    "WHERE booking_ref=?")) {
                        upd.setDouble(1, total);
                        upd.setString(2, ref);
                        upd.executeUpdate();
                    }

                    coBtn.setDisable(false);
                } else {
                    invoice.setText(
                            "No checked-in reservation found.\n" +
                                    "Make sure the guest is checked in first.");
                    coBtn.setDisable(true);
                }
            } catch (SQLException ex) {
                invoice.setText("Error: " + ex.getMessage());
            }
        });

        coBtn.setOnAction(e -> {
            if (refH[0] == null) return;
            if (!confirm("Confirm check-out for " + refH[0] + "?\n" +
                    "This will mark the reservation completed and free the room.")) return;
            try (Connection c = DatabaseManager.getConnection()) {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE reservations SET status='Completed' " +
                                "WHERE booking_ref=?")) {
                    ps.setString(1, refH[0]);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE rooms SET status='Available' " +
                                "WHERE room_number=?")) {
                    ps.setString(1, roomH[0]);
                    ps.executeUpdate();
                }
                invoice.appendText(
                        "\n\n✅  Check-out complete. Room now available.");
                coBtn.setDisable(true);
                refH[0] = null; roomH[0] = null;
                fRef.clear();
            } catch (SQLException ex) {
                invoice.setText("Error: " + ex.getMessage());
            }
        });

        page.getChildren().addAll(form, invoice, toolbar(lookupBtn, coBtn));
        return scrollWrap(page);
    }

    private int countFor(Connection c, String table, String guestId)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM " + table + " WHERE guest_id=?")) {
            ps.setString(1, guestId);
            ResultSet r = ps.executeQuery();
            return r.next() ? r.getInt(1) : 0;
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SPRINT 3 — VIEW ALL RESERVATIONS (with cancel/delete)
    // ═══════════════════════════════════════════════════════════
    private ScrollPane buildAllResScreen() {
        VBox page = screenPage();
        page.getChildren().add(pageHeader(
                "View All Reservations",
                "Monitor reservations, cancel pending ones, or remove records.",
                "Sprint 3", PURPLE));

        TableView<ObservableList<String>> table = buildTable(
                "Booking Ref", "Guest Name", "Room",
                "Check-In", "Check-Out", "Status", "Total");
        styleStatusCol(table, 5);

        Runnable load = () -> {
            table.getItems().clear();
            try (Connection c = DatabaseManager.getConnection();
                 Statement s = c.createStatement();
                 ResultSet r = s.executeQuery(
                         "SELECT booking_ref,guest_name,room_number," +
                                 "checkin_date,checkout_date,status,total_amount " +
                                 "FROM reservations ORDER BY created_at DESC")) {
                while (r.next()) {
                    double total = r.getDouble(7);
                    table.getItems().add(FXCollections.observableArrayList(
                            r.getString(1), r.getString(2),
                            r.getString(3), r.getString(4),
                            r.getString(5), r.getString(6),
                            "PKR " + String.format("%,.0f", total)));
                }
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        };

        Button cancelBtn = secondaryBtn("⊗  Cancel Reservation");
        cancelBtn.setOnAction(e -> {
            ObservableList<String> sel =
                    table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showAlert("Select a reservation first."); return;
            }
            String status = sel.get(5);
            if (!"Pending".equals(status)) {
                showAlert("Only Pending reservations can be cancelled.\n" +
                        "Use Check Out for Checked-In stays."); return;
            }
            String ref  = sel.get(0);
            String room = sel.get(2);
            if (!confirm("Cancel reservation " + ref + "?\nRoom " + room +
                    " will be released.")) return;
            try (Connection c = DatabaseManager.getConnection()) {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE reservations SET status='Cancelled' " +
                                "WHERE booking_ref=?")) {
                    ps.setString(1, ref);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE rooms SET status='Available' " +
                                "WHERE room_number=?")) {
                    ps.setString(1, room);
                    ps.executeUpdate();
                }
                load.run();
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        });

        Button delBtn = dangerBtn("🗑  Delete Record");
        delBtn.setOnAction(e -> {
            ObservableList<String> sel =
                    table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showAlert("Select a reservation first."); return;
            }
            String status = sel.get(5);
            if ("Checked In".equals(status)) {
                showAlert("Cannot delete a Checked-In reservation.\n" +
                        "Check out the guest first."); return;
            }
            String ref  = sel.get(0);
            String room = sel.get(2);
            if (!confirm("Permanently delete reservation " + ref + "?\n\n" +
                    "This cannot be undone.")) return;
            try (Connection c = DatabaseManager.getConnection()) {
                // if this was a pending reservation still holding the room
                if ("Pending".equals(status)) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE rooms SET status='Available' " +
                                    "WHERE room_number=?")) {
                        ps.setString(1, room);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM reservations WHERE booking_ref=?")) {
                    ps.setString(1, ref);
                    ps.executeUpdate();
                }
                load.run();
            } catch (SQLException ex) { showAlert(ex.getMessage()); }
        });

        Button refresh = secondaryBtn("↻  Refresh");
        refresh.setOnAction(e -> load.run());
        load.run();

        page.getChildren().addAll(
                toolbar(refresh, cancelBtn, delBtn), table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return scrollWrap(page);
    }

    // ═══════════════════════════════════════════════════════════
    //  SHARED UI HELPER METHODS
    // ═══════════════════════════════════════════════════════════
    private VBox screenPage() {
        VBox p = new VBox(16);
        p.setStyle("-fx-background-color:" + BG + ";");
        p.setPadding(new Insets(0, 0, 28, 0));
        VBox.setVgrow(p, Priority.ALWAYS);
        return p;
    }

    private ScrollPane scrollWrap(VBox page) {
        ScrollPane sp = new ScrollPane(page);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setStyle("-fx-background:" + BG +
                ";-fx-background-color:" + BG + ";");
        return sp;
    }

    private HBox pageHeader(String title, String sub,
                            String badge, String badgeColor) {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(20, 32, 16, 32));
        bar.setStyle(
                "-fx-background-color:" + CARD + ";" +
                        "-fx-border-color:" + BORDER + ";" +
                        "-fx-border-width:0 0 1 0;");

        VBox left = new VBox(5);
        HBox titleRow = new HBox(12);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label t = lbl(title, 19, true, TEXT);
        Label b = lbl(" " + badge + " ", 10, true, badgeColor);
        b.setStyle("""
            -fx-background-color:%s22;
            -fx-text-fill:%s;
            -fx-background-radius:5;
            -fx-padding:4 8;
        """.formatted(badgeColor, badgeColor));

        titleRow.getChildren().addAll(t, b);
        left.getChildren().addAll(
                titleRow, lbl(sub, 12, false, MUTED));
        bar.getChildren().add(left);
        return bar;
    }

    private VBox cardBase() {
        VBox c = new VBox(14);
        c.setPadding(new Insets(18));
        c.setStyle("""
            -fx-background-color:%s;
            -fx-background-radius:14;
            -fx-border-color:%s;
            -fx-border-radius:14;
            -fx-border-width:1;
        """.formatted(CARD, BORDER));
        return c;
    }

    private VBox formCard() {
        VBox f = new VBox(12);
        f.setPadding(new Insets(22, 26, 22, 26));
        f.setStyle("""
            -fx-background-color:%s;
            -fx-background-radius:12;
            -fx-border-color:%s;
            -fx-border-radius:12;
            -fx-border-width:1;
        """.formatted(CARD, BORDER));
        return f;
    }

    private HBox fr(String labelTxt, javafx.scene.Node field) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        Label l = lbl(labelTxt, 13, true, TEXT);
        l.setMinWidth(200);
        if (field instanceof TextField tf) {
            tf.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(tf, Priority.ALWAYS);
        }
        if (field instanceof ComboBox<?> cb) {
            cb.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(cb, Priority.ALWAYS);
        }
        row.getChildren().addAll(l, field);
        return row;
    }

    private HBox sectionHeader(String title, String btn) {
        HBox h = new HBox();
        h.setAlignment(Pos.CENTER_LEFT);
        Label t = lbl(title, 14, true, TEXT);
        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);
        Label b = lbl(btn, 11, true, "#C4B5FD");
        b.setPadding(new Insets(6, 12, 6, 12));
        b.setStyle("""
            -fx-background-color:#15122B;
            -fx-text-fill:#C4B5FD;
            -fx-background-radius:7;
            -fx-cursor:hand;
        """);
        h.getChildren().addAll(t, grow, b);
        return h;
    }

    private HBox toolbar(javafx.scene.Node... nodes) {
        HBox tb = new HBox(10);
        tb.setAlignment(Pos.CENTER_LEFT);
        tb.setPadding(new Insets(6, 0, 6, 0));
        tb.getChildren().addAll(nodes);
        return tb;
    }

    private HBox botRow(Button btn, Label res) {
        HBox r = new HBox(14);
        r.setAlignment(Pos.CENTER_LEFT);
        r.setPadding(new Insets(8, 0, 0, 0));
        r.getChildren().addAll(btn, res);
        return r;
    }

    // ── DARK-THEMED TABLE (fixes invisible row issue) ────────
    @SuppressWarnings("unchecked")
    private TableView<ObservableList<String>> buildTable(String... cols) {
        TableView<ObservableList<String>> t = new TableView<>();

        // Inline CSS that styles every visual layer of the table.
        String css =
                ".table-view {" +
                        "  -fx-background-color: " + CARD + ";" +
                        "  -fx-control-inner-background: " + CARD + ";" +
                        "  -fx-control-inner-background-alt: #111A2E;" +
                        "  -fx-table-cell-border-color: " + BORDER + ";" +
                        "  -fx-border-color: " + BORDER + ";" +
                        "  -fx-background-radius: 10;" +
                        "  -fx-border-radius: 10;" +
                        "}" +
                        ".table-view .column-header-background {" +
                        "  -fx-background-color: #111A2E;" +
                        "  -fx-background-radius: 10 10 0 0;" +
                        "}" +
                        ".table-view .column-header, " +
                        ".table-view .filler {" +
                        "  -fx-background-color: transparent;" +
                        "  -fx-border-color: transparent " + BORDER +
                        " transparent transparent;" +
                        "  -fx-padding: 10 12 10 12;" +
                        "}" +
                        ".table-view .column-header .label {" +
                        "  -fx-text-fill: " + TEXT + ";" +
                        "  -fx-font-weight: bold;" +
                        "  -fx-font-size: 12px;" +
                        "  -fx-alignment: CENTER_LEFT;" +
                        "}" +
                        ".table-view .table-row-cell {" +
                        "  -fx-background-color: " + CARD + ";" +
                        "  -fx-text-fill: " + TEXT + ";" +
                        "  -fx-border-color: transparent;" +
                        "}" +
                        ".table-view .table-row-cell:odd {" +
                        "  -fx-background-color: #111A2E;" +
                        "}" +
                        ".table-view .table-row-cell:selected {" +
                        "  -fx-background-color: #2A1F5F;" +
                        "  -fx-text-fill: white;" +
                        "}" +
                        ".table-view .table-row-cell:selected .text {" +
                        "  -fx-fill: white;" +
                        "}" +
                        ".table-view .table-cell {" +
                        "  -fx-text-fill: " + TEXT + ";" +
                        "  -fx-padding: 10 12 10 12;" +
                        "  -fx-font-size: 13px;" +
                        "  -fx-border-color: transparent;" +
                        "}" +
                        ".table-view .table-row-cell:empty {" +
                        "  -fx-background-color: " + CARD + ";" +
                        "}" +
                        ".table-view .placeholder .label {" +
                        "  -fx-text-fill: " + MUTED + ";" +
                        "}";
        t.getStylesheets().add(
                "data:text/css;charset=utf-8," +
                        java.net.URLEncoder.encode(css,
                                java.nio.charset.StandardCharsets.UTF_8));

        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        for (int i = 0; i < cols.length; i++) {
            final int idx = i;
            TableColumn<ObservableList<String>, String> col =
                    new TableColumn<>(cols[i]);
            col.setCellValueFactory(p ->
                    new SimpleStringProperty(
                            p.getValue().get(idx)));
            t.getColumns().add(col);
        }
        t.setPlaceholder(lbl("No data found.", 13, false, MUTED));
        return t;
    }

    @SuppressWarnings("unchecked")
    private void styleStatusCol(
            TableView<ObservableList<String>> table, int idx) {
        ((TableColumn<ObservableList<String>,String>)
                table.getColumns().get(idx))
                .setCellFactory(c -> new TableCell<>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setStyle("");
                            return;
                        }
                        setText(item);
                        String style =
                                "-fx-alignment:CENTER;" +
                                        "-fx-font-weight:bold;" +
                                        "-fx-font-size:11px;" +
                                        "-fx-background-radius:5;";
                        style += switch (item) {
                            case "Available", "Checked In", "Completed" ->
                                    "-fx-text-fill:" + GREEN +
                                            ";-fx-background-color:#22C55E22;";
                            case "Booked", "Pending" ->
                                    "-fx-text-fill:" + ORANGE +
                                            ";-fx-background-color:#F59E0B22;";
                            case "Cancelled" ->
                                    "-fx-text-fill:" + RED +
                                            ";-fx-background-color:#EF444422;";
                            default ->
                                    "-fx-text-fill:" + TEXT + ";";
                        };
                        setStyle(style);
                    }
                });
    }

    private TextField tf(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setStyle("""
            -fx-background-color:#0F172A;
            -fx-border-color:%s;
            -fx-border-radius:8;
            -fx-background-radius:8;
            -fx-padding:9 13;
            -fx-font-size:13px;
            -fx-text-fill:white;
            -fx-prompt-text-fill:#64748B;
        """.formatted(BORDER));
        return f;
    }

    private ComboBox<String> cbx(String... items) {
        ComboBox<String> c = new ComboBox<>();
        c.getItems().addAll(items);
        c.setValue(items[0]);
        c.setStyle(comboStyle());
        c.setMaxWidth(Double.MAX_VALUE);
        return c;
    }

    private String comboStyle() {
        return """
            -fx-background-color:#0F172A;
            -fx-border-color:%s;
            -fx-border-radius:8;
            -fx-background-radius:8;
            -fx-padding:4 8;
            -fx-font-size:13px;
        """.formatted(BORDER);
    }

    private Button primaryBtn(String text) {
        Button b = new Button(text);
        String base = """
            -fx-background-color: linear-gradient(
                to right, #6D5DFB, #3B2ABF);
            -fx-text-fill:white;
            -fx-font-size:13px; -fx-font-weight:bold;
            -fx-padding:11 22;
            -fx-background-radius:9;
            -fx-cursor:hand;
        """;
        String hov = """
            -fx-background-color: linear-gradient(
                to right, #7C3AED, #4F46E5);
            -fx-text-fill:white;
            -fx-font-size:13px; -fx-font-weight:bold;
            -fx-padding:11 22;
            -fx-background-radius:9;
            -fx-cursor:hand;
        """;
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(hov));
        b.setOnMouseExited(e -> b.setStyle(base));
        return b;
    }

    private Button secondaryBtn(String text) {
        Button b = new Button(text);
        b.setStyle("""
            -fx-background-color:#0F172A;
            -fx-text-fill:#CBD5E1;
            -fx-font-size:13px;
            -fx-padding:10 18;
            -fx-background-radius:9;
            -fx-border-color:%s;
            -fx-border-radius:9;
            -fx-cursor:hand;
        """.formatted(BORDER));
        return b;
    }

    private Button dangerBtn(String text) {
        Button b = new Button(text);
        String base = """
            -fx-background-color:#7F1D1D;
            -fx-text-fill:#FECACA;
            -fx-font-size:13px;
            -fx-font-weight:bold;
            -fx-padding:10 18;
            -fx-background-radius:9;
            -fx-border-color:#991B1B;
            -fx-border-radius:9;
            -fx-cursor:hand;
        """;
        String hov = """
            -fx-background-color:#991B1B;
            -fx-text-fill:white;
            -fx-font-size:13px;
            -fx-font-weight:bold;
            -fx-padding:10 18;
            -fx-background-radius:9;
            -fx-border-color:#B91C1C;
            -fx-border-radius:9;
            -fx-cursor:hand;
        """;
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(hov));
        b.setOnMouseExited(e -> b.setStyle(base));
        return b;
    }

    // ── INFO AREA: high-contrast white-on-dark (fixes the
    //              old unreadable green-on-white invoice) ────
    private TextArea infoArea(int rows) {
        TextArea a = new TextArea();
        a.setPrefRowCount(rows);
        a.setEditable(false);
        a.setWrapText(false);
        String css =
                ".text-area {" +
                        "  -fx-control-inner-background: #0A0F1E;" +
                        "  -fx-background-color: #0A0F1E;" +
                        "  -fx-text-fill: #F8FAFC;" +
                        "  -fx-background-radius: 8;" +
                        "  -fx-border-color: " + BORDER + ";" +
                        "  -fx-border-radius: 8;" +
                        "  -fx-font-family: 'Consolas', 'Courier New', monospace;" +
                        "  -fx-font-size: 13px;" +
                        "}" +
                        ".text-area .content {" +
                        "  -fx-background-color: #0A0F1E;" +
                        "  -fx-background-radius: 8;" +
                        "}" +
                        ".text-area .text {" +
                        "  -fx-fill: #F8FAFC;" +
                        "}" +
                        ".text-area:focused {" +
                        "  -fx-border-color: " + PURPLE + ";" +
                        "}";
        a.getStylesheets().add(
                "data:text/css;charset=utf-8," +
                        java.net.URLEncoder.encode(css,
                                java.nio.charset.StandardCharsets.UTF_8));
        return a;
    }

    private Label resLbl() {
        Label l = new Label();
        l.setStyle("-fx-font-size:13px;-fx-font-weight:bold;");
        return l;
    }

    private Label lbl(String t, int size,
                      boolean bold, String color) {
        Label l = new Label(t);
        l.setTextFill(Color.web(color));
        l.setFont(Font.font("Segoe UI",
                bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        return l;
    }

    private Label secLbl(String text) {
        Label l = lbl(text, 10, true, "#64748B");
        l.setPadding(new Insets(10, 0, 4, 0));
        return l;
    }

    private Region hline() {
        Region r = new Region();
        r.setMinHeight(1); r.setMaxHeight(1);
        r.setStyle("-fx-background-color:#1E293B;");
        VBox.setMargin(r, new Insets(6, 0, 6, 0));
        return r;
    }

    private void err(Label l, String m) {
        l.setTextFill(Color.web(RED));
        l.setText("⚠  " + m);
    }

    private void ok(Label l, String m) {
        l.setTextFill(Color.web(GREEN));
        l.setText("✔  " + m);
    }

    private boolean anyEmpty(String... v) {
        for (String s : v) if (s.trim().isEmpty()) return true;
        return false;
    }

    private void showAlert(String msg) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
            a.setHeaderText(null);
            a.showAndWait();
        });
    }

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg,
                ButtonType.OK, ButtonType.CANCEL);
        a.setHeaderText(null);
        a.setTitle("Please confirm");
        java.util.Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.OK;
    }

    // ── Validation helpers ────────────────────────────────────
    private boolean isValidName(String name) {
        return name != null && name.trim().matches("^[A-Za-z ]{3,50}$");
    }

    private boolean isValidCNIC(String cnic) {
        return cnic != null && cnic.trim().matches("^\\d{5}-\\d{7}-\\d$");
    }

    private boolean isValidPhone(String phone) {
        return phone != null && phone.trim().matches("^03\\d{9}$");
    }

    private boolean isValidEmail(String email) {
        return email != null && email.trim().matches(
                "^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");
    }

    private boolean isValidDate(String date) {
        if (date == null || !date.trim().matches("^\\d{2}-\\d{2}-\\d{4}$"))
            return false;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            sdf.setLenient(false);
            sdf.parse(date.trim());
            return true;
        } catch (Exception e) { return false; }
    }

    private boolean isCheckoutAfterCheckin(String in, String out) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            sdf.setLenient(false);
            Date checkIn = sdf.parse(in.trim());
            Date checkOut = sdf.parse(out.trim());
            return checkOut.after(checkIn);
        } catch (Exception e) { return false; }
    }

    private int nightsBetween(String in, String out) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            sdf.setLenient(false);
            Date a = sdf.parse(in.trim());
            Date b = sdf.parse(out.trim());
            long ms = b.getTime() - a.getTime();
            return Math.max(1, (int) (ms / (1000L * 60 * 60 * 24)));
        } catch (Exception e) { return 1; }
    }

    private boolean isValidGuestId(String guestId) {
        return guestId != null && guestId.trim().matches("^G-\\d{10,}$");
    }

    private boolean isValidBookingRef(String ref) {
        return ref != null && ref.trim().matches("^BK-\\d{10,}$");
    }

    private boolean isValidGuestCount(String value) {
        try {
            int n = Integer.parseInt(value.trim());
            return n >= 1 && n <= 10;
        } catch (Exception e) { return false; }
    }

    private boolean guestExists(String guestId) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM guests WHERE guest_id=?")) {
            ps.setString(1, guestId.trim());
            ResultSet r = ps.executeQuery();
            return r.next() && r.getInt(1) > 0;
        } catch (SQLException e) { return false; }
    }

    /**
     * Returns true if the given date (DD-MM-YYYY) falls within at
     * least one Pending or Checked-In reservation for this guest.
     * Used to enforce that spa/gym/pool bookings line up with the
     * actual stay window.
     */
    private boolean dateIsWithinActiveStay(String guestId, String date) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT checkin_date,checkout_date FROM reservations " +
                             "WHERE guest_id=? AND status IN ('Pending','Checked In')")) {
            ps.setString(1, guestId);
            ResultSet r = ps.executeQuery();
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            sdf.setLenient(false);
            Date target = sdf.parse(date.trim());
            while (r.next()) {
                Date in  = sdf.parse(r.getString(1));
                Date out = sdf.parse(r.getString(2));
                if (!target.before(in) && !target.after(out)) return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    private String navNormal() {
        return """
            -fx-background-color:transparent;
            -fx-background-radius:10;
            -fx-cursor:hand;
        """;
    }

    private String navHover() {
        return """
            -fx-background-color:rgba(255,255,255,0.08);
            -fx-background-radius:10;
            -fx-cursor:hand;
        """;
    }

    private String navActive() {
        return """
            -fx-background-color:linear-gradient(
                to right,#4F46E5,#6D28D9);
            -fx-background-radius:10;
            -fx-cursor:hand;
        """;
    }

    // ═══════════════════════════════════════════════════════════
    //  MAIN
    // ═══════════════════════════════════════════════════════════
    public static void main(String[] args) {
        launch(args);
    }
}