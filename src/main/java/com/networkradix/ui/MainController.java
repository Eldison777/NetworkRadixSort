package com.networkradix.ui;

import com.networkradix.algorithm.RadixSortIP;
import com.networkradix.model.Packet;
import com.networkradix.model.SortStep;
import com.networkradix.util.IPGenerator;
import com.networkradix.util.NetstatReader;
import com.networkradix.util.PcapReader;
import javafx.animation.*;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainController {

    private List<Packet> packets = new ArrayList<>();
    private List<SortStep> steps;
    private int stepIndex = 0;
    private Timeline timeline;
    private long startTime;

    // UI components
    private BarChartPane   barChart;
    private BucketPanel    bucketPanel;
    private PacketTableView tableView;
    private ObservableList<Packet> tableData;

    private Label statTotal, statSorted, statPass, statTime, passDesc;
    private Label[] passIndicators = new Label[4];
    private Slider packetSlider, speedSlider;
    private Button sortBtn;

    private final RadixSortIP radixSort = new RadixSortIP();

    public Parent getRoot() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0d1117;");
        root.setTop(buildTopBar());
        root.setCenter(buildMainArea());
        root.setBottom(buildBottomBar());

        // Generate initial packets
        generatePackets(30);
        return root;
    }

    // ── Top bar

    private HBox buildTopBar() {
        Label title = new Label("RouterSort — IP Packet Visualizer");
        title.setStyle("-fx-text-fill: #e5e7eb; -fx-font-size: 14px; -fx-font-weight: bold;");

        Label badge = new Label("Radix Sort LSD");
        badge.setStyle("-fx-background-color: #1a3a5c; -fx-text-fill: #60a5fa; " +
                       "-fx-padding: 2 8 2 8; -fx-background-radius: 4; -fx-font-size: 11px;");

        sortBtn = new Button("▶  Sort");
        sortBtn.setStyle(btnStyle("#1a3a5c", "#60a5fa"));
        sortBtn.setOnAction(e -> startSort());

        Button genBtn = new Button("⟳  Generate");
        genBtn.setStyle(btnStyle("#1e293b", "#9ca3af"));
        genBtn.setOnAction(e -> generatePackets((int) packetSlider.getValue()));

        Button netstatBtn = new Button("⬡  Netstat");
        netstatBtn.setStyle(btnStyle("#1e293b", "#9ca3af"));
        netstatBtn.setOnAction(e -> loadNetstat());

        Button pcapBtn = new Button("⬡  Load .pcap");
        pcapBtn.setStyle(btnStyle("#1e293b", "#9ca3af"));
        pcapBtn.setOnAction(e -> loadPcap());

        HBox left  = new HBox(10, title, badge);
        left.setAlignment(Pos.CENTER_LEFT);
        HBox right = new HBox(8, genBtn, netstatBtn, pcapBtn, sortBtn);
        right.setAlignment(Pos.CENTER_RIGHT);

        HBox bar = new HBox();
        HBox.setHgrow(left, Priority.ALWAYS);
        bar.getChildren().addAll(left, right);
        bar.setPadding(new Insets(10, 16, 10, 16));
        bar.setStyle("-fx-background-color: #161b22; -fx-border-color: #2d3748; " +
                     "-fx-border-width: 0 0 1 0;");
        return bar;
    }

    // ── Stats row ────────────────────────────────────────────────────────────

    private HBox buildStatsRow() {
        statTotal  = new Label(String.valueOf(packets.size()));
        statSorted = new Label("0");
        statPass   = new Label("—");
        statTime   = new Label("—");

        HBox row = new HBox(8,
            statCard("Packets",  statTotal,  "#378ADD"),
            statCard("Sorted",   statSorted, "#639922"),
            statCard("Pass",     statPass,   "#BA7517"),
            statCard("Time (ms)", statTime,  "#9ca3af")
        );
        row.setPadding(new Insets(10, 16, 10, 16));
        row.setStyle("-fx-border-color: #2d3748; -fx-border-width: 0 0 1 0;");
        return row;
    }

    private VBox statCard(String label, Label valueLabel, String color) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px;");
        valueLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 22px; -fx-font-weight: bold;");
        VBox card = new VBox(2, lbl, valueLabel);
        card.setPadding(new Insets(8, 14, 8, 14));
        card.setStyle("-fx-background-color: #161b22; -fx-background-radius: 6;");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // ── Main area ─────────────────────────────────────────────────────────

    private VBox buildMainArea() {
        // Stats
        HBox stats = buildStatsRow();

        // Bar chart
        barChart = new BarChartPane(700, 130);
        Label barLabel = sectionLabel("IP address distribution");
        VBox barBox = new VBox(6, barLabel, barChart);

        // Bucket panel
        Label bucketLabel = sectionLabel("Buckets (0–9 grouped)");
        bucketPanel = new BucketPanel();
        VBox bucketBox = new VBox(6, bucketLabel, bucketPanel);

        // Controls sidebar
        VBox controls = buildControls();
        controls.setPrefWidth(200);

        HBox center = new HBox(12, new VBox(12, barBox, bucketBox), controls);
        center.setPadding(new Insets(14, 16, 14, 16));
        HBox.setHgrow(center.getChildren().get(0), Priority.ALWAYS);

        // Packet table
        tableData = FXCollections.observableArrayList();
        tableView = new PacketTableView();
        tableView.setPackets(tableData);
        tableView.setPrefHeight(220);

        Label tableLabel = sectionLabel("Packet queue");
        VBox tableBox = new VBox(6, tableLabel, tableView);
        tableBox.setPadding(new Insets(0, 16, 12, 16));

        VBox main = new VBox(0, stats, center, tableBox);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        return main;
    }

    // ── Controls sidebar ──────────────────────────────────────────────────

    private VBox buildControls() {
        // Packet count slider
        packetSlider = new Slider(10, 200, 30);
        Label pktLabel = new Label("Packets: 30");
        pktLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 11px;");
        packetSlider.valueProperty().addListener((o, ov, nv) -> {
            pktLabel.setText("Packets: " + nv.intValue());
        });
        styleSlider(packetSlider);

        // Speed slider
        speedSlider = new Slider(1, 3, 2);
        speedSlider.setSnapToTicks(true);
        speedSlider.setMajorTickUnit(1);
        Label spdLabel = new Label("Speed: Normal");
        spdLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 11px;");
        speedSlider.valueProperty().addListener((o, ov, nv) -> {
            String[] labels = {"", "Slow", "Normal", "Fast"};
            spdLabel.setText("Speed: " + labels[nv.intValue()]);
        });
        styleSlider(speedSlider);

        // Playback buttons
        Button playBtn  = iconBtn("▶");
        Button pauseBtn = iconBtn("⏸");
        Button stepBtn  = iconBtn("→");
        Button resetBtn = iconBtn("↺");
        playBtn.setOnAction(e -> startSort());
        pauseBtn.setOnAction(e -> pauseSort());
        stepBtn.setOnAction(e -> stepForward());
        resetBtn.setOnAction(e -> reset());

        HBox playbar = new HBox(4, playBtn, pauseBtn, stepBtn, resetBtn);

        // Pass indicators
        HBox passRow = new HBox(4);
        String[] passLabels = {"Octet 4", "Octet 3", "Octet 2", "Octet 1"};
        for (int i = 0; i < 4; i++) {
            passIndicators[i] = new Label(passLabels[i]);
            passIndicators[i].setStyle(pillStyle(false, false));
            passRow.getChildren().add(passIndicators[i]);
        }

        // Legend
        VBox legend = new VBox(5,
            legendItem("#2a4a7f", "Waiting"),
            legendItem("#378ADD", "Active"),
            legendItem("#639922", "Sorted")
        );

        VBox sidebar = new VBox(14,
            labeledGroup("Packets", pktLabel, packetSlider),
            labeledGroup("Speed",   spdLabel,  speedSlider),
            playbar,
            new VBox(6, sectionLabel("Pass"), passRow),
            new VBox(6, sectionLabel("Legend"), legend)
        );
        sidebar.setPadding(new Insets(0, 0, 0, 8));
        return sidebar;
    }

    // ── Bottom bar ────────────────────────────────────────────────────────

    private HBox buildBottomBar() {
        passDesc = new Label("Ready — press Sort to begin");
        passDesc.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px; -fx-font-family: monospace;");

        HBox bar = new HBox(passDesc);
        bar.setPadding(new Insets(8, 16, 8, 16));
        bar.setStyle("-fx-background-color: #161b22; -fx-border-color: #2d3748; " +
                     "-fx-border-width: 1 0 0 0;");
        return bar;
    }

    // ── Sort logic ────────────────────────────────────────────────────────

    private void generatePackets(int count) {
        stopTimeline();
        packets = IPGenerator.generate(count);
        steps   = null;
        stepIndex = 0;
        refreshTable();
        barChart.render(packets);
        bucketPanel.reset();
        resetPassUI();
        statTotal.setText(String.valueOf(packets.size()));
        statSorted.setText("0");
        statPass.setText("—");
        statTime.setText("—");
        passDesc.setText("Ready — press Sort to begin");
        sortBtn.setText("▶  Sort");
    }

    private void loadNetstat() {
        stopTimeline();
        List<Packet> loaded = NetstatReader.readFromNetstat();
        if (loaded.isEmpty()) {
            passDesc.setText("No packets found — try running as Administrator");
            return;
        }
        packets = loaded;
        steps = null; stepIndex = 0;
        refreshTable();
        barChart.render(packets);
        bucketPanel.reset();
        statTotal.setText(String.valueOf(packets.size()));
        passDesc.setText("Loaded " + packets.size() + " real packets from netstat");
    }

    private void loadPcap() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open .pcap file");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("PCAP Files", "*.pcap", "*.pcapng"));
        File file = chooser.showOpenDialog(null);
        if (file == null) return;

        stopTimeline();
        packets = PcapReader.readFromFile(file.getAbsolutePath());
        steps = null; stepIndex = 0;
        refreshTable();
        barChart.render(packets);
        bucketPanel.reset();
        statTotal.setText(String.valueOf(packets.size()));
        passDesc.setText("Loaded " + packets.size() + " packets from " + file.getName());
    }

    private void startSort() {
        if (packets == null || packets.isEmpty()) return;
        if (steps == null) {
            steps     = radixSort.sort(packets);
            stepIndex = 0;
            startTime = System.currentTimeMillis();
        }
        stopTimeline();

        int speedMs = getSpeedMs();
        timeline    = new Timeline();
        timeline.setCycleCount(1);

        final int startIdx = stepIndex;
        for (int i = startIdx; i < steps.size(); i++) {
            final SortStep step = steps.get(i);
            final int nextIndex = i + 1;
            KeyFrame kf = new KeyFrame(
                Duration.millis((long)(i - startIdx + 1) * speedMs),
                e -> {
                    stepIndex = nextIndex;
                    applyStep(step);
                }
            );
            timeline.getKeyFrames().add(kf);
        }

        timeline.setOnFinished(e -> {
            sortBtn.setText("✓  Done");
            passDesc.setText("Sorting complete — " + packets.size() + " packets sorted");
        });
        timeline.play();
    }

    private void pauseSort() {
        if (timeline != null) timeline.pause();
    }

    private void stepForward() {
        stopTimeline();
        if (steps == null) {
            steps     = radixSort.sort(packets);
            stepIndex = 0;
            startTime = System.currentTimeMillis();
        }
        if (stepIndex < steps.size()) {
            applyStep(steps.get(stepIndex));
            stepIndex++;
        }
    }

    private void reset() {
        stopTimeline();
        generatePackets((int) packetSlider.getValue());
    }

    private void applyStep(SortStep step) {
        packets = step.packets;

        // Mark all as sorted on last pass, active otherwise
        for (int i = 0; i < packets.size(); i++) {
            if (step.bytePosition == 3) {
                packets.get(i).setStatus("SORTED");
            } else {
                packets.get(i).setStatus(i % 3 == 0 ? "ACTIVE" : "WAITING");
            }
        }

        refreshTable();
        barChart.render(packets);
        bucketPanel.update(step.bucketCounts);
        updatePassUI(step.bytePosition);

        int sorted = step.bytePosition == 3 ? packets.size() :
                     (int)(packets.size() * (step.bytePosition + 1) / 4.0);
        statSorted.setText(String.valueOf(sorted));
        statPass.setText((step.bytePosition + 1) + " / 4");
        statTime.setText(String.valueOf(System.currentTimeMillis() - startTime));
        passDesc.setText(step.description);
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private void refreshTable() {
        tableData.setAll(packets);
    }

    private void stopTimeline() {
        if (timeline != null) { timeline.stop(); timeline = null; }
    }

    private int getSpeedMs() {
        int speed = (int) speedSlider.getValue();
        return speed == 1 ? 900 : speed == 2 ? 400 : 120;
    }

    private void updatePassUI(int pass) {
        for (int i = 0; i < 4; i++) {
            boolean done    = i < pass;
            boolean current = i == pass;
            passIndicators[i].setStyle(pillStyle(done, current));
        }
    }

    private void resetPassUI() {
        for (Label l : passIndicators) l.setStyle(pillStyle(false, false));
    }

    // ── Style helpers ─────────────────────────────────────────────────────

    private String pillStyle(boolean done, boolean current) {
        if (current) return "-fx-background-color:#1a3a5c; -fx-text-fill:#60a5fa; " +
                           "-fx-padding:3 8 3 8; -fx-background-radius:10; -fx-font-size:10px;";
        if (done)    return "-fx-background-color:#1a3a1a; -fx-text-fill:#86efac; " +
                           "-fx-padding:3 8 3 8; -fx-background-radius:10; -fx-font-size:10px;";
        return "-fx-background-color:#1e293b; -fx-text-fill:#6b7280; " +
               "-fx-padding:3 8 3 8; -fx-background-radius:10; -fx-font-size:10px;";
    }

    private String btnStyle(String bg, String fg) {
        return "-fx-background-color:" + bg + "; -fx-text-fill:" + fg + "; " +
               "-fx-border-color:" + fg + "; -fx-border-width:0.5; " +
               "-fx-border-radius:6; -fx-background-radius:6; " +
               "-fx-padding:5 12 5 12; -fx-font-size:12px; -fx-cursor:hand;";
    }

    private Button iconBtn(String icon) {
        Button b = new Button(icon);
        b.setStyle("-fx-background-color:#1e293b; -fx-text-fill:#9ca3af; " +
                   "-fx-border-color:#2d3748; -fx-border-width:0.5; " +
                   "-fx-border-radius:6; -fx-background-radius:6; " +
                   "-fx-padding:5 10 5 10; -fx-font-size:12px; -fx-cursor:hand;");
        HBox.setHgrow(b, Priority.ALWAYS);
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    private void styleSlider(Slider s) {
        s.setStyle("-fx-control-inner-background: #2d3748;");
    }

    private Label sectionLabel(String text) {
        Label l = new Label(text.toUpperCase());
        l.setStyle("-fx-text-fill:#6b7280; -fx-font-size:10px; -fx-font-weight:bold;");
        return l;
    }

    private VBox labeledGroup(String title, Label valueLabel, Slider slider) {
        return new VBox(4, new HBox(6, sectionLabel(title), valueLabel), slider);
    }

    private HBox legendItem(String color, String label) {
        javafx.scene.shape.Rectangle dot = new javafx.scene.shape.Rectangle(8, 8);
        dot.setFill(Color.web(color));
        dot.setArcWidth(2); dot.setArcHeight(2);
        Label l = new Label(label);
        l.setStyle("-fx-text-fill:#9ca3af; -fx-font-size:11px;");
        return new HBox(6, dot, l);
    }
}
