package com.smartreviser.csv;

import com.smartreviser.model.User;

import java.util.*;

/**
 * Data-access object for users.csv.
 * All I/O goes through CSVHelper.
 */
public class UserDAO {

    private static final String FILE_PATH = "data/users.csv";

    private static final String[] HEADER = {
        "user_id", "username", "password_hash", "full_name",
        "email", "created_at", "total_score", "streak_days"
    };

    public UserDAO() {
        CSVHelper.initFile(FILE_PATH, HEADER);
    }

    // ------------------------------------------------------------------ CRUD

    /** Returns all users. */
    public List<User> findAll() {
        List<String[]> rows = CSVHelper.readAll(FILE_PATH);
        List<User> users = new ArrayList<>();
        for (String[] row : rows) {
            if (row.length < 8) continue;
            users.add(rowToUser(row));
        }
        return users;
    }

    /** Finds a user by their unique userId. Returns null if not found. */
    public User findById(String userId) {
        for (User u : findAll()) {
            if (u.getUserId().equals(userId)) return u;
        }
        return null;
    }

    /** Finds a user by their username. Returns null if not found. */
    public User findByUsername(String username) {
        for (User u : findAll()) {
            if (u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }

    /** Saves a brand-new user (appends a row). */
    public void save(User user) {
        CSVHelper.appendRow(FILE_PATH, HEADER, userToRow(user));
    }

    /**
     * Updates an existing user record identified by userId.
     * All rows are rewritten; the matching row is replaced.
     */
    public void update(User updated) {
        List<User> all = findAll();
        List<String[]> rows = new ArrayList<>();
        for (User u : all) {
            if (u.getUserId().equals(updated.getUserId())) {
                rows.add(userToRow(updated));
            } else {
                rows.add(userToRow(u));
            }
        }
        CSVHelper.writeAll(FILE_PATH, HEADER, rows);
    }

    /** Deletes a user by userId. */
    public void deleteById(String userId) {
        List<User> all = findAll();
        List<String[]> rows = new ArrayList<>();
        for (User u : all) {
            if (!u.getUserId().equals(userId)) {
                rows.add(userToRow(u));
            }
        }
        CSVHelper.writeAll(FILE_PATH, HEADER, rows);
    }

    // --------------------------------------------------------- username check

    /** Returns true if the username is already taken. */
    public boolean usernameExists(String username) {
        return findByUsername(username) != null;
    }

    // -------------------------------------------------------- row conversion

    private User rowToUser(String[] row) {
        return new User(
            row[0].trim(),                                // user_id
            row[1].trim(),                                // username
            row[2].trim(),                                // password_hash
            row[3].trim(),                                // full_name
            row[4].trim(),                                // email
            row[5].trim(),                                // created_at
            safeInt(row[6], 0),                           // total_score
            safeInt(row[7], 0)                            // streak_days
        );
    }

    private String[] userToRow(User u) {
        return new String[]{
            u.getUserId(),
            u.getUsername(),
            u.getPasswordHash(),
            u.getFullName(),
            u.getEmail(),
            u.getCreatedAt(),
            String.valueOf(u.getTotalScore()),
            String.valueOf(u.getStreakDays())
        };
    }

    private int safeInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { return def; }
    }
}
