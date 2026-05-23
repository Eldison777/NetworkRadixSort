package com.networkradix.util;

import com.networkradix.model.Packet;

import java.util.ArrayList;
import java.util.List;

public class PcapReader {

    // Reads packets from a .pcap file (captured with Wireshark)
    // Pcap4J relies on a native library (WinPcap/Npcap on Windows, libpcap on Linux).
    // If that library is missing we fail gracefully and return an empty list so the
    // app still launches and the rest of the UI keeps working.
    public static List<Packet> readFromFile(String filePath) {
        List<Packet> packets = new ArrayList<>();
        try {
            packets.addAll(readWithPcap4j(filePath));
        } catch (UnsatisfiedLinkError | NoClassDefFoundError e) {
            System.err.println(
                "PCAP native library not available — install Npcap (Windows) " +
                "or libpcap (Linux/macOS) to read .pcap files. Returning empty list. " +
                "Cause: " + e.getMessage()
            );
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("PCAP read error: " + e.getMessage());
        }
        return packets;
    }

    // Isolated so the Pcap4J classes are only resolved when this method is invoked.
    // This means a missing native library throws at call time, not at class load.
    private static List<Packet> readWithPcap4j(String filePath) throws Exception {
        List<Packet> packets = new ArrayList<>();

        org.pcap4j.core.PcapHandle handle = org.pcap4j.core.Pcaps.openOffline(filePath);

        org.pcap4j.core.PacketListener listener = rawPacket -> {
            org.pcap4j.packet.IpV4Packet ipPacket =
                rawPacket.get(org.pcap4j.packet.IpV4Packet.class);
            if (ipPacket == null) return;

            String srcIP = ipPacket.getHeader().getSrcAddr().getHostAddress();
            String dstIP = ipPacket.getHeader().getDstAddr().getHostAddress();
            int    size  = ipPacket.length();

            String protocol = "TCP";
            if (ipPacket.get(org.pcap4j.packet.UdpPacket.class) != null) protocol = "UDP";
            else if (ipPacket.get(org.pcap4j.packet.TcpPacket.class) == null) protocol = "ICMP";

            packets.add(new Packet(srcIP, dstIP, size, protocol));
        };

        handle.loop(-1, listener);
        handle.close();
        return packets;
    }
}
