package com.testable.branchlab;

/**
 * Concentrated, intentionally varied control-flow for JaCoCo branch metrics.
 * Each API uses a different predicate domain / shape (null-check + switch, pure switch,
 * numeric ladders, char classes, nested guards, loop + break, compound booleans).
 * Target: ~30–38 distinct branch endpoints across bytecode (JaCoCo counts comparisons).
 */
public final class BranchCoverageLab {

    private BranchCoverageLab() {
    }

    /** Shape: null guard + {@code switch} string (5 arms + default). */
    public static String priorityTier(String code) {
        if (code == null) {
            return "nil";
        }
        return switch (code) {
            case "P1" -> "critical";
            case "P2" -> "high";
            case "P3" -> "medium";
            case "P4" -> "low";
            default -> "unspecified";
        };
    }

    /** Shape: ordered numeric ladder (5 exits). */
    public static String moisturePct(double pct) {
        if (pct < 0) {
            return "invalid";
        }
        if (pct < 15) {
            return "arid";
        }
        if (pct < 40) {
            return "dry";
        }
        if (pct < 70) {
            return "humid";
        }
        return "saturated";
    }

    /** Shape: {@code switch} on verb upper (+ default). */
    public static String httpVerbBucket(String verb) {
        if (verb == null) {
            return "nil";
        }
        String v = verb.toUpperCase();
        return switch (v) {
            case "GET", "HEAD" -> "safe-read";
            case "POST" -> "create";
            case "PUT", "PATCH" -> "replace";
            case "DELETE" -> "remove";
            default -> "other";
        };
    }

    /** Shape: threshold staircase on latency ms (5 buckets). */
    public static String latencyBucket(int ms) {
        if (ms < 0) {
            return "invalid";
        }
        if (ms <= 10) {
            return "instant";
        }
        if (ms <= 80) {
            return "fast";
        }
        if (ms <= 250) {
            return "ok";
        }
        if (ms <= 1000) {
            return "slow";
        }
        return "timeout-risk";
    }

    /** Shape: {@code char} classification (hex digit + case). */
    public static int hexValue(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'a' && c <= 'f') {
            return 10 + (c - 'a');
        }
        if (c >= 'A' && c <= 'F') {
            return 10 + (c - 'A');
        }
        return -1;
    }

    /** Shape: independent booleans (8 combinations, collapsed to 4 returns via nesting). */
    public static String triFlag(boolean a, boolean b, boolean c) {
        if (a) {
            if (b) {
                return c ? "ABC" : "ABn";
            }
            return c ? "AnC" : "An_n";
        }
        if (b) {
            return c ? "nBC" : "nBn";
        }
        return c ? "nnC" : "nnn";
    }

    /** Shape: retry counter discrete bins. */
    public static String backoffMs(int attempt) {
        return switch (attempt) {
            case 0 -> "0";
            case 1 -> "50";
            case 2 -> "150";
            case 3 -> "400";
            default -> "1000";
        };
    }

    /** Shape: sign triage. */
    public static String popGrowth(double rate) {
        if (rate < -1e-6) {
            return "shrinking";
        }
        if (rate > 1e-6) {
            return "growing";
        }
        return "flat";
    }

    /** Shape: loop + early exit (digit hunt). */
    public static int indexOfDigit(String s) {
        if (s == null) {
            return -2;
        }
        if (s.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= '0' && ch <= '9') {
                return i;
            }
        }
        return -3;
    }

    /** Shape: weekday-ish ordinal bands via {@code switch} int range simulation. */
    public static String shiftCode(int dayIndex) {
        int d = ((dayIndex % 7) + 7) % 7;
        return switch (d) {
            case 0, 6 -> "weekend";
            case 1, 2, 3 -> "early-week";
            case 4 -> "mid-week";
            case 5 -> "pre-weekend";
            default -> "unknown";
        };
    }

    /** Shape: IPv4-style first-octet class ladder (simplified classful). */
    public static String ipv4RoughClass(int octet1) {
        if (octet1 < 0 || octet1 > 255) {
            return "bad";
        }
        if (octet1 < 128) {
            return "A-ish";
        }
        if (octet1 < 192) {
            return "B-ish";
        }
        if (octet1 < 224) {
            return "C-ish";
        }
        if (octet1 < 240) {
            return "D-ish";
        }
        return "E-ish";
    }

    /** Shape: compound range membership without nesting pollution. */
    public static String zoneHit(int x, int y) {
        boolean inGreen = x >= 10 && x <= 20 && y >= 5 && y <= 15;
        boolean inBlue = x >= 30 && x <= 40 || y >= 40 && y <= 50;
        if (inGreen && inBlue) {
            return "overlap";
        }
        if (inGreen) {
            return "green";
        }
        if (inBlue) {
            return "blue";
        }
        return "outside";
    }
}
