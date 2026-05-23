package com.networkradix.ui;

import com.networkradix.model.Packet;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.paint.Color;

public class PacketTableView extends TableView<Packet> {

    public PacketTableView() {
        buildColumns();
        colorRows();
        setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void buildColumns() {
        TableColumn<Packet, String> srcCol = new TableColumn<>("Source IP");
        srcCol.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(c.getValue().getSourceIP()));

        TableColumn<Packet, String> dstCol = new TableColumn<>("Dest IP");
        dstCol.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(c.getValue().getDestIP()));

        TableColumn<Packet, String> protoCol = new TableColumn<>("Protocol");
        protoCol.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(c.getValue().getProtocol()));
        protoCol.setMaxWidth(90);

        TableColumn<Packet, String> sizeCol = new TableColumn<>("Size");
        sizeCol.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(c.getValue().getSize() + " B"));
        sizeCol.setMaxWidth(80);

        TableColumn<Packet, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setMaxWidth(100);

        getColumns().addAll(srcCol, dstCol, protoCol, sizeCol, statusCol);
    }

    // Color rows based on packet status
    private void colorRows() {
        setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Packet packet, boolean empty) {
                super.updateItem(packet, empty);
                if (packet == null || empty) {
                    setStyle("");
                    return;
                }
                switch (packet.getStatus()) {
                    case "ACTIVE" -> setStyle("-fx-background-color: #1a3a5c;");
                    case "SORTED" -> setStyle("-fx-background-color: #1a3a1a;");
                    default       -> setStyle("");
                }
            }
        });
    }

    public void setPackets(ObservableList<Packet> packets) {
        setItems(packets);
        refresh();
    }
}