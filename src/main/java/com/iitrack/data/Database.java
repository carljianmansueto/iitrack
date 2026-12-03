package com.iitrack.data;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** SQLite file at ~/.iitrack/iitrack.db — created automatically on first run. */
public final class Database {
    private static Connection conn;

    private Database() {}

    public static void init() {
        try {
            Path dir = Path.of(System.getProperty("user.home"), ".iitrack");
            Files.createDirectories(dir);
            conn = DriverManager.getConnection("jdbc:sqlite:" + dir.resolve("iitrack.db"));
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
                st.execute("CREATE TABLE IF NOT EXISTS users(email TEXT PRIMARY KEY, name TEXT NOT NULL, "
                    + "salt TEXT NOT NULL, hash TEXT NOT NULL, joined TEXT NOT NULL, claims INTEGER NOT NULL DEFAULT 0)");
                st.execute("CREATE TABLE IF NOT EXISTS items(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, type TEXT, "
                    + "category TEXT, location TEXT, date TEXT, description TEXT, owner TEXT, status TEXT, "
                    + "claim_line INTEGER DEFAULT 0, photo_uri TEXT)");
                st.execute("CREATE TABLE IF NOT EXISTS conversations(id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "owner TEXT, title TEXT, with_name TEXT)");
                st.execute("CREATE TABLE IF NOT EXISTS messages(id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "conv_id INTEGER REFERENCES conversations(id) ON DELETE CASCADE, mine INTEGER, text TEXT)");
                // columns added later: older database files get them here
                for (String col : new String[] {"kept_at TEXT", "contact TEXT"}) {
                    try {
                        st.execute("ALTER TABLE items ADD COLUMN " + col);
                    } catch (SQLException alreadyThere) {
                        // column exists already, nothing to do
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not open the database", e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Connection get() { return conn; }
}
