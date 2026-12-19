package com.nexora.launcher.connect;

import android.content.Context;
import android.os.Environment;
import android.os.StatFs;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * NEXORA Connect Core v1 — Giao thức đồng bộ có phiên bản giữa S21 Ultra & J2 Prime.
 * Hỗ trợ Bluetooth RFCOMM SPP và Local Wi-Fi TCP (cổng mặc định 49210).
 */
public class NexoraConnectCore {

    public static final int PROTOCOL_VERSION = 1;
    public static final int DEFAULT_LAN_PORT = 49210;
    public static final int MAX_FRAME_BYTES = 16 * 1024;
    public static final long MIN_FREE_STORAGE_BYTES = 150L * 1024L * 1024L;
    public static final String SPP_UUID = "6d4f8c2a-3b91-4f6b-9f1a-88e2c1b0a501";

    public enum ConnectionState {
        DISCONNECTED("Chưa kết nối"),
        PAIRING("Đang ghép đôi..."),
        CONNECTED_BT("Đã kết nối (Bluetooth)"),
        CONNECTED_WIFI("Đã kết nối (Wi-Fi nội bộ)");

        public final String labelVi;
        ConnectionState(String labelVi) { this.labelVi = labelVi; }
    }

    public interface StateListener {
        void onStateChanged(ConnectionState state);
    }

    private static NexoraConnectCore instance;
    private ExecutorService ioPool;
    private StateListener listener;
    private ConnectionState state = ConnectionState.DISCONNECTED;
    private String sessionKeyHex = "";
    private int seqCounter = 0;

    private NexoraConnectCore(Context context) {
        // Không cấp phát thread nền cho tới khi người dùng thực sự ghép đôi
    }

    public boolean hasEnoughStorageForFile(long incomingBytes) {
        StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
        long available = stat.getAvailableBytes();
        return (available - incomingBytes) >= MIN_FREE_STORAGE_BYTES;
    }

    private synchronized ExecutorService ensurePool() {
        if (ioPool == null || ioPool.isShutdown()) {
            ioPool = Executors.newSingleThreadExecutor();
        }
        return ioPool;
    }

    public static synchronized NexoraConnectCore getInstance(Context ctx) {
        if (instance == null) {
            instance = new NexoraConnectCore(ctx.getApplicationContext());
        }
        return instance;
    }

    public void setListener(StateListener listener) {
        this.listener = listener;
        if (listener != null) listener.onStateChanged(state);
    }

    public JSONObject buildSignedFrame(String type, String transport, JSONObject payload)
            throws Exception {
        JSONObject body = new JSONObject();
        body.put("v", PROTOCOL_VERSION);
        body.put("seq", ++seqCounter);
        body.put("ts", System.currentTimeMillis());
        body.put("type", type);
        body.put("transport", transport);
        body.put("from", "SM_G532F");
        body.put("payload", payload);

        String sig = computeHmacSha256(body.toString(), sessionKeyHex);
        body.put("sig", sig);
        return body;
    }

    public boolean verifyFrame(JSONObject frame) {
        try {
            if (frame.optInt("v", -1) != PROTOCOL_VERSION) return false;
            String receivedSig = frame.optString("sig", "");
            if (receivedSig.isEmpty() || sessionKeyHex.isEmpty()) return false;

            JSONObject unsigned = new JSONObject(frame.toString());
            unsigned.remove("sig");
            String expected = computeHmacSha256(unsigned.toString(), sessionKeyHex);
            return constantTimeEquals(expected, receivedSig);
        } catch (Exception e) {
            return false;
        }
    }

    private static String computeHmacSha256(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] digest = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }

    public void shutdown() {
        if (ioPool != null) {
            ioPool.shutdownNow();
            ioPool = null;
        }
        sessionKeyHex = "";
        state = ConnectionState.DISCONNECTED;
        if (listener != null) listener.onStateChanged(state);
    }
}
