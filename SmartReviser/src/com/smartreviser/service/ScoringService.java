package com.smartreviser.service;

import com.smartreviser.csv.AttemptDAO;
import com.smartreviser.csv.UserDAO;
import com.smartreviser.model.Attempt;
import com.smartreviser.model.Question;
import com.smartreviser.model.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Evaluates a submitted answer, persists the Attempt, and updates the User's total score.
 *
 * Scoring rules:
 *  Easy   → 5 points
 *  Medium → 10 points
 *  Hard   → 20 points
 */
public class ScoringService {

    public static final int SCORE_EASY   = 5;
    public static final int SCORE_MEDIUM = 10;
    public static final int SCORE_HARD   = 20;

    private final AttemptDAO attemptDAO;
    private final UserDAO    userDAO;

    public ScoringService(AttemptDAO attemptDAO, UserDAO userDAO) {
        this.attemptDAO = attemptDAO;
        this.userDAO    = userDAO;
    }

    // ----------------------------------------------------------- public API

    /**
     * Records the user's answer for one question.
     *
     * @param user           the current user
     * @param question       the question being answered
     * @param selectedOption the option the user chose (A/B/C/D)
     * @return the persisted Attempt object
     */
    public Attempt submitAnswer(User user, Question question, char selectedOption) {
        char chosen    = Character.toUpperCase(selectedOption);
        boolean correct = chosen == Character.toUpperCase(question.getCorrectOption());
        int score      = correct ? pointsFor(question.getDifficulty()) : 0;

        String now     = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String today   = LocalDate.now().toString();

        Attempt attempt = new Attempt(
            UUID.randomUUID().toString(),
            user.getUserId(),
            question.getQuestionId(),
            chosen,
            correct,
            score,
            now,
            today
        );

        attemptDAO.save(attempt);

        // Update user's cumulative score
        if (score > 0) {
            user.setTotalScore(user.getTotalScore() + score);
            userDAO.update(user);
        }

        return attempt;
    }

    // ---------------------------------------------------------- point lookup

    /**
     * Returns the points awarded for a correct answer at the given difficulty.
     */
    public static int pointsFor(String difficulty) {
        if (difficulty == null) return SCORE_EASY;
        switch (difficulty.trim().toLowerCase()) {
            case "medium": return SCORE_MEDIUM;
            case "hard":   return SCORE_HARD;
            default:       return SCORE_EASY;
        }
    }

    // ----------------------------------------------------- session summary

    /**
     * Calculates the total score earned in a single quiz session
     * (a list of attempts).
     */
    public int sessionTotal(java.util.List<Attempt> attempts) {
        return attempts.stream().mapToInt(Attempt::getScoreAwarded).sum();
    }

    /**
     * Counts correct answers in a list of attempts.
     */
    public long countCorrect(java.util.List<Attempt> attempts) {
        return attempts.stream().filter(Attempt::isCorrect).count();
    }
}
