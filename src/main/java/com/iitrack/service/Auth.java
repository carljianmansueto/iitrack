package com.iitrack.service;

import com.iitrack.data.Database;
import com.iitrack.data.Store;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Accounts stored in SQLite. Passwords are salted + hashed (PBKDF2), never saved as plain text. */
public final class Auth {
    private static final int ITERATIONS = 120_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Auth() {}

    private static byte[] hash(String password, byte[] salt) {
        try {
            var spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** @return null on success, otherwise an error message to show the user */
    public static String register(String name, String email, String password) {
        email = email.trim().toLowerCase();
        try {
            try (PreparedStatement ps = Database.get().prepareStatement("SELECT 1 FROM users WHERE email=?")) {
                ps.setString(1, email);
                if (ps.executeQuery().next()) return "An account with that email already exists.";
            }
            byte[] salt = new byte[16];
            RANDOM.nextBytes(salt);
            try (PreparedStatement ps = Database.get().prepareStatement(
                "INSERT INTO users(email,name,salt,hash,joined) VALUES(?,?,?,?,?)")) {
                ps.setString(1, email);
                ps.setString(2, name.trim());
                ps.setString(3, Base64.getEncoder().encodeToString(salt));
                ps.setString(4, Base64.getEncoder().encodeToString(hash(password, salt)));
                ps.setString(5, LocalDate.now().toString());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        startSession(email);
        return null;
    }

    public static boolean login(String email, String password) {
        email = email.trim().toLowerCase();
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT salt,hash FROM users WHERE email=?")) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return false;
            byte[] salt = Base64.getDecoder().decode(rs.getString(1));
            byte[] expected = Base64.getDecoder().decode(rs.getString(2));
            if (!MessageDigest.isEqual(expected, hash(password, salt))) return false;
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        startSession(email);
        return true;
    }

    private static void startSession(String email) {
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT name,joined,claims FROM users WHERE email=?")) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            rs.next();
            Session.email = email;
            Session.displayName = rs.getString(1);
            Session.joined = LocalDate.parse(rs.getString(2));
            Session.claims = rs.getInt(3);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        Store.loadConversations();
    }

    /** @param newPassword null or empty to keep the current password */
    public static void updateProfile(String name, String newPassword) {
        try {
            try (PreparedStatement ps = Database.get().prepareStatement("UPDATE users SET name=? WHERE email=?")) {
                ps.setString(1, name);
                ps.setString(2, Session.email);
                ps.executeUpdate();
            }
            if (newPassword != null && !newPassword.isEmpty()) {
                byte[] salt = new byte[16];
                RANDOM.nextBytes(salt);
                try (PreparedStatement ps = Database.get().prepareStatement("UPDATE users SET salt=?, hash=? WHERE email=?")) {
                    ps.setString(1, Base64.getEncoder().encodeToString(salt));
                    ps.setString(2, Base64.getEncoder().encodeToString(hash(newPassword, salt)));
                    ps.setString(3, Session.email);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        Session.displayName = name;
    }

    public static void addClaim() {
        Session.claims++;
        try (PreparedStatement ps = Database.get().prepareStatement("UPDATE users SET claims=? WHERE email=?")) {
            ps.setInt(1, Session.claims);
            ps.setString(2, Session.email);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Name shown as "Reported by"; falls back to "Campus user" for unknown emails. */
    public static String nameFor(String email) {
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT name FROM users WHERE email=?")) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        return "Campus user";
    }

    public static void logout() {
        Store.conversations.clear();
        Store.activeConversation = null;
        Session.clear();
    }

    public static void deleteAccount() {
        Store.removeUserData(Session.email);
        try (PreparedStatement ps = Database.get().prepareStatement("DELETE FROM users WHERE email=?")) {
            ps.setString(1, Session.email);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        logout();
    }
}
