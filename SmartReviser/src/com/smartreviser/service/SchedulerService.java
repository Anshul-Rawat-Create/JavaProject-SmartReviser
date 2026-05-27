package com.smartreviser.service;

import com.smartreviser.csv.AttemptDAO;
import com.smartreviser.csv.QuestionDAO;
import com.smartreviser.model.Attempt;
import com.smartreviser.model.Question;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Determines which questions are assigned to a user for today's session.
 *
 * Strategy:
 *  1. Collect all question IDs already attempted by the user today.
 *  2. From the remaining pool, pick questions round-robin across languages,
 *     mixing difficulties (2 Easy, 2 Medium, 1 Hard per batch of 5).
 *  3. Return up to DAILY_LIMIT questions.
 */
public class SchedulerService {

    /** Number of questions per daily session. */
    public static final int DAILY_LIMIT = 5;

    private final QuestionDAO questionDAO;
    private final AttemptDAO  attemptDAO;

    public SchedulerService(QuestionDAO questionDAO, AttemptDAO attemptDAO) {
        this.questionDAO = questionDAO;
        this.attemptDAO  = attemptDAO;
    }

    // --------------------------------------------------------- public API

    /**
     * Returns the list of questions for today's session for the given user.
     * Already-answered questions are excluded.
     *
     * @param userId user identifier
     * @return ordered list of questions (up to DAILY_LIMIT)
     */
    public List<Question> getDailyQuestions(String userId) {
        String today = LocalDate.now().toString(); // YYYY-MM-DD

        // IDs already attempted today
        Set<String> attemptedToday = attemptDAO.findByUserAndDate(userId, today)
            .stream()
            .map(Attempt::getQuestionId)
            .collect(Collectors.toSet());

        // Full pool minus today's attempts
        List<Question> pool = questionDAO.findAll().stream()
            .filter(q -> !attemptedToday.contains(q.getQuestionId()))
            .collect(Collectors.toList());

        if (pool.isEmpty()) return Collections.emptyList();

        return pickBalanced(pool, DAILY_LIMIT);
    }

    /**
     * Returns today's already-answered questions for the review panel.
     */
    public List<Question> getAnsweredTodayQuestions(String userId) {
        String today = LocalDate.now().toString();
        List<Attempt> todayAttempts = attemptDAO.findByUserAndDate(userId, today);
        List<Question> answered = new ArrayList<>();
        for (Attempt a : todayAttempts) {
            Question q = questionDAO.findById(a.getQuestionId());
            if (q != null) answered.add(q);
        }
        return answered;
    }

    /**
     * Returns true when the user has completed their daily quota.
     */
    public boolean isDailyComplete(String userId) {
        String today = LocalDate.now().toString();
        return attemptDAO.findByUserAndDate(userId, today).size() >= DAILY_LIMIT;
    }

    /**
     * Remaining question count for today.
     */
    public int remainingToday(String userId) {
        String today = LocalDate.now().toString();
        int done = attemptDAO.findByUserAndDate(userId, today).size();
        return Math.max(0, DAILY_LIMIT - done);
    }

    // ------------------------------------------------------- selection logic

    /**
     * Picks up to {@code limit} questions from the pool using a balanced
     * difficulty distribution: Easy → Medium → Hard cycling with slight
     * Easy bias.
     */
    private List<Question> pickBalanced(List<Question> pool, int limit) {
        Map<String, List<Question>> byDiff = new LinkedHashMap<>();
        byDiff.put("Easy",   new ArrayList<>());
        byDiff.put("Medium", new ArrayList<>());
        byDiff.put("Hard",   new ArrayList<>());

        for (Question q : pool) {
            String diff = capitalize(q.getDifficulty());
            byDiff.getOrDefault(diff, byDiff.get("Easy")).add(q);
        }

        // Shuffle each bucket
        byDiff.values().forEach(Collections::shuffle);

        // Target distribution: 2 Easy, 2 Medium, 1 Hard (for limit=5)
        int[] targets = computeTargets(
            byDiff.get("Easy").size(),
            byDiff.get("Medium").size(),
            byDiff.get("Hard").size(),
            limit
        );

        List<Question> selected = new ArrayList<>();
        String[] order = {"Easy", "Medium", "Hard"};
        for (int i = 0; i < 3; i++) {
            List<Question> bucket = byDiff.get(order[i]);
            int take = Math.min(targets[i], bucket.size());
            selected.addAll(bucket.subList(0, take));
        }

        // Fill remainder from any available bucket if we didn't hit limit
        if (selected.size() < limit) {
            Set<String> selectedIds = selected.stream()
                .map(Question::getQuestionId).collect(Collectors.toSet());
            for (Question q : pool) {
                if (selected.size() >= limit) break;
                if (!selectedIds.contains(q.getQuestionId())) {
                    selected.add(q);
                    selectedIds.add(q.getQuestionId());
                }
            }
        }

        Collections.shuffle(selected); // final randomise order
        return selected.subList(0, Math.min(limit, selected.size()));
    }

    private int[] computeTargets(int easy, int medium, int hard, int limit) {
        // Default ratio: 2:2:1 for limit=5
        int tEasy   = (int) Math.round(limit * 0.4);
        int tHard   = Math.max(1, (int) Math.round(limit * 0.2));
        int tMedium = limit - tEasy - tHard;

        // If a bucket doesn't have enough, redistribute
        if (easy < tEasy) { tMedium += tEasy - easy; tEasy = easy; }
        if (medium < tMedium) { tHard += tMedium - medium; tMedium = medium; }
        if (hard < tHard) { tMedium += tHard - hard; tHard = hard; }

        return new int[]{tEasy, tMedium, tHard};
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
