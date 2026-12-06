package com.batterysense.dashboard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

/**
 * BatterySense AI live monitoring dashboard.
 * Keeps the public methods used by the existing Main.java integration.
 */
public class BatterySenseDashboard extends JFrame {

    private static final Color BG = new Color(242, 246, 251);
    private static final Color NAVY = new Color(25, 48, 76);
    private static final Color MUTED = new Color(111, 128, 147);
    private static final Color BORDER = new Color(222, 230, 239);
    private static final Color GRID = new Color(232, 238, 245);
    private static final int MAX_POINTS = 60;

    private JLabel voltageLabel, currentLabel, powerLabel, temperatureLabel;
    private JLabel ruleStatusLabel, wekaStatusLabel, finalStatusLabel;
    private JLabel readingCountLabel, alertCountLabel, connectionLabel;
    private JTextArea alertArea;
    private JButton startButton, stopButton;

    private Runnable startAction, stopAction, exportAction, clearAction;

    private LiveChartPanel voltageChart, currentChart, powerChart, temperatureChart;

    public BatterySenseDashboard() {
        setTitle("BatterySense AI | Intelligent Power Monitoring");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1500, 980);
        setMinimumSize(new Dimension(1180, 850));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(18, 20, 16, 20));
        setContentPane(root);

        root.add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        root.add(body, BorderLayout.CENTER);
        body.add(createMetricPanel(), BorderLayout.NORTH);
        body.add(createChartPanel(), BorderLayout.CENTER);
        body.add(createLowerPanel(), BorderLayout.SOUTH);

        setMonitoringState(false);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 2, 2, 2));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("BATTERYSENSE AI");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel("LIVE POWER CONSUMPTION  |  SENSOR ANALYTICS  |  EDGE AI MONITORING");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(MUTED);
        subtitle.setBorder(new EmptyBorder(3, 1, 0, 0));
        titles.add(title);
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);

        connectionLabel = new JLabel("●  NOT MONITORING");
        connectionLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        connectionLabel.setForeground(MUTED);
        connectionLabel.setOpaque(true);
        connectionLabel.setBackground(Color.WHITE);
        connectionLabel.setBorder(new EmptyBorder(9, 15, 9, 15));
        header.add(connectionLabel, BorderLayout.EAST);
        return header;
    }

    private JPanel createMetricPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 14, 0));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(1000, 112));
        voltageLabel = createMetricCard(panel, "VOLTAGE", "0.000 V", "DC BUS VOLTAGE", new Color(39, 119, 190));
        currentLabel = createMetricCard(panel, "CURRENT", "0.00000 A", "LOAD CURRENT", new Color(20, 150, 140));
        powerLabel = createMetricCard(panel, "POWER", "0.000 W", "CALCULATED POWER", new Color(130, 91, 190));
        temperatureLabel = createMetricCard(panel, "TEMPERATURE", "0.00 °C", "DS18B20 SENSOR", new Color(221, 139, 55));
        return panel;
    }

    private JLabel createMetricCard(JPanel parent, String title, String initial,
                                    String caption, Color accent) {
        JPanel card = new JPanel(new BorderLayout(8, 5)) {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(accent);
                g.fillRoundRect(0, 0, 5, getHeight(), 5, 5);
                g.dispose();
            }
        };
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(12, 17, 11, 12)));

        JLabel name = new JLabel(title);
        name.setFont(new Font("Segoe UI", Font.BOLD, 11));
        name.setForeground(MUTED);
        JLabel value = new JLabel(initial);
        value.setFont(new Font("Segoe UI", Font.BOLD, 25));
        value.setForeground(NAVY);
        JLabel note = new JLabel(caption);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        note.setForeground(new Color(145, 157, 170));

        JPanel middle = new JPanel(new BorderLayout());
        middle.setOpaque(false);
        middle.add(value, BorderLayout.CENTER);
        middle.add(note, BorderLayout.SOUTH);
        card.add(name, BorderLayout.NORTH);
        card.add(middle, BorderLayout.CENTER);
        parent.add(card);
        return value;
    }

    private JPanel createChartPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 14, 14));
        panel.setOpaque(false);
        voltageChart = new LiveChartPanel("VOLTAGE HISTORY", "Voltage (V)", MAX_POINTS, new Color(39, 119, 190));
        currentChart = new LiveChartPanel("CURRENT HISTORY", "Current (A)", MAX_POINTS, new Color(20, 150, 140));
        powerChart = new LiveChartPanel("POWER HISTORY", "Power (W)", MAX_POINTS, new Color(130, 91, 190));
        temperatureChart = new LiveChartPanel("TEMPERATURE HISTORY", "Temperature (°C)", MAX_POINTS, new Color(221, 139, 55));
        panel.add(voltageChart);
        panel.add(currentChart);
        panel.add(powerChart);
        panel.add(temperatureChart);
        return panel;
    }

    private JPanel createLowerPanel() {
        JPanel lower = new JPanel(new BorderLayout(14, 0));
        lower.setOpaque(false);
        lower.setPreferredSize(new Dimension(1000, 190));

        JPanel analysis = new JPanel(new GridLayout(4, 2, 8, 5));
        analysis.setBackground(Color.WHITE);
        analysis.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 14, 10, 14)));
        JLabel heading = new JLabel("AI ANALYSIS & PREDICTIONS");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 12));
        heading.setForeground(NAVY);
        analysis.add(heading);
        analysis.add(new JLabel(""));
        addAnalysisRow(analysis, "Rule-based analysis", "WAITING", 0);
        addAnalysisRow(analysis, "WEKA prediction", "WAITING", 1);
        addAnalysisRow(analysis, "Final status", "WAITING", 2);
        lower.add(analysis, BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout(0, 7));
        right.setOpaque(false);
        JPanel counts = new JPanel(new BorderLayout());
        counts.setOpaque(false);
        readingCountLabel = new JLabel("READINGS  0");
        alertCountLabel = new JLabel("ALERTS  0");
        styleCount(readingCountLabel);
        styleCount(alertCountLabel);
        counts.add(readingCountLabel, BorderLayout.WEST);
        counts.add(alertCountLabel, BorderLayout.EAST);
        right.add(counts, BorderLayout.NORTH);

        alertArea = new JTextArea(3, 35);
        alertArea.setEditable(false);
        alertArea.setLineWrap(true);
        alertArea.setWrapStyleWord(true);
        alertArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        alertArea.setForeground(new Color(90, 65, 45));
        alertArea.setBackground(new Color(255, 251, 244));
        alertArea.setBorder(new EmptyBorder(7, 9, 7, 9));
        JScrollPane scroll = new JScrollPane(alertArea);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER), "ALERT LOG"));
        right.add(scroll, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        startButton = createButton("START MONITORING", new Color(31, 143, 91));
        stopButton = createButton("STOP", new Color(190, 65, 65));
        JButton exportButton = createButton("EXPORT CSV", new Color(42, 104, 166));
        JButton clearButton = createButton("CLEAR ALERTS", new Color(104, 119, 137));
        startButton.addActionListener(e -> { if (startAction != null) startAction.run(); });
        stopButton.addActionListener(e -> { if (stopAction != null) stopAction.run(); });
        exportButton.addActionListener(e -> { if (exportAction != null) exportAction.run(); });
        clearButton.addActionListener(e -> { if (clearAction != null) clearAction.run(); });
        controls.add(startButton);
        controls.add(stopButton);
        controls.add(exportButton);
        controls.add(clearButton);
        right.add(controls, BorderLayout.SOUTH);
        lower.add(right, BorderLayout.CENTER);
        return lower;
    }

    private void addAnalysisRow(JPanel panel, String name, String initial, int row) {
        JLabel key = new JLabel(name);
        key.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        key.setForeground(MUTED);
        JLabel value = new JLabel(initial);
        value.setFont(new Font("Segoe UI", Font.BOLD, 12));
        value.setForeground(NAVY);
        if (row == 0) ruleStatusLabel = value;
        else if (row == 1) wekaStatusLabel = value;
        else finalStatusLabel = value;
        panel.add(key);
        panel.add(value);
    }

    private void styleCount(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(NAVY);
        label.setBorder(new EmptyBorder(2, 2, 2, 2));
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 10));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 13, 9, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    // Public API retained for compatibility with Main.java.
    public void setControlActions(Runnable start, Runnable stop, Runnable export, Runnable clear) {
        this.startAction = start;
        this.stopAction = stop;
        this.exportAction = export;
        this.clearAction = clear;
    }

    public void setMonitoringState(boolean active) {
        SwingUtilities.invokeLater(() -> {
            startButton.setEnabled(!active);
            stopButton.setEnabled(active);
            connectionLabel.setText(active ? "●  MONITORING LIVE" : "●  NOT MONITORING");
            connectionLabel.setForeground(active ? new Color(25, 139, 86) : MUTED);
            if (active) finalStatusLabel.setText("MONITORING");
        });
    }

    public void clearAlertsDisplay() {
        SwingUtilities.invokeLater(() -> {
            alertArea.setText("");
            alertCountLabel.setText("ALERTS  0");
        });
    }

    public void updateAlertCount(int count) {
        SwingUtilities.invokeLater(() -> alertCountLabel.setText("ALERTS  " + count));
    }

    public void updateReadings(double voltage, double current, double power,
                               double temperature, String ruleStatus,
                               String wekaStatus, String finalStatus,
                               int totalReadings, int pendingAlerts) {
        SwingUtilities.invokeLater(() -> {
            voltageLabel.setText(String.format(Locale.US, "%.2f V", voltage));
            currentLabel.setText(String.format(Locale.US, "%.5f A", current));
            powerLabel.setText(String.format(Locale.US, "%.3f W", power));
            temperatureLabel.setText(String.format(Locale.US, "%.2f °C", temperature));
            ruleStatusLabel.setText(ruleStatus);
            wekaStatusLabel.setText(wekaStatus);
            finalStatusLabel.setText(finalStatus);
            readingCountLabel.setText("READINGS  " + totalReadings);
            alertCountLabel.setText("ALERTS  " + pendingAlerts);

            voltageChart.addReading(voltage);
            currentChart.addReading(current);
            powerChart.addReading(power);
            temperatureChart.addReading(temperature);

            if (finalStatus != null && !"NORMAL".equalsIgnoreCase(finalStatus)
                    && !"LOW POWER".equalsIgnoreCase(finalStatus)
                    && !"LOW_POWER".equalsIgnoreCase(finalStatus)) {
                alertArea.append("•  " + finalStatus + "\n");
                alertArea.setCaretPosition(alertArea.getDocument().getLength());
            }
        });
    }

    /** Professional real-time chart with adaptive scale, grid, filled area and markers. */
    private static class LiveChartPanel extends JPanel {
        private final String chartTitle;
        private final String axisTitle;
        private final Deque<Double> readings = new ArrayDeque<>();
        private final int maxPoints;
        private final Color lineColor;

        LiveChartPanel(String title, String axis, int maxPoints, Color lineColor) {
            this.chartTitle = title;
            this.axisTitle = axis;
            this.maxPoints = maxPoints;
            this.lineColor = lineColor;
            setBackground(Color.WHITE);
            setOpaque(true);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 5, 4, 5)));
            setPreferredSize(new Dimension(500, 205));
            setMinimumSize(new Dimension(260, 105));
        }

        public synchronized void addReading(double value) {
            if (!Double.isFinite(value)) return;
            readings.addLast(value);
            while (readings.size() > maxPoints) readings.removeFirst();
            repaint();
        }

        private double niceStep(double rawStep) {
            if (!(rawStep > 0) || !Double.isFinite(rawStep)) return 1.0;
            double exponent = Math.floor(Math.log10(rawStep));
            double fraction = rawStep / Math.pow(10, exponent);
            double niceFraction;
            if (fraction <= 1.0) niceFraction = 1.0;
            else if (fraction <= 2.0) niceFraction = 2.0;
            else if (fraction <= 2.5) niceFraction = 2.5;
            else if (fraction <= 5.0) niceFraction = 5.0;
            else niceFraction = 10.0;
            return niceFraction * Math.pow(10, exponent);
        }

        private String valueFormat(double step) {
            int decimals = step >= 1 ? 0 : Math.min(7, Math.max(1,
                    (int) Math.ceil(-Math.log10(step)) + 1));
            return "%1$." + decimals + "f";
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                Double[] values;
                synchronized (this) { values = readings.toArray(new Double[0]); }

                // Chart heading and sample badge.
                g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g.setColor(NAVY);
                g.drawString(chartTitle, 15, 22);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g.setColor(MUTED);
                g.drawString(axisTitle, 15, 37);

                String sampleText = "LIVE  |  " + values.length + " SAMPLES";
                FontMetrics badgeFm = g.getFontMetrics();
                int badgeW = badgeFm.stringWidth(sampleText) + 16;
                g.setColor(new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 22));
                g.fillRoundRect(w - badgeW - 14, 8, badgeW, 21, 10, 10);
                g.setColor(lineColor);
                g.drawString(sampleText, w - badgeW - 6, 22);

                // Responsive plot margins: preserve the chart at smaller window heights.
                int top = h < 150 ? 42 : 51;
                int bottom = h < 150 ? 24 : 31;
                int right = 17;
                if (h - top - bottom < 18 || w < 260) return;

                if (values.length == 0) {
                    g.setColor(MUTED);
                    g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    g.drawString("Waiting for sensor data...", 30, top + 48);
                    return;
                }

                double dataMin = Double.POSITIVE_INFINITY;
                double dataMax = Double.NEGATIVE_INFINITY;
                for (double v : values) {
                    dataMin = Math.min(dataMin, v);
                    dataMax = Math.max(dataMax, v);
                }

                double rawRange = dataMax - dataMin;
                double basePad = Math.max(Math.abs(dataMax) * 0.005, 0.000001);
                double paddedMin = dataMin - (rawRange == 0 ? basePad : rawRange * 0.16);
                double paddedMax = dataMax + (rawRange == 0 ? basePad : rawRange * 0.16);
                double step = niceStep((paddedMax - paddedMin) / 4.0);
                double axisMin = Math.floor(paddedMin / step) * step;
                double axisMax = Math.ceil(paddedMax / step) * step;
                if (axisMax <= axisMin) axisMax = axisMin + step;
                String fmt = valueFormat(step);

                Font tickFont = new Font("Segoe UI", Font.PLAIN, 9);
                g.setFont(tickFont);
                FontMetrics fm = g.getFontMetrics();
                int maxLabelWidth = 0;
                for (int i = 0; i <= 4; i++) {
                    double tick = axisMax - (axisMax - axisMin) * i / 4.0;
                    maxLabelWidth = Math.max(maxLabelWidth,
                            fm.stringWidth(String.format(Locale.US, fmt, tick)));
                }

                int left = Math.max(57, maxLabelWidth + 17);
                int plotW = w - left - right;
                int plotH = h - top - bottom;
                if (plotW < 50 || plotH < 30) return;

                // Horizontal grid and properly right-aligned Y-axis labels.
                for (int i = 0; i <= 4; i++) {
                    double tick = axisMax - (axisMax - axisMin) * i / 4.0;
                    int y = top + (int) Math.round((double) i * plotH / 4.0);
                    g.setColor(GRID);
                    g.drawLine(left, y, left + plotW, y);
                    String label = String.format(Locale.US, fmt, tick);
                    g.setColor(MUTED);
                    g.drawString(label, left - 9 - fm.stringWidth(label), y + 3);
                }

                // Subtle vertical guides.
                for (int i = 0; i <= 4; i++) {
                    int x = left + (int) Math.round((double) i * plotW / 4.0);
                    g.setColor(new Color(241, 244, 248));
                    g.drawLine(x, top, x, top + plotH);
                }

                // Clip the series to the plot rectangle.
                Graphics2D plot = (Graphics2D) g.create();
                try {
                    plot.clipRect(left, top, plotW + 1, plotH + 1);
                    Path2D line = new Path2D.Double();
                    Path2D area = new Path2D.Double();
                    int firstX = left;
                    int firstY = top + plotH - (int) Math.round((values[0] - axisMin) / (axisMax - axisMin) * plotH);
                    area.moveTo(firstX, top + plotH);
                    area.lineTo(firstX, firstY);
                    line.moveTo(firstX, firstY);

                    int[] xs = new int[values.length];
                    int[] ys = new int[values.length];
                    for (int i = 0; i < values.length; i++) {
                        int x = values.length == 1 ? left + plotW
                                : left + (int) Math.round((double) i * plotW / (values.length - 1));
                        int y = top + plotH - (int) Math.round(
                                (values[i] - axisMin) / (axisMax - axisMin) * plotH);
                        xs[i] = x;
                        ys[i] = y;
                        if (i > 0) {
                            line.lineTo(x, y);
                            area.lineTo(x, y);
                        }
                    }
                    area.lineTo(xs[values.length - 1], top + plotH);
                    area.closePath();

                    Color fill = new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 24);
                    plot.setColor(fill);
                    plot.fill(area);
                    plot.setColor(lineColor);
                    plot.setStroke(new BasicStroke(2.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    plot.draw(line);

                    for (int i = 0; i < xs.length; i++) {
                        plot.setColor(Color.WHITE);
                        plot.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
                        plot.setColor(lineColor);
                        plot.fillOval(xs[i] - 2, ys[i] - 2, 4, 4);
                    }
                } finally {
                    plot.dispose();
                }

                // X-axis endpoint labels and latest value footer.
                g.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                g.setColor(MUTED);
                g.drawString("Oldest", left, h - 17);
                String newest = "Latest sample";
                g.drawString(newest, left + plotW - g.getFontMetrics().stringWidth(newest), h - 17);

                double latest = values[values.length - 1];
                String latestText = "Latest: " + String.format(Locale.US, fmt, latest) + "   " + axisTitle;
                g.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g.setColor(NAVY);
                g.drawString(latestText, 15, h - 5);
            } finally {
                g.dispose();
            }
        }
    }
}
