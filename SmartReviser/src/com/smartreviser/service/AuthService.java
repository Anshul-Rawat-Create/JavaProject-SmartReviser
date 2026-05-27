package com.smartreviser.service;

import com.smartreviser.csv.UserDAO;
import com.smartreviser.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Handles registration, login, and password hashing.
 */
public class AuthService {

    private final UserDAO userDAO;

    /** Currently logged-in user (null when no session is active). */
    private User currentUser;

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    // ----------------------------------------------------------------- login

    /**
     * Attempts login with the supplied credentials.
     *
     * @return the User on success, null on failure
     */
    public User login(String username, String plainPassword) {
        User user = userDAO.findByUsername(username);
        if (user == null) return null;

        String hash = hash(plainPassword);
        if (!hash.equals(user.getPasswordHash())) return null;

        currentUser = user;
        updateStreak(user);
        return user;
    }

    // --------------------------------------------------------------- signup

    /**
     * Registers a new user.
     *
     * @return the newly created User, or null if the username is taken
     */
    public User signup(String username, String plainPassword, String fullName, String email) {
        if (userDAO.usernameExists(username)) return null;

        String userId    = UUID.randomUUID().toString();
        String pwdHash   = hash(plainPassword);
        String createdAt = LocalDateTime.now()
                               .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        User newUser = new User(userId, username, pwdHash, fullName, email, createdAt, 0, 0);
        userDAO.save(newUser);
        currentUser = newUser;
        return newUser;
    }

    // ---------------------------------------------------------------- logout

    public void logout() {
        currentUser = null;
    }

    // --------------------------------------------------------- session query

    public User getCurrentUser()     { return currentUser; }
    public boolean isLoggedIn()      { return currentUser != null; }

    // ---------------------------------------------------------- streak logic

    /**
     * Increments the streak by 1 on each new login day.
     * Resets to 1 if the last login was more than 1 day ago.
     * (Simplified: streak is bumped on every app login for now;
     *  SchedulerService tracks the actual daily session dates.)
     */
    private void updateStreak(User user) {
        // For a simple implementation we just increment on login.
        // A production version would compare today's date against lastLoginDate.
        user.setStreakDays(user.getStreakDays() + 1);
        userDAO.update(user);
    }

    // ------------------------------------------------------- password hashing

    /**
     * Returns the SHA-256 hex digest of the input string.
     */
    public static String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    // ---------------------------------------------- update cached user fields

    /**
     * Refreshes the currentUser object from the CSV (call after score updates).
     */
    public void refreshCurrentUser() {
        if (currentUser != null) {
            User fresh = userDAO.findById(currentUser.getUserId());
            if (fresh != null) currentUser = fresh;
        }
    }
}
