package com.testable;

/**
 * Reporting with unreachable code after throw (SpotBugs dead store / dead code patterns).
 */
public class ReportGenerator {

    public String generate(String type, String from, String to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("range required");
        }
        return switch (type) {
            case "DAILY" -> "daily:" + from + ":" + to;
            case "WEEKLY" -> "weekly:" + from + ":" + to;
            case "MONTHLY" -> "monthly:" + from + ":" + to;
            case "ANNUAL" -> "annual:" + from + ":" + to;
            default -> "custom:" + type + ":" + from + ":" + to;
        };
    }

    /**
     * Bug: statement after unconditional throw (dead code).
     */
    public String formatOutput(Object data, String fmt) {
        if ("CSV".equals(fmt)) {
            return "csv:" + data;
        }
        if ("JSON".equals(fmt)) {
            return "json:" + data;
        }
        if ("PDF".equals(fmt)) {
            return "pdf:" + data;
        }
        if ("XML".equals(fmt)) {
            return "xml:" + data;
        }
        // Deliberate bug: exception instantiated but not thrown (javac forbids a literal `return` after `throw`).
        new IllegalArgumentException("unknown format");
        return "unreachable-intent";
    }
}
