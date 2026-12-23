package org.fitness.view.components;

import org.fitness.models.health.BodyCompositionEntry;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class WeightChartPanel extends JPanel {

    private static final int LEFT = 65;
    private static final int RIGHT = 25;
    private static final int TOP = 30;
    private static final int BOTTOM = 55;

    private static final int DAYS = 14;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("M/d");

    private final Map<LocalDate, Double> weights = new TreeMap<>();

    private LocalDate endDate = LocalDate.now();

    public WeightChartPanel() {
        setPreferredSize(new Dimension(600, 260));
        setBackground(Color.WHITE);
    }

    public void setEntries(List<BodyCompositionEntry> entries) {

        weights.clear();

        endDate = LocalDate.now();

        LocalDate startDate = endDate.minusDays(DAYS - 1);

        // Entries are assumed to be in chronological order.
        // Later entries for the same day replace earlier ones.
        for (BodyCompositionEntry entry : entries) {

            LocalDate date = entry.getDate()
                    .toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            if (date.isBefore(startDate) || date.isAfter(endDate)) {
                continue;
            }

            Double weight = entry.getWeightInLbs();

            if (weight != null && Double.isFinite(weight)) {
                weights.put(date, weight);
            }
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        try {
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            int chartWidth = width - LEFT - RIGHT;
            int chartHeight = height - TOP - BOTTOM;

            if (chartWidth <= 0 || chartHeight <= 0) {
                return;
            }

            int chartBottom = TOP + chartHeight;

            g.setColor(Color.DARK_GRAY);

            g.drawString("Weight (lbs)", 10, 18);

            // Draw axes
            g.drawLine(LEFT, TOP, LEFT, chartBottom);
            g.drawLine(LEFT, chartBottom,
                    LEFT + chartWidth, chartBottom);

            if (weights.isEmpty()) {

                g.drawString(
                        "No weight measurements recorded in the last 14 days.",
                        LEFT + 15,
                        TOP + chartHeight / 2
                );

                return;
            }

            double minWeight = weights.values()
                    .stream()
                    .mapToDouble(Double::doubleValue)
                    .min()
                    .orElse(0);

            double maxWeight = weights.values()
                    .stream()
                    .mapToDouble(Double::doubleValue)
                    .max()
                    .orElse(0);

            // Add padding so points don't sit on the chart edges
            double padding = Math.max(
                    1.0,
                    (maxWeight - minWeight) * 0.15
            );

            double minY = minWeight - padding;
            double maxY = maxWeight + padding;

            // Horizontal grid lines
            g.setColor(Color.LIGHT_GRAY);

            for (int i = 0; i <= 4; i++) {

                int y = TOP + i * chartHeight / 4;

                g.drawLine(
                        LEFT,
                        y,
                        LEFT + chartWidth,
                        y
                );

                double value = maxY
                        - i * (maxY - minY) / 4;

                g.setColor(Color.DARK_GRAY);

                g.drawString(
                        String.format("%.1f", value),
                        12,
                        y + 5
                );

                g.setColor(Color.LIGHT_GRAY);
            }

            LocalDate startDate = endDate.minusDays(DAYS - 1);

            Path2D line = new Path2D.Double();

            boolean started = false;

            for (int day = 0; day < DAYS; day++) {

                LocalDate date = startDate.plusDays(day);

                int x = LEFT
                        + day * chartWidth / (DAYS - 1);

                // Show every other date label
                if (day % 2 == 0 || day == DAYS - 1) {

                    g.setColor(Color.DARK_GRAY);

                    g.drawString(
                            date.format(DATE_FORMAT),
                            x - 12,
                            chartBottom + 20
                    );
                }

                Double weight = weights.get(date);

                if (weight == null) {
                    continue;
                }

                int y = TOP + (int) Math.round(
                        (maxY - weight)
                                / (maxY - minY)
                                * chartHeight
                );

                if (!started) {
                    line.moveTo(x, y);
                    started = true;
                } else {
                    line.lineTo(x, y);
                }
            }

            // Draw connecting line
            g.setColor(new Color(40, 110, 200));
            g.setStroke(new BasicStroke(2.5f));
            g.draw(line);

            // Draw individual measurement points
            for (int day = 0; day < DAYS; day++) {

                LocalDate date = startDate.plusDays(day);
                Double weight = weights.get(date);

                if (weight == null) {
                    continue;
                }

                int x = LEFT
                        + day * chartWidth / (DAYS - 1);

                int y = TOP + (int) Math.round(
                        (maxY - weight)
                                / (maxY - minY)
                                * chartHeight
                );

                g.setColor(new Color(40, 110, 200));
                g.fillOval(x - 4, y - 4, 8, 8);
            }

        } finally {
            g.dispose();
        }
    }
}