package com.smartreviser.ui;

import com.smartreviser.csv.AttemptDAO;
import com.smartreviser.csv.QuestionDAO;
import com.smartreviser.model.Attempt;
import com.smartreviser.model.Question;
import com.smartreviser.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

import static com.smartreviser.ui.DashboardFrame.*;

/**
 * Shows the quiz result summary + per-question review for today's session.
 */
public class ResultPanel extends JPanel {

    private final User        user;
    private final AttemptDAO  attemptDAO;
    private final QuestionDAO questionDAO;
    private final Runnable    onHome;

    public ResultPanel(User user, AttemptDAO attemptDAO,
                       QuestionDAO questionDAO, Runnable onHome) {
        this.user         = user;
        this.attemptDAO   = attemptDAO;
        this.questionDAO  = questionDAO;
        this.onHome       = onHome;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(BG_BASE);
        setBorder(new EmptyBorder(20, 28, 20, 28));

        String today = LocalDate.now().toString();
        List<Attempt> todayAttempts = attemptDAO.findByUserAndDate(user.getUserId(), today);

        long correct   = todayAttempts.stream().filter(Attempt::isCorrect).count();
        int  total     = todayAttempts.size();
        int  score     = todayAttempts.stream().mapToInt(Attempt::getScoreAwarded).sum();
        double pct     = total == 0 ? 0 : Math.round(correct * 1000.0 / total) / 10.0;

        // ── Header summary
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BG_SURFACE);
        header.setBorder(new EmptyBorder(20, 24, 20, 24));

        header.add(centeredLabel("Session Complete! 🎉", 20, ACCENT, Font.BOLD));
        header.add(Box.createVerticalStrut(14));

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statsRow.setOpaque(false);
        statsRow.add(statCard("Correct",  correct + " / " + total,  GREEN));
        statsRow.add(statCard("Accuracy", pct + "%",                 YELLOW));
        statsRow.add(statCard("Points",   "+" + score + " pts",      ACCENT));
        header.add(statsRow);

        add(header, BorderLayout.NORTH);

        // ── Scrollable review list
        JPanel reviewList = new JPanel();
        reviewList.setLayout(new BoxLayout(reviewList, BoxLayout.Y_AXIS));
        reviewList.setBackground(BG_BASE);
        reviewList.setBorder(new EmptyBorder(12, 0, 0, 0));

        JLabel reviewTitle = new JLabel("Answer Review");
        reviewTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        reviewTitle.setForeground(FG_TEXT);
        reviewTitle.setAlignmentX(LEFT_ALIGNMENT);
        reviewList.add(reviewTitle);
        reviewList.add(Box.createVerticalStrut(10));

        for (Attempt a : todayAttempts) {
            Question q = questionDAO.findById(a.getQuestionId());
            if (q == null) continue;
            reviewList.add(buildReviewCard(a, q));
            reviewList.add(Box.createVerticalStrut(8));
        }

        JScrollPane scroll = new JScrollPane(reviewList);
        scroll.setBorder(null);
        scroll.setBackground(BG_BASE);
        scroll.getViewport().setBackground(BG_BASE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // ── Bottom
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(12, 0, 0, 0));

        JButton homeBtn = new JButton("← Back to Home");
        homeBtn.setBackground(ACCENT);
        homeBtn.setForeground(BG_BASE);
        homeBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        homeBtn.setFocusPainted(false);
        homeBtn.setBorderPainted(false);
        homeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        homeBtn.setPreferredSize(new Dimension(180, 38));
        homeBtn.addActionListener(e -> onHome.run());
        bottom.add(homeBtn);

        add(bottom, BorderLayout.SOUTH);
    }

    // ---------------------------------------------------------------- card

    private JPanel buildReviewCard(Attempt attempt, Question question) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(BG_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(attempt.isCorrect() ? GREEN : RED, 1),
            new EmptyBorder(10, 14, 10, 14)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        // Question text
        JLabel qText = new JLabel("<html><body style='width:520px'>" +
            question.getQuestionText() + "</body></html>");
        qText.setFont(new Font("SansSerif", Font.BOLD, 13));
        qText.setForeground(FG_TEXT);
        card.add(qText, BorderLayout.NORTH);

        // Answer details
        JPanel details = new JPanel(new GridLayout(1, 3, 8, 0));
        details.setOpaque(false);

        String yourAnswer = attempt.getSelectedOption() + ". " +
            question.getOptionText(attempt.getSelectedOption());
        String correct    = question.getCorrectOption() + ". " +
            question.getOptionText(question.getCorrectOption());

        details.add(detail("Your Answer",   yourAnswer, attempt.isCorrect() ? GREEN : RED));
        details.add(detail("Correct",       correct,    GREEN));
        details.add(detail("Score",         "+" + attempt.getScoreAwarded() + " pts", YELLOW));
        card.add(details, BorderLayout.CENTER);

        // Explanation
        JLabel exp = new JLabel("<html><i>" + question.getExplanation() + "</i></html>");
        exp.setFont(new Font("SansSerif", Font.PLAIN, 11));
        exp.setForeground(BG_OVERLAY);
        card.add(exp, BorderLayout.SOUTH);

        return card;
    }

    private JPanel detail(String heading, String value, Color color) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel h = new JLabel(heading);
        h.setFont(new Font("SansSerif", Font.PLAIN, 10));
        h.setForeground(BG_OVERLAY);
        JLabel v = new JLabel("<html>" + value + "</html>");
        v.setFont(new Font("SansSerif", Font.BOLD, 12));
        v.setForeground(color);
        p.add(h, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    // ---------------------------------------------------------------- style

    private JPanel statCard(String heading, String value, Color valueColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(BG_OVERLAY);
        card.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel h = new JLabel(heading, SwingConstants.CENTER);
        h.setForeground(FG_TEXT);
        h.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JLabel v = new JLabel(value, SwingConstants.CENTER);
        v.setForeground(valueColor);
        v.setFont(new Font("SansSerif", Font.BOLD, 18));
        card.add(h, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        return card;
    }

    private JLabel centeredLabel(String text, int size, Color color, int style) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(color);
        l.setAlignmentX(CENTER_ALIGNMENT);
        return l;
    }
}
