package com.smartreviser.service;

import com.smartreviser.csv.AttemptDAO;
import com.smartreviser.csv.QuestionDAO;
import com.smartreviser.csv.UserDAO;
import com.smartreviser.model.Attempt;
import com.smartreviser.model.Question;
import com.smartreviser.model.User;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Provides analytics for the Progress panel and the Leaderboard.
 */
public class AnalyticsService {

    private final AttemptDAO  attemptDAO;
    private final QuestionDAO questionDAO;
    private final UserDAO     userDAO;

    public AnalyticsService(AttemptDAO attemptDAO, QuestionDAO questionDAO, UserDAO userDAO) {
        this.attemptDAO  = attemptDAO;
        this.questionDAO = questionDAO;
        this.userDAO     = userDAO;
    }

    // ===================================================== per-user analytics

    /**
     * Total number of questions attempted by the user.
     */
    public int totalAttempted(String userId) {
        return attemptDAO.findByUserId(userId).size();
    }

    /**
     * Total number of correct answers by the user.
     */
    public long totalCorrect(String userId) {
        return attemptDAO.findByUserId(userId).stream()
            .filter(Attempt::isCorrect).count();
    }

    /**
     * Overall accuracy percentage (0–100), rounded to 1 decimal.
     */
    public double accuracy(String userId) {
        int total = totalAttempted(userId);
        if (total == 0) return 0.0;
        return Math.round((totalCorrect(userId) * 1000.0 / total)) / 10.0;
    }

    /**
     * Accuracy percentage per topic for the user.
     * Returns a map: topic → accuracy% (0.0–100.0)
     */
    public Map<String, Double> accuracyByTopic(String userId) {
        List<Attempt> attempts = attemptDAO.findByUserId(userId);
        Map<String, int[]> counts = new LinkedHashMap<>(); // [total, correct]

        for (Attempt a : attempts) {
            Question q = questionDAO.findById(a.getQuestionId());
            if (q == null) continue;
            counts.computeIfAbsent(q.getTopic(), k -> new int[]{0, 0});
            counts.get(q.getTopic())[0]++;
            if (a.isCorrect()) counts.get(q.getTopic())[1]++;
        }

        Map<String, Double> result = new LinkedHashMap<>();
        for (Map.Entry<String, int[]> e : counts.entrySet()) {
            int total   = e.getValue()[0];
            int correct = e.getValue()[1];
            result.put(e.getKey(), total == 0 ? 0.0 : Math.round(correct * 1000.0 / total) / 10.0);
        }
        return result;
    }

    /**
     * Accuracy percentage per language for the user.
     */
    public Map<String, Double> accuracyByLanguage(String userId) {
        List<Attempt> attempts = attemptDAO.findByUserId(userId);
        Map<String, int[]> counts = new LinkedHashMap<>();

        for (Attempt a : attempts) {
            Question q = questionDAO.findById(a.getQuestionId());
            if (q == null) continue;
            counts.computeIfAbsent(q.getLanguage(), k -> new int[]{0, 0});
            counts.get(q.getLanguage())[0]++;
            if (a.isCorrect()) counts.get(q.getLanguage())[1]++;
        }

        Map<String, Double> result = new LinkedHashMap<>();
        for (Map.Entry<String, int[]> e : counts.entrySet()) {
            int total   = e.getValue()[0];
            int correct = e.getValue()[1];
            result.put(e.getKey(), total == 0 ? 0.0 : Math.round(correct * 1000.0 / total) / 10.0);
        }
        return result;
    }

    /**
     * Score per day for the user (map: date → score earned that day).
     * Sorted by date ascending.
     */
    public Map<String, Integer> scoreByDate(String userId) {
        List<Attempt> attempts = attemptDAO.findByUserId(userId);
        Map<String, Integer> daily = new TreeMap<>();
        for (Attempt a : attempts) {
            daily.merge(a.getSessionDate(), a.getScoreAwarded(), Integer::sum);
        }
        return daily;
    }

    /**
     * Weak topics: topics where accuracy is below the given threshold (%).
     */
    public List<String> weakTopics(String userId, double threshold) {
        return accuracyByTopic(userId).entrySet().stream()
            .filter(e -> e.getValue() < threshold)
            .sorted(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }

    // ======================================================= leaderboard

    /**
     * Returns all users sorted by total_score descending (leaderboard order).
     */
    public List<User> getLeaderboard() {
        return userDAO.findAll().stream()
            .sorted(Comparator.comparingInt(User::getTotalScore).reversed())
            .collect(Collectors.toList());
    }

    /**
     * Returns the rank (1-based) of a given user in the leaderboard.
     */
    public int getUserRank(String userId) {
        List<User> board = getLeaderboard();
        for (int i = 0; i < board.size(); i++) {
            if (board.get(i).getUserId().equals(userId)) return i + 1;
        }
        return -1;
    }

    /**
     * Number of active days (distinct session dates) for the user.
     */
    public int activeDays(String userId) {
        return attemptDAO.getSessionDates(userId).size();
    }
}
