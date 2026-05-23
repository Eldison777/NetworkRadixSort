package com.networkradix.model;

import java.util.List;
import java.util.ArrayList;

public class SortStep {

    public List<Packet> packets;     // packet order after this pass
    public int[]  bucketCounts;      // how many packets went into each bucket (0-9)
    public int    bytePosition;      // 0=last octet, 1, 2, 3=first octet
    public String description;       // human-readable description for UI

    public SortStep(List<Packet> packets, int[] bucketCounts,
                    int bytePosition, String description) {
        this.packets      = new ArrayList<>(packets);
        this.bucketCounts = bucketCounts.clone();
        this.bytePosition = bytePosition;
        this.description  = description;
    }

    // Returns which octet is being sorted as a readable string
    public String getOctetLabel() {
        switch (bytePosition) {
            case 0: return "last octet  (x.x.x.?)";
            case 1: return "third octet (x.x.?.x)";
            case 2: return "second octet (x.?.x.x)";
            case 3: return "first octet  (?.x.x.x)";
            default: return "";
        }
    }
}