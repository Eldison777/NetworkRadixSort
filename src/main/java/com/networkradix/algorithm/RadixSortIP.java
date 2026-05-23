package com.networkradix.algorithm;

import com.networkradix.model.Packet;
import com.networkradix.model.SortStep;

import java.util.*;

public class RadixSortIP {

    // Sorts packets by destination IP using LSD Radix Sort
    // Returns a list of SortStep snapshots — one per pass
    public List<SortStep> sort(List<Packet> input) {
        List<SortStep> steps = new ArrayList<>();

        // Work on a copy so original list is untouched
        List<Packet> arr = new ArrayList<>(input);

        // 4 passes — one per byte of the 32-bit IP address
        for (int bytePos = 0; bytePos < 4; bytePos++) {
            final int shift = bytePos * 8;

            // 256 buckets — one per possible byte value (0-255)
            List<List<Packet>> buckets = new ArrayList<>();
            for (int i = 0; i < 256; i++) buckets.add(new ArrayList<>());

            // Distribute packets into buckets based on current byte
            for (Packet p : arr) {
                int digit = (int) ((p.getIpAsLong() >> shift) & 0xFF);
                buckets.get(digit).add(p);
            }

            // Collect back from buckets in order
            arr.clear();
            for (List<Packet> bucket : buckets) arr.addAll(bucket);

            // Build a summarized bucket count (256 → grouped into 10 for display)
            int[] displayCounts = new int[10];
            for (int i = 0; i < 256; i++) {
                displayCounts[i * 10 / 256] += buckets.get(i).size();
            }

            String desc = "Pass " + (bytePos + 1) + " of 4 — sorting by " +
                          getOctetLabel(bytePos);

            steps.add(new SortStep(arr, displayCounts, bytePos, desc));
        }

        return steps;
    }

    private String getOctetLabel(int bytePos) {
        switch (bytePos) {
            case 0: return "last octet  (x.x.x.?)";
            case 1: return "third octet (x.x.?.x)";
            case 2: return "second octet (x.?.x.x)";
            case 3: return "first octet  (?.x.x.x)";
            default: return "";
        }
    }
}