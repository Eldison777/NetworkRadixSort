package com.networkradix.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class BucketPanel extends HBox {

    private static final int BUCKET_COUNT = 10;
    private final Label[] countLabels = new Label[BUCKET_COUNT];
    private final VBox[]  bucketBoxes = new VBox[BUCKET_COUNT];

    public BucketPanel() {
        setSpacing(4);
        setAlignment(Pos.BOTTOM_CENTER);
        buildBuckets();
    }

    private void buildBuckets() {
        for (int i = 0; i < BUCKET_COUNT; i++) {
            countLabels[i] = new Label("0");
            countLabels[i].setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 11px;");

            Label indexLabel = new Label(String.valueOf(i));
            indexLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 10px;");

            VBox box = new VBox(4, countLabels[i], indexLabel);
            box.setAlignment(Pos.CENTER);
            box.setPrefWidth(48);
            box.setPrefHeight(52);
            box.setStyle("-fx-border-color: #2d3748; -fx-border-width: 0.5px; " +
                         "-fx-border-radius: 4; -fx-background-radius: 4;");

            bucketBoxes[i] = box;
            getChildren().add(box);
        }
    }

    // Update bucket counts and highlight active ones
    public void update(int[] counts) {
        for (int i = 0; i < BUCKET_COUNT; i++) {
            int count = (counts != null && i < counts.length) ? counts[i] : 0;
            countLabels[i].setText(String.valueOf(count));

            if (count > 0) {
                bucketBoxes[i].setStyle(
                    "-fx-border-color: #378ADD; -fx-border-width: 1px; " +
                    "-fx-border-radius: 4; -fx-background-color: #1a2a3a; " +
                    "-fx-background-radius: 4;"
                );
                countLabels[i].setStyle("-fx-text-fill: #60a5fa; -fx-font-size: 11px; -fx-font-weight: bold;");
            } else {
                bucketBoxes[i].setStyle(
                    "-fx-border-color: #2d3748; -fx-border-width: 0.5px; " +
                    "-fx-border-radius: 4; -fx-background-radius: 4;"
                );
                countLabels[i].setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 11px;");
            }
        }
    }

    public void reset() {
        update(new int[BUCKET_COUNT]);
    }
}