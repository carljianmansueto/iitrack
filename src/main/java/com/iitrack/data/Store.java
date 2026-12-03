package com.iitrack.data;

import com.iitrack.model.Conversation;
import com.iitrack.model.Item;
import com.iitrack.service.Auth;
import com.iitrack.service.Session;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Items, conversations and messages. Kept in memory for the UI and saved to SQLite on every change. */
public final class Store {
    public static final ObservableList<Item> items = FXCollections.observableArrayList();
    public static final List<Conversation> conversations = new ArrayList<>();
    public static Conversation activeConversation;
    public static String pendingKeyword = "";
    public static Item selectedItem; // item shown on the details page

    public static final List<String> CATEGORIES =
        List.of("Bottles", "IDs", "Wallets", "Gadgets", "Bags", "Keys", "Clothing", "Books", "Stationery", "Accessories");

    private static final String OTHER = "someone@g.msuiit.edu.ph";

    /** Bundled pictures for the sample items (files in resources/iitrack/images). */
    private static final java.util.Map<String, String> SAMPLE_PHOTOS = java.util.Map.ofEntries(
        java.util.Map.entry("Black Hydro Flask", "res:flask.png"),
        java.util.Map.entry("Brown Wallet", "res:wallet.png"),
        java.util.Map.entry("Blue IIT ID Lace", "res:id-lace.png"),
        java.util.Map.entry("Scientific Calculator", "res:calculator.png"),
        java.util.Map.entry("Maroon Jacket", "res:jacket.png"),
        java.util.Map.entry("Small Backpack", "res:backpack.png"),
        java.util.Map.entry("Transparent Ruler", "res:ruler.png"),
        java.util.Map.entry("Wireless Earbuds", "res:earbuds.png"),
        java.util.Map.entry("Data Structures Book", "res:book.png"),
        java.util.Map.entry("Silver House Keys", "res:keys.png"),
        java.util.Map.entry("Canvas Tote Bag", "res:tote.png"),
        java.util.Map.entry("Maroon Umbrella", "res:umbrella.png"));

    private Store() {}

    /** Call once after Database.init(). */
    public static void init() {
        loadItems();
        if (items.isEmpty()) seed();
        // Databases made before the pictures existed: give the sample items their pictures.
        for (Item it : items) {
            if (it.owner.equals(OTHER) && it.photoUri == null && SAMPLE_PHOTOS.containsKey(it.title)) {
                it.photoUri = SAMPLE_PHOTOS.get(it.title);
                update(it);
            }
        }
    }

    private static IllegalStateException wrap(SQLException e) { return new IllegalStateException(e); }

    // ---------- items ----------
    private static void loadItems() {
        items.clear();
        try (Statement st = Database.get().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM items ORDER BY id")) {
            while (rs.next()) {
                Item it = new Item(rs.getString("title"), rs.getString("type"), rs.getString("category"),
                    rs.getString("location"), LocalDate.parse(rs.getString("date")),
                    rs.getString("description"), rs.getString("owner"));
                it.id = rs.getLong("id");
                it.status = Item.Status.valueOf(rs.getString("status"));
                it.claimLine = rs.getInt("claim_line");
                it.photoUri = rs.getString("photo_uri");
                it.keptAt = rs.getString("kept_at");
                it.contact = rs.getString("contact");
                items.add(it);
            }
        } catch (SQLException e) { throw wrap(e); }
    }

    private static void insert(Item it) {
        try (PreparedStatement ps = Database.get().prepareStatement(
            "INSERT INTO items(title,type,category,location,date,description,owner,status,claim_line,photo_uri,kept_at,contact) "
                + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, it.title);
            ps.setString(2, it.type);
            ps.setString(3, it.category);
            ps.setString(4, it.location);
            ps.setString(5, it.date.toString());
            ps.setString(6, it.description);
            ps.setString(7, it.owner);
            ps.setString(8, it.status.name());
            ps.setInt(9, it.claimLine);
            ps.setString(10, it.photoUri);
            ps.setString(11, it.keptAt);
            ps.setString(12, it.contact);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) it.id = keys.getLong(1);
        } catch (SQLException e) { throw wrap(e); }
    }

    /** Adds a new report (newest first in the list) and saves it. */
    public static void add(Item it) {
        insert(it);
        items.add(0, it);
    }

    /** Saves changes to status / claim line. */
    public static void save(Item it) {
        try (PreparedStatement ps = Database.get().prepareStatement(
            "UPDATE items SET status=?, claim_line=? WHERE id=?")) {
            ps.setString(1, it.status.name());
            ps.setInt(2, it.claimLine);
            ps.setLong(3, it.id);
            ps.executeUpdate();
        } catch (SQLException e) { throw wrap(e); }
    }

    /** Saves every editable field of a report (used by Edit). */
    public static void update(Item it) {
        try (PreparedStatement ps = Database.get().prepareStatement(
            "UPDATE items SET title=?,type=?,category=?,location=?,date=?,description=?,status=?,claim_line=?,photo_uri=?,kept_at=?,contact=? WHERE id=?")) {
            ps.setString(1, it.title);
            ps.setString(2, it.type);
            ps.setString(3, it.category);
            ps.setString(4, it.location);
            ps.setString(5, it.date.toString());
            ps.setString(6, it.description);
            ps.setString(7, it.status.name());
            ps.setInt(8, it.claimLine);
            ps.setString(9, it.photoUri);
            ps.setString(10, it.keptAt);
            ps.setString(11, it.contact);
            ps.setLong(12, it.id);
            ps.executeUpdate();
        } catch (SQLException e) { throw wrap(e); }
    }

    public static void delete(Item it) {
        try (PreparedStatement ps = Database.get().prepareStatement("DELETE FROM items WHERE id=?")) {
            ps.setLong(1, it.id);
            ps.executeUpdate();
        } catch (SQLException e) { throw wrap(e); }
        items.remove(it);
    }

    public static List<Item> mine() {
        return items.stream().filter(i -> i.owner.equals(Session.email)).toList();
    }

    public static final List<String> LANDMARKS = List.of("Admin Building", "CED Building", "CEBA Building",
        "Cafeteria", "College of Computer Studies", "Gymnasium", "Library", "Main Gate", "Oval", "PRISM");

    /** Landmarks for the "Pick a landmark" list, plus any place already used by a report. */
    public static List<String> landmarks() {
        var set = new java.util.TreeSet<>(LANDMARKS);
        for (Item i : items) set.add(i.location);
        return new ArrayList<>(set);
    }

    public static List<String> locations() {
        return items.stream().map(i -> i.location).distinct().sorted().toList();
    }

    // ---------- demo data ----------
    /** Wipes all reports and chats, then re-adds the sample board. Accounts are kept. */
    public static void reset() {
        try (Statement st = Database.get().createStatement()) {
            st.executeUpdate("DELETE FROM messages");
            st.executeUpdate("DELETE FROM conversations");
            st.executeUpdate("DELETE FROM items");
            st.executeUpdate("UPDATE users SET claims=0");
        } catch (SQLException e) { throw wrap(e); }
        items.clear();
        conversations.clear();
        activeConversation = null;
        seed();
    }

    private static void seed() {
        add("Black Hydro Flask", "FOUND", "Bottles", "Library", 12, 1, "Found beside the second-floor reading nook. Has two tiny stickers.", Item.Status.OPEN, 1);
        add("Brown Wallet", "FOUND", "Wallets", "Admin Building", 12, 1, "No cash; school receipt is inside.", Item.Status.CLAIMED, 0);
        add("Blue IIT ID Lace", "LOST", "IDs", "College of Computer Studies", 11, 30, "My ID lace has a small pixel-art keychain.", Item.Status.OPEN, 0);
        add("Scientific Calculator", "FOUND", "Gadgets", "CEBA Building", 11, 29, "Casio, initials on the back.", Item.Status.OPEN, 0);
        add("Maroon Jacket", "FOUND", "Clothing", "Gymnasium", 11, 28, "Oversized jacket with a CCC patch.", Item.Status.OPEN, 1);
        add("Small Backpack", "FOUND", "Bags", "Cafeteria", 11, 27, "Small backpack turned over to the desk.", Item.Status.OPEN, 0);
        add("Transparent Ruler", "LOST", "Stationery", "Library", 11, 26, "Transparent 30cm ruler with initials.", Item.Status.OPEN, 0);
        add("Wireless Earbuds", "FOUND", "Gadgets", "Oval", 11, 25, "White case, left earbud scratched.", Item.Status.RETURNED, 0);
        add("Data Structures Book", "LOST", "Books", "PRISM", 11, 24, "Blue cover, name written inside.", Item.Status.OPEN, 0);
        add("Silver House Keys", "LOST", "Keys", "Gymnasium", 11, 23, "Three keys on a silver ring.", Item.Status.OPEN, 0);
        add("Canvas Tote Bag", "FOUND", "Bags", "Cafeteria", 11, 22, "Plain canvas tote with notebooks.", Item.Status.OPEN, 0);
        add("Maroon Umbrella", "LOST", "Accessories", "Main Gate", 11, 21, "Folding umbrella, maroon.", Item.Status.OPEN, 0);
    }

    private static void add(String title, String type, String cat, String loc, int m, int d,
                            String desc, Item.Status st, int claims) {
        Item it = new Item(title, type, cat, loc, LocalDate.of(2026, m, d), desc, OTHER);
        it.status = st;
        it.claimLine = claims;
        it.photoUri = SAMPLE_PHOTOS.get(title);
        insert(it);
        items.add(it);
    }

    // ---------- conversations ----------
    /** Loads the logged-in user's chats. Called by Auth after sign in / sign up. */
    public static void loadConversations() {
        conversations.clear();
        activeConversation = null;
        try (PreparedStatement ps = Database.get().prepareStatement(
            "SELECT id,title,with_name FROM conversations WHERE owner=? ORDER BY id")) {
            ps.setString(1, Session.email);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Conversation c = new Conversation(rs.getLong(1), rs.getString(2), rs.getString(3));
                try (PreparedStatement mp = Database.get().prepareStatement(
                    "SELECT mine,text FROM messages WHERE conv_id=? ORDER BY id")) {
                    mp.setLong(1, c.id);
                    ResultSet mr = mp.executeQuery();
                    while (mr.next()) c.messages.add(new Conversation.Message(mr.getInt(1) == 1, mr.getString(2)));
                }
                conversations.add(c);
            }
        } catch (SQLException e) { throw wrap(e); }
    }

    public static Conversation openConversation(Item it) {
        for (Conversation c : conversations) {
            if (c.title.equals(it.title)) { activeConversation = c; return c; }
        }
        try (PreparedStatement ps = Database.get().prepareStatement(
            "INSERT INTO conversations(owner,title,with_name) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, Session.email);
            ps.setString(2, it.title);
            ps.setString(3, "Campus user");
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            Conversation c = new Conversation(keys.getLong(1), it.title, "Campus user");
            conversations.add(c);
            activeConversation = c;
            return c;
        } catch (SQLException e) { throw wrap(e); }
    }

    public static void addMessage(Conversation c, boolean mine, String text) {
        try (PreparedStatement ps = Database.get().prepareStatement(
            "INSERT INTO messages(conv_id,mine,text) VALUES(?,?,?)")) {
            ps.setLong(1, c.id);
            ps.setInt(2, mine ? 1 : 0);
            ps.setString(3, text);
            ps.executeUpdate();
        } catch (SQLException e) { throw wrap(e); }
        c.messages.add(new Conversation.Message(mine, text));
    }

    /** Removes a user's reports and chats (used when deleting an account). */
    public static void removeUserData(String email) {
        try {
            try (PreparedStatement ps = Database.get().prepareStatement("DELETE FROM items WHERE owner=?")) {
                ps.setString(1, email);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = Database.get().prepareStatement("DELETE FROM conversations WHERE owner=?")) {
                ps.setString(1, email);
                ps.executeUpdate();
            }
        } catch (SQLException e) { throw wrap(e); }
        items.removeIf(i -> i.owner.equals(email));
    }
}
