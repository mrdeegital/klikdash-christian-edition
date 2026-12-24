package com.ashafizullah.klikdash;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * Penguji protokol ADB TCP tingkat rendah (mengirim paket jabat tangan {@code CNXN} dan memvalidasi magic serta
 * checksum balasan {@code CNXN}/{@code AUTH}), plus validator alamat LAN privat RFC1918 dari CleanYourHeadunit.
 */
final class AdbProbe {
    static final int A_CNXN = 0x4e584e43;
    static final int A_AUTH = 0x48545541;
    private static final int MAX_PAYLOAD = 65536;

    private AdbProbe() { }

    static boolean listening(int port) {
        return listening("127.0.0.1", port);
    }

    static boolean listening(String host, int port) {
        if (!isValidPort(port)) return false;
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(host, port), 1200);
            s.setSoTimeout(1600);
            byte[] body = "host::features=shell_v2\0".getBytes(StandardCharsets.UTF_8);
            byte[] frame = encodeCnxnFrame(body);
            s.getOutputStream().write(frame);
            s.getOutputStream().flush();

            DataInputStream in = new DataInputStream(s.getInputStream());
            byte[] hdr = new byte[24];
            in.readFully(hdr);
            int[] meta = parseHeader(hdr);
            if (meta == null) return false;
            int len = meta[1], checksum = meta[2];
            byte[] payload = new byte[len];
            in.readFully(payload);
            return checksum(payload) == checksum;
        } catch (IOException e) {
            return false;
        }
    }

    static byte[] encodeCnxnFrame(byte[] body) {
        return ByteBuffer.allocate(24 + body.length).order(ByteOrder.LITTLE_ENDIAN)
                .putInt(A_CNXN)
                .putInt(0x01000000)
                .putInt(4096)
                .putInt(body.length)
                .putInt(checksum(body))
                .putInt(~A_CNXN)
                .put(body)
                .array();
    }

    /** Kembalikan {@code [cmd, length, checksum]} jika header valid untuk {@code CNXN}/{@code AUTH}, else {@code null}. */
    static int[] parseHeader(byte[] hdr24) {
        if (hdr24 == null || hdr24.length < 24) return null;
        ByteBuffer b = ByteBuffer.wrap(hdr24).order(ByteOrder.LITTLE_ENDIAN);
        int cmd = b.getInt();
        b.getInt(); // arg0
        b.getInt(); // arg1
        int len = b.getInt();
        int csum = b.getInt();
        int magic = b.getInt();
        if (magic != ~cmd || len < 0 || len > MAX_PAYLOAD) return null;
        if (cmd != A_CNXN && cmd != A_AUTH) return null;
        return new int[]{cmd, len, csum};
    }

    static int checksum(byte[] data) {
        int s = 0;
        for (byte value : data) s += (value & 0xFF);
        return s;
    }

    static boolean isValidPort(int port) {
        return port >= 1 && port <= 65535;
    }

    static boolean isValidLanHost(String ip) {
        if (ip == null) return false;
        String s = ip.trim();
        if ("127.0.0.1".equals(s)) return true;
        String[] parts = s.split("\\.", -1);
        if (parts.length != 4) return false;
        int[] o = new int[4];
        for (int i = 0; i < 4; i++) {
            try {
                if (parts[i].isEmpty() || parts[i].length() > 3) return false;
                o[i] = Integer.parseInt(parts[i]);
                if (o[i] < 0 || o[i] > 255) return false;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return o[0] == 10
                || (o[0] == 172 && o[1] >= 16 && o[1] <= 31)
                || (o[0] == 192 && o[1] == 168);
    }
}
