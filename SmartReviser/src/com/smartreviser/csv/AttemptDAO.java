package com.smartreviser.csv;

import com.smartreviser.model.Attempt;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Data-access object for attempts.csv.
 */
public class AttemptDAO {

    private static final String FILE_PATH = "data/attempts.csv";

    private static final String[] HEADER = {
        "attempt_id", "user_id", "question_id", "selected_option",
        "is_correct", "score_awarded", "attempted_at", "session_date"
    };

    public AttemptDAO() {
        CSVHelper.initFile(FILE_PATH, HEADER);
    }

    // ------------------------------------------------------------------ read

    /** Returns all attempts. */
    public List<Attempt> findAll() {
        List<String[]> rows = CSVHelper.readAll(FILE_PATH);
        List<Attempt> list = new ArrayList<>();
        for (String[] row : rows) {
            if (row.length < 8) continue;
            list.add(rowToAttempt(row));
        }
        return list;
    }

    /** Returns all attempts by a specific user. */
    public List<Attempt> findByUserId(String userId) {
        return findAll().stream()
            .filter(a -> a.getUserId().equals(userId))
            .collect(Collectors.toList());
    }

    /** Returns all attempts by a user on a given session date (YYYY-MM-DD). */
    public List<Attempt> findByUserAndDate(String userId, String sessionDate) {
        return findByUserId(userId).stream()
            .filter(a -> a.getSessionDate().equals(sessionDate))
            .collect(Collectors.toList());
    }

    /**
     * Returns attempts for a specific user + question (used to check if
     * a question was already attempted today).
     */
    public List<Attempt> findByUserAndQuestion(String userId, String questionId) {
        return findByUserId(userId).stream()
            .filter(a -> a.getQuestionId().equals(questionId))
            .collect(Collectors.toList());
    }

    /**
     * Returns true if the user has already attempted the given question
     * on the given session date.
     */
    public boolean hasAttemptedToday(String userId, String questionId, String sessionDate) {
        return findByUserAndDate(userId, sessionDate).stream()
            .anyMatch(a -> a.getQuestionId().equals(questionId));
    }

    /** Returns all distinct session dates for a user (sorted ascending). */
    public List<String> getSessionDates(String userId) {
        return findByUserId(userId).stream()
            .map(Attempt::getSessionDate)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    /** Counts correct attempts for a user per topic (map: topic → correct count). */
    public Map<String, Long> correctCountByTopic(String userId,
                                                  com.smartreviser.csv.QuestionDAO questionDAO) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Attempt a : findByUserId(userId)) {
            if (a.isCorrect()) {
                com.smartreviser.model.Question q = questionDAO.findById(a.getQuestionId());
                if (q != null) {
                    map.merge(q.getTopic(), 1L, Long::sum);
                }
            }
        }
        return map;
    }

    /** Returns total score accumulated by a user across all attempts. */
    public int totalScoreForUser(String userId) {
        return findByUserId(userId).stream()
            .mapToInt(Attempt::getScoreAwarded)
            .sum();
    }

    // ----------------------------------------------------------------- write

    /** Saves a new attempt (appends). */
    public void save(Attempt attempt) {
        CSVHelper.appendRow(FILE_PATH, HEADER, attemptToRow(attempt));
    }

    // -------------------------------------------------------- row conversion

    private Attempt rowToAttempt(String[] row) {
        char selected = row[3].trim().isEmpty() ? 'A' : row[3].trim().toUpperCase().charAt(0);
        boolean correct = Boolean.parseBoolean(row[4].trim());
        int score = safeInt(row[5], 0);
        return new Attempt(
            row[0].trim(),  // attempt_id
            row[1].trim(),  // user_id
            row[2].trim(),  // question_id
            selected,       // selected_option
            correct,        // is_correct
            score,          // score_awarded
            row[6].trim(),  // attempted_at
            row[7].trim()   // session_date
        );
    }

    private String[] attemptToRow(Attempt a) {
        return new String[]{
            a.getAttemptId(),
            a.getUserId(),
            a.getQuestionId(),
            String.valueOf(a.getSelectedOption()),
            String.valueOf(a.isCorrect()),
            String.valueOf(a.getScoreAwarded()),
            a.getAttemptedAt(),
            a.getSessionDate()
        };
    }

    private int safeInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { return def; }
    }
}
