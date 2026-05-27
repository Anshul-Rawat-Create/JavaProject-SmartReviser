package com.smartreviser.ui;

import com.smartreviser.csv.AttemptDAO;
import com.smartreviser.csv.QuestionDAO;
import com.smartreviser.csv.UserDAO;
import com.smartreviser.model.Question;
import com.smartreviser.model.User;
import com.smartreviser.service.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Main dashboard shown after login.
 * Hosts a left sidebar for navigation and a central content area.
 */
public class DashboardFrame extends JFrame {

    // Services / DAOs
    private final AuthService      authService;
    private final UserDAO          userDAO;
    private final QuestionDAO      questionDAO;
    private final AttemptDAO       attemptDAO;
    private final SchedulerService schedulerService;
    private final ScoringService   scoringService;
    private final AnalyticsService analyticsService;

    // UI
    private JPanel   contentArea;
    private JLabel   userLabel;
    private JLabel   scoreLabel;

    // Colour palette (Catppuccin Mocha)
    static final Color BG_BASE    = new Color(30,  30,  46);
    static final Color BG_SURFACE = new Color(49,  50,  68);
    static final Color BG_OVERLAY = new Color(88,  91, 112);
    static final Color FG_TEXT    = new Color(205, 214, 244);
    static final Color ACCENT     = new Color(137, 180, 250);
    static final Color GREEN      = new Color(166, 227, 161);
    static final Color RED        = new Color(243, 139, 168);
    static final Color YELLOW     = new Color(249, 226, 175);

    public DashboardFrame(AuthService authService) {
        this.authService  = authService;

        // Wire up the DAO / service layer
        this.userDAO      = new UserDAO();
        this.questionDAO  = new QuestionDAO();
        this.attemptDAO   = new AttemptDAO();
        this.schedulerService  = new SchedulerService(questionDAO, attemptDAO);
        this.scoringService    = new ScoringService(attemptDAO, userDAO);
        this.analyticsService  = new AnalyticsService(attemptDAO, questionDAO, userDAO);

        initUI();
    }

    private void initUI() {
        setTitle("SmartReviser");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        getContentPane().setBackground(BG_BASE);

        // ── Sidebar
        JPanel sidebar = buildSidebar();
        add(sidebar, BorderLayout.WEST);

        // ── Content area
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BG_BASE);
        add(contentArea, BorderLayout.CENTER);

        // Show home card by default
        showHome();
    }

    // ================================================================ sidebar

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_SURFACE);
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBorder(new EmptyBorder(20, 10, 20, 10));

        // Logo / app name
        JLabel logo = new JLabel("SmartReviser");
        logo.setFont(new Font("SansSerif", Font.BOLD, 16));
        logo.setForeground(ACCENT);
        logo.setAlignmentX(CENTER_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(4));

        // User info
        User user = authService.getCurrentUser();
        userLabel = new JLabel(user.getFullName());
        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        userLabel.setForeground(FG_TEXT);
        userLabel.setAlignmentX(CENTER_ALIGNMENT);
        sidebar.add(userLabel);

        scoreLabel = new JLabel("Score: " + user.getTotalScore());
        scoreLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        scoreLabel.setForeground(YELLOW);
        scoreLabel.setAlignmentX(CENTER_ALIGNMENT);
        sidebar.add(scoreLabel);

        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(separator());

        // Nav buttons
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(navButton("🏠  Home",        () -> showHome()));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(navButton("📝  Daily Quiz",   () -> showQuiz()));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(navButton("📊  Progress",     () -> showProgress()));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(navButton("🏆  Leaderboard",  () -> showLeaderboard()));

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(separator());
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(navButton("🚪  Logout",       () -> logout()));

        return sidebar;
    }

    private JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BG_OVERLAY);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    private JButton navButton(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setAlignmentX(CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        b.setBackground(BG_SURFACE);
        b.setForeground(FG_TEXT);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.addActionListener(e -> action.run());
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(BG_OVERLAY);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(BG_SURFACE);
            }
        });
        return b;
    }

    // ============================================================ navigation

    private void showHome() {
        refreshScoreLabel();
        setContent(buildHomePanel());
    }

    private void showQuiz() {
        refreshScoreLabel();
        User user = authService.getCurrentUser();
        List<Question> questions = schedulerService.getDailyQuestions(user.getUserId());

        if (questions.isEmpty()) {
            JPanel done = centeredMessage(
                "🎉 You've completed today's quiz!",
                "Come back tomorrow for new questions.",
                GREEN
            );
            setContent(done);
            return;
        }

        QuizPanel qp = new QuizPanel(
            user, questions, questionDAO, attemptDAO,
            scoringService, authService,
            () -> showResult()
        );
        setContent(qp);
    }

    private void showResult() {
        authService.refreshCurrentUser();
        refreshScoreLabel();
        User user = authService.getCurrentUser();
        ResultPanel rp = new ResultPanel(
            user, attemptDAO, questionDAO,
            () -> showHome()
        );
        setContent(rp);
    }

    private void showProgress() {
        refreshScoreLabel();
        User user = authService.getCurrentUser();
        ProgressPanel pp = new ProgressPanel(user, analyticsService);
        setContent(pp);
    }

    private void showLeaderboard() {
        LeaderboardPanel lp = new LeaderboardPanel(
            authService.getCurrentUser(), analyticsService
        );
        setContent(lp);
    }

    private void logout() {
        authService.logout();
        dispose();
        new LoginFrame(authService).setVisible(true);
    }

    // =========================================================== home panel

    private JPanel buildHomePanel() {
        User user = authService.getCurrentUser();
        int remaining = schedulerService.remainingToday(user.getUserId());
        int rank      = analyticsService.getUserRank(user.getUserId());
        double acc    = analyticsService.accuracy(user.getUserId());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_BASE);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_SURFACE);
        card.setBorder(new EmptyBorder(30, 40, 30, 40));

        card.add(centeredLabel("Welcome back, " + user.getFullName() + "! 👋", 20, ACCENT, Font.BOLD));
        card.add(Box.createVerticalStrut(20));

        // Stats row
        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.add(statCard("🔥 Streak",    user.getStreakDays() + " days",   YELLOW));
        stats.add(statCard("⭐ Score",     user.getTotalScore() + " pts",    GREEN));
        stats.add(statCard("🏅 Rank",      "#" + rank,                       ACCENT));
        card.add(stats);

        card.add(Box.createVerticalStrut(20));
        card.add(centeredLabel("Overall Accuracy: " + acc + "%", 14, FG_TEXT, Font.PLAIN));
        card.add(Box.createVerticalStrut(6));
        card.add(centeredLabel(
            remaining > 0
                ? "📋 " + remaining + " question(s) left for today"
                : "✅ Today's quiz is complete!",
            14, remaining > 0 ? YELLOW : GREEN, Font.PLAIN
        ));
        card.add(Box.createVerticalStrut(24));

        if (remaining > 0) {
            JButton startBtn = actionButton("Start Today's Quiz →");
            startBtn.addActionListener(e -> showQuiz());
            startBtn.setAlignmentX(CENTER_ALIGNMENT);
            card.add(startBtn);
        }

        panel.add(card);
        return panel;
    }

    // =========================================================== helpers

    private JPanel statCard(String heading, String value, Color valueColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(BG_OVERLAY);
        card.setBorder(new EmptyBorder(12, 16, 12, 16));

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

    private JButton actionButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(ACCENT);
        b.setForeground(BG_BASE);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(220, 40));
        return b;
    }

    private JPanel centeredMessage(String line1, String line2, Color color) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_BASE);
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);
        JLabel l1 = new JLabel(line1, SwingConstants.CENTER);
        l1.setFont(new Font("SansSerif", Font.BOLD, 18));
        l1.setForeground(color);
        l1.setAlignmentX(CENTER_ALIGNMENT);
        JLabel l2 = new JLabel(line2, SwingConstants.CENTER);
        l2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        l2.setForeground(FG_TEXT);
        l2.setAlignmentX(CENTER_ALIGNMENT);
        inner.add(l1);
        inner.add(Box.createVerticalStrut(8));
        inner.add(l2);
        p.add(inner);
        return p;
    }

    private void setContent(JPanel panel) {
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void refreshScoreLabel() {
        authService.refreshCurrentUser();
        User u = authService.getCurrentUser();
        if (u != null) {
            scoreLabel.setText("Score: " + u.getTotalScore());
            userLabel.setText(u.getFullName());
        }
    }
}
