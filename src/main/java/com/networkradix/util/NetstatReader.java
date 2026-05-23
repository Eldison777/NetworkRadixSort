package com.networkradix.util;

import com.networkradix.model.Packet;

import java.io.*;
import java.util.*;
import java.util.regex.*;

public class NetstatReader {

    // Regex to match IPv4 addresses with port: 192.168.1.1:443
    private static final Pattern IP_PATTERN =
        Pattern.compile("(\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}):(\\d+)");

    // Runs netstat -n and parses real IP connections from this machine
    public static List<Packet> readFromNetstat() {
        List<Packet> packets = new ArrayList<>();
        try {
            String os  = System.getProperty("os.name").toLowerCase();
            String cmd = os.contains("win") ? "netstat -n" : "netstat -tn";

            Process process = Runtime.getRuntime().exec(cmd);
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );

            String line;
            while ((line = reader.readLine()) != null) {
                // Skip header lines
                if (line.trim().isEmpty() || line.contains("Proto")
                        || line.contains("Active") || line.contains("Local")) {
                    continue;
                }

                String[] parts = line.trim().split("\\s+");
                if (parts.length < 4) continue;

                // netstat columns: Proto  Local  Foreign  State
                String proto   = parts[0].toUpperCase();
                String localAddr   = parts[1];
                String foreignAddr = parts[2];

                Matcher srcMatcher = IP_PATTERN.matcher(localAddr);
                Matcher dstMatcher = IP_PATTERN.matcher(foreignAddr);

                if (srcMatcher.find() && dstMatcher.find()) {
                    String srcIP = srcMatcher.group(1);
                    String dstIP = dstMatcher.group(1);

                    // Skip loopback addresses
                    if (dstIP.startsWith("127.") || dstIP.startsWith("0.")) continue;

                    String protocol = proto.contains("UDP") ? "UDP" : "TCP";
                    int port        = Integer.parseInt(dstMatcher.group(2));
                    int size        = 64 + (port % 1400); // estimated size from port

                    packets.add(new Packet(srcIP, dstIP, size, protocol));
                }
            }
            reader.close();
        } catch (IOException e) {
            System.err.println("Netstat error: " + e.getMessage());
        }

        return packets;
    }
}