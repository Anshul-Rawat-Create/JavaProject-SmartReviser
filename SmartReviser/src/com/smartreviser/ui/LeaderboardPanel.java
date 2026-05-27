package com.smartreviser.ui;

import com.smartreviser.model.User;
import com.smartreviser.service.AnalyticsService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

import static com.smartreviser.ui.DashboardFrame.*;

/**
 * Shows the global leaderboard sorted by total score.
 */
public class LeaderboardPanel extends JPanel {

    private final User             currentUser;
    private final AnalyticsService analytics;

    public LeaderboardPanel(User currentUser, AnalyticsService analytics) {
        this.currentUser = currentUser;
        this.analytics   = analytics;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(BG_BASE);
        setBorder(new EmptyBorder(20, 28, 20, 28));

        // ── Title
        JLabel title = new JLabel("🏆  Leaderboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(YELLOW);
        title.setBorder(new EmptyBorder(0, 0, 4, 0));
        add(title, BorderLayout.NORTH);

        // ── Your rank banner
        int myRank = analytics.getUserRank(currentUser.getUserId());
        JLabel rankBanner = new JLabel(
            "Your rank:  #" + myRank + "   |   Score: " + currentUser.getTotalScore() + " pts",
            SwingConstants.CENTER
        );
        rankBanner.setFont(new Font("SansSerif", Font.BOLD, 13));
        rankBanner.setForeground(ACCENT);
        rankBanner.setBorder(new EmptyBorder(4, 0, 14, 0));
        add(rankBanner, BorderLayout.PAGE_START);

        // ── Table
        List<User> board = analytics.getLeaderboard();

        String[] columns = {"Rank", "Player", "Score", "Streak"};
        Object[][] rows  = new Object[board.size()][4];

        for (int i = 0; i < board.size(); i++) {
            User u = board.get(i);
            String medal = i == 0 ? "🥇" : i == 1 ? "🥈" : i == 2 ? "🥉" : String.valueOf(i + 1);
            rows[i][0] = medal;
            rows[i][1] = u.getFullName() + (u.getUserId().equals(currentUser.getUserId()) ? "  ← you" : "");
            rows[i][2] = u.getTotalScore() + " pts";
            rows[i][3] = u.getStreakDays() + " 🔥";
        }

        JTable table = new JTable(rows, columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        styleTable(table, board);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BG_OVERLAY, 1));
        scroll.getViewport().setBackground(BG_SURFACE);
        add(scroll, BorderLayout.CENTER);
    }

    private void styleTable(JTable table, List<User> board) {
        table.setBackground(BG_SURFACE);
        table.setForeground(FG_TEXT);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(BG_OVERLAY);
        table.setSelectionForeground(ACCENT);
        table.setFocusable(false);

        // Header
        table.getTableHeader().setBackground(BG_OVERLAY);
        table.getTableHeader().setForeground(FG_TEXT);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);

        // Custom renderer — highlight current user row
        javax.swing.table.DefaultTableCellRenderer renderer =
            new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(
                        JTable t, Object value, boolean selected,
                        boolean focused, int row, int col) {
                    super.getTableCellRendererComponent(t, value, selected, focused, row, col);
                    setHorizontalAlignment(col == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);

                    // Medal row colours
                    if (!selected) {
                        if (row == 0) { setBackground(new Color(249, 226, 175, 40)); setForeground(YELLOW); }
                        else if (row == 1) { setBackground(new Color(186, 194, 222, 30)); setForeground(FG_TEXT); }
                        else if (row == 2) { setBackground(new Color(250, 179, 135, 30)); setForeground(FG_TEXT); }
                        else            { setBackground(BG_SURFACE); setForeground(FG_TEXT); }
                    }

                    // Highlight own row
                    if (row < board.size()
                            && board.get(row).getUserId().equals(currentUser.getUserId())) {
                        setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, ACCENT));
                        setForeground(ACCENT);
                    } else {
                        setBorder(null);
                    }
                    return this;
                }
            };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }
}
