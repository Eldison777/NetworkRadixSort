package com.networkradix.ui;

import com.networkradix.model.Packet;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class BarChartPane extends Canvas {

    private static final Color COLOR_WAITING = Color.web("#2a4a7f");
    private static final Color COLOR_ACTIVE  = Color.web("#378ADD");
    private static final Color COLOR_SORTED  = Color.web("#639922");
    private static final Color COLOR_BG      = Color.web("#0d1117");

    public BarChartPane(double width, double height) {
        super(width, height);
    }

    public void render(List<Packet> packets) {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        // Clear background
        gc.setFill(COLOR_BG);
        gc.fillRect(0, 0, w, h);

        if (packets == null || packets.isEmpty()) return;

        // Find max IP value for proportional bar height
        long maxIP = packets.stream()
                            .mapToLong(Packet::getIpAsLong)
                            .max().orElse(1L);

        double barWidth  = (w - 2) / packets.size();
        double maxHeight = h - 10;

        for (int i = 0; i < packets.size(); i++) {
            Packet p      = packets.get(i);
            double barH   = Math.max(4, (p.getIpAsLong() / (double) maxIP) * maxHeight);
            double x      = i * barWidth;
            double y      = h - barH;

            // Choose color based on status
            switch (p.getStatus()) {
                case "ACTIVE" -> gc.setFill(COLOR_ACTIVE);
                case "SORTED" -> gc.setFill(COLOR_SORTED);
                default       -> gc.setFill(COLOR_WAITING);
            }

            gc.fillRoundRect(x + 1, y, barWidth - 2, barH, 2, 2);
        }
    }
}