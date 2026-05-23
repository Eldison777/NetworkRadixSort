package com.networkradix.model;

public class Packet {

    private String sourceIP;
    private String destIP;
    private long ipAsLong;
    private int size;
    private String protocol;
    private String status; // WAITING, ACTIVE, SORTED

    public Packet(String sourceIP, String destIP, int size, String protocol) {
        this.sourceIP = sourceIP;
        this.destIP   = destIP;
        this.ipAsLong = ipToLong(destIP);
        this.size     = size;
        this.protocol = protocol;
        this.status   = "WAITING";
    }

    // Converts "192.168.1.5" to a long for numeric sorting
    public static long ipToLong(String ip) {
        String[] parts = ip.split("\\.");
        long result = 0;
        for (String part : parts) {
            result = result * 256 + Long.parseLong(part.trim());
        }
        return result;
    }

    // Converts long back to IP string for display
    public static String longToIp(long ip) {
        return ((ip >> 24) & 0xFF) + "."
             + ((ip >> 16) & 0xFF) + "."
             + ((ip >>  8) & 0xFF) + "."
             + ( ip        & 0xFF);
    }

    // Getters
    public String getSourceIP()  { return sourceIP; }
    public String getDestIP()    { return destIP; }
    public long   getIpAsLong()  { return ipAsLong; }
    public int    getSize()      { return size; }
    public String getProtocol()  { return protocol; }
    public String getStatus()    { return status; }

    // Setters
    public void setStatus(String status)    { this.status   = status; }
    public void setIpAsLong(long ipAsLong)  { this.ipAsLong = ipAsLong; }
    public void setDestIP(String destIP)    { this.destIP   = destIP; }
    public void setSourceIP(String src)     { this.sourceIP = src; }
    public void setSize(int size)           { this.size     = size; }
    public void setProtocol(String proto)   { this.protocol = proto; }

    @Override
    public String toString() {
        return sourceIP + " -> " + destIP + " [" + protocol + "] " + size + "B";
    }
}