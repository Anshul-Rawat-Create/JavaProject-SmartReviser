package com.smartreviser.ui;

import com.smartreviser.model.User;
import com.smartreviser.service.AnalyticsService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

import static com.smartreviser.ui.DashboardFrame.*;

/**
 * Shows the user's performance analytics: overall stats, per-topic accuracy bars,
 * per-language breakdown, and daily score history.
 */
public class ProgressPanel extends JPanel {

    private final User             user;
    private final AnalyticsService analytics;

    public ProgressPanel(User user, AnalyticsService analytics) {
        this.user      = user;
        this.analytics = analytics;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(BG_BASE);
        setBorder(new EmptyBorder(20, 28, 20, 28));

        // ── Title
        JLabel title = new JLabel("My Progress");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(ACCENT);
        title.setBorder(new EmptyBorder(0, 0, 14, 0));
        add(title, BorderLayout.NORTH);

        // ── Scrollable content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_BASE);

        // Overall stats row
        content.add(buildOverallStats());
        content.add(Box.createVerticalStrut(16));

        // By language
        content.add(sectionLabel("Accuracy by Language"));
        content.add(Box.createVerticalStrut(8));
        content.add(buildAccuracySection(analytics.accuracyByLanguage(user.getUserId()), ACCENT));
        content.add(Box.createVerticalStrut(16));

        // By topic
        content.add(sectionLabel("Accuracy by Topic"));
        content.add(Box.createVerticalStrut(8));
        content.add(buildAccuracySection(analytics.accuracyByTopic(user.getUserId()), GREEN));
        content.add(Box.createVerticalStrut(16));

        // Daily score history
        content.add(sectionLabel("Daily Score History"));
        content.add(Box.createVerticalStrut(8));
        content.add(buildDailyHistory());
        content.add(Box.createVerticalStrut(8));

        // Weak topics
        java.util.List<String> weak = analytics.weakTopics(user.getUserId(), 50.0);
        if (!weak.isEmpty()) {
            content.add(sectionLabel("⚠️  Weak Topics (< 50% accuracy)"));
            content.add(Box.createVerticalStrut(8));
            JPanel wp = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            wp.setOpaque(false);
            for (String t : weak) {
                JLabel chip = new JLabel(" " + t + " ");
                chip.setBackground(new Color(243, 139, 168, 60));
                chip.setForeground(RED);
                chip.setFont(new Font("SansSerif", Font.BOLD, 12));
                chip.setOpaque(true);
                chip.setBorder(BorderFactory.createLineBorder(RED, 1));
                wp.add(chip);
            }
            wp.setAlignmentX(LEFT_ALIGNMENT);
            content.add(wp);
        }

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setBackground(BG_BASE);
        scroll.getViewport().setBackground(BG_BASE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    // ============================================================= sections

    private JPanel buildOverallStats() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        int    total    = analytics.totalAttempted(user.getUserId());
        long   correct  = analytics.totalCorrect(user.getUserId());
        double acc      = analytics.accuracy(user.getUserId());
        int    active   = analytics.activeDays(user.getUserId());

        row.add(statCard("Attempted",   String.valueOf(total),   FG_TEXT));
        row.add(statCard("Correct",     String.valueOf(correct), GREEN));
        row.add(statCard("Accuracy",    acc + "%",               YELLOW));
        row.add(statCard("Active Days", String.valueOf(active),  ACCENT));
        return row;
    }

    private JPanel buildAccuracySection(Map<String, Double> data, Color barColor) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        if (data.isEmpty()) {
            JLabel none = new JLabel("No data yet.");
            none.setForeground(BG_OVERLAY);
            none.setFont(new Font("SansSerif", Font.ITALIC, 12));
            none.setAlignmentX(LEFT_ALIGNMENT);
            panel.add(none);
            return panel;
        }

        for (Map.Entry<String, Double> e : data.entrySet()) {
            panel.add(buildBar(e.getKey(), e.getValue(), barColor));
            panel.add(Box.createVerticalStrut(6));
        }
        return panel;
    }

    private JPanel buildBar(String label, double pct, Color barColor) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(FG_TEXT);
        lbl.setPreferredSize(new Dimension(130, 0));
        row.add(lbl, BorderLayout.WEST);

        // Bar
        JPanel barBg = new JPanel(new BorderLayout());
        barBg.setBackground(BG_OVERLAY);
        barBg.setPreferredSize(new Dimension(0, 18));

        JPanel fill = new JPanel();
        fill.setBackground(barColor);
        fill.setPreferredSize(new Dimension((int)(pct * 3.5), 18));
        barBg.add(fill, BorderLayout.WEST);
        row.add(barBg, BorderLayout.CENTER);

        JLabel pctLabel = new JLabel(pct + "%");
        pctLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        pctLabel.setForeground(barColor);
        pctLabel.setPreferredSize(new Dimension(52, 0));
        pctLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(pctLabel, BorderLayout.EAST);

        return row;
    }

    private JPanel buildDailyHistory() {
        Map<String, Integer> daily = analytics.scoreByDate(user.getUserId());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        if (daily.isEmpty()) {
            JLabel none = new JLabel("No session history yet.");
            none.setForeground(BG_OVERLAY);
            none.setFont(new Font("SansSerif", Font.ITALIC, 12));
            none.setAlignmentX(LEFT_ALIGNMENT);
            panel.add(none);
            return panel;
        }

        // Find max for scaling
        int max = daily.values().stream().mapToInt(Integer::intValue).max().orElse(1);

        for (Map.Entry<String, Integer> e : daily.entrySet()) {
            double scaled = max == 0 ? 0 : (e.getValue() * 100.0 / max);
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

            JLabel dateLbl = new JLabel(e.getKey());
            dateLbl.setFont(new Font("Monospaced", Font.PLAIN, 11));
            dateLbl.setForeground(FG_TEXT);
            dateLbl.setPreferredSize(new Dimension(100, 0));
            row.add(dateLbl, BorderLayout.WEST);

            JPanel barBg = new JPanel(new BorderLayout());
            barBg.setBackground(BG_OVERLAY);
            JPanel fill = new JPanel();
            fill.setBackground(YELLOW);
            fill.setPreferredSize(new Dimension((int)(scaled * 3), 16));
            barBg.add(fill, BorderLayout.WEST);
            row.add(barBg, BorderLayout.CENTER);

            JLabel scoreLbl = new JLabel(e.getValue() + " pts");
            scoreLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            scoreLbl.setForeground(YELLOW);
            scoreLbl.setPreferredSize(new Dimension(60, 0));
            scoreLbl.setHorizontalAlignment(SwingConstants.RIGHT);
            row.add(scoreLbl, BorderLayout.EAST);

            panel.add(row);
            panel.add(Box.createVerticalStrut(4));
        }
        return panel;
    }

    // ---------------------------------------------------------------- style

    private JPanel statCard(String h, String v, Color c) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(BG_SURFACE);
        card.setBorder(new EmptyBorder(10, 12, 10, 12));
        JLabel hl = new JLabel(h, SwingConstants.CENTER);
        hl.setForeground(FG_TEXT);
        hl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JLabel vl = new JLabel(v, SwingConstants.CENTER);
        vl.setForeground(c);
        vl.setFont(new Font("SansSerif", Font.BOLD, 18));
        card.add(hl, BorderLayout.NORTH);
        card.add(vl, BorderLayout.CENTER);
        return card;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(FG_TEXT);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }
}
