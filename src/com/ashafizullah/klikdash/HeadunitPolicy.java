package com.ashafizullah.klikdash;

import java.util.regex.Pattern;

/**
 * Penjaga kebijakan perintah istimewa: hanya menerima operasi dan argumen yang telah divalidasi ketat
 * (tanpa injeksi shell bebas), diadaptasi dari CleanYourHeadunit {@code LocalPolicy}.
 */
final class HeadunitPolicy {
    static final Pattern PACKAGE_RE = Pattern.compile("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+");

    private HeadunitPolicy() { }

    static String command(String op, String arg) {
        String safeArg = arg == null ? "" : arg.trim();
        switch (op == null ? "" : op) {
            case "identity":
                return "id -u";
            case "enabled":
                return "pm list packages -e --user 0";
            case "disabled":
                return "pm list packages -d --user 0";
            case "device":
                return "getprop ro.product.manufacturer; getprop ro.product.model; getprop ro.build.version.release; getprop ro.product.device; getprop ro.board.platform";
            case "androidId":
                return "settings get secure android_id";
            case "serial":
                return "getprop ro.build.fingerprint; getprop ro.serialno";
            case "home":
                return "cmd package resolve-activity --brief --user 0 -a android.intent.action.MAIN -c android.intent.category.HOME";
            case "ime":
                return "settings get secure default_input_method";
            case "disable":
            case "enable":
                if (!PACKAGE_RE.matcher(safeArg).matches()) {
                    throw new IllegalArgumentException("Invalid package name.");
                }
                if (HeadunitCatalog.find(safeArg) == null || HeadunitCatalog.PROTECTED.contains(safeArg)
                        || safeArg.contains(".nwd.")) {
                    throw new IllegalArgumentException("Package is protected or not in curated catalog.");
                }
                return "pm " + ("disable".equals(op) ? "disable-user" : "enable") + " --user 0 " + safeArg;
            case "tcp":
                if (!"5555".equals(safeArg) && !"8555".equals(safeArg)) {
                    throw new IllegalArgumentException("Port not allowed.");
                }
                return "settings put global adb_enabled 1 && setprop service.adb.tcp.port "
                        + safeArg + " && setprop ctl.restart adbd";
            case "tcpOff":
                return "setprop service.adb.tcp.port -1 && setprop ctl.restart adbd";
            default:
                throw new IllegalArgumentException("Unknown operation: " + op);
        }
    }
}
