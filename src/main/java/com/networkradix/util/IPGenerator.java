package com.networkradix.util;

import com.networkradix.model.Packet;

import java.util.*;

public class IPGenerator {

    private static final Random rand = new Random();

    private static final String[] PROTOCOLS = {"TCP", "UDP", "ICMP"};

    // Realistic subnet prefixes used in demos
    private static final String[] SUBNETS = {
        "192.168.", "10.0.", "10.1.", "172.16.", "172.17.",
        "8.8.",     "1.1.", "142.250.", "185.60.", "104.16."
    };

    public static List<Packet> generate(int count) {
        List<Packet> packets = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String src   = randomIP();
            String dst   = randomIP();
            int    size  = 64 + rand.nextInt(1437);  // 64B to 1500B
            String proto = PROTOCOLS[rand.nextInt(PROTOCOLS.length)];
            packets.add(new Packet(src, dst, size, proto));
        }
        return packets;
    }

    private static String randomIP() {
        String subnet = SUBNETS[rand.nextInt(SUBNETS.length)];
        return subnet + rand.nextInt(256) + "." + (1 + rand.nextInt(254));
    }
}