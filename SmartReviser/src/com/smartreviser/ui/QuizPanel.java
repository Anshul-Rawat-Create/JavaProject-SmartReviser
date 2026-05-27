package com.smartreviser.ui;

import com.smartreviser.csv.AttemptDAO;
import com.smartreviser.csv.QuestionDAO;
import com.smartreviser.model.Attempt;
import com.smartreviser.model.Question;
import com.smartreviser.model.User;
import com.smartreviser.service.AuthService;
import com.smartreviser.service.ScoringService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

import static com.smartreviser.ui.DashboardFrame.*;

/**
 * Shows questions one at a time; moves to ResultPanel when all are done.
 */
public class QuizPanel extends JPanel {

    private final User            user;
    private final List<Question>  questions;
    private final ScoringService  scoringService;
    private final AuthService     authService;
    private final Runnable        onFinished;

    private int currentIndex = 0;

    // UI components updated per question
    private JLabel     progressLabel;
    private JLabel     difficultyLabel;
    private JLabel     topicLabel;
    private JLabel     questionLabel;
    private JButton[]  optionButtons;
    private JLabel     feedbackLabel;
    private JButton    nextButton;

    private boolean answered = false;
    private char    lastCorrect;

    public QuizPanel(User user, List<Question> questions,
                     QuestionDAO questionDAO, AttemptDAO attemptDAO,
                     ScoringService scoringService, AuthService authService,
                     Runnable onFinished) {
        this.user           = user;
        this.questions      = questions;
        this.scoringService = scoringService;
        this.authService    = authService;
        this.onFinished     = onFinished;
        initUI();
        loadQuestion(0);
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(BG_BASE);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        // ── Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(0, 0, 16, 0));

        progressLabel = new JLabel();
        progressLabel.setForeground(ACCENT);
        progressLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        topBar.add(progressLabel, BorderLayout.WEST);

        JPanel meta = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        meta.setOpaque(false);
        topicLabel      = new JLabel();
        difficultyLabel = new JLabel();
        styleMetaLabel(topicLabel, FG_TEXT);
        styleMetaLabel(difficultyLabel, YELLOW);
        meta.add(topicLabel);
        meta.add(difficultyLabel);
        topBar.add(meta, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // ── Centre card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_SURFACE);
        card.setBorder(new EmptyBorder(24, 28, 24, 28));

        questionLabel = new JLabel();
        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        questionLabel.setForeground(FG_TEXT);
        questionLabel.setAlignmentX(LEFT_ALIGNMENT);
        // Allow wrapping via HTML
        card.add(questionLabel);
        card.add(Box.createVerticalStrut(20));

        // Option buttons
        optionButtons = new JButton[4];
        char[] labels = {'A', 'B', 'C', 'D'};
        for (int i = 0; i < 4; i++) {
            final char opt = labels[i];
            JButton btn = buildOptionButton(opt);
            btn.addActionListener(e -> handleAnswer(opt, btn));
            optionButtons[i] = btn;
            card.add(btn);
            card.add(Box.createVerticalStrut(8));
        }

        card.add(Box.createVerticalStrut(4));

        // Feedback
        feedbackLabel = new JLabel(" ", SwingConstants.CENTER);
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        feedbackLabel.setAlignmentX(CENTER_ALIGNMENT);
        card.add(feedbackLabel);

        add(card, BorderLayout.CENTER);

        // ── Bottom bar
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(16, 0, 0, 0));

        nextButton = new JButton("Next →");
        nextButton.setBackground(ACCENT);
        nextButton.setForeground(BG_BASE);
        nextButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        nextButton.setFocusPainted(false);
        nextButton.setBorderPainted(false);
        nextButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextButton.setPreferredSize(new Dimension(130, 38));
        nextButton.setEnabled(false);
        nextButton.addActionListener(e -> advance());
        bottom.add(nextButton);

        add(bottom, BorderLayout.SOUTH);
    }

    // ----------------------------------------------------------------- logic

    private void loadQuestion(int idx) {
        answered = false;
        feedbackLabel.setText(" ");
        nextButton.setEnabled(false);

        Question q = questions.get(idx);
        lastCorrect = q.getCorrectOption();

        progressLabel.setText("Question " + (idx + 1) + " / " + questions.size());
        topicLabel.setText(q.getLanguage() + " · " + q.getTopic());
        difficultyLabel.setText("[" + q.getDifficulty() + "]");
        difficultyLabel.setForeground(difficultyColor(q.getDifficulty()));

        // HTML wrapping for long text
        questionLabel.setText("<html><body style='width:520px'>" + q.getQuestionText() + "</body></html>");

        String[] opts = {q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD()};
        char[]   lbls = {'A', 'B', 'C', 'D'};
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(lbls[i] + ". " + opts[i]);
            optionButtons[i].setBackground(BG_OVERLAY);
            optionButtons[i].setForeground(FG_TEXT);
            optionButtons[i].setEnabled(true);
        }
    }

    private void handleAnswer(char chosen, JButton clickedBtn) {
        if (answered) return;
        answered = true;

        // Disable all buttons
        for (JButton b : optionButtons) b.setEnabled(false);

        // Submit and get attempt
        Question q = questions.get(currentIndex);
        Attempt attempt = scoringService.submitAnswer(
            authService.getCurrentUser(), q, chosen
        );
        // Refresh user in AuthService so score updates
        authService.refreshCurrentUser();

        // Colour feedback
        char[] lbls = {'A', 'B', 'C', 'D'};
        for (int i = 0; i < 4; i++) {
            if (lbls[i] == Character.toUpperCase(lastCorrect)) {
                optionButtons[i].setBackground(GREEN);
                optionButtons[i].setForeground(BG_BASE);
            }
        }
        if (Character.toUpperCase(chosen) != Character.toUpperCase(lastCorrect)) {
            clickedBtn.setBackground(RED);
            clickedBtn.setForeground(Color.WHITE);
        }

        if (attempt.isCorrect()) {
            feedbackLabel.setText("✅  Correct! +" + attempt.getScoreAwarded() + " pts");
            feedbackLabel.setForeground(GREEN);
        } else {
            feedbackLabel.setText("❌  Incorrect. Correct answer: " + lastCorrect
                + ". " + q.getExplanation());
            feedbackLabel.setForeground(RED);
        }

        nextButton.setEnabled(true);
        String nextLabel = (currentIndex + 1 >= questions.size()) ? "Finish →" : "Next →";
        nextButton.setText(nextLabel);
    }

    private void advance() {
        currentIndex++;
        if (currentIndex >= questions.size()) {
            onFinished.run();
        } else {
            loadQuestion(currentIndex);
        }
    }

    // ----------------------------------------------------------------- style

    private JButton buildOptionButton(char opt) {
        JButton b = new JButton();
        b.setBackground(BG_OVERLAY);
        b.setForeground(FG_TEXT);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setPreferredSize(new Dimension(0, 40));
        b.setAlignmentX(LEFT_ALIGNMENT);
        return b;
    }

    private void styleMetaLabel(JLabel l, Color c) {
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(c);
    }

    private Color difficultyColor(String diff) {
        if (diff == null) return FG_TEXT;
        switch (diff.toLowerCase()) {
            case "easy":   return GREEN;
            case "medium": return YELLOW;
            case "hard":   return RED;
            default:       return FG_TEXT;
        }
    }
}
